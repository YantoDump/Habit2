package com.contoh.habit2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contoh.habit2.data.model.Habit
import com.contoh.habit2.data.repository.HabitRepository
import com.contoh.habit2.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HabitViewModel(private val repository: HabitRepository = HabitRepository()) : ViewModel() {

    private val _habitsState = MutableStateFlow<Resource<List<Habit>>>(Resource.Loading())
    val habitsState: StateFlow<Resource<List<Habit>>> = _habitsState

    private val _createHabitState = MutableStateFlow<Resource<Unit>?>(null)
    val createHabitState: StateFlow<Resource<Unit>?> = _createHabitState

    fun getMyHabits(userId: String) {
        viewModelScope.launch {
            repository.getMyHabits(userId).collect {
                _habitsState.value = it
            }
        }
    }

    fun createHabit(habit: Habit) {
        viewModelScope.launch {
            _createHabitState.value = Resource.Loading()
            _createHabitState.value = repository.createHabit(habit)
        }
    }

    fun deleteHabit(habitId: String, userId: String) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
            // Refresh list
            getMyHabits(userId)
        }
    }

    fun completeHabit(userId: String, habit: Habit) {
        viewModelScope.launch {
            repository.markHabitComplete(userId, habit)
            // Refresh list
            getMyHabits(userId)
        }
    }
    
    fun resetCreateState() {
        _createHabitState.value = null
    }
}
