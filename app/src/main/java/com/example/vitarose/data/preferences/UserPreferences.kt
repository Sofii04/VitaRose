package com.example.vitarose.data.preferences

enum class ContentSection { MEALS, COCKTAILS, BOTH }

/** Valores persistentes que personalizan la experiencia de VitaRosé. */
data class UserPreferences(
    val darkMode: Boolean = false,
    val defaultSection: ContentSection = ContentSection.BOTH,
    val rememberLastSection: Boolean = true,
    val lastSection: ContentSection = ContentSection.MEALS
)
