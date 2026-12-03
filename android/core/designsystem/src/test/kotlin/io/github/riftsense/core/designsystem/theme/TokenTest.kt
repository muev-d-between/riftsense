package io.github.riftsense.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class TokenTest {

    @Test
    fun spacingFollowsTheFourDpGrid() {
        assertEquals(2f, RiftSpacing.xxs.value)
        assertEquals(4f, RiftSpacing.xs.value)
        assertEquals(8f, RiftSpacing.sm.value)
        assertEquals(12f, RiftSpacing.md.value)
        assertEquals(16f, RiftSpacing.lg.value)
        assertEquals(24f, RiftSpacing.xl.value)
        assertEquals(32f, RiftSpacing.xxl.value)
        assertEquals(48f, RiftSpacing.xxxl.value)
    }

    @Test
    fun shapeRadiiMatchTheSpecifiedScale() {
        assertEquals(4.dp, RiftRadii.standard.extraSmall)
        assertEquals(8.dp, RiftRadii.standard.small)
        assertEquals(12.dp, RiftRadii.standard.medium)
        assertEquals(16.dp, RiftRadii.standard.large)
        assertEquals(20.dp, RiftRadii.standard.largeIncreased)
        assertEquals(28.dp, RiftRadii.standard.extraLarge)
    }

    @Test
    fun extendedColorsMatchTheSpecifiedGroups() {
        val colors = RiftExtendedColors.standard

        assertGroup(colors.ally, 0xFFB2C5FF, 0xFF002B73, 0xFF0040A1, 0xFFDAE2FF)
        assertGroup(colors.enemy, 0xFFFFB3B0, 0xFF68000F, 0xFF92011A, 0xFFFFDAD8)
        assertGroup(colors.positive, 0xFF6BDE80, 0xFF003913, 0xFF00531F, 0xFF88FB99)
        assertGroup(colors.negative, 0xFFFFB3B0, 0xFF68000F, 0xFF92011A, 0xFFFFDAD8)
        assertGroup(colors.warning, 0xFFFABC45, 0xFF422C00, 0xFF5F4100, 0xFFFFDEAA)
        assertGroup(colors.tierSPlus, 0xFFF0C03E, 0xFF3E2E00, 0xFF594400, 0xFFFFDF95)
        assertGroup(colors.tierS, 0xFFFFB68D, 0xFF532200, 0xFF763300, 0xFFFFDBC9)
        assertGroup(colors.tierA, 0xFFD5BBFF, 0xFF41008B, 0xFF5A21AB, 0xFFECDCFF)
        assertGroup(colors.tierB, 0xFFB2C5FF, 0xFF002B73, 0xFF0040A1, 0xFFDAE2FF)
        assertGroup(colors.tierC, 0xFFBBC8D8, 0xFF25323E, 0xFF3B4855, 0xFFD7E4F5)
        assertGroup(colors.tierD, 0xFF8891A4, 0xFF283141, 0xFF3E4758, 0xFFDAE3F8)
    }

    private fun assertGroup(
        group: RiftColorGroup,
        color: Long,
        onColor: Long,
        container: Long,
        onContainer: Long,
    ) {
        assertEquals(Color(color), group.color)
        assertEquals(Color(onColor), group.onColor)
        assertEquals(Color(container), group.container)
        assertEquals(Color(onContainer), group.onContainer)
    }
}
