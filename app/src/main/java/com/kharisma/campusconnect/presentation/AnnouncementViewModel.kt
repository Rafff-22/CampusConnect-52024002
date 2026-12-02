package com.kharisma.campusconnect.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kharisma.campusconnect.domain.ObserveAnnouncementsUseCase
import com.kharisma.campusconnect.domain.RefreshAnnouncementsUseCase
import com.kharisma.campusconnect.domain.Result
import com.kharisma.campusconnect.shared.Pengumuman
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class AnnouncementViewModel @Inject constructor(
    observeAnnouncementsUseCase: ObserveAnnouncementsUseCase,
    private val refreshAnnouncementsUseCase: RefreshAnnouncementsUseCase
) : ViewModel() {
    private val _announcements = MutableStateFlow<List<Pengumuman>>(emptyList())
    val announcements: StateFlow<List<Pengumuman>> = _announcements

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _refreshError = MutableStateFlow<String?>(null)
    val refreshError: StateFlow<String?> = _refreshError

    init {
        observeAnnouncementsUseCase()
            .onEach { _announcements.value = it }
            .launchIn(viewModelScope)
        refreshAnnouncements()
    }

    fun refreshAnnouncements() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _refreshError.value = null
            when (val hasil = refreshAnnouncementsUseCase()) {
                is Result.Success -> Unit
                is Result.Error -> _refreshError.value = hasil.message
            }
            _isRefreshing.value = false
        }
    }
}
