package io.github.riftsense.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Test

class TypographyTest {

    @Test
    fun englishTypeScaleMatchesTheSpecification() {
        val type = riftTypography("en")

        assertStyle(type.displaySmall, 36f, 44f, 400, 0f)
        assertStyle(type.headlineMedium, 28f, 36f, 400, 0f)
        assertStyle(type.headlineSmall, 24f, 32f, 400, 0f)
        assertStyle(type.titleLarge, 22f, 28f, 400, 0f)
        assertStyle(type.titleMedium, 16f, 24f, 500, 0.15f)
        assertStyle(type.titleSmall, 14f, 20f, 500, 0.1f)
        assertStyle(type.bodyLarge, 16f, 24f, 400, 0.5f)
        assertStyle(type.bodyMedium, 14f, 20f, 400, 0.25f)
        assertStyle(type.bodySmall, 12f, 16f, 400, 0.4f)
        assertStyle(type.labelLarge, 14f, 20f, 500, 0.1f)
        assertStyle(type.labelMedium, 12f, 16f, 500, 0.5f)
        assertStyle(type.labelSmall, 11f, 16f, 500, 0.5f)
    }

    @Test
    fun arabicTypeUsesNoTrackingAndTallerBodyAndLabelLines() {
        val type = riftTypography("ar")
        val english = riftTypography("en")
        val styles = listOf(
            type.displayLarge,
            type.displayMedium,
            type.displaySmall,
            type.headlineLarge,
            type.headlineMedium,
            type.headlineSmall,
            type.titleLarge,
            type.titleMedium,
            type.titleSmall,
            type.bodyLarge,
            type.bodyMedium,
            type.bodySmall,
            type.labelLarge,
            type.labelMedium,
            type.labelSmall,
        )

        styles.forEach { style ->
            assertEquals(0f, style.letterSpacing.value)
        }
        assertLineHeightIsFourSpTaller(english.bodyLarge, type.bodyLarge)
        assertLineHeightIsFourSpTaller(english.bodyMedium, type.bodyMedium)
        assertLineHeightIsFourSpTaller(english.bodySmall, type.bodySmall)
        assertLineHeightIsFourSpTaller(english.labelLarge, type.labelLarge)
        assertLineHeightIsFourSpTaller(english.labelMedium, type.labelMedium)
        assertLineHeightIsFourSpTaller(english.labelSmall, type.labelSmall)
    }

    private fun assertStyle(
        style: TextStyle,
        size: Float,
        lineHeight: Float,
        weight: Int,
        tracking: Float,
    ) {
        assertEquals(size, style.fontSize.value)
        assertEquals(lineHeight, style.lineHeight.value)
        assertEquals(weight, style.fontWeight?.weight)
        assertEquals(tracking, style.letterSpacing.value)
    }

    private fun assertLineHeightIsFourSpTaller(english: TextStyle, arabic: TextStyle) {
        assertEquals(english.lineHeight.value + 4f, arabic.lineHeight.value)
    }
}
