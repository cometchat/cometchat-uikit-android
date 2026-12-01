package com.cometchat.uikit.kotlin.calls

import com.cometchat.uikit.kotlin.shared.layoutdirection.CometChatActivityDirection
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Rational
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.cometchat.calls.core.CallSession
import com.cometchat.calls.core.CometChatCalls
import com.cometchat.chat.core.Call
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.utils.CallRingingUtils
import com.cometchat.uikit.core.utils.CallsUtils
import com.cometchat.uikit.kotlin.presentation.shared.permission.CometChatPermissionHandler
import com.cometchat.uikit.kotlin.presentation.shared.permission.listener.PermissionResultListener
import com.cometchat.uikit.core.utils.CallingState
import com.cometchat.uikit.core.utils.CometChatLogger
import com.cometchat.uikit.kotlin.presentation.incomingcall.CometChatIncomingCall
import com.cometchat.uikit.kotlin.presentation.incomingcall.style.CometChatIncomingCallStyle
import com.cometchat.uikit.kotlin.presentation.ongoingcall.ui.CometChatOngoingCallActivity
import com.cometchat.uikit.kotlin.presentation.outgoingcall.CometChatOutgoingCall
import com.cometchat.uikit.kotlin.presentation.outgoingcall.style.CometChatOutgoingCallStyle
import com.cometchat.uikit.kotlin.shared.resources.utils.Utils

/**
 * CometChatCallActivity is an Activity that hosts call screens (outgoing call, incoming call).
 * 
 * This activity:
 * - Displays CometChatOutgoingCall for outgoing calls
 * - Displays CometChatIncomingCall for incoming calls an app rings itself (deprecated path,
 *   `launchIncomingCallScreen`); the Push SDK's own ring screen is the primary path
 * - Handles Picture-in-Picture mode for ongoing calls
 * - Manages call lifecycle and cleanup
 * 
 * Usage:
 * ```kotlin
 * CometChatCallActivity.launchOutgoingCallScreen(context, call, null)
 * ```
 */
public class CometChatCallActivity : AppCompatActivity() {

    public companion object {
        private const val TAG = "CometChatCallActivity"
        private const val OUTGOING_CALL = "outgoing_call"
        private const val INCOMING_CALL = "incoming_call"
        private const val DIRECT_CALL = "direct_call"
        private const val STORE_INSTANCE = "store_instance"

        private var baseMessage: BaseMessage? = null
        private var call: Call? = null
        private var user: User? = null
        private var outgoingCallStyle: CometChatOutgoingCallStyle? = null
        private var incomingCallStyle: CometChatIncomingCallStyle? = null
        private var onGoingSessionSettingsBuilder: CometChatCalls.SessionSettingsBuilder? = null
        private var callingType: String? = null
        
        // Flag to prevent double launches
        @Volatile
        private var isLaunching: Boolean = false

        /**
         * Launches the outgoing call screen.
         * 
         * @param context The context to start the activity from
         * @param call The Call object representing the outgoing call
         * @param style Optional style configuration for the outgoing call screen
         */
        @JvmStatic
        @Synchronized
        public fun launchOutgoingCallScreen(
            context: Context,
            call: Call,
            style: CometChatOutgoingCallStyle? = null
        ) {
            // Prevent double launches
            if (isLaunching) {
                return
            }
            isLaunching = true
            callingType = OUTGOING_CALL
            outgoingCallStyle = style
            Companion.call = call
            baseMessage = null
            if (call.receiverType == "user" && call.receiver != null) {
                user = call.receiver as? User
            }
            startActivity(context)
        }

        /**
         * Launches the incoming call screen.
         * 
         * @param context The context to start the activity from
         * @param call The Call object representing the incoming call
         * @param style Optional style configuration for the incoming call screen
         */
        @JvmStatic
        @Deprecated("Ringing v2 runs the Push SDK in AUTO mode: push-notifications-calls-android rings and draws the incoming call itself. The app's answer activity opens CometChatOngoingCallActivity with the answered call; drop this component unless the app draws its own ring screen with setIncomingCallActivity and wires accept and decline to CometChatCallNotifications itself.")
        public fun launchIncomingCallScreen(
            context: Context,
            call: Call,
            style: CometChatIncomingCallStyle? = null
        ) {
            callingType = INCOMING_CALL
            incomingCallStyle = style
            Companion.call = call
            baseMessage = null
            if (call.callInitiator != null) {
                user = call.callInitiator as? User
            }
            startActivity(context)
        }

        /**
         * Launches the conference call screen.
         * 
         * @param context The context to start the activity from
         * @param baseMessage The BaseMessage containing call information
         * @param callSettingsBuilder Optional call settings builder
         */
        @JvmStatic
        public fun launchConferenceCallScreen(
            context: Context,
            baseMessage: BaseMessage,
            callSettingsBuilder: CometChatCalls.SessionSettingsBuilder? = null
        ) {
            callingType = DIRECT_CALL
            Companion.baseMessage = baseMessage
            onGoingSessionSettingsBuilder = callSettingsBuilder
            startActivity(context)
        }

        private fun startActivity(context: Context) {
            val intent = Intent(context, CometChatCallActivity::class.java)
            // Use SINGLE_TOP to prevent multiple instances and NEW_TASK for non-Activity contexts
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            context.startActivity(intent)
        }
    }

    private lateinit var callScreenContainer: FrameLayout
    private var outgoingCallView: CometChatOutgoingCall? = null
    private var incomingCallView: CometChatIncomingCall? = null

    /**
     * True once this activity has handed a call off to [CometChatOngoingCallActivity] (the group
     * conference path). That screen owns and joins the session, so this activity's onDestroy must
     * NOT leave it - otherwise the leave races the join and the new screen fails with
     * "The session was cancelled before it was joined".
     */
    private var handedOverToOngoing: Boolean = false

    /**
     * The session this instance was created for. The companion's [call] is shared and cleared
     * by whichever instance is destroyed last, so the id is captured per instance: onDestroy
     * tears down this session only, never the next call's (see [CallsUtils.ownsActiveSession]).
     */
    private var ownedSessionId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CometChatActivityDirection.apply(this)
        
        // Reset the launching flag now that activity is created
        isLaunching = false
        ownedSessionId = call?.sessionId

        // Handle direct call (group conference) - launch ongoing call activity directly
        // and finish this activity to prevent blank screen when call ends
        if (callingType == DIRECT_CALL) {
            handleDirectCall()
            return
        }
        
        // Create container layout
        callScreenContainer = FrameLayout(this).apply {
            id = View.generateViewId()
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        setContentView(callScreenContainer)
        
        applyWindowInsets()

        // Restore state if needed
        if (savedInstanceState != null && savedInstanceState.containsKey(STORE_INSTANCE)) {
            // State is preserved in companion object
        }

        when (callingType) {
            OUTGOING_CALL -> setupOutgoingCall()
            INCOMING_CALL -> {
                setupScreenManagement()
                setupIncomingCall()
            }
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val pipMetrics = resources.displayMetrics
            setPictureInPictureParams(
                PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(pipMetrics.widthPixels, pipMetrics.heightPixels))
                    .setAutoEnterEnabled(true)
                    .build()
            )
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                startPictureInPictureMode()
            }
        })
    }
    
    /**
     * Handles direct call (group conference) by launching CometChatOngoingCallActivity
     * and finishing this activity to prevent blank screen when call ends.
     */
    private fun handleDirectCall() {
        val message = baseMessage as? CustomMessage
        if (message != null && message.type == UIKitConstants.MessageType.MEETING) {
            val sessionId = message.customData?.optString(UIKitConstants.CallingJSONConstants.CALL_SESSION_ID)
            val callType = message.customData?.optString(UIKitConstants.CallingJSONConstants.CALL_TYPE)
            
            if (!sessionId.isNullOrEmpty() && !callType.isNullOrEmpty()) {
                // The ongoing-call screen owns and joins this session; do not leave it in onDestroy.
                handedOverToOngoing = true
                CometChatOngoingCallActivity.launchOngoingCallActivity(
                    context = this,
                    sessionId = sessionId,
                    callType = callType,
                    callWorkFlow = UIKitConstants.CallWorkFlow.MEETING,
                    callSettingsBuilder = onGoingSessionSettingsBuilder
                )
            }
        }
        // Finish this activity so it's not in the back stack
        finish()
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(callScreenContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupOutgoingCall() {
        val currentCall = call ?: return
        val currentUser = user

        outgoingCallView = CometChatOutgoingCall(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            
            // Apply style if provided
            outgoingCallStyle?.let { setStyle(it) }
            
            // Set call and user
            setCall(currentCall)
            currentUser?.let { setUser(it) }
            
            // Set back press handler
            setOnBackPressListener {
                finish()
            }
        }

        callScreenContainer.addView(outgoingCallView)
    }

    /**
     * Shows the ring screen over the lock screen and turns the screen on.
     */
    private fun setupScreenManagement() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
    }

    private fun setupIncomingCall() {
        val currentCall = call ?: return

        incomingCallView = CometChatIncomingCall(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            
            // Apply style if provided
            incomingCallStyle?.let { setStyle(it) }
            
            // Set call
            setCall(currentCall)
            
            // Decline through the component's ViewModel (Calls SDK endCall as rejected), then
            // close the ring screen.
            setOnRejectClickListener(com.cometchat.uikit.kotlin.shared.interfaces.OnClick {
                getViewModel()?.rejectCall()
                finish()
            })

            // Answer through the component's ViewModel: it opens the ongoing-call screen,
            // then this ring screen closes.
            setOnAcceptClickListener(com.cometchat.uikit.kotlin.shared.interfaces.OnClick {
                // A custom ring screen asks for mic and camera itself. A denial still
                // answers, muted.
                CometChatPermissionHandler.withContext(this@CometChatCallActivity)
                    .withPermissions(CallRingingUtils.permissionsToAnswer(currentCall))
                    .withListener(object : PermissionResultListener {
                        override fun permissionResult(granted: List<String>, denied: List<String>) {
                            getViewModel()?.acceptCall()
                            finish()
                        }
                    })
                    .check()
            })
            
            setOnError { exception ->
                CometChatLogger.e(TAG, "Incoming call error: ${exception.message}")
                finish()
            }
        }

        callScreenContainer.addView(incomingCallView)
    }

    private fun startPictureInPictureMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val metrics = resources.displayMetrics
            enterPictureInPictureMode(
                PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(metrics.widthPixels, metrics.heightPixels))
                    .build()
            )
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STORE_INSTANCE, true)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode)
        if (isInPictureInPictureMode) {
            CallSession.getInstance()?.enablePictureInPictureLayout()
        } else {
            CallSession.getInstance()?.disablePictureInPictureLayout()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        startPictureInPictureMode()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (callingType != INCOMING_CALL && !handedOverToOngoing) {
            // Only this screen's own session. After "End & accept" the next call's screen may
            // already hold the active session, and leaving it here would drop that call.
            if (CallsUtils.ownsActiveSession(ownedSessionId)) {
                CallSession.getInstance()?.leave()
            }
            if (CallingState.getActiveCall()?.sessionId.let { it == null || it == ownedSessionId }) {
                CallingState.setActiveCall(null)
            }
        }
        // An incoming call's prepared session survives into the ongoing-call screen that the
        // answer opened, so it is not left here. A group/direct call hands its session to the
        // ongoing-call screen too (handedOverToOngoing), so it is not left here either.
        
        // Reset the launching flag to allow new calls
        isLaunching = false
        
        // Clear static references
        baseMessage = null
        call = null
        callingType = null
        user = null
        onGoingSessionSettingsBuilder = null
        outgoingCallStyle = null
        incomingCallStyle = null
    }
}
