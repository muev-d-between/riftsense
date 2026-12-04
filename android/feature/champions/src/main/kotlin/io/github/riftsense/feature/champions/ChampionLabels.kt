package io.github.riftsense.feature.champions

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.riftsense.core.designsystem.component.RiftTier

fun roleLabelRes(role: String): Int = when (role) {
    "baron" -> R.string.role_baron
    "jungle" -> R.string.role_jungle
    "mid" -> R.string.role_mid
    "dragon" -> R.string.role_dragon
    "support" -> R.string.role_support
    else -> R.string.filter_all
}

fun classLabelRes(className: String): Int = when (className) {
    "assassin" -> R.string.class_assassin
    "fighter" -> R.string.class_fighter
    "mage" -> R.string.class_mage
    "marksman" -> R.string.class_marksman
    "support" -> R.string.class_support
    "tank" -> R.string.class_tank
    else -> R.string.filter_all
}

@Composable
fun roleLabel(role: String): String = stringResource(roleLabelRes(role))

@Composable
fun classLabel(className: String): String = stringResource(classLabelRes(className))

fun tierFromLabel(label: String): RiftTier? = when (label) {
    "S+" -> RiftTier.SPlus
    "S" -> RiftTier.S
    "A" -> RiftTier.A
    "B" -> RiftTier.B
    "C" -> RiftTier.C
    "D" -> RiftTier.D
    else -> null
}
