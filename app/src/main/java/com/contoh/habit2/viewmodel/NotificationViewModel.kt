package com.contoh.habit2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contoh.habit2.data.model.Notification
import com.contoh.habit2.data.repository.NotificationRepository
import com.contoh.habit2.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificationViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {

    private val _notificationsState = MutableStateFlow<Resource<List<Notification>>>(Resource.Loading())
    val notificationsState: StateFlow<Resource<List<Notification>>> = _notificationsState

    fun getNotifications(userId: String) {
        viewModelScope.launch {
            repository.getNotifications(userId).collect {
                _notificationsState.value = it
            }
        }
    }

    fun markAsRead(userId: String, notificationId: String) {
        viewModelScope.launch {
            repository.markAsRead(userId, notificationId)
        }
    }
}
