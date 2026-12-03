package io.github.riftsense.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class RiftColorGroup(
    val color: Color,
    val onColor: Color,
    val container: Color,
    val onContainer: Color,
)

@Immutable
data class RiftExtendedColors(
    val ally: RiftColorGroup,
    val enemy: RiftColorGroup,
    val positive: RiftColorGroup,
    val negative: RiftColorGroup,
    val warning: RiftColorGroup,
    val tierSPlus: RiftColorGroup,
    val tierS: RiftColorGroup,
    val tierA: RiftColorGroup,
    val tierB: RiftColorGroup,
    val tierC: RiftColorGroup,
    val tierD: RiftColorGroup,
) {
    companion object {
        val standard = RiftExtendedColors(
            ally = RiftColorGroup(
                color = Color(0xFFB2C5FF),
                onColor = Color(0xFF002B73),
                container = Color(0xFF0040A1),
                onContainer = Color(0xFFDAE2FF),
            ),
            enemy = RiftColorGroup(
                color = Color(0xFFFFB3B0),
                onColor = Color(0xFF68000F),
                container = Color(0xFF92011A),
                onContainer = Color(0xFFFFDAD8),
            ),
            positive = RiftColorGroup(
                color = Color(0xFF6BDE80),
                onColor = Color(0xFF003913),
                container = Color(0xFF00531F),
                onContainer = Color(0xFF88FB99),
            ),
            negative = RiftColorGroup(
                color = Color(0xFFFFB3B0),
                onColor = Color(0xFF68000F),
                container = Color(0xFF92011A),
                onContainer = Color(0xFFFFDAD8),
            ),
            warning = RiftColorGroup(
                color = Color(0xFFFABC45),
                onColor = Color(0xFF422C00),
                container = Color(0xFF5F4100),
                onContainer = Color(0xFFFFDEAA),
            ),
            tierSPlus = RiftColorGroup(
                color = Color(0xFFF0C03E),
                onColor = Color(0xFF3E2E00),
                container = Color(0xFF594400),
                onContainer = Color(0xFFFFDF95),
            ),
            tierS = RiftColorGroup(
                color = Color(0xFFFFB68D),
                onColor = Color(0xFF532200),
                container = Color(0xFF763300),
                onContainer = Color(0xFFFFDBC9),
            ),
            tierA = RiftColorGroup(
                color = Color(0xFFD5BBFF),
                onColor = Color(0xFF41008B),
                container = Color(0xFF5A21AB),
                onContainer = Color(0xFFECDCFF),
            ),
            tierB = RiftColorGroup(
                color = Color(0xFFB2C5FF),
                onColor = Color(0xFF002B73),
                container = Color(0xFF0040A1),
                onContainer = Color(0xFFDAE2FF),
            ),
            tierC = RiftColorGroup(
                color = Color(0xFFBBC8D8),
                onColor = Color(0xFF25323E),
                container = Color(0xFF3B4855),
                onContainer = Color(0xFFD7E4F5),
            ),
            tierD = RiftColorGroup(
                color = Color(0xFF8891A4),
                onColor = Color(0xFF283141),
                container = Color(0xFF3E4758),
                onContainer = Color(0xFFDAE3F8),
            ),
        )
    }
}

val LocalRiftExtendedColors = staticCompositionLocalOf { RiftExtendedColors.standard }
