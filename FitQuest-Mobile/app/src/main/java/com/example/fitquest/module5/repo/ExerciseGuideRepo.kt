package com.example.fitquest.module5.repo

import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.Pages.BenchPressPage

object ExerciseGuideRepository {

    private val pages = listOf(
        BenchPressPage.data
        // Add more exercise guide pages here (e.g., SquatPage.data)
    )

    fun getAllPages(): List<ExerciseGuidePage> = pages

    fun getPageById(id: String): ExerciseGuidePage? =
        pages.find { it.id == id }
}