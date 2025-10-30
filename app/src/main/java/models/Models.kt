package com.example.kaitiki.models

// Модель блюда
data class Dish(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val category: String = "",
    val imageUrl: String = "",
    val votes: Int = 0,
    val description: String = ""
)

// Модель пользователя
data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val username: String = "",
    val createdAt: Long = 0
)

// Категории меню
object MenuCategories {
    const val SOUPS = "Супы"
    const val MAIN_COURSES = "Горячие блюда"
    const val SALADS = "Салаты"
    const val DRINKS = "Напитки"
    const val DESSERTS = "Десерты"

    fun getAllCategories(): List<String> {
        return listOf(SOUPS, MAIN_COURSES, SALADS, DRINKS, DESSERTS)
    }
}