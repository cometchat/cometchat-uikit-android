package com.cometchat.uikit.core

import android.os.Looper
import com.cometchat.calls.core.CometChatCalls
import com.cometchat.calls.model.CallUser
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.offline.OfflineHub
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq
import org.mockito.kotlin.times

/**
 * ENG-57965: CometChatUIKit.login / loginWithAuthToken hand every call to the Chat SDK and let it
 * decide. There is no stored-session pre-check in the Kit any more.
 *
 * [FakeSdk] stands in for the Chat SDK behind the mocked `CometChat.login` and follows its session
 * rule (CometChat.java login(uid) and login(authToken)): the same uid or token with a stored
 * session resolves locally with the stored user, anything else ends the session and goes to the
 * server, which fails while offline. Its [FakeSdk.serverLogins] counts those server round trips.
 * The fake proves the Kit adds no request and no shortcut of its own. It cannot show the real SDK
 * makes no HTTP call; that belongs to the SDK's own tests.
 */
class CometChatUIKitLoginTest : FunSpec({

    class FakeSdk {
        var storedUid: String? = null
        var storedToken: String? = null
        var online = true
        var serverLogins = 0
        var tokenOwner: (String) -> String = { it.removePrefix("token-") }

        fun storedUser(): User? = storedUid?.let { User().apply { uid = it } }

        fun loginUid(uid: String, listener: CometChat.CallbackListener<User>) {
            if (storedUid == uid && storedToken != null) return listener.onSuccess(storedUser())
            server(listener) { storedUid = uid; storedToken = "token-$uid" }
        }

        fun loginToken(token: String, listener: CometChat.CallbackListener<User>) {
            if (storedToken == token && storedUid != null) return listener.onSuccess(storedUser())
            server(listener) { storedUid = tokenOwner(token); storedToken = token }
        }

        private fun server(listener: CometChat.CallbackListener<User>, store: () -> Unit) {
            storedUid = null // logout() of the previous session
            storedToken = null
            serverLogins++
            if (!online) {
                return listener.onError(CometChatException("ERROR_INTERNET_UNAVAILABLE", "offline"))
            }
            store()
            listener.onSuccess(storedUser())
        }
    }

    class Recorder : CometChat.CallbackListener<User>() {
        var user: User? = null
        var error: CometChatException? = null
        override fun onSuccess(result: User) { user = result }
        override fun onError(e: CometChatException?) { error = e }
    }

    lateinit var looperStatic: MockedStatic<Looper>
    lateinit var chatStatic: MockedStatic<CometChat>
    lateinit var callsStatic: MockedStatic<CometChatCalls>
    lateinit var sdk: FakeSdk
    var callsLogins = 0
    var callsFails = false
    var callsUid: String? = null

    fun setKitField(name: String, value: Any?) {
        CometChatUIKit::class.java.getDeclaredField(name).apply { isAccessible = true }.set(CometChatUIKit, value)
    }

    fun configureKit(enableCalling: Boolean = false) {
        setKitField(
            "authenticationSettings",
            UIKitSettings.UIKitSettingsBuilder().setAppId("app").setRegion("us").setAuthKey("key")
                .setEnableCalling(enableCalling).build()
        )
        setKitField("isCallsSDKInitialized", enableCalling)
    }

    beforeTest {
        sdk = FakeSdk()
        callsLogins = 0
        callsFails = false
        callsUid = null
        OfflineHub.resetForTest()

        looperStatic = Mockito.mockStatic(Looper::class.java)
        val main = Mockito.mock(Looper::class.java)
        looperStatic.`when`<Looper> { Looper.getMainLooper() }.thenReturn(main)
        looperStatic.`when`<Looper?> { Looper.myLooper() }.thenReturn(main)

        chatStatic = Mockito.mockStatic(CometChat::class.java)
        chatStatic.`when`<User?> { CometChat.getLoggedInUser() }.thenAnswer { sdk.storedUser() }
        chatStatic.`when`<String?> { CometChat.getUserAuthToken() }.thenAnswer { sdk.storedToken }
        chatStatic.`when`<Unit> { CometChat.login(any<String>(), any<String>(), any()) }.thenAnswer { inv ->
            @Suppress("UNCHECKED_CAST")
            sdk.loginUid(inv.getArgument(0), inv.getArgument(2) as CometChat.CallbackListener<User>)
            null
        }
        chatStatic.`when`<Unit> { CometChat.login(any<String>(), any<CometChat.CallbackListener<User>>()) }
            .thenAnswer { inv ->
                @Suppress("UNCHECKED_CAST")
                sdk.loginToken(inv.getArgument(0), inv.getArgument(1) as CometChat.CallbackListener<User>)
                null
            }

        callsStatic = Mockito.mockStatic(CometChatCalls::class.java)
        callsStatic.`when`<Unit> { CometChatCalls.login(anyOrNull(), any()) }.thenAnswer { inv ->
            callsLogins++
            @Suppress("UNCHECKED_CAST")
            val listener = inv.getArgument(1) as CometChatCalls.CallbackListener<CallUser>
            if (callsFails) {
                listener.onError(com.cometchat.calls.exceptions.CometChatException("ERR", "calls offline"))
            } else {
                callsUid = sdk.storedUid
                listener.onSuccess(null)
            }
            null
        }
        callsStatic.`when`<CallUser?> { CometChatCalls.getLoggedInUser() }
            .thenAnswer { callsUid?.let { CallUser(it, it) } }

        configureKit()
    }

    afterTest {
        looperStatic.close()
        chatStatic.close()
        callsStatic.close()
        setKitField("authenticationSettings", null)
        setKitField("isCallsSDKInitialized", false)
        OfflineHub.resetForTest()
    }

    // ---- uid path ----

    test("uid, no session: a real login as that uid") {
        val r = Recorder()
        CometChatUIKit.login("uid-1", r)

        chatStatic.verify({ CometChat.login(eq("uid-1"), eq("key"), any()) }, times(1))
        sdk.serverLogins shouldBe 1
        r.user.shouldNotBeNull().uid shouldBe "uid-1"
    }

    test("uid, same session: resolves with the stored user and no server login") {
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        val r = Recorder()
        CometChatUIKit.login("uid-1", r)

        chatStatic.verify({ CometChat.login(eq("uid-1"), eq("key"), any()) }, times(1))
        sdk.serverLogins shouldBe 0
        r.user.shouldNotBeNull().uid shouldBe "uid-1"
    }

    test("uid, different session: a real login online, the SDK's error offline") {
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        val online = Recorder()
        CometChatUIKit.login("uid-2", online)
        sdk.serverLogins shouldBe 1
        online.user.shouldNotBeNull().uid shouldBe "uid-2"

        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"; sdk.online = false
        val offline = Recorder()
        CometChatUIKit.login("uid-2", offline)
        sdk.serverLogins shouldBe 2
        offline.user.shouldBeNull()
        offline.error.shouldNotBeNull().code shouldBe "ERROR_INTERNET_UNAVAILABLE"
    }

    // ---- token path ----

    test("token, no session: a real login with that token") {
        val r = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-1", r)

        chatStatic.verify({ CometChat.login(eq("token-uid-1"), any<CometChat.CallbackListener<User>>()) }, times(1))
        sdk.serverLogins shouldBe 1
        r.user.shouldNotBeNull().uid shouldBe "uid-1"
    }

    test("token, same session: resolves with the stored user and no server login") {
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        val r = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-1", r)

        chatStatic.verify({ CometChat.login(eq("token-uid-1"), any<CometChat.CallbackListener<User>>()) }, times(1))
        sdk.serverLogins shouldBe 0
        r.user.shouldNotBeNull().uid shouldBe "uid-1"
    }

    test("token, different session: never the stored user; a real login online, the SDK's error offline") {
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        val online = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-2", online)
        sdk.serverLogins shouldBe 1
        online.user.shouldNotBeNull().uid shouldBe "uid-2"

        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"; sdk.online = false
        val offline = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-2", offline)
        sdk.serverLogins shouldBe 2
        offline.user.shouldBeNull()
        offline.error.shouldNotBeNull().code shouldBe "ERROR_INTERNET_UNAVAILABLE"
    }

    // ---- resumed path runs the same steps as a fresh login ----

    test("a resumed session notes the session with OfflineHub") {
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        CometChatUIKit.loginWithAuthToken("token-uid-1", Recorder())
        OfflineHub.gen shouldBe 0L

        // The hub now holds uid-1, so a switch to another uid ends that session.
        OfflineHub.noteSession("uid-2")
        OfflineHub.gen shouldBe 1L
    }

    test("a resumed session logs in to the Calls SDK when calling is on") {
        configureKit(enableCalling = true)
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"

        val byToken = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-1", byToken)
        val byUid = Recorder()
        CometChatUIKit.login("uid-1", byUid)

        sdk.serverLogins shouldBe 0
        callsLogins shouldBe 2
        byToken.user.shouldNotBeNull().uid shouldBe "uid-1"
        byUid.user.shouldNotBeNull().uid shouldBe "uid-1"
    }

    test("a Calls login failure is logged and the chat login still succeeds, on both paths") {
        configureKit(enableCalling = true)
        callsFails = true

        val fresh = Recorder()
        CometChatUIKit.login("uid-1", fresh)
        val resumed = Recorder()
        CometChatUIKit.loginWithAuthToken("token-uid-1", resumed)

        callsLogins shouldBe 2
        fresh.user.shouldNotBeNull().uid shouldBe "uid-1"
        fresh.error.shouldBeNull()
        resumed.user.shouldNotBeNull().uid shouldBe "uid-1"
        resumed.error.shouldBeNull()
    }

    test("a failed switch to another user ends the session in OfflineHub") {
        OfflineHub.noteSession("uid-1")
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"; sdk.online = false

        CometChatUIKit.loginWithAuthToken("token-uid-2", Recorder())

        // The SDK logged uid-1 out before failing; the hub ended that session too.
        OfflineHub.gen shouldBe 1L
        // It no longer holds uid-1: logging uid-1 back in is a first login, not a switch.
        OfflineHub.noteSession("uid-1")
        OfflineHub.gen shouldBe 1L
    }

    test("a failed first login leaves OfflineHub untouched") {
        sdk.online = false

        CometChatUIKit.login("uid-1", Recorder())

        OfflineHub.gen shouldBe 0L
    }

    // ---- isCallsLoggedIn ----

    test("isCallsLoggedIn is true after a Calls login as the chat user") {
        configureKit(enableCalling = true)

        CometChatUIKit.login("uid-1", Recorder())

        CometChatUIKit.isCallsLoggedIn() shouldBe true
    }

    test("isCallsLoggedIn is false when the Calls login failed, though chat is logged in") {
        configureKit(enableCalling = true)
        callsFails = true

        val r = Recorder()
        CometChatUIKit.login("uid-1", r)

        r.user.shouldNotBeNull().uid shouldBe "uid-1"
        CometChatUIKit.isCallsLoggedIn() shouldBe false
    }

    test("isCallsLoggedIn is false when the Calls SDK still holds a previous user") {
        configureKit(enableCalling = true)
        CometChatUIKit.login("uid-1", Recorder())
        callsFails = true

        CometChatUIKit.login("uid-2", Recorder())

        CometChatUIKit.isCallsLoggedIn() shouldBe false
    }

    test("isCallsLoggedIn is false when calling is off or nobody is logged in") {
        CometChatUIKit.isCallsLoggedIn() shouldBe false // no chat user

        callsUid = "uid-1"
        sdk.storedUid = "uid-1"; sdk.storedToken = "token-uid-1"
        CometChatUIKit.isCallsLoggedIn() shouldBe false // calling off (configureKit default)
    }
})
