package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.R

// ============================================================================
// FOXUS GLOBAL TYPOGRAPHY — STITCH INTER DESIGN SYSTEM
// Uses Inter across display, headline, title, body, and label roles with
// tight negative letter-spacing for major headlines, bold + regular split
// headline support, and a vertical white-to-silver linear gradient effect.
// ============================================================================

// Primary Inter font family across the entire app
val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal)
)

// Backwards-compatible alias mapped to Inter so all existing screens adopt
// the unified Stitch Inter design system seamlessly.
val PlusJakartaSansFontFamily = InterFontFamily

// Selective Technical Accents ONLY — Dot-Matrix (Doto)
val DotMatrixFontFamily = FontFamily(
    Font(R.font.doto, FontWeight.Normal)
)

// Vertical White-to-Silver Linear Gradient Text Brushes (Stitch `.headline-gradient`)
val HeadlineWhiteToSilverBrush: Brush = Brush.verticalGradient(
    0.0f to HeadlineGradientTop,
    0.65f to HeadlineGradientMid,
    1.0f to HeadlineGradientBottom
)

val HeadlineMutedSilverBrush: Brush = Brush.verticalGradient(
    0.0f to HeadlineMutedGradientTop,
    1.0f to HeadlineMutedGradientBottom
)

/**
 * Splits a multi-word headline into a Bold leading emphasis part and a Regular
 * muted-silver trailing part, matching Stitch's signature editorial split headlines.
 */
fun splitHeadlineParts(fullTitle: String): Pair<String, String> {
    val trimmed = fullTitle.trim()
    if (trimmed.isEmpty()) return "" to ""
    val spaceIdx = trimmed.indexOf(' ')
    if (spaceIdx <= 0) return trimmed to ""
    return trimmed.substring(0, spaceIdx) to trimmed.substring(spaceIdx)
}

/**
 * Renders a major headline using Inter, tight headline letter-spacing, and
 * the vertical white-to-silver linear gradient text effect.
 */
@Composable
fun GradientHeadlineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val isDark = isObsidianDarkTheme()
    val effectiveStyle = if (isDark) {
        style.copy(
            fontFamily = InterFontFamily,
            brush = HeadlineWhiteToSilverBrush
        )
    } else {
        style.copy(
            fontFamily = InterFontFamily,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
    Text(
        text = text,
        style = effectiveStyle,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

/**
 * Renders a Bold + Regular split headline with Inter tight tracking and vertical
 * white-to-silver gradient brushes (`.headline-gradient` + `font-normal .headline-gradient-muted`).
 */
@Composable
fun GradientSplitHeadline(
    boldPart: String,
    regularPart: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    val isDark = isObsidianDarkTheme()
    val annotated = buildAnnotatedString {
        if (isDark) {
            withStyle(
                SpanStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    brush = HeadlineWhiteToSilverBrush
                )
            ) {
                append(boldPart)
            }
            if (regularPart.isNotEmpty()) {
                withStyle(
                    SpanStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        brush = HeadlineMutedSilverBrush
                    )
                ) {
                    append(regularPart)
                }
            }
        } else {
            withStyle(
                SpanStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF101613)
                )
            ) {
                append(boldPart)
            }
            if (regularPart.isNotEmpty()) {
                withStyle(
                    SpanStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF4F5C54)
                    )
                ) {
                    append(regularPart)
                }
            }
        }
    }
    Text(
        text = annotated,
        style = style.copy(fontFamily = InterFontFamily),
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

// Primary Readable Display & Metric Styles (Inter with tabular numerals & tight tracking)
val TimerDisplayStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 46.sp,
    lineHeight = 52.sp,
    letterSpacing = (-1.1).sp,
    fontFeatureSettings = "tnum"
)

val HeroMetricStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 36.sp,
    lineHeight = 42.sp,
    letterSpacing = (-0.9).sp,
    fontFeatureSettings = "tnum"
)

val CardMetricStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.45).sp,
    fontFeatureSettings = "tnum"
)

val CompactMetricStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    letterSpacing = (-0.25).sp,
    fontFeatureSettings = "tnum"
)

val BadgeNumericStyle = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.5.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.1.sp,
    fontFeatureSettings = "tnum"
)

// Extremely Selective Dot-Matrix Style (tiny technical labels & level tags only)
val DotMatrixTechnicalLabelStyle = TextStyle(
    fontFamily = DotMatrixFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.8.sp
)

// Material 3 Typography Scale — Unified Inter with Stitch tight headline letter-spacing
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.9).sp
    ),
    displayMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.8).sp
    ),
    displaySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.7).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 17.5.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.15.sp
    )
)
