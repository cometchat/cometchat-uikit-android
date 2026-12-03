package com.cometchat.uikit.core

import android.content.Context
import android.os.Looper
import androidx.annotation.MainThread
import com.cometchat.calls.core.CallAppSettings
import com.cometchat.calls.core.CometChatCalls
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.utils.CallInitiationUtils
import com.cometchat.uikit.core.utils.CallingState
import com.cometchat.uikit.core.utils.CallsUtils
import com.cometchat.chat.core.AppSettings
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.ConversationUpdateSettings
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.MediaMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.events.CometChatEvents
import com.cometchat.uikit.core.offline.OfflineGate
import com.cometchat.uikit.core.offline.OfflineHub
import com.cometchat.uikit.core.offline.OfflineSend
import com.cometchat.uikit.core.utils.CometChatThreadSubscription
import com.cometchat.uikit.core.events.CometChatMessageEvent
import com.cometchat.uikit.core.events.MessageStatus
import com.cometchat.uikit.core.utils.CometChatLogger
import org.json.JSONObject

/**
 * The CometChatUIKit object provides utility methods for initializing and
 * interacting with the CometChat SDK in Jetpack Compose applications.
 * 
 * This is a simplified version without extension features.
 * 
 * Usage:
 * ```kotlin
 * val settings = UIKitSettings.UIKitSettingsBuilder()
 *     .setAppId("YOUR_APP_ID")
 *     .setRegion("YOUR_REGION")
 *     .setAuthKey("YOUR_AUTH_KEY")
 *     .build()
 * 
 * CometChatUIKit.init(context, settings, object : CometChat.CallbackListener<String>() {
 *     override fun onSuccess(result: String) { }
 *     override fun onError(e: CometChatException) { }
 * })
 * ```
 *
 * ## Threading contract (ENG-38658 / X5)
 *
 * [init], [initFromSettings], [login], [loginWithAuthToken] and [logout] MUST be
 * called from the main thread; each fails fast with [IllegalStateException]
 * when called from any other thread. Their callbacks are invoked on the main
 * thread by the underlying Chat SDK. The singleton's mutable state is marked
 * @Volatile so late writes are visible across threads, but the entry points
 * themselves are main-thread-only by contract.
 */
public object CometChatUIKit {
    private const val TAG = "CometChatUIKit"

    @Volatile
    private var authenticationSettings: UIKitSettings? = null

    /**
     * The kit-wide layout direction. Read once by each component when it is created, so a
     * change here applies to components created afterwards and never re-lays out live ones.
     */
    @Volatile
    private var layoutDirection: CometChatLayoutDirection = CometChatLayoutDirection.AUTO

    @Volatile
    private var isCallsSDKInitialized: Boolean = false

    @Volatile
    private var storedSessionSettingsBuilder: CometChatCalls.SessionSettingsBuilder? = null

    @Volatile
    private var applicationContext: Context? = null

    /**
     * The application context captured by [init] / [initFromSettings], for core code that has
     * no context of its own (e.g. `CometChatCalls.initiateCall`).
     */
    internal fun getApplicationContext(): Context? = applicationContext

    /**
     * Fails fast when a main-thread-only entry point is called off the main
     * thread. A wrong-thread call is a programming error: better an immediate,
     * clearly-attributed crash at the call site than settings written from two
     * threads or callbacks observed in a half-initialized state.
     */
    private fun requireMainThread(method: String) {
        check(Looper.myLooper() == Looper.getMainLooper()) {
            "CometChatUIKit.$method must be called from the main thread " +
                "(current: ${Thread.currentThread().name}). See the threading " +
                "contract in the CometChatUIKit documentation."
        }
    }

    /**
     * Initializes the CometChat SDK with the provided authentication settings.
     *
     * @param context The context of the calling activity or application
     * @param authSettings The UIKitSettings object containing the authentication settings
     * @param callbackListener The callback listener to handle initialization success or failure
     */
    @MainThread
    public fun init(
        context: Context,
        authSettings: UIKitSettings,
        callbackListener: CometChat.CallbackListener<String>?
    ) {
        requireMainThread("init")
        CometChatLogger.initFromContext(context)
        applicationContext = context.applicationContext
        authenticationSettings = authSettings
        applyLayoutDirection(authSettings)

        if (!checkAuthSettings(callbackListener)) return

        val appSettingsBuilder = AppSettings.AppSettingsBuilder()

        authenticationSettings?.let { settings ->
            val roles = settings.roles
            when {
                !roles.isNullOrEmpty() -> appSettingsBuilder.subscribePresenceForRoles(roles)
                settings.subscriptionType == "ALL_USERS" -> appSettingsBuilder.subscribePresenceForAllUsers()
                settings.subscriptionType == "FRIENDS" -> appSettingsBuilder.subscribePresenceForFriends()
            }

            appSettingsBuilder.autoEstablishSocketConnection(settings.autoEstablishSocketConnection)
            settings.region?.let { appSettingsBuilder.setRegion(it) }
            settings.overrideAdminHost?.let { appSettingsBuilder.overrideAdminHost(it) }
            settings.overrideClientHost?.let { appSettingsBuilder.overrideClientHost(it) }
            // G14: pass the offline config straight through to the SDK. Absent → offline off.
            settings.offlineConfig?.let { appSettingsBuilder.setOfflineConfig(it) }
        }

        val appSettings = appSettingsBuilder.build()

        val appId = authenticationSettings?.appId ?: return

        CometChat.init(
            context,
            appId,
            appSettings,
            object : CometChat.CallbackListener<String>() {
                override fun onSuccess(result: String) {
                    CometChat.setSource("uikit-v6", "android", "kotlin")

                    // Start the offline hub once, after SDK init succeeds (idempotent; inert while
                    // offline is off). Never tied to a ViewModel, never removed on logout.
                    OfflineHub.start()
                    OfflineHub.noteSession(CometChat.getLoggedInUser()?.uid)

                    // Auto-initialize CometChatCalls if enableCalling is true.
                    // The Calls SDK is a compileOnly dependency: a calling app adds
                    // com.cometchat:calls-sdk-android itself, a chat-only app has no copy of it.
                    // Only enter initCometChatCalls when the SDK is actually on the classpath,
                    // otherwise the first CometChatCalls.* reference throws NoClassDefFoundError
                    // and crashes the app at launch. If the flag is on but the artifact is
                    // missing, log and continue chat init instead of crashing.
                    if (authenticationSettings?.enableCalling == true && CallsUtils.isCallsSDKAvailable()) {
                        initCometChatCalls(context, callbackListener, result)
                    } else {
                        if (authenticationSettings?.enableCalling == true) {
                            CometChatLogger.w(
                                TAG,
                                "enableCalling=true but the CometChat Calls SDK is not on the " +
                                    "classpath; skipping Calls init. Add " +
                                    "com.cometchat:calls-sdk-android to enable calling."
                            )
                        }
                        callbackListener?.onSuccess(result)
                    }
                }

                override fun onError(e: CometChatException?) {
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Initializes the CometChat UIKit by reading configuration from the
     * `cometchat-settings.json` file located in the app's assets directory.
     *
     * This method reads the `uiKit` and `credentials` sections from the settings file,
     * builds [UIKitSettings], and delegates to the Chat SDK's `initFromSettings` method
     * which persists the `integrationSource` flag for telemetry attribution.
     *
     * The settings file must contain at minimum `appId` and `region` at the root level.
     * The `uiKit` section and `credentials` section are optional with sensible defaults.
     *
     * @param context The context of the calling activity or application
     * @param callbackListener The callback listener to handle initialization success or failure
     *
     */
    @MainThread
    public fun initFromSettings(
        context: Context,
        callbackListener: CometChat.CallbackListener<String>?
    ) {
        requireMainThread("initFromSettings")
        CometChatLogger.initFromContext(context)
        applicationContext = context.applicationContext
        // 1. Read cometchat-settings.json from assets
        val settingsJson: JSONObject
        try {
            val jsonString = context.assets.open("cometchat-settings.json").bufferedReader().use { it.readText() }
            settingsJson = JSONObject(jsonString)
        } catch (e: Exception) {
            callbackListener?.onError(
                CometChatException(
                    "ERR_SETTINGS_FILE_NOT_FOUND",
                    "cometchat-settings.json not found. Ensure the file exists at app/src/main/assets/.",
                    e.message ?: ""
                )
            )
            return
        }

        // 2. Parse uiKit + credentials sections and build UIKitSettings
        val appId = settingsJson.optString("appId", "")
        if (appId.isEmpty()) {
            callbackListener?.onError(
                CometChatException("ERR_SETTINGS_INVALID", "appId is required in cometchat-settings.json.", "")
            )
            return
        }

        val region = settingsJson.optString("region", "")
        if (region.isEmpty()) {
            callbackListener?.onError(
                CometChatException("ERR_SETTINGS_INVALID", "region is required in cometchat-settings.json.", "")
            )
            return
        }

        val credentials = settingsJson.optJSONObject("credentials")
        val authKey = credentials?.optString("authKey", "") ?: ""

        val uiKitSection = settingsJson.optJSONObject("uiKit")
        val subscribePresenceForAllUsers = uiKitSection?.optBoolean("subscribePresenceForAllUsers", true) ?: true
        // Calling toggle for the file-based path (ENG-37369) — without this the
        // settings door could never initialize the Calls SDK at all (UIKitSettings
        // defaults enableCalling to false and the file was the only input here).
        val enableCalling = uiKitSection?.optBoolean("enableCalling", false) ?: false
        // On by default, like the builder path — an absent key must not silently disable the feature.
        val enableThreadSubscription = uiKitSection?.optBoolean("enableThreadSubscription", true) ?: true

        // The thread-subscription setter is deprecated but still the only global opt-out, and the
        // settings file must keep honouring an explicit `false`.
        @Suppress("DEPRECATION")
        val settingsBuilder = UIKitSettings.UIKitSettingsBuilder()
            .setAppId(appId)
            .setRegion(region)
            .setEnableCalling(enableCalling)
            .setEnableThreadSubscription(enableThreadSubscription)

        if (authKey.isNotEmpty()) {
            settingsBuilder.setAuthKey(authKey)
        }

        if (subscribePresenceForAllUsers) {
            settingsBuilder.subscribePresenceForAllUsers()
        }

        authenticationSettings = settingsBuilder.build()

        // 3. Delegate to Chat SDK's initFromSettings which reads the chatSDK section
        //    and persists integrationSource = "ai-agent"
        CometChat.initFromSettings(
            context,
            object : CometChat.CallbackListener<String>() {
                override fun onSuccess(result: String) {
                    CometChat.setSource("uikit-v6", "android", "kotlin")

                    // Start the offline hub once, after SDK init succeeds (idempotent; inert while
                    // offline is off). The SDK's initFromSettings reads the offline config from
                    // cometchat-settings.json itself.
                    OfflineHub.start()
                    OfflineHub.noteSession(CometChat.getLoggedInUser()?.uid)

                    // 4. Auto-initialize CometChatCalls if enableCalling is true.
                    //    fromSettings = true routes the Calls SDK through its own
                    //    telemetry-aware initFromSettings so integrationSource =
                    //    "ai-agent" propagates past the Chat SDK (ENG-37369).
                    // Guard on Calls SDK presence (compileOnly, so it may be absent) so a
                    // settings.json with enableCalling:true but no calls-sdk artifact logs and
                    // continues rather than crashing with NoClassDefFoundError at launch.
                    if (authenticationSettings?.enableCalling == true && CallsUtils.isCallsSDKAvailable()) {
                        initCometChatCalls(context, callbackListener, result, fromSettings = true)
                    } else {
                        if (authenticationSettings?.enableCalling == true) {
                            CometChatLogger.w(
                                TAG,
                                "enableCalling=true but the CometChat Calls SDK is not on the " +
                                    "classpath; skipping Calls init. Add " +
                                    "com.cometchat:calls-sdk-android to enable calling."
                            )
                        }
                        callbackListener?.onSuccess(result)
                    }
                }

                override fun onError(e: CometChatException?) {
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Initializes the CometChatCalls SDK internally.
     * Called automatically when enableCalling is set to true in UIKitSettings.
     *
     * @param context The application context
     * @param callbackListener The callback listener to notify after Calls SDK initialization
     * @param chatInitResult The result from CometChat SDK initialization
     * @param fromSettings true when the app entered through [initFromSettings] — routes the
     * Calls SDK through its telemetry-aware CometChatCalls.initFromSettings (reads the same
     * assets/cometchat-settings.json and persists integrationSource = "ai-agent", ENG-37369);
     * false keeps the plain CometChatCalls.init (integrationSource = "manual"), preserving
     * existing behavior for the [init] path.
     */
    private fun initCometChatCalls(
        context: Context,
        callbackListener: CometChat.CallbackListener<String>?,
        chatInitResult: String,
        fromSettings: Boolean = false
    ) {
        // The Calls SDK is a compileOnly dependency, so any reference below can throw
        // NoClassDefFoundError / LinkageError at runtime when the artifact is absent. Callers already
        // gate on CallsUtils.isCallsSDKAvailable(), but this catch is a defensive backstop so a Calls
        // SDK linkage failure can never break chat init — we log it, mark calling uninitialized, and
        // still report the Chat SDK success.
        try {
            // Store the custom sessionSettingsBuilder if provided
            storedSessionSettingsBuilder = authenticationSettings?.callSettingsBuilder as? CometChatCalls.SessionSettingsBuilder

            val callsInitCallback = object : CometChatCalls.CallbackListener<String>() {
                override fun onSuccess(result: String?) {
                    CometChatLogger.d(TAG, "CometChatCalls initialized successfully: $result")
                    isCallsSDKInitialized = true
                    callbackListener?.onSuccess(chatInitResult)
                }

                override fun onError(e: com.cometchat.calls.exceptions.CometChatException?) {
                    CometChatLogger.e(TAG, "CometChatCalls initialization failed: ${e?.message}")
                    isCallsSDKInitialized = false
                    // Still report success for Chat SDK, but log the Calls SDK error
                    callbackListener?.onSuccess(chatInitResult)
                }
            }

            if (fromSettings) {
                // The settings file is guaranteed present on this path — initFromSettings()
                // already read it. The Calls SDK reads appId/region (+ optional callsSDK
                // host overrides) from the file itself.
                CometChatCalls.initFromSettings(context, callsInitCallback)
                return
            }

            val appId = authenticationSettings?.appId
            val region = authenticationSettings?.region
            val clientHost = authenticationSettings?.overrideClientHost
            val adminHost = authenticationSettings?.overrideAdminHost
            val callsHost = authenticationSettings?.overrideCallsHost

            if (appId.isNullOrEmpty() || region.isNullOrEmpty()) {
                CometChatLogger.e(TAG, "Cannot initialize CometChatCalls: missing appId or region")
                callbackListener?.onSuccess(chatInitResult)
                return
            }

            // The Calls SDK keeps the hosts of its first init (ApiConnection is one-shot), so every
            // override the app gave the UIKit is forwarded here: admin and client as the Chat SDK
            // got them, plus the Calls host the call-token requests go to.
            val callAppSettings = CallAppSettings.CallAppSettingBuilder()
                .setAppId(appId)
                .setRegion(region)
                .setHost(clientHost)
                .apply {
                    adminHost?.takeIf { it.isNotBlank() }?.let { overrideAdminHost(it) }
                    clientHost?.takeIf { it.isNotBlank() }?.let { overrideClientHost(it) }
                    callsHost?.takeIf { it.isNotBlank() }?.let { overrideCallsHost(it) }
                }
                .build()

            CometChatCalls.init(context, callAppSettings, callsInitCallback)
        } catch (t: Throwable) {
            // NoClassDefFoundError / LinkageError (Calls SDK absent), or any unexpected failure.
            CometChatLogger.e(TAG, "Skipping CometChatCalls init (Calls SDK unavailable): ${t.message}")
            isCallsSDKInitialized = false
            callbackListener?.onSuccess(chatInitResult)
        }
    }

    /**
     * Checks if the authentication settings are valid.
     *
     * @param onError The callback listener to handle the error case
     * @return True if the authentication settings are valid, false otherwise
     */
    private fun checkAuthSettings(onError: CometChat.CallbackListener<*>?): Boolean {
        if (authenticationSettings == null) {
            onError?.onError(
                CometChatException(
                    "ERR",
                    "Authentication null",
                    "Populate authSettings before initializing"
                )
            )
            return false
        }

        if (authenticationSettings?.appId == null) {
            onError?.onError(
                CometChatException(
                    "appIdErr",
                    "APP ID null",
                    "Populate authSettings before initializing"
                )
            )
            return false
        }
        return true
    }

    /**
     * Retrieves the currently logged-in user.
     *
     * @return The User object representing the logged-in user, or null if no user is logged in
     */
    public fun getLoggedInUser(): User? = CometChat.getLoggedInUser()

    /**
     * Checks if the SDK has been initialized.
     *
     * @return True if the SDK is initialized, false otherwise
     */
    public fun isSDKInitialized(): Boolean = CometChat.isInitialized()

    /**
     * Checks if the CometChatCalls SDK has been initialized.
     * This will return true only if enableCalling was set to true in UIKitSettings
     * and the Calls SDK was successfully initialized.
     *
     * @return True if the Calls SDK is initialized, false otherwise
     */
    public fun isCallsSDKInitialized(): Boolean = isCallsSDKInitialized

    /**
     * Checks whether calling is available for the logged-in user: calling is enabled, the
     * CometChatCalls SDK is initialized, and it is logged in as the same user as the Chat SDK.
     *
     * A failed Calls SDK login does not fail [login] or [loginWithAuthToken]; chat stays logged in
     * and this returns false until the next successful login. Use it to hide or disable call
     * actions.
     *
     * @return True if the Calls SDK is logged in as the current chat user, false otherwise
     */
    public fun isCallsLoggedIn(): Boolean {
        if (authenticationSettings?.enableCalling != true || !isCallsSDKInitialized) return false
        val chatUid = CometChat.getLoggedInUser()?.uid ?: return false
        // compileOnly Calls SDK: guard the reference so a missing artifact reads as "not logged in".
        return runCatching { CometChatCalls.getLoggedInUser()?.uid == chatUid }.getOrDefault(false)
    }

    /**
     * Checks whether the thread-subscription (follow/unfollow) feature is enabled.
     * Reads [UIKitSettings.enableThreadSubscription], which is **on by default** — an
     * integrator opts OUT with the deprecated `setEnableThreadSubscription(false)`. Before init there are
     * no settings to read, so the default applies there too. The thread-subscription UI
     * surfaces are gated on this; when false, neither the thread-header control nor the
     * message action-sheet option renders.
     *
     * @return True if thread subscription is enabled, false only if explicitly disabled
     */
    public fun isThreadSubscriptionEnabled(): Boolean = authenticationSettings?.enableThreadSubscription ?: true

    /**
     * Whether the Pin Message feature is enabled for this app. Delegates to the SDK feature flag
     * ([CometChat.isPinMessageEnabled]), which treats an absent flag as enabled. The pin/unpin
     * action-sheet options and the Pinned Messages panel are gated on this.
     */
    public fun isPinMessageEnabled(): Boolean = CometChat.isPinMessageEnabled()

    /**
     * Whether the Save Message feature is enabled for this app. Delegates to the SDK feature flag
     * ([CometChat.isSaveMessageEnabled]). The save/unsave action-sheet options and the Saved
     * Messages view are gated on this.
     */
    public fun isSaveMessageEnabled(): Boolean = CometChat.isSaveMessageEnabled()

    /**
     * Whether the Pin Conversation feature is enabled for this app. Delegates to the SDK feature
     * flag ([CometChat.isPinConversationEnabled]). The pin/unpin conversation option is gated on this.
     */
    public fun isPinConversationEnabled(): Boolean = CometChat.isPinConversationEnabled()

    /**
     * Gets the custom SessionSettingsBuilder if one was provided during initialization,
     * or null if using defaults.
     *
     * This can be used by call components to get the configured SessionSettingsBuilder
     * for joining sessions. If null, components should create a default SessionSettingsBuilder.
     *
     * @return The custom CometChatCalls.SessionSettingsBuilder if provided, null otherwise
     */
    public fun getSessionSettingsBuilder(): CometChatCalls.SessionSettingsBuilder? = storedSessionSettingsBuilder

    /**
     * Logs in a user with the specified UID.
     *
     * The Chat SDK decides whether a login is needed: the same uid with a stored session resolves
     * locally with the stored user, a different uid ends that session and logs in for real.
     *
     * @param uid The UID of the user to be logged in
     * @param callbackListener The callback listener to handle login success or failure
     */
    @MainThread
    public fun login(uid: String, callbackListener: CometChat.CallbackListener<User>?) {
        requireMainThread("login")
        if (!checkAuthSettings(callbackListener)) return

        val authKey = authenticationSettings?.authKey ?: ""
        CometChat.login(uid, authKey, loginListener(callbackListener))
    }

    /**
     * Logs in a user with the provided authentication token.
     *
     * The Chat SDK decides whether a login is needed: the same token resolves locally with the
     * stored user, a different token ends the stored session and logs in for real.
     *
     * @param authToken The authentication token for the user
     * @param callbackListener The callback listener to handle the login result
     */
    @MainThread
    public fun loginWithAuthToken(authToken: String, callbackListener: CometChat.CallbackListener<User>?) {
        requireMainThread("loginWithAuthToken")
        if (!checkAuthSettings(callbackListener)) return

        CometChat.login(authToken, loginListener(callbackListener))
    }

    /**
     * The SDK login result, shared by both login doors so a resumed session and a fresh one run
     * the same steps: note the session, then the Calls SDK login when calling is on.
     */
    private fun loginListener(callbackListener: CometChat.CallbackListener<User>?) =
        object : CometChat.CallbackListener<User>() {
            override fun onSuccess(user: User) {
                // A login as a different uid ends the previous session and bumps gen; the
                // same uid (token refresh) does not clear. Inert while offline is off.
                OfflineHub.noteSession(user.uid)
                if (authenticationSettings?.enableCalling == true && isCallsSDKInitialized) {
                    loginCometChatCalls(user, callbackListener)
                } else {
                    callbackListener?.onSuccess(user)
                }
            }

            override fun onError(e: CometChatException?) {
                // A failed switch to another user has already logged the stored session out in
                // the SDK; end it in the hub too so it does not keep the previous uid.
                if (getLoggedInUser() == null) OfflineHub.noteNoSession()
                e?.let { callbackListener?.onError(it) }
            }
        }

    /**
     * Logs in to the CometChatCalls SDK using the current user's auth token.
     * Called automatically after successful CometChat login when calling is enabled.
     * v5 requires CometChatCalls.login() to cache the auth token internally.
     * A Calls failure is logged and the chat login still succeeds, as in [init]: chat is logged
     * in, and calling is unavailable until the next login. [isCallsLoggedIn] reports which.
     */
    private fun loginCometChatCalls(user: User, callbackListener: CometChat.CallbackListener<User>?) {
        val authToken = CometChat.getUserAuthToken()
        CometChatCalls.login(authToken, object : CometChatCalls.CallbackListener<com.cometchat.calls.model.CallUser>() {
            override fun onSuccess(callUser: com.cometchat.calls.model.CallUser?) {
                callbackListener?.onSuccess(user)
                CometChatLogger.d(TAG, "CometChatCalls login successful")
            }

            override fun onError(e: com.cometchat.calls.exceptions.CometChatException?) {
                CometChatLogger.w(TAG, "CometChatCalls login failed, continuing without calling: ${e?.message}")
                callbackListener?.onSuccess(user)
            }
        })
    }

    /**
     * Logs out the currently logged-in user.
     *
     * @param callbackListener The callback listener to handle the logout result
     */
    @MainThread
    public fun logout(callbackListener: CometChat.CallbackListener<String>?) {
        requireMainThread("logout")
        // Calls end with the user, as on Flutter: the other side must not be left ringing or
        // talking to someone who has gone. Done first, while the Calls login can still send.
        // A call still ringing here is stopped by the Push SDK on the Calls logout.
        endCallsBeforeLogout { logoutChat(callbackListener) }
    }

    /**
     * Cancels the outgoing call still ringing, if any, and leaves a joined call, then runs [then]
     * — after the cancel reports back or [LOGOUT_CALL_TEARDOWN_MS] at the latest.
     */
    private fun endCallsBeforeLogout(then: () -> Unit) {
        if (authenticationSettings?.enableCalling != true || !isCallsSDKInitialized ||
            !CallsUtils.isCallsSDKAvailable()
        ) {
            then()
            return
        }
        runCatching {
            CometChatCalls.getActiveSession()?.takeIf { it.isSessionJoined() }?.leave()
        }
        val outgoing = CallingState.ringingOutgoingCall?.sessionId
        if (outgoing.isNullOrEmpty()) {
            then()
            return
        }
        CallingState.ringingOutgoingCall = null
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        var done = false
        val proceed = Runnable {
            if (done) return@Runnable
            done = true
            then()
        }
        main.postDelayed(proceed, LOGOUT_CALL_TEARDOWN_MS)
        CallInitiationUtils.endCall(outgoing, UIKitConstants.CallStatusConstants.CANCELLED) {
            main.post { main.removeCallbacks(proceed); proceed.run() }
        }
    }

    private const val LOGOUT_CALL_TEARDOWN_MS = 3_000L

    private fun logoutChat(callbackListener: CometChat.CallbackListener<String>?) {
        CometChat.logout(object : CometChat.CallbackListener<String>() {
            override fun onSuccess(successMessage: String) {
                // End the offline session: bump gen so in-flight events are dropped, and clear the
                // hub's per-send dedupe. SDK listener registrations are kept (survive logout).
                OfflineHub.onLogout()
                // Cleanup the events bridge on logou
                if (authenticationSettings?.enableCalling == true && isCallsSDKInitialized) {
                    CometChatCalls.logout(object : CometChatCalls.CallbackListener<String>() {
                        override fun onSuccess(result: String?) {
                            callbackListener?.onSuccess(successMessage)
                        }

                        override fun onError(e: com.cometchat.calls.exceptions.CometChatException?) {
                            e?.let { callbackListener?.onError(CometChatException(e.code, e.message)) }
                        }
                    })
                } else {
                    callbackListener?.onSuccess(successMessage)
                }
            }

            override fun onError(e: CometChatException?) {
                e?.let { callbackListener?.onError(it) }
            }
        })
    }

    /**
     * Creates a new user in the CometChat platform.
     *
     * @param user The user object containing the details of the user to be created
     * @param callbackListener The callback listener to handle the create user result
     */
    public fun createUser(user: User, callbackListener: CometChat.CallbackListener<User>?) {
        if (!checkAuthSettings(callbackListener)) return

        val authKey = authenticationSettings?.authKey ?: ""
        CometChat.createUser(
            user,
            authKey,
            object : CometChat.CallbackListener<User>() {
                override fun onSuccess(createdUser: User) {
                    callbackListener?.onSuccess(createdUser)
                }

                override fun onError(e: CometChatException?) {
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Sends a text message.
     *
     * @param textMessage The text message to be sent
     * @param callbackListener The callback listener to handle the send result
     */
    public fun sendTextMessage(
        textMessage: TextMessage,
        callbackListener: CometChat.CallbackListener<TextMessage>?
    ) {
        // Offline send seam (W4). With offline off this is skipped entirely and today's path runs;
        // with offline on, OfflineSend handles the send and returns true.
        if (OfflineGate.isOn() && OfflineSend.interceptTextMessage(textMessage, callbackListener)) return
        if (textMessage.sender == null) {
            textMessage.sender = CometChat.getLoggedInUser()
        }
        if (textMessage.muid.isNullOrEmpty()) {
            textMessage.muid = System.currentTimeMillis().toString()
        }
        if (textMessage.sentAt == 0L) {
            textMessage.sentAt = System.currentTimeMillis() / 1000
        }


        // Emit IN_PROGRESS event
        CometChatEvents.emitMessageEvent(
            CometChatMessageEvent.MessageSent(textMessage, MessageStatus.IN_PROGRESS)
        )

        CometChat.sendMessage(
            textMessage,
            object : CometChat.CallbackListener<TextMessage>() {
                override fun onSuccess(message: TextMessage) {
                    // The server subscribes the sender on every send but stamps the flag only on
                    // fetched copies — the resolved send result arrives flagless. Stamp it here:
                    // a reply also mirrors the flip onto its parent thread (Case 4), a root is
                    // stamped for its own future thread (Case 2).
                    CometChatThreadSubscription.applyOwnMessageSent(message)
                    // Emit SUCCESS event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(message, MessageStatus.SUCCESS)
                    )
                    callbackListener?.onSuccess(message)
                }

                override fun onError(e: CometChatException?) {
                    textMessage.metadata = placeErrorObjectInMetaData(e)
                    // Emit ERROR event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(textMessage, MessageStatus.ERROR)
                    )
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Sends a media message.
     *
     * @param mediaMessage The media message to be sent
     * @param callbackListener The callback listener to handle the send result
     */
    public fun sendMediaMessage(
        mediaMessage: MediaMessage,
        callbackListener: CometChat.CallbackListener<MediaMessage>?
    ) {
        // Offline send seam (W4). With offline off this is skipped entirely and today's path runs;
        // with offline on, OfflineSend handles the send and returns true.
        if (OfflineGate.isOn() && OfflineSend.interceptMediaMessage(mediaMessage, callbackListener)) return

        CometChatLogger.d(
            "CometChatUIKit",
            "sendMediaMessage: file=${mediaMessage.file?.absolutePath}, fileSize=${mediaMessage.file?.length()}, type=${mediaMessage.type}"
        )

        if (mediaMessage.sender == null) {
            mediaMessage.sender = CometChat.getLoggedInUser()
        }
        if (mediaMessage.muid.isNullOrEmpty()) {
            mediaMessage.muid = System.currentTimeMillis().toString()
        }
        if (mediaMessage.sentAt == 0L) {
            mediaMessage.sentAt = System.currentTimeMillis() / 1000
        }

        // Emit IN_PROGRESS event
        CometChatEvents.emitMessageEvent(
            CometChatMessageEvent.MessageSent(mediaMessage, MessageStatus.IN_PROGRESS)
        )

        CometChat.sendMediaMessage(
            mediaMessage,
            object : CometChat.CallbackListener<MediaMessage>() {
                override fun onSuccess(message: MediaMessage) {
                    // The server subscribes the sender on every send but stamps the flag only on
                    // fetched copies — the resolved send result arrives flagless. Stamp it here:
                    // a reply also mirrors the flip onto its parent thread (Case 4), a root is
                    // stamped for its own future thread (Case 2).
                    CometChatThreadSubscription.applyOwnMessageSent(message)
                    // Emit SUCCESS event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(message, MessageStatus.SUCCESS)
                    )
                    callbackListener?.onSuccess(message)
                }

                override fun onError(e: CometChatException?) {
                    CometChatLogger.e("CometChatUIKit", "sendMediaMessage ERROR: code=${e?.code}, message=${e?.message}")
                    mediaMessage.metadata = placeErrorObjectInMetaData(e)
                    // Emit ERROR event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(mediaMessage, MessageStatus.ERROR)
                    )
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Sends a custom message.
     *
     * @param customMessage The custom message to be sent
     * @param callbackListener The callback listener to handle the send result
     */
    public fun sendCustomMessage(
        customMessage: CustomMessage,
        callbackListener: CometChat.CallbackListener<CustomMessage>?
    ) {
        // Offline send seam (W4). With offline off this is skipped entirely and today's path runs;
        // with offline on, OfflineSend handles the send and returns true.
        if (OfflineGate.isOn() && OfflineSend.interceptCustomMessage(customMessage, callbackListener)) return
        if (customMessage.sender == null) {
            customMessage.sender = CometChat.getLoggedInUser()
        }
        if (customMessage.muid.isNullOrEmpty()) {
            customMessage.muid = System.currentTimeMillis().toString()
        }
        if (customMessage.sentAt == 0L) {
            customMessage.sentAt = System.currentTimeMillis() / 1000
        }
        customMessage.shouldSendNotification(true)

        // Emit IN_PROGRESS event
        CometChatEvents.emitMessageEvent(
            CometChatMessageEvent.MessageSent(customMessage, MessageStatus.IN_PROGRESS)
        )

        CometChat.sendCustomMessage(
            customMessage,
            object : CometChat.CallbackListener<CustomMessage>() {
                override fun onSuccess(message: CustomMessage) {
                    // The server subscribes the sender on every send but stamps the flag only on
                    // fetched copies — the resolved send result arrives flagless. Stamp it here:
                    // a reply also mirrors the flip onto its parent thread (Case 4), a root is
                    // stamped for its own future thread (Case 2).
                    CometChatThreadSubscription.applyOwnMessageSent(message)
                    // Emit SUCCESS event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(message, MessageStatus.SUCCESS)
                    )
                    callbackListener?.onSuccess(message)
                }

                override fun onError(e: CometChatException?) {
                    customMessage.metadata = placeErrorObjectInMetaData(e)
                    // Emit ERROR event
                    CometChatEvents.emitMessageEvent(
                        CometChatMessageEvent.MessageSent(customMessage, MessageStatus.ERROR)
                    )
                    e?.let { callbackListener?.onError(it) }
                }
            }
        )
    }

    /**
     * Gets the conversation update settings.
     *
     * @return The ConversationUpdateSettings object
     */
    public fun getConversationUpdateSettings(): ConversationUpdateSettings {
        return CometChat.getConversationUpdateSettings()
    }

    /**
     * Gets the current authentication settings.
     *
     * @return The UIKitSettings object, or null if not initialized
     */
    public fun getAuthSettings(): UIKitSettings? = authenticationSettings

    /**
     * Changes the kit-wide layout direction at runtime.
     *
     * Applies to components created afterwards; components already on screen keep the
     * direction they resolved when created (recreate the activity to re-apply). Does not
     * change the app's direction, language, digits or dates. The initial value comes from
     * [UIKitSettings.UIKitSettingsBuilder.setLayoutDirection].
     *
     * @param direction [CometChatLayoutDirection.AUTO] to follow the app, or a forced direction
     */
    @JvmStatic
    public fun setLayoutDirection(direction: CometChatLayoutDirection) {
        layoutDirection = direction
    }

    /**
     * Applies the direction set on the [UIKitSettings] builder. Settings built without
     * [UIKitSettings.UIKitSettingsBuilder.setLayoutDirection] leave the current direction
     * alone, so a re-init (after logout, or per activity) doesn't undo [setLayoutDirection].
     */
    internal fun applyLayoutDirection(settings: UIKitSettings) {
        if (settings.isLayoutDirectionSet) layoutDirection = settings.layoutDirection
    }

    /**
     * The kit-wide layout direction: the last [setLayoutDirection] call, or the value set on
     * the [UIKitSettings] builder at init, whichever came last. [CometChatLayoutDirection.AUTO]
     * until either is set.
     */
    @JvmStatic
    public fun getLayoutDirection(): CometChatLayoutDirection = layoutDirection

    /**
     * Places error information in the message metadata.
     *
     * @param e The CometChatException to extract error info from
     * @return A JSONObject containing the error information
     */
    private fun placeErrorObjectInMetaData(e: CometChatException?): JSONObject {
        val jsonObject = JSONObject()
        try {
            jsonObject.put("error", e?.message ?: "Unknown error")
            jsonObject.put("errorCode", e?.code ?: "UNKNOWN")
            jsonObject.put("errorDetails", e?.details ?: "")
        } catch (ex: Exception) {
            // Ignore JSON exceptions
        }
        return jsonObject
    }
}
