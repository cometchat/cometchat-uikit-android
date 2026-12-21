package com.cometchat.uikit.compose.presentation.shared.messagebubble

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil.Coil
import coil.ImageLoader
import coil.decode.DataSource
import coil.intercept.Interceptor
import coil.request.ImageResult
import coil.request.SuccessResult
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messagelist.style.CometChatMessageListStyle
import com.cometchat.uikit.compose.presentation.messagelist.ui.messageInformationBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudioBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatAudiosBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatCollaborativeBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatDeleteBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFileBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatFilesBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatImagesBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMeetCallBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatMessageBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatPollBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatTextBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideoBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.CometChatVideosBubbleStyle
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.mergeWithBase
import com.cometchat.uikit.compose.presentation.shared.messagebubble.style.withOutgoingColors
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMessageBubble
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.LocalEnableMultipleAttachments
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.layerOnSideDefault
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.resolveEditedLabelColor
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.compose.theme.darkColorScheme
import com.cometchat.uikit.compose.theme.lightColorScheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.testutils.MockFactory
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.whenever
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Which colours a bubble is drawn with: one the app set is always used as given, one it did not set is
 * the default of the side the bubble is on.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class BubbleReadabilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private companion object {
        val OUTGOING = UIKitConstants.MessageBubbleAlignment.RIGHT
        val INCOMING = UIKitConstants.MessageBubbleAlignment.LEFT
        val LIGHT_GREEN = Color(0xFFDCF8C6)
        val NAVY = Color(0xFF0B1F4B)
        val YELLOW = Color(0xFFFFFF00)
        val MID_BLUE = Color(0xFF007AFF)
        val ORANGE = Color(0xFFFF9800)
    }

    /** Thumbnails load on another thread, so a capture could catch the spinner. This loader answers at once. */
    @Before
    fun installImmediateImageLoader() {
        val interceptor = object : Interceptor {
            override suspend fun intercept(chain: Interceptor.Chain): ImageResult = SuccessResult(
                drawable = ColorDrawable(android.graphics.Color.TRANSPARENT),
                request = chain.request,
                dataSource = DataSource.MEMORY_CACHE,
            )
        }
        Coil.setImageLoader(
            ImageLoader.Builder(RuntimeEnvironment.getApplication())
                .components { add(interceptor) }
                .crossfade(false)
                .build()
        )
    }

    @After
    fun resetImageLoader() = Coil.reset()

    private var primary = 0
    private var neutral = 0
    private var received = 0
    private var darkText = 0

    /** Pixels of each colour in the last [paint]. Text edges blend into any grey, so a fill is told by its size. */
    private val pixels = HashMap<Int, Int>()

    private fun file() = MockFactory.createMediaMessage(
        count = 1, type = CometChatConstants.MESSAGE_TYPE_FILE, mimeType = "application/pdf", extension = "pdf"
    )

    /** A poll reads the logged-in user to mark their vote, and shows an error bubble without the SDK. */
    private fun withLoggedInUser(block: () -> Unit) = Mockito.mockStatic(CometChat::class.java).use { sdk ->
        sdk.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "logged-in-user" })
        block()
    }

    private fun capture(): Bitmap {
        composeRule.waitForIdle()
        val view = composeRule.activity.window.decorView
        return Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also { view.draw(Canvas(it)) }
    }

    private fun scheme(dark: Boolean, brand: Color?) = when {
        dark -> if (brand != null) darkColorScheme(primary = brand) else darkColorScheme()
        else -> if (brand != null) lightColorScheme(primary = brand) else lightColorScheme()
    }

    /** Renders a bubble, outgoing unless [alignment] says otherwise, and returns every colour painted. */
    private fun paint(
        message: BaseMessage,
        side: (@Composable () -> CometChatMessageBubbleStyle)? = null,
        listText: (@Composable () -> CometChatTextBubbleStyle)? = null,
        listFile: (@Composable () -> CometChatFileBubbleStyle)? = null,
        brand: Color? = null,
        dark: Boolean = false,
        alignment: UIKitConstants.MessageBubbleAlignment = OUTGOING,
    ): Set<Int> {
        composeRule.setContent {
            CometChatTheme(colorScheme = scheme(dark, brand)) {
                primary = CometChatTheme.colorScheme.primary.toArgb()
                neutral = CometChatTheme.colorScheme.backgroundColor2.toArgb()
                received = CometChatMessageBubbleStyle.incoming().backgroundColor.toArgb()
                darkText = CometChatTheme.colorScheme.textColorPrimary.toArgb()
                CompositionLocalProvider(LocalEnableMultipleAttachments provides true) {
                    CometChatMessageBubble(
                        message = message, alignment = alignment,
                        incomingMessageBubbleStyle = if (alignment == INCOMING) side?.invoke() else null,
                        outgoingMessageBubbleStyle = if (alignment == OUTGOING) side?.invoke() else null,
                        textBubbleStyle = listText?.invoke(), fileBubbleStyle = listFile?.invoke(),
                    )
                }
            }
        }
        val bitmap = capture()
        pixels.clear()
        for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) pixels.merge(bitmap.getPixel(x, y), 1, Int::plus)
        return pixels.keys
    }

    // ── Grids: list-level style built with default(...) ──

    @Test fun listLevelDefaultFileStyle_keepsWhiteTextOnTheOutgoingBubble() {
        val seen = paint(file(), listFile = { CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp) })
        assertTrue("outgoing bubble background", primary in seen)
        assertTrue("dark text on the outgoing background", darkText !in seen)
    }

    @Test fun listLevelDefaultFileStyle_keepsWhiteTextOnADarkCustomBubble() {
        val seen = paint(
            file(), side = { CometChatMessageBubbleStyle.default(backgroundColor = NAVY) },
            listFile = { CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp) },
        )
        assertTrue("custom bubble background", NAVY.toArgb() in seen)
        assertTrue("dark text on a dark bubble", darkText !in seen)
    }

    /** White on these is below the 4.5 body-text contrast, yet it is the side's own text colour. */
    @Test fun listLevelDefaultFileStyle_keepsWhiteTextOnAMidToneBrand() {
        val seen = paint(file(), listFile = { CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp) }, brand = MID_BLUE)
        assertTrue("brand bubble background", MID_BLUE.toArgb() in seen)
        assertTrue("dark text on the brand bubble", darkText !in seen)
    }

    @Test fun listLevelDefaultFileStyle_keepsWhiteTextOnALightBrand() {
        val seen = paint(file(), listFile = { CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp) }, brand = ORANGE)
        assertTrue("brand bubble background", ORANGE.toArgb() in seen)
        assertTrue("dark text on the brand bubble", darkText !in seen)
    }

    @Test fun listLevelDefaultFileStyle_keepsWhiteTextOnAMidToneCustomBubble() {
        val seen = paint(
            file(), side = { CometChatMessageBubbleStyle.default(backgroundColor = MID_BLUE) },
            listFile = { CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp) },
        )
        assertTrue("custom bubble background", MID_BLUE.toArgb() in seen)
        assertTrue("dark text on a mid-tone bubble", darkText !in seen)
    }

    @Test fun defaultFileStyle_keepsTheSentTextColourOnALightCustomBubble() {
        val seen = paint(
            file(),
            side = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = LIGHT_GREEN,
                    fileBubbleStyle = CometChatFileBubbleStyle.default(fileIconCornerRadius = 8.dp),
                )
            },
        )
        assertTrue("custom bubble background", LIGHT_GREEN.toArgb() in seen)
        assertTrue("a title colour the app did not set", darkText !in seen)
    }

    @Test fun defaultStyles_passOnlyTheirChangedValuesToTheGrids() {
        val checks = LinkedHashMap<String, Pair<Any?, Any?>>()
        composeRule.setContent {
            CometChatTheme {
                val files = CometChatFilesBubbleStyle.outgoing()
                checks["files"] = files.copy(fileIconCornerRadius = 3.dp) to InternalContentRenderer.deriveFilesBubbleStyle(
                    CometChatFileBubbleStyle.default(fileIconCornerRadius = 3.dp), files, CometChatFileBubbleStyle.outgoing(),
                )
                val images = CometChatImagesBubbleStyle.outgoing()
                checks["images"] = images.copy(tileCornerRadius = 3.dp) to InternalContentRenderer.deriveImagesBubbleStyle(
                    CometChatImageBubbleStyle.default(imageCornerRadius = 3.dp), images, CometChatImageBubbleStyle.outgoing(),
                )
                val videos = CometChatVideosBubbleStyle.outgoing()
                checks["videos"] = videos.copy(tileCornerRadius = 3.dp) to InternalContentRenderer.deriveVideosBubbleStyle(
                    CometChatVideoBubbleStyle.default(videoCornerRadius = 3.dp), videos, CometChatVideoBubbleStyle.outgoing(),
                )
                val audios = CometChatAudiosBubbleStyle.outgoing()
                checks["audio duration"] = audios.durationTextColor to InternalContentRenderer.deriveAudiosBubbleStyle(
                    CometChatAudioBubbleStyle.default(), audios, CometChatAudioBubbleStyle.outgoing(),
                ).durationTextColor
            }
        }
        composeRule.waitForIdle()
        assertEquals(4, checks.size)
        checks.forEach { (type, pair) -> assertEquals(type, pair.first, pair.second) }
    }

    // ── A sent style built with default(...) looks like an unstyled sent bubble ──

    /** Renders [message] with only [reference], then with [side] and [list], and returns both pictures. */
    private fun referenceAndStyled(
        message: BaseMessage,
        multipleAttachments: Boolean,
        side: (@Composable () -> CometChatMessageBubbleStyle)?,
        reference: @Composable () -> ListStyles,
        dark: Boolean,
        brand: Color?,
        alignment: UIKitConstants.MessageBubbleAlignment,
        list: @Composable () -> ListStyles,
    ): Pair<Bitmap, Bitmap> {
        val styled = mutableStateOf(false)
        composeRule.setContent {
            CometChatTheme(colorScheme = scheme(dark, brand)) {
                CompositionLocalProvider(LocalEnableMultipleAttachments provides multipleAttachments) {
                    key(styled.value) {
                        val st = if (styled.value) list() else reference()
                        CometChatMessageBubble(
                            message = message, alignment = alignment,
                            incomingMessageBubbleStyle = if (styled.value && alignment == INCOMING) side?.invoke() else null,
                            outgoingMessageBubbleStyle = if (styled.value && alignment == OUTGOING) side?.invoke() else null,
                            textBubbleStyle = st.text, imageBubbleStyle = st.image, videoBubbleStyle = st.video,
                            audioBubbleStyle = st.audio, fileBubbleStyle = st.file, deleteBubbleStyle = st.delete,
                            pollBubbleStyle = st.poll, collaborativeBubbleStyle = st.collaborative, meetCallBubbleStyle = st.meetCall,
                        )
                    }
                }
            }
        }
        val before = capture()
        styled.value = true
        return before to capture()
    }

    private class ListStyles(
        val text: CometChatTextBubbleStyle? = null,
        val image: CometChatImageBubbleStyle? = null,
        val video: CometChatVideoBubbleStyle? = null,
        val audio: CometChatAudioBubbleStyle? = null,
        val file: CometChatFileBubbleStyle? = null,
        val delete: CometChatDeleteBubbleStyle? = null,
        val poll: CometChatPollBubbleStyle? = null,
        val collaborative: CometChatCollaborativeBubbleStyle? = null,
        val meetCall: CometChatMeetCallBubbleStyle? = null,
    )

    @Composable
    private fun allDefaults() = ListStyles(
        CometChatTextBubbleStyle.default(), CometChatImageBubbleStyle.default(), CometChatVideoBubbleStyle.default(),
        CometChatAudioBubbleStyle.default(), CometChatFileBubbleStyle.default(), CometChatDeleteBubbleStyle.default(),
        CometChatPollBubbleStyle.default(), CometChatCollaborativeBubbleStyle.default(), CometChatMeetCallBubbleStyle.default(),
    )

    private fun assertLooksUnstyled(
        message: BaseMessage,
        multipleAttachments: Boolean = true,
        side: (@Composable () -> CometChatMessageBubbleStyle)? = { CometChatMessageBubbleStyle.default() },
        reference: @Composable () -> ListStyles = { ListStyles() },
        dark: Boolean = false,
        brand: Color? = null,
        alignment: UIKitConstants.MessageBubbleAlignment = OUTGOING,
        list: @Composable () -> ListStyles = { allDefaults() },
    ) {
        val (expected, styled) =
            referenceAndStyled(message, multipleAttachments, side, reference, dark, brand, alignment, list)
        assertTrue("the styled bubble should look like a normal one", expected.sameAs(styled))
    }

    private fun media(type: String, mime: String, extension: String) = MockFactory.createMediaMessage(
        count = 1, type = type, mimeType = mime, extension = extension, caption = "Caption"
    )

    @Test fun defaultText_looksUnstyled() = assertLooksUnstyled(MockFactory.createTextMessage())
    @Test fun defaultText_darkMode_looksUnstyled() = assertLooksUnstyled(MockFactory.createTextMessage(), dark = true)
    @Test fun defaultText_listLevelOnly_looksUnstyled() = assertLooksUnstyled(MockFactory.createTextMessage(), side = null)
    @Test fun defaultText_onOutgoingSide_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createTextMessage(), side = { CometChatMessageBubbleStyle.outgoing() })
    @Test fun defaultImage_looksUnstyled() = assertLooksUnstyled(media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"))
    @Test fun defaultImage_single_looksUnstyled() =
        assertLooksUnstyled(media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"), multipleAttachments = false)
    @Test fun defaultVideo_looksUnstyled() = assertLooksUnstyled(media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"))
    @Test fun defaultVideo_single_looksUnstyled() =
        assertLooksUnstyled(media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"), multipleAttachments = false)

    /** Audio cards take their seek colours from any audio style, so the reference is the outgoing one. */
    @Test fun defaultAudio_looksLikeTheOutgoingStyle() = assertLooksUnstyled(
        media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"),
        reference = { ListStyles(audio = CometChatAudioBubbleStyle.outgoing()) },
    )

    @Test fun defaultAudio_single_looksUnstyled() =
        assertLooksUnstyled(media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3"), multipleAttachments = false)
    @Test fun defaultFile_looksUnstyled() = assertLooksUnstyled(file())
    @Test fun defaultFile_single_darkMode_looksUnstyled() = assertLooksUnstyled(file(), multipleAttachments = false, dark = true)
    @Test fun defaultFile_single_looksUnstyled() = assertLooksUnstyled(file(), multipleAttachments = false)
    @Test fun defaultDeleted_looksUnstyled() = assertLooksUnstyled(MockFactory.createDeletedMessage())
    @Test fun defaultPoll_looksUnstyled() = withLoggedInUser { assertLooksUnstyled(MockFactory.createPollMessage()) }
    @Test fun nestedPoll_setTitleColor_isUsed() = withLoggedInUser {
        val seen = paint(
            MockFactory.createPollMessage(),
            side = { CometChatMessageBubbleStyle.default(pollBubbleStyle = CometChatPollBubbleStyle.default(titleTextColor = ORANGE)) },
        )
        assertTrue("the poll's title colour", ORANGE.toArgb() in seen)
        assertTrue("the sent bubble", pixels.getOrDefault(primary, 0) > 1_000)
    }
    @Test fun defaultCollaborative_looksUnstyled() = assertLooksUnstyled(MockFactory.createCollaborativeMessage())
    @Test fun defaultMeetCall_looksUnstyled() = assertLooksUnstyled(MockFactory.createMeetCallMessage())

    /** Some of the kit's own colours are below the 4.5 contrast here; the bubble keeps its side's background all the same. */
    @Test fun defaultDeleted_darkMode_looksUnstyled() = assertLooksUnstyled(MockFactory.createDeletedMessage(), dark = true)
    @Test fun defaultText_darkMode_midToneBrand_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createTextMessage(), dark = true, brand = MID_BLUE)
    @Test fun defaultDeleted_midToneBrand_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createDeletedMessage(), brand = MID_BLUE)
    @Test fun defaultPoll_darkMode_midToneBrand_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createPollMessage(), dark = true, brand = MID_BLUE)
    @Test fun outgoingText_darkMode_midToneBrand_looksUnstyled() = assertLooksUnstyled(
        MockFactory.createTextMessage(), dark = true, brand = MID_BLUE,
        list = { ListStyles(text = CometChatTextBubbleStyle.outgoing()) },
    )

    // ── The same on the received side ──

    private fun audio() = media(CometChatConstants.MESSAGE_TYPE_AUDIO, "audio/mpeg", "mp3")

    @Test fun receivedDefaultText_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createTextMessage(), alignment = INCOMING)
    @Test fun receivedDefaultDeleted_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createDeletedMessage(), alignment = INCOMING)
    @Test fun receivedDefaultDeleted_darkMode_looksUnstyled() =
        assertLooksUnstyled(MockFactory.createDeletedMessage(), alignment = INCOMING, dark = true)
    @Test fun receivedDefaultAudio_looksLikeTheIncomingStyle() = assertLooksUnstyled(
        audio(), alignment = INCOMING, reference = { ListStyles(audio = CometChatAudioBubbleStyle.incoming()) },
    )
    @Test fun receivedDefaultAudio_darkMode_looksLikeTheIncomingStyle() = assertLooksUnstyled(
        audio(), alignment = INCOMING, dark = true, reference = { ListStyles(audio = CometChatAudioBubbleStyle.incoming()) },
    )

    /** The information sheet rebuilds the outgoing style from the list's; the result must behave the same. */
    @Test fun defaultText_inTheInformationSheetStyle_looksUnstyled() = assertLooksUnstyled(
        MockFactory.createTextMessage(),
        side = {
            CometChatMessageListStyle.default(outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default())
                .messageInformationBubbleStyle()!!
        },
    )

    /** A message must look the same in the information sheet as in the list it was opened from. */
    private fun assertSheetLooksLikeTheRow(
        dark: Boolean = false,
        list: @Composable () -> ListStyles = { allDefaults() },
        side: (@Composable () -> CometChatMessageBubbleStyle)?,
    ) = withLoggedInUser {
        val messages = linkedMapOf(
            "text" to MockFactory.createTextMessage(),
            "image" to media(CometChatConstants.MESSAGE_TYPE_IMAGE, "image/jpeg", "jpg"),
            "video" to media(CometChatConstants.MESSAGE_TYPE_VIDEO, "video/mp4", "mp4"),
            "audio" to audio(),
            "file" to file(),
            "deleted" to MockFactory.createDeletedMessage(),
            "poll" to MockFactory.createPollMessage(),
            "collaborative" to MockFactory.createCollaborativeMessage(),
            "meeting" to MockFactory.createMeetCallMessage(),
        )
        val shown = mutableStateOf(Triple("text", true, false))
        composeRule.setContent {
            CometChatTheme(colorScheme = scheme(dark, null)) {
                val (type, grid, sheet) = shown.value
                CompositionLocalProvider(LocalEnableMultipleAttachments provides grid) {
                    key(shown.value) {
                        val st = list()
                        if (sheet) {
                            CometChatMessageBubble(
                                message = messages.getValue(type), alignment = OUTGOING,
                                outgoingMessageBubbleStyle = CometChatMessageListStyle.default(
                                    outgoingMessageBubbleStyle = side?.invoke(),
                                    textBubbleStyle = st.text, imageBubbleStyle = st.image, videoBubbleStyle = st.video,
                                    audioBubbleStyle = st.audio, fileBubbleStyle = st.file, deleteBubbleStyle = st.delete,
                                    pollBubbleStyle = st.poll, collaborativeBubbleStyle = st.collaborative,
                                    meetCallBubbleStyle = st.meetCall,
                                ).messageInformationBubbleStyle(),
                            )
                        } else {
                            CometChatMessageBubble(
                                message = messages.getValue(type), alignment = OUTGOING,
                                outgoingMessageBubbleStyle = side?.invoke(),
                                textBubbleStyle = st.text, imageBubbleStyle = st.image, videoBubbleStyle = st.video,
                                audioBubbleStyle = st.audio, fileBubbleStyle = st.file, deleteBubbleStyle = st.delete,
                                pollBubbleStyle = st.poll, collaborativeBubbleStyle = st.collaborative,
                                meetCallBubbleStyle = st.meetCall,
                            )
                        }
                    }
                }
            }
        }
        val different = messages.keys.flatMap { type -> listOf(true, false).map { type to it } }.filterNot { (type, grid) ->
            shown.value = Triple(type, grid, false)
            val row = capture()
            shown.value = Triple(type, grid, true)
            row.sameAs(capture())
        }
        assertEquals("types (and grid on/off) that look different in the sheet", emptyList<Any>(), different)
    }

    @Test fun informationSheet_lightSentBubble_looksLikeTheRow() =
        assertSheetLooksLikeTheRow { CometChatMessageBubbleStyle.default(backgroundColor = LIGHT_GREEN) }
    @Test fun informationSheet_lightSentBubble_darkMode_looksLikeTheRow() =
        assertSheetLooksLikeTheRow(dark = true) { CometChatMessageBubbleStyle.default(backgroundColor = LIGHT_GREEN) }
    @Test fun informationSheet_darkSentBubble_looksLikeTheRow() =
        assertSheetLooksLikeTheRow { CometChatMessageBubbleStyle.outgoing().copyWithBackground(NAVY) }
    @Test fun informationSheet_defaultSentBubble_looksLikeTheRow() =
        assertSheetLooksLikeTheRow { CometChatMessageBubbleStyle.default() }
    @Test fun informationSheet_noSideStyle_looksLikeTheRow() = assertSheetLooksLikeTheRow(side = null)
    @Test fun informationSheet_nestedTextStyle_looksLikeTheRow() = assertSheetLooksLikeTheRow {
        CometChatMessageBubbleStyle.default(backgroundColor = LIGHT_GREEN, textBubbleStyle = CometChatTextBubbleStyle.default())
    }

    private fun CometChatMessageBubbleStyle.copyWithBackground(color: Color) =
        CometChatMessageBubbleStyle(
            backgroundColor = color, cornerRadius = cornerRadius, strokeWidth = strokeWidth, strokeColor = strokeColor,
            padding = padding, senderNameTextColor = senderNameTextColor, senderNameTextStyle = senderNameTextStyle,
            threadIndicatorTextColor = threadIndicatorTextColor, threadIndicatorTextStyle = threadIndicatorTextStyle,
            threadIndicatorIconTint = threadIndicatorIconTint, timestampTextColor = timestampTextColor,
            timestampTextStyle = timestampTextStyle,
        )

    @Test fun defaultText_keepsTheColourTheAppChanged() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default() }, listText = { CometChatTextBubbleStyle.default(textColor = YELLOW) },
        )
        assertTrue("sent background", primary in seen)
        assertTrue("the app's text colour", YELLOW.toArgb() in seen)
    }

    @Test fun defaultText_looksUnstyledOnALightBrand() =
        assertLooksUnstyled(MockFactory.createTextMessage(), side = null, brand = ORANGE)

    @Test fun defaultText_staysDarkOnALightCustomBubble() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(backgroundColor = LIGHT_GREEN) }, listText = { CometChatTextBubbleStyle.default() },
        )
        assertTrue("custom background", LIGHT_GREEN.toArgb() in seen)
        assertTrue("dark text", darkText in seen)
    }

    /** Every colour an outgoing() style changes must be covered, so default() ends up equal to it. */
    @Test fun withOutgoingColors_turnsEveryDefaultStyleIntoItsOutgoingOne() {
        val pairs = LinkedHashMap<String, Pair<Any, Any>>()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                pairs["text"] = CometChatTextBubbleStyle.outgoing() to CometChatTextBubbleStyle.default().withOutgoingColors()
                pairs["image"] = CometChatImageBubbleStyle.outgoing() to CometChatImageBubbleStyle.default().withOutgoingColors()
                pairs["video"] = CometChatVideoBubbleStyle.outgoing() to CometChatVideoBubbleStyle.default().withOutgoingColors()
                pairs["audio"] = CometChatAudioBubbleStyle.outgoing() to CometChatAudioBubbleStyle.default().withOutgoingColors()
                pairs["file"] = CometChatFileBubbleStyle.outgoing() to CometChatFileBubbleStyle.default().withOutgoingColors()
                pairs["delete"] = CometChatDeleteBubbleStyle.outgoing() to CometChatDeleteBubbleStyle.default().withOutgoingColors()
                pairs["poll"] = CometChatPollBubbleStyle.outgoing() to CometChatPollBubbleStyle.default().withOutgoingColors()
                pairs["collaborative"] = CometChatCollaborativeBubbleStyle.outgoing() to CometChatCollaborativeBubbleStyle.default().withOutgoingColors()
                pairs["meetCall"] = CometChatMeetCallBubbleStyle.outgoing() to CometChatMeetCallBubbleStyle.default().withOutgoingColors()
            }
        }
        composeRule.waitForIdle()
        assertEquals(9, pairs.size)
        pairs.forEach { (type, pair) -> assertEquals(type, pair.first, pair.second) }
    }

    // ── A colour the app passes is drawn even when it equals the default ──

    private fun assertDarkTextOnTheSentBubble(seen: Set<Int>) {
        assertTrue("sent background", primary in seen)
        assertTrue("the text colour the app set", darkText in seen)
    }

    @Test fun textColourEqualToTheDefault_listLevel_isUsed() = assertDarkTextOnTheSentBubble(
        paint(
            MockFactory.createTextMessage(),
            listText = { CometChatTextBubbleStyle.default(textColor = CometChatTheme.colorScheme.textColorPrimary) },
        )
    )

    @Test fun textColourEqualToTheDefault_nested_isUsed() = assertDarkTextOnTheSentBubble(
        paint(
            MockFactory.createTextMessage(),
            side = {
                CometChatMessageBubbleStyle.default(
                    textBubbleStyle = CometChatTextBubbleStyle.default(textColor = CometChatTheme.colorScheme.textColorPrimary)
                )
            },
        )
    )

    @Test fun fileTitleColourEqualToTheDefault_isUsed() = assertDarkTextOnTheSentBubble(
        paint(
            file(),
            listFile = { CometChatFileBubbleStyle.default(titleTextColor = CometChatTheme.colorScheme.textColorPrimary) },
        )
    )

    @Test fun fileTitleColourEqualToTheDefault_onACustomBubble_isUsed() {
        val seen = paint(
            file(), side = { CometChatMessageBubbleStyle.default(backgroundColor = LIGHT_GREEN) },
            listFile = { CometChatFileBubbleStyle.default(titleTextColor = CometChatTheme.colorScheme.textColorPrimary) },
        )
        assertTrue("custom bubble background", LIGHT_GREEN.toArgb() in seen)
        assertTrue("the title colour the app set", darkText in seen)
    }

    /** A copy of [style], as merging makes one before drawing, next to what the sent side makes of it. */
    @Composable
    private fun beforeAndAfter(style: CometChatMessageBubbleStyle): Pair<Any, Any> =
        mergeWithBase(style, CometChatMessageBubbleStyle.outgoing()).let { it to it.withOutgoingColors() }

    /** Every colour an outgoing() style changes counts as set when the app passes it, also in a copy. */
    @Test fun withOutgoingColors_keepsEveryColourTheAppPassedInACopy() {
        val pairs = LinkedHashMap<String, Pair<Any, Any>>()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                CometChatTextBubbleStyle.default().let { d ->
                    pairs["text"] = beforeAndAfter(CometChatTextBubbleStyle.default(
                        textColor = d.textColor, linkColor = d.linkColor, translatedTextColor = d.translatedTextColor,
                        linkPreviewBackgroundColor = d.linkPreviewBackgroundColor,
                    ))
                }
                CometChatImageBubbleStyle.default().let { d ->
                    pairs["image"] = beforeAndAfter(CometChatImageBubbleStyle.default(captionTextColor = d.captionTextColor))
                }
                CometChatVideoBubbleStyle.default().let { d ->
                    pairs["video"] = beforeAndAfter(CometChatVideoBubbleStyle.default(captionTextColor = d.captionTextColor))
                }
                CometChatAudioBubbleStyle.default().let { d ->
                    pairs["audio"] = beforeAndAfter(CometChatAudioBubbleStyle.default(
                        playedBarColor = d.playedBarColor, unplayedBarColor = d.unplayedBarColor,
                        durationTextColor = d.durationTextColor, audioWaveColor = d.audioWaveColor, subtitleTextColor = d.subtitleTextColor,
                    ))
                }
                CometChatFileBubbleStyle.default().let { d ->
                    pairs["file"] = beforeAndAfter(CometChatFileBubbleStyle.default(
                        titleTextColor = d.titleTextColor, subtitleTextColor = d.subtitleTextColor, downloadIconTint = d.downloadIconTint,
                    ))
                }
                CometChatDeleteBubbleStyle.default().let { d ->
                    pairs["delete"] = beforeAndAfter(CometChatDeleteBubbleStyle.default(textColor = d.textColor, iconTint = d.iconTint))
                }
                CometChatPollBubbleStyle.default().let { d ->
                    pairs["poll"] = beforeAndAfter(CometChatPollBubbleStyle.default(
                        titleTextColor = d.titleTextColor, optionTextColor = d.optionTextColor,
                        selectedRadioButtonStrokeColor = d.selectedRadioButtonStrokeColor, selectedIconTint = d.selectedIconTint,
                        unselectedRadioButtonStrokeColor = d.unselectedRadioButtonStrokeColor, unselectedIconTint = d.unselectedIconTint,
                        progressColor = d.progressColor, progressBackgroundColor = d.progressBackgroundColor,
                        voteCountTextColor = d.voteCountTextColor,
                    ))
                }
                CometChatCollaborativeBubbleStyle.default().let { d ->
                    pairs["collaborative"] = beforeAndAfter(CometChatCollaborativeBubbleStyle.default(
                        titleTextColor = d.titleTextColor, subtitleTextColor = d.subtitleTextColor, iconTint = d.iconTint,
                        buttonTextColor = d.buttonTextColor, separatorColor = d.separatorColor,
                    ))
                }
                CometChatMeetCallBubbleStyle.default().let { d ->
                    pairs["meetCall"] = beforeAndAfter(CometChatMeetCallBubbleStyle.default(
                        titleTextColor = d.titleTextColor, subtitleTextColor = d.subtitleTextColor, joinButtonTextColor = d.joinButtonTextColor,
                    ))
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(9, pairs.size)
        pairs.forEach { (type, pair) -> assertEquals(type, pair.first, pair.second) }
    }

    @Test fun editedLabelColourEqualToTheDefault_isKept() {
        var pair: Pair<Color, Color>? = null
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                val grey = CometChatTheme.colorScheme.textColorSecondary
                val style = CometChatTextBubbleStyle.default(textColor = NAVY, translatedTextColor = grey)
                pair = grey to resolveEditedLabelColor(style, CometChatTextBubbleStyle.incoming())
            }
        }
        composeRule.waitForIdle()
        assertEquals(pair!!.first, pair!!.second)
    }

    // ── copy() keeps track of which colours the app set ──

    @Test fun copiedStyle_keepsTheColourEqualToTheDefault() = assertDarkTextOnTheSentBubble(
        paint(
            MockFactory.createTextMessage(),
            listText = {
                CometChatTextBubbleStyle.default(textColor = CometChatTheme.colorScheme.textColorPrimary).copy(topEndCornerRadius = 0.dp)
            },
        )
    )

    @Test fun copiedStyle_leavesUnsetColoursToTheSide() {
        val seen = paint(MockFactory.createTextMessage(), listText = { CometChatTextBubbleStyle.default().copy(topEndCornerRadius = 0.dp) })
        assertTrue("sent background", primary in seen)
        assertTrue("dark text on the sent bubble", darkText !in seen)
    }

    @Test fun outgoingStyle_copiedWithTheNeutralTextColour_usesIt() = assertDarkTextOnTheSentBubble(
        paint(
            MockFactory.createTextMessage(),
            listText = { CometChatTextBubbleStyle.outgoing().copy(textColor = CometChatTheme.colorScheme.textColorPrimary) },
        )
    )

    @Test fun outgoingStyle_copiedWithTheNeutralTextColour_onALightBubble_usesIt() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = LIGHT_GREEN,
                    textBubbleStyle = CometChatTextBubbleStyle.outgoing().copy(textColor = CometChatTheme.colorScheme.textColorPrimary)
                )
            },
        )
        assertTrue("custom bubble background", LIGHT_GREEN.toArgb() in seen)
        assertTrue("the text colour the app set", darkText in seen)
    }

    private fun editedLabel(style: @Composable () -> CometChatTextBubbleStyle, outgoing: Boolean): Pair<Color, Color> {
        var pair: Pair<Color, Color>? = null
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                val base = if (outgoing) CometChatMessageBubbleStyle.outgoing() else CometChatMessageBubbleStyle.incoming()
                val defaults = if (outgoing) CometChatTextBubbleStyle.outgoing() else CometChatTextBubbleStyle.incoming()
                // The bubble merges the side's style into the text style before drawing it.
                pair = CometChatTheme.colorScheme.textColorSecondary to resolveEditedLabelColor(mergeWithBase(style(), base), defaults)
            }
        }
        composeRule.waitForIdle()
        return pair!!
    }

    @Test fun editedLabelColourEqualToTheDefault_isKeptWhenMerged() {
        val (grey, label) = editedLabel(
            { CometChatTextBubbleStyle.default(textColor = NAVY, translatedTextColor = CometChatTheme.colorScheme.textColorSecondary) },
            outgoing = false,
        )
        assertEquals(grey, label)
    }

    @Test fun editedLabel_followsTheTextColourChangedOnTheOutgoingStyle() {
        val (_, label) = editedLabel({ CometChatTextBubbleStyle.outgoing().copy(textColor = NAVY) }, outgoing = true)
        assertEquals(NAVY.copy(alpha = 0.7f), label)
    }

    @Test fun stylesThatDrawDifferently_areNotEqual() {
        var pair: Pair<CometChatTextBubbleStyle, CometChatTextBubbleStyle>? = null
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                val primaryText = CometChatTheme.colorScheme.textColorPrimary
                pair = CometChatTextBubbleStyle.default() to CometChatTextBubbleStyle.default(textColor = primaryText)
            }
        }
        composeRule.waitForIdle()
        assertTrue("equal styles would skip the redraw", pair!!.first != pair!!.second)
    }

    @Test fun playBadgeColourEqualToTheDefault_isUsedInTheGrid() {
        var pair: Pair<Color, Color>? = null
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                val brand = CometChatTheme.colorScheme.primary
                pair = brand to InternalContentRenderer.deriveVideosBubbleStyle(
                    CometChatVideoBubbleStyle.default(playIconBackgroundColor = brand), CometChatVideosBubbleStyle.incoming(),
                    CometChatVideoBubbleStyle.incoming(),
                ).playBadgeBackgroundColor
            }
        }
        composeRule.waitForIdle()
        assertEquals(pair!!.first, pair!!.second)
    }

    private fun linkPreview(): TextMessage {
        val link = """{"title":"T","description":"D","url":"https://example.com"}"""
        val metadata = JSONObject("""{"@injected":{"extensions":{"linkPreview":{"links":[$link]}}}}""")
        return MockFactory.createTextMessage().also { whenever(it.metadata).thenReturn(metadata) }
    }

    @Test fun previewLinkColourEqualToTheDefault_isUsed() {
        var info = 0
        val seen = paint(
            linkPreview(), alignment = INCOMING,
            listText = {
                info = CometChatTheme.colorScheme.infoColor.toArgb()
                CometChatTextBubbleStyle.default(linkPreviewLinkColor = CometChatTheme.colorScheme.infoColor)
            },
        )
        assertTrue("the preview's link colour the app set", info in seen)
    }

    @Test fun previewLinkColour_notSet_followsTheLinkColour() {
        var info = 0
        val seen = paint(
            linkPreview(), alignment = INCOMING,
            listText = {
                info = CometChatTheme.colorScheme.infoColor.toArgb()
                CometChatTextBubbleStyle.default(linkColor = NAVY)
            },
        )
        assertTrue("the link colour the app set", NAVY.toArgb() in seen)
        assertTrue("a preview link colour the app did not set", info !in seen)
    }

    @Test fun timestampColourEqualToTheDefault_isKept() {
        val seen = LinkedHashMap<String, Pair<Color, Color>>()
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                val sent = CometChatMessageBubbleStyle.outgoing()
                val grey = CometChatTheme.colorScheme.textColorSecondary
                val own = CometChatMessageBubbleStyle.default(timestampTextColor = grey)
                seen["set"] = grey to layerOnSideDefault(own, sent).timestampTextColor
                seen["not set"] = sent.timestampTextColor to
                    layerOnSideDefault(CometChatMessageBubbleStyle.default(), sent).timestampTextColor
                seen["set, information sheet"] = grey to layerOnSideDefault(
                    CometChatMessageListStyle.default(outgoingMessageBubbleStyle = own).messageInformationBubbleStyle()!!, sent
                ).timestampTextColor
            }
        }
        composeRule.waitForIdle()
        assertEquals(3, seen.size)
        seen.forEach { (case, pair) -> assertEquals(case, pair.first, pair.second) }
    }

    // ── Side style that leaves (or sets) the neutral background ──

    @Test fun explicitNeutralSide_withDarkText_keepsTheNeutralBubble() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(backgroundColor = CometChatTheme.colorScheme.backgroundColor2) },
            listText = { CometChatTextBubbleStyle.default() },
        )
        assertTrue("neutral background", neutral in seen)
        assertTrue("outgoing background under dark text", primary !in seen)
    }

    private val explicitNeutral: @Composable () -> CometChatMessageBubbleStyle = {
        CometChatMessageBubbleStyle.default(backgroundColor = CometChatTheme.colorScheme.backgroundColor2)
    }

    private fun assertNeutralFill(side: Int) {
        assertTrue("the background the app set", (pixels[neutral] ?: 0) > 1000)
        assertTrue("the side's default background", (pixels[side] ?: 0) < 1000)
    }

    @Test fun explicitNeutralSide_received_isUsed() {
        paint(MockFactory.createDeletedMessage(), side = explicitNeutral, alignment = INCOMING)
        assertNeutralFill(received)
    }

    @Test fun explicitNeutralSide_received_darkMode_isUsed() {
        paint(MockFactory.createTextMessage(), side = explicitNeutral, alignment = INCOMING, dark = true)
        assertNeutralFill(received)
    }

    @Test fun explicitNeutralSide_sent_darkMode_isUsed() {
        val seen = paint(
            MockFactory.createTextMessage(), side = explicitNeutral,
            listText = { CometChatTextBubbleStyle.default() }, dark = true,
        )
        assertTrue("the background the app set", neutral in seen)
        assertTrue("outgoing default background", primary !in seen)
    }

    @Test fun explicitNeutralSide_sent_unstyledText_isUsed() {
        paint(MockFactory.createTextMessage(), side = explicitNeutral)
        assertNeutralFill(primary)
    }

    @Test fun explicitNeutralSide_sent_unstyledDeleted_isUsed() {
        paint(MockFactory.createDeletedMessage(), side = explicitNeutral)
        assertNeutralFill(primary)
    }

    @Test fun textColourAlone_keepsTheDefaultSentBubble() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.default(textColor = NAVY)) },
        )
        assertTrue("the app's text colour", NAVY.toArgb() in seen)
        assertTrue("the default sent background", (pixels[primary] ?: 0) > 1000)
    }

    // ── Colours left unset on a background the app set ──

    @Test fun nestedDefaultText_onACustomBubble_keepsTheSentTextColour() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(backgroundColor = NAVY, textBubbleStyle = CometChatTextBubbleStyle.default()) },
        )
        assertTrue("custom bubble background", NAVY.toArgb() in seen)
        assertTrue("a text colour the app did not set", darkText !in seen)
    }

    @Test fun nestedDefaultText_withItsOwnBackground_keepsItsOwnTextColour() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.default(backgroundColor = LIGHT_GREEN)) },
        )
        assertTrue("the text style's background", LIGHT_GREEN.toArgb() in seen)
        assertTrue("the text style's own text colour", darkText in seen)
    }

    @Test fun nestedDefaultAudio_onACustomBubble_looksLikeTheListLevelOne() {
        val nested = mutableStateOf(false)
        composeRule.setContent {
            CometChatTheme(colorScheme = lightColorScheme()) {
                CompositionLocalProvider(LocalEnableMultipleAttachments provides true) {
                    key(nested.value) {
                        val style = CometChatAudioBubbleStyle.default()
                        CometChatMessageBubble(
                            message = audio(), alignment = OUTGOING,
                            outgoingMessageBubbleStyle = CometChatMessageBubbleStyle.default(
                                backgroundColor = LIGHT_GREEN, audioBubbleStyle = style.takeIf { nested.value }
                            ),
                            audioBubbleStyle = style.takeIf { !nested.value },
                        )
                    }
                }
            }
        }
        val listLevel = capture()
        nested.value = true
        assertTrue("nested and list-level audio should match", listLevel.sameAs(capture()))
    }

    // ── Translucent bubble background ──

    @Test fun translucentSide_keepsTheSentFileColours() {
        val seen = paint(
            file(),
            side = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = CometChatTheme.colorScheme.primary.copy(alpha = 0.15f),
                    fileBubbleStyle = CometChatFileBubbleStyle.default(),
                )
            },
        )
        assertTrue("a title colour the app did not set", darkText !in seen)
    }

    @Test fun almostSolidSide_keepsWhiteText() {
        val seen = paint(
            file(),
            side = {
                CometChatMessageBubbleStyle.default(
                    backgroundColor = CometChatTheme.colorScheme.primary.copy(alpha = 0.95f),
                    fileBubbleStyle = CometChatFileBubbleStyle.default(),
                )
            },
        )
        assertTrue("dark text on a purple bubble", darkText !in seen)
    }

    @Test fun neutralSide_withOutgoingText_usesTheOutgoingBubble() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default() }, listText = { CometChatTextBubbleStyle.outgoing() },
        )
        assertTrue("white text needs the outgoing background", primary in seen)
    }

    @Test fun neutralSide_withLightCustomText_usesTheOutgoingBubble() {
        val seen = paint(
            MockFactory.createTextMessage(),
            side = { CometChatMessageBubbleStyle.default(textBubbleStyle = CometChatTextBubbleStyle.outgoing().copy(textColor = YELLOW)) },
        )
        assertTrue("yellow text", YELLOW.toArgb() in seen)
        assertTrue("yellow text needs the outgoing background", primary in seen)
    }

}
