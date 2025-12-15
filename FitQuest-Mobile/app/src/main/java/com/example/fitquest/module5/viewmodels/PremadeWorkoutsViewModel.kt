package com.example.fitquest.module5.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module5.repo.PremadeWorkoutRepository

class PremadeWorkoutsViewModel : ViewModel() {
    private val _premadeWorkouts by lazy { mutableStateOf(PremadeWorkoutRepository.getAllPremadeWorkouts()) }
    val workouts: State<List<PremadeWorkout>> get() = _premadeWorkouts

    fun getWorkoutById(id: String): PremadeWorkout? =
        _premadeWorkouts.value.find { it.workout.id == id }
}
