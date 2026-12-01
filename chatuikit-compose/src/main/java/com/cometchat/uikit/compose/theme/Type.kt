package com.cometchat.uikit.compose.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

// Every appearance reads in its own language's direction (TextDirection.Content). Left
// unspecified, Compose lays text out in the layout direction, so an English string inside an
// RTL screen would become an RTL paragraph and its trailing "?", "..." or units would jump to
// the front. Styles derived with copy() keep this.

public val CometChatTextAppearanceTitleBold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,  // Set bold weight
    fontSize = 32.sp
)

public val CometChatTextAppearanceTitleMedium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,  // Set medium weight
    fontSize = 32.sp
)

public val CometChatTextAppearanceTitleRegular: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,  // Set regular weight
    fontSize = 32.sp
)

// Heading1 Styles
public val CometChatTextAppearanceHeading1: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,  // Default weight
    fontSize = 24.sp
)

public val CometChatTextAppearanceHeading1Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,  // Bold weight
    fontSize = 24.sp
)

public val CometChatTextAppearanceHeading1Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,  // Medium weight
    fontSize = 24.sp
)

// Heading2 Styles
public val CometChatTextAppearanceHeading2: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 20.sp
)

public val CometChatTextAppearanceHeading2Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp
)

public val CometChatTextAppearanceHeading2Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 20.sp
)

// Heading3 Styles
public val CometChatTextAppearanceHeading3: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 18.sp
)

public val CometChatTextAppearanceHeading3Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp
)

public val CometChatTextAppearanceHeading3Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 18.sp
)

// Heading4 Styles
public val CometChatTextAppearanceHeading4: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp
)

public val CometChatTextAppearanceHeading4Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp
)

public val CometChatTextAppearanceHeading4Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 16.sp
)

// Body Styles
public val CometChatTextAppearanceBody: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,  // Default weight
    fontSize = 14.sp
)

public val CometChatTextAppearanceBodyBold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,  // Bold weight
    fontSize = 14.sp
)

public val CometChatTextAppearanceBodyMedium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,  // Medium weight
    fontSize = 14.sp
)

// Caption1 Styles
public val CometChatTextAppearanceCaption1: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp
)

public val CometChatTextAppearanceCaption1Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp
)

public val CometChatTextAppearanceCaption1Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp
)

// Caption2 Styles
public val CometChatTextAppearanceCaption2: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 10.sp
)

public val CometChatTextAppearanceCaption2Bold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp
)

public val CometChatTextAppearanceCaption2Medium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp
)

// Button Styles
public val CometChatTextAppearanceButton: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp
)

public val CometChatTextAppearanceButtonBold: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontBold,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp
)

public val CometChatTextAppearanceButtonMedium: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontMedium,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp
)

// Link Styles
public val CometChatTextAppearanceLink: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp
)

public val CometChatTextAppearanceLinkRegular: TextStyle = TextStyle(
    textDirection = TextDirection.Content,
    fontFamily = cometchatFontRegular,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp
)
