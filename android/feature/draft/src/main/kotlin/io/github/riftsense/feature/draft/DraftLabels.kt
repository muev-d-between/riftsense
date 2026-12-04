package io.github.riftsense.feature.draft

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.riftsense.core.engine.CompWarning
import io.github.riftsense.core.engine.ReasonCode

fun roleLabelRes(role: String): Int = when (role) {
    "baron" -> R.string.role_baron
    "jungle" -> R.string.role_jungle
    "mid" -> R.string.role_mid
    "dragon" -> R.string.role_dragon
    "support" -> R.string.role_support
    else -> R.string.all
}

@Composable
fun roleLabel(role: String): String = stringResource(roleLabelRes(role))

fun warningLabelRes(warning: CompWarning): Int = when (warning) {
    CompWarning.FullAd -> R.string.warning_full_ad
    CompWarning.FullAp -> R.string.warning_full_ap
    CompWarning.NoFrontline -> R.string.warning_no_frontline
    CompWarning.NoEngage -> R.string.warning_no_engage
    CompWarning.LowCc -> R.string.warning_low_cc
}

fun reasonLabelRes(code: ReasonCode): Int = when (code) {
    ReasonCode.LaneGood, ReasonCode.LaneBad -> R.string.breakdown_lane
    ReasonCode.TeamGood, ReasonCode.TeamBad -> R.string.breakdown_team
    ReasonCode.Synergy -> R.string.breakdown_synergy
    ReasonCode.FillsFrontline -> R.string.frontline
    ReasonCode.FillsMagicDamage, ReasonCode.FillsPhysicalDamage -> R.string.damage
    ReasonCode.MissingEngage -> R.string.engage
    ReasonCode.LowCc -> R.string.cc
    ReasonCode.MetaStrong, ReasonCode.MetaWeak -> R.string.breakdown_meta
    ReasonCode.Pool -> R.string.breakdown_pool
}
