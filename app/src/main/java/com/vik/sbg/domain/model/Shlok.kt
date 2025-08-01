package com.vik.sbg.domain.model

data class Shlok(
    val number: Int = 0,
    val text: String = "",
    val meaning: String = "",
    val practicalMeaning: String = "",
    val examples: List<ShlokExample> = emptyList(),
    val lifeLessons: List<String> = emptyList()
)

data class ShlokExample(
    val title: String,
    val description: String,
    val category: ExampleCategory
)

enum class ExampleCategory {
    PERSONAL_LIFE,
    PROFESSIONAL_LIFE,
    RELATIONSHIPS,
    SPIRITUAL_GROWTH,
    DAILY_CHALLENGES,
    LEADERSHIP,
    DECISION_MAKING,
    EMOTIONAL_BALANCE
}
