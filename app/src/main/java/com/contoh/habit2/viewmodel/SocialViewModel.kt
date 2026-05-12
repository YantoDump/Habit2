package com.contoh.habit2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contoh.habit2.data.model.FeedEntry
import com.contoh.habit2.data.model.User
import com.contoh.habit2.data.repository.SocialRepository
import com.contoh.habit2.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SocialViewModel(private val repository: SocialRepository = SocialRepository()) : ViewModel() {

    private val _feedState = MutableStateFlow<Resource<List<FeedEntry>>>(Resource.Loading())
    val feedState: StateFlow<Resource<List<FeedEntry>>> = _feedState

    private val _searchState = MutableStateFlow<Resource<List<User>>?>(null)
    val searchState: StateFlow<Resource<List<User>>?> = _searchState

    fun getFeed(userId: String) {
        viewModelScope.launch {
            repository.getSocialFeed(userId).collect {
                _feedState.value = it
            }
        }
    }

    fun searchUsers(query: String) {
        viewModelScope.launch {
            _searchState.value = Resource.Loading()
            _searchState.value = repository.searchUsers(query)
        }
    }

    fun followUser(currentUserId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.followUser(currentUserId, targetUserId)
        }
    }

    fun unfollowUser(currentUserId: String, targetUserId: String) {
        viewModelScope.launch {
            repository.unfollowUser(currentUserId, targetUserId)
        }
    }
}
