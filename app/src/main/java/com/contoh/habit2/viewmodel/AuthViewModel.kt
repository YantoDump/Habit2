package com.contoh.habit2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contoh.habit2.data.model.User
import com.contoh.habit2.data.repository.AuthRepository
import com.contoh.habit2.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _authState = MutableStateFlow<Resource<User>?>(null)
    val authState: StateFlow<Resource<User>?> = _authState

    val currentUser: User? get() = repository.currentUser

    fun login(email: String, orgPassword: String) {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.login(email, orgPassword)
        }
    }

    fun register(username: String, email: String, orgPassword: String) {
        viewModelScope.launch {
            _authState.value = Resource.Loading()
            _authState.value = repository.register(username, email, orgPassword)
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = null
    }

    fun clearState() {
        _authState.value = null
    }
}
