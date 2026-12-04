package io.github.riftsense.core.engine

import java.util.Locale

object ReasonRenderer {
    fun render(
        reason: DraftReason,
        language: String,
        championName: (String) -> String = { it },
    ): String {
        val arabic = language.startsWith("ar")
        val enemy = reason.enemyId?.let(championName).orEmpty()
        val ally = reason.allyId?.let(championName).orEmpty()
        val percent = reason.value?.let { String.format(Locale.US, "%.1f%%", it * 100) }.orEmpty()
        return when (reason.code) {
            ReasonCode.LaneGood -> if (arabic) {
                "قوي ضد $enemy (+$percent WR)"
            } else {
                "Strong vs $enemy (+$percent WR)"
            }

            ReasonCode.LaneBad -> if (arabic) {
                "صعب ضد $enemy ($percent WR)"
            } else {
                "Tough vs $enemy ($percent WR)"
            }

            ReasonCode.TeamGood -> if (arabic) {
                "جيد ضد فريقهم (+$percent WR)"
            } else {
                "Good into their team (+$percent WR)"
            }

            ReasonCode.TeamBad -> if (arabic) {
                "مواجهة فريق صعبة ($percent WR)"
            } else {
                "Tough team matchup ($percent WR)"
            }

            ReasonCode.Synergy -> if (arabic) {
                "تناغم مع $ally"
            } else {
                "Synergy with $ally"
            }

            ReasonCode.FillsFrontline -> if (arabic) {
                "فريقك يحتاج خط أمامي"
            } else {
                "Your team needs a frontline"
            }

            ReasonCode.FillsMagicDamage -> if (arabic) {
                "فريقك يحتاج ضررًا سحريًا"
            } else {
                "Your team needs magic damage"
            }

            ReasonCode.FillsPhysicalDamage -> if (arabic) {
                "فريقك يحتاج ضررًا بدنيًا"
            } else {
                "Your team needs physical damage"
            }

            ReasonCode.MissingEngage -> if (arabic) {
                "فريقك يحتاج بدء قتال"
            } else {
                "Your team needs engage"
            }

            ReasonCode.LowCc -> if (arabic) {
                "فريقك يحتاج مزيدًا من التحكم"
            } else {
                "Your team needs crowd control"
            }

            ReasonCode.MetaStrong -> if (arabic) {
                "قوي هذا الإصدار (${reason.tier})"
            } else {
                "Strong this patch (Tier ${reason.tier})"
            }

            ReasonCode.MetaWeak -> if (arabic) {
                "أقل من المتوسط هذا الإصدار"
            } else {
                "Below-average this patch"
            }

            ReasonCode.Pool -> if (arabic) {
                "ضمن أبطالك المفضلين"
            } else {
                "In your champion pool"
            }
        }
    }
}
