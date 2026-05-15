package com.sjc.kaushalyakarnataka.data.model

enum class TradeCategory(val displayName: String, val icon: String) {
    ELECTRICIAN("Electrician", "⚡"),
    PLUMBER("Plumber", "🔧"),
    CARPENTER("Carpenter", "🪚"),
    PAINTER("Painter", "🎨"),
    MASON("Mason", "🧱"),
    WELDER("Welder", "🔥"),
    MECHANIC("Mechanic", "🔩"),
    OTHER("Other", "👷");

    companion object {
        fun fromString(value: String): TradeCategory =
            entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: OTHER
    }
}
