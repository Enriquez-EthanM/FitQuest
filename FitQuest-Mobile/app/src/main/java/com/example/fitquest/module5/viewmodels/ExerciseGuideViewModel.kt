package com.example.fitquest.module5.viewmodels


import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.repo.ExerciseGuideRepository

class ExerciseGuideViewModel : ViewModel() {
    private val _pages by lazy { mutableStateOf(ExerciseGuideRepository.getAllPages())}
    val pages: State<List<ExerciseGuidePage>> get() = _pages

    fun getPageById(id: String): ExerciseGuidePage? =
        _pages.value.find { it.id == id }
}