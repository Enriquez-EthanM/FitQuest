package com.example.fitquest.module5.repo

import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.pages.backRowPage
import com.example.fitquest.module5.pages.benchPressPage
import com.example.fitquest.module5.pages.bicepCurlPage
import com.example.fitquest.module5.pages.calfRaisePage
import com.example.fitquest.module5.pages.chestFlyPage
import com.example.fitquest.module5.pages.deadliftPage
import com.example.fitquest.module5.pages.legExtensionPage
import com.example.fitquest.module5.pages.legPressPage
import com.example.fitquest.module5.pages.lungePage
import com.example.fitquest.module5.pages.squatPage
import com.example.fitquest.module5.pages.trapShrugsPage
import com.example.fitquest.module5.pages.tricepExtensionPage

object ExerciseGuideRepository {

    private val pages = listOf(
        backRowPage.data,
        benchPressPage.data,
        bicepCurlPage.data,
        calfRaisePage.data,
        chestFlyPage.data,
        deadliftPage.data,
        legExtensionPage.data,
        legPressPage.data,
        lungePage.data,
        squatPage.data,
        trapShrugsPage.data,
        tricepExtensionPage.data,
    )

    fun getAllPages(): List<ExerciseGuidePage> = pages

    fun getPageById(id: String): ExerciseGuidePage? =
        pages.find { it.id == id }
}