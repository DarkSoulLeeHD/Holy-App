package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonYellow

data class BadgeDefinition(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String,
    val requirementText: String,
    val accentColor: Color
)

object BadgeCatalog {
    val FIRST_SIP = BadgeDefinition(
        id = "first_sip",
        title = "Erster Schluck",
        emoji = "🥤",
        description = "Das Tasting-Abenteuer hat begonnen!",
        requirementText = "Erste Sorte bewertet",
        accentColor = NeonGreen
    )

    val TASTING_PRO = BadgeDefinition(
        id = "tasting_pro",
        title = "Tasting Pro",
        emoji = "🥇",
        description = "Schon 10 verschiedene Geschmacksrichtungen getestet!",
        requirementText = "10 Sorten probiert",
        accentColor = NeonCyan
    )

    val ENERGY_OVERLOAD = BadgeDefinition(
        id = "energy_overload",
        title = "Energy Overload",
        emoji = "⚡",
        description = "Maximal fokussiert! Alle 11 Energy-Sorten durchprobiert.",
        requirementText = "Alle 11 Energy-Sorten",
        accentColor = NeonYellow
    )

    val TEA_SOMMELIER = BadgeDefinition(
        id = "tea_master",
        title = "Tea Sommelier",
        emoji = "🍵",
        description = "Echte Tee-Kultur! Alle 6 Eistee-Varianten verkostet.",
        requirementText = "Alle 6 Eistee-Sorten",
        accentColor = NeonGreen
    )

    val MIXOLOGIST = BadgeDefinition(
        id = "master_mixologist",
        title = "Mixologist",
        emoji = "🧪",
        description = "Eigene Kreation erschaffen und im Labor verewigt!",
        requirementText = "Erstes Mix-Rezept gespeichert",
        accentColor = NeonPink
    )

    val DELUXE_MASTER = BadgeDefinition(
        id = "deluxe_box_conquered",
        title = "Deluxe Master",
        emoji = "👑",
        description = "Legendär! Alle 29 Sorten der Box komplett durchgetestet.",
        requirementText = "Alle 29 Sorten getestet",
        accentColor = NeonOrange
    )

    val ALL_BADGES = listOf(
        FIRST_SIP,
        TASTING_PRO,
        ENERGY_OVERLOAD,
        TEA_SOMMELIER,
        MIXOLOGIST,
        DELUXE_MASTER
    )

    fun getBadgeById(id: String): BadgeDefinition? = ALL_BADGES.find { it.id == id }
}
