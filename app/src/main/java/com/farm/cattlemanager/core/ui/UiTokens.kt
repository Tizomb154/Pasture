package com.farm.cattlemanager.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object UiTokens {
    val MinTouchTarget: Dp = 48.dp

    // Spacing (Material 3 4dp grid)
    val SpacingXXS: Dp = 4.dp
    val SpacingXS: Dp = 8.dp
    val SpacingSM: Dp = 12.dp
    val SpacingMD: Dp = 16.dp
    val SpacingLG: Dp = 24.dp
    val SpacingXL: Dp = 32.dp

    // Elevation (Material 3 levels 0-5)
    val ElevationLevel0: Dp = 0.dp
    val ElevationLevel1: Dp = 1.dp
    val ElevationLevel2: Dp = 3.dp
    val ElevationLevel3: Dp = 6.dp
    val ElevationLevel4: Dp = 8.dp
    val ElevationLevel5: Dp = 12.dp

    // Shapes (Material 3)
    val ShapeExtraSmall = RoundedCornerShape(4.dp)
    val ShapeSmall = RoundedCornerShape(8.dp)
    val ShapeMedium = RoundedCornerShape(12.dp)
    val ShapeLarge = RoundedCornerShape(16.dp)
    val ShapeExtraLarge = RoundedCornerShape(28.dp)
    val ShapeFull = RoundedCornerShape(9999.dp)

    // Font size aliases for backward compatibility - use MaterialTheme.typography in new code
    val FontSizeXS: androidx.compose.ui.unit.TextUnit = 12.sp
    val FontSizeSM: androidx.compose.ui.unit.TextUnit = 14.sp
    val FontSizeMD: androidx.compose.ui.unit.TextUnit = 16.sp
    val FontSizeLG: androidx.compose.ui.unit.TextUnit = 18.sp
    val FontSizeXL: androidx.compose.ui.unit.TextUnit = 20.sp
    val FontSizeXXL: androidx.compose.ui.unit.TextUnit = 24.sp
}

val FarmTypography = Typography(
    displayLarge = TextStyle(fontSize = 57.sp, fontWeight = FontWeight.Normal, lineHeight = 64.sp),
    displayMedium = TextStyle(fontSize = 45.sp, fontWeight = FontWeight.Normal, lineHeight = 52.sp),
    displaySmall = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Normal, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Normal, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Normal, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Normal, lineHeight = 32.sp),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Medium, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 24.sp),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 16.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp),
)

val FarmShapes = androidx.compose.material3.Shapes(
    extraSmall = UiTokens.ShapeExtraSmall,
    small = UiTokens.ShapeSmall,
    medium = UiTokens.ShapeMedium,
    large = UiTokens.ShapeLarge,
    extraLarge = UiTokens.ShapeExtraLarge,
)
