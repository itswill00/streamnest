package com.lagradost.cloudstream4.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.lagradost.cloudstream4.generated.resources.Res
import com.lagradost.cloudstream4.generated.resources.fraunces_medium
import com.lagradost.cloudstream4.generated.resources.fraunces_semibold
import com.lagradost.cloudstream4.generated.resources.sora_bold
import com.lagradost.cloudstream4.generated.resources.sora_extrabold
import com.lagradost.cloudstream4.generated.resources.sora_light
import com.lagradost.cloudstream4.generated.resources.sora_medium
import com.lagradost.cloudstream4.generated.resources.sora_regular
import com.lagradost.cloudstream4.generated.resources.sora_semibold
import org.jetbrains.compose.resources.Font

/** StreamNest's type family: Sora, bundled under the SIL Open Font License. */
object AppFont {
    val streamNestSans @Composable get() = FontFamily(
        Font(Res.font.sora_light, weight = FontWeight.W300),
        Font(Res.font.sora_regular, weight = FontWeight.W400),
        Font(Res.font.sora_medium, weight = FontWeight.W500),
        Font(Res.font.sora_semibold, weight = FontWeight.W600),
        Font(Res.font.sora_bold, weight = FontWeight.W700),
        Font(Res.font.sora_extrabold, weight = FontWeight.W800),
    )

    /** Editorial display face for screen titles, hero titles and the wordmark. */
    val streamNestDisplay @Composable get() = FontFamily(
        Font(Res.font.fraunces_medium, weight = FontWeight.Medium),
        Font(Res.font.fraunces_semibold, weight = FontWeight.SemiBold),
    )

    private val defaultTypography = Typography()

    val typography @Composable get() = streamNestSans.let { fontFamily ->
        val displayFamily = streamNestDisplay
        val bodyLineHeight = 1.45.em
        val headingLineHeight = 1.2.em
        Typography(
            displayLarge = defaultTypography.displayLarge.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),
            displayMedium = defaultTypography.displayMedium.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),
            displaySmall = defaultTypography.displaySmall.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),

            headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),
            headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),
            headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = displayFamily, lineHeight = headingLineHeight),

            titleLarge = defaultTypography.titleLarge.copy(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                lineHeight = headingLineHeight
            ),
            titleMedium = defaultTypography.titleMedium.copy(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                lineHeight = headingLineHeight
            ),
            titleSmall = defaultTypography.titleSmall.copy(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                lineHeight = headingLineHeight
            ),

            bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = fontFamily, lineHeight = bodyLineHeight),
            bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = fontFamily, lineHeight = bodyLineHeight),
            bodySmall = defaultTypography.bodySmall.copy(fontFamily = fontFamily, lineHeight = bodyLineHeight),

            labelLarge = defaultTypography.labelLarge.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            labelMedium = defaultTypography.labelMedium.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
            labelSmall = defaultTypography.labelSmall.copy(fontFamily = fontFamily, fontWeight = FontWeight.Medium),
        )
    }
}
