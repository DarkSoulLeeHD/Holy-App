package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class FlavorCategory(
    val displayName: String,
    val emoji: String,
    val defaultHexColor: String,
    val caffeineInfo: String
) {
    ENERGY("Energy", "⚡", "#00FF88", "160mg Koffein"),
    HYDRATION("Hydration", "💧", "#00E5FF", "0mg Koffein"),
    ICED_TEA("Iced Tea", "🍃", "#FFD600", "Tee-Extrakte"),
    MILKSHAKE("Milkshake", "🥛", "#FF66B2", "Creamy Shake");

    val accentColor: Color
        get() = parseHexColor(defaultHexColor)
}

data class HolyFlavor(
    val id: String,
    val name: String,
    val category: FlavorCategory,
    val emoji: String,
    val hexColor: String,
    val caffeineMg: Int,
    val description: String,
    val defaultSachets: Int = 2
) {
    val color: Color
        get() = parseHexColor(hexColor)
}

fun parseHexColor(hex: String): Color {
    val cleanHex = hex.removePrefix("#")
    val colorInt = when (cleanHex.length) {
        6 -> "FF$cleanHex".toLong(16)
        8 -> cleanHex.toLong(16)
        else -> 0xFF00FF88
    }
    return Color(colorInt)
}

object HolyFlavorsCatalog {
    val ALL_FLAVORS = listOf(
        // 1. ENERGY (11 Sorten)
        HolyFlavor(
            id = "raspberry_raptor",
            name = "Raspberry Raptor",
            category = FlavorCategory.ENERGY,
            emoji = "🦖",
            hexColor = "#FF2A6D",
            caffeineMg = 160,
            description = "Wilde Himbeere mit energiegeladenem Kick"
        ),
        HolyFlavor(
            id = "citrus_cobra",
            name = "Citrus Cobra",
            category = FlavorCategory.ENERGY,
            emoji = "🐍",
            hexColor = "#CCFF00",
            caffeineMg = 160,
            description = "Elektrisierende Zitrone-Limette Explosion"
        ),
        HolyFlavor(
            id = "strawberry_shark",
            name = "Strawberry Shark",
            category = FlavorCategory.ENERGY,
            emoji = "🦈",
            hexColor = "#FF3366",
            caffeineMg = 160,
            description = "Fruchtige Erdbeere mit Tiefsee-Frische"
        ),
        HolyFlavor(
            id = "fruity_frog",
            name = "Fruity Frog",
            category = FlavorCategory.ENERGY,
            emoji = "🐸",
            hexColor = "#00FF88",
            caffeineMg = 160,
            description = "Saurer Tropen-Mix im giftgrünen Style"
        ),
        HolyFlavor(
            id = "pomegranate_piranha",
            name = "Pomegranate Piranha",
            category = FlavorCategory.ENERGY,
            emoji = "🐟",
            hexColor = "#C70039",
            caffeineMg = 160,
            description = "Herber Granatapfel mit intensivem Biss"
        ),
        HolyFlavor(
            id = "watermelon_whale",
            name = "Watermelon Whale",
            category = FlavorCategory.ENERGY,
            emoji = "🐳",
            hexColor = "#00F0FF",
            caffeineMg = 160,
            description = "Saftige Wassermelone im Riesenformat"
        ),
        HolyFlavor(
            id = "apple_alligator",
            name = "Apple Alligator",
            category = FlavorCategory.ENERGY,
            emoji = "🐊",
            hexColor = "#76FF03",
            caffeineMg = 160,
            description = "Knackig-saurer grüner Apfel mit Power"
        ),
        HolyFlavor(
            id = "mojito_macaw",
            name = "Mojito Macaw",
            category = FlavorCategory.ENERGY,
            emoji = "🦜",
            hexColor = "#00E676",
            caffeineMg = 160,
            description = "Spritzige Limette, frische Minze & tropischer Mojito-Kick"
        ),
        HolyFlavor(
            id = "daiquiri_dolphin",
            name = "Daiquiri Dolphin",
            category = FlavorCategory.ENERGY,
            emoji = "🐬",
            hexColor = "#FF4081",
            caffeineMg = 160,
            description = "Fruchtiger Erdbeer-Daiquiri Vibe mit tropischer Frische"
        ),
        HolyFlavor(
            id = "caipirinha_crab",
            name = "Caipirinha Crab",
            category = FlavorCategory.ENERGY,
            emoji = "🦀",
            hexColor = "#C6FF00",
            caffeineMg = 160,
            description = "Säuerlich-frische Limette mit spritziger Rohrzucker-Note"
        ),
        HolyFlavor(
            id = "colada_capybara",
            name = "Colada Capybara",
            category = FlavorCategory.ENERGY,
            emoji = "🥥",
            hexColor = "#FFD54F",
            caffeineMg = 160,
            description = "Tropische Piña Colada: Süße Ananas meets cremige Kokosnuss"
        ),

        // 2. HYDRATION (7 Sorten)
        HolyFlavor(
            id = "coconut",
            name = "Coconut",
            category = FlavorCategory.HYDRATION,
            emoji = "🥥",
            hexColor = "#E0F7FA",
            caffeineMg = 0,
            description = "Cremige Kokosnuss-Erfrischung ohne Koffein"
        ),
        HolyFlavor(
            id = "lemon",
            name = "Lemon",
            category = FlavorCategory.HYDRATION,
            emoji = "🍋",
            hexColor = "#FFE600",
            caffeineMg = 0,
            description = "Spritzig-saubere Zitrone mit Elektrolyten"
        ),
        HolyFlavor(
            id = "pear",
            name = "Pear",
            category = FlavorCategory.HYDRATION,
            emoji = "🍐",
            hexColor = "#AEEA00",
            caffeineMg = 0,
            description = "Süß-milde Birne für maximalen Durstlöscher"
        ),
        HolyFlavor(
            id = "pineapple",
            name = "Pineapple",
            category = FlavorCategory.HYDRATION,
            emoji = "🍍",
            hexColor = "#FFAB00",
            caffeineMg = 0,
            description = "Sonnige Ananas mit tropischem Vibe"
        ),
        HolyFlavor(
            id = "sour_cherry",
            name = "Sour Cherry",
            category = FlavorCategory.HYDRATION,
            emoji = "🍒",
            hexColor = "#D50000",
            caffeineMg = 0,
            description = "Säuerliche Sauerkirsche voller Fruchtkick & Elektrolyte"
        ),
        HolyFlavor(
            id = "strawberry_kiwi",
            name = "Strawberry Kiwi",
            category = FlavorCategory.HYDRATION,
            emoji = "🥝",
            hexColor = "#00E676",
            caffeineMg = 0,
            description = "Perfektes Duo aus Erdbeere und frischer Kiwi"
        ),
        HolyFlavor(
            id = "white_peach",
            name = "White Peach",
            category = FlavorCategory.HYDRATION,
            emoji = "🍑",
            hexColor = "#FFAB91",
            caffeineMg = 0,
            description = "Eleganter weißer Pfirsich, samtig und sanft"
        ),

        // 3. ICED TEA (6 Sorten mit vollständiger Zusammensetzung)
        HolyFlavor(
            id = "lime_mint_matcha_green_tea",
            name = "Lime x Mint x Matcha x Green Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🍵",
            hexColor = "#69F0AE",
            caffeineMg = 45,
            description = "Japanischer Matcha & Grüner Tee mit spritziger Limette & Minze"
        ),
        HolyFlavor(
            id = "acai_hibiscus_tea",
            name = "Acai x Hibiscus Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🫐",
            hexColor = "#7C4DFF",
            caffeineMg = 30,
            description = "Dunkle Acai-Beeren mit aromatischem Hibiskustee"
        ),
        HolyFlavor(
            id = "apple_green_tea",
            name = "Apple x Green Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🍏",
            hexColor = "#76FF03",
            caffeineMg = 30,
            description = "Fruchtiger Apfel kombiniert mit echtem Grüntee"
        ),
        HolyFlavor(
            id = "mango_passionfruit_black_tea",
            name = "Mango x Passion Fruit x Black Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🥭",
            hexColor = "#FF9100",
            caffeineMg = 30,
            description = "Exotische Mango & Maracuja auf vollmundigem Schwarztee"
        ),
        HolyFlavor(
            id = "raspberry_vanilla_hibiscus_tea",
            name = "Raspberry x Vanilla x Hibiscus Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🌸",
            hexColor = "#F48FB1",
            caffeineMg = 25,
            description = "Florale Himbeere & Bourbon-Vanille auf feinem Hibiskustee"
        ),
        HolyFlavor(
            id = "lemon_honey_black_tea",
            name = "Lemon Honey x Black Tea",
            category = FlavorCategory.ICED_TEA,
            emoji = "🍋",
            hexColor = "#FFD54F",
            caffeineMg = 35,
            description = "Spritzige Zitrone & feiner Honig auf klassischem Schwarztee"
        ),

        // 4. MILKSHAKE (5 Sorten)
        HolyFlavor(
            id = "vanilla_shake",
            name = "Vanilla",
            category = FlavorCategory.MILKSHAKE,
            emoji = "🍦",
            hexColor = "#FFF9C4",
            caffeineMg = 0,
            description = "Cremig-samtiger Vanille-Traum für Milch/Hafermilch"
        ),
        HolyFlavor(
            id = "banana_shake",
            name = "Banana",
            category = FlavorCategory.MILKSHAKE,
            emoji = "🍌",
            hexColor = "#FFEE58",
            caffeineMg = 0,
            description = "Reife Banane wie ein frischer Milkshake im Diner"
        ),
        HolyFlavor(
            id = "hazelnut_shake",
            name = "Hazelnut",
            category = FlavorCategory.MILKSHAKE,
            emoji = "🌰",
            hexColor = "#A1887F",
            caffeineMg = 0,
            description = "Röstige Haselnuss mit nussig-cremiger Note"
        ),
        HolyFlavor(
            id = "caramel_shake",
            name = "Caramel",
            category = FlavorCategory.MILKSHAKE,
            emoji = "🍮",
            hexColor = "#D7CCC8",
            caffeineMg = 0,
            description = "Flüssiges Karamell mit einer Prise Meersalz"
        ),
        HolyFlavor(
            id = "strawberry_shake",
            name = "Strawberry",
            category = FlavorCategory.MILKSHAKE,
            emoji = "🍓",
            hexColor = "#F06292",
            caffeineMg = 0,
            description = "Klassischer Erdbeer-Shake voller Cremigkeit"
        )
    )

    fun getFlavorById(id: String): HolyFlavor? {
        val exact = ALL_FLAVORS.find { it.id == id }
        if (exact != null) return exact
        return when (id) {
            "cherry" -> ALL_FLAVORS.find { it.id == "sour_cherry" }
            "acai" -> ALL_FLAVORS.find { it.id == "acai_hibiscus_tea" }
            "raspberry_vanilla" -> ALL_FLAVORS.find { it.id == "raspberry_vanilla_hibiscus_tea" }
            "lime_mint_matcha" -> ALL_FLAVORS.find { it.id == "lime_mint_matcha_green_tea" }
            "classic_green_tea" -> ALL_FLAVORS.find { it.id == "apple_green_tea" }
            "mango_passionfruit" -> ALL_FLAVORS.find { it.id == "mango_passionfruit_black_tea" }
            "peach_black_tea" -> ALL_FLAVORS.find { it.id == "lemon_honey_black_tea" }
            else -> null
        }
    }
}
