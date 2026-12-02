package com.kharisma.campusconnect.domain

import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.flow.Flow

class ObserveAnnouncementsUseCase(private val repository: AnnouncementRepository) {
    operator fun invoke(): Flow<List<Pengumuman>> = repository.observeAnnouncements()
}
