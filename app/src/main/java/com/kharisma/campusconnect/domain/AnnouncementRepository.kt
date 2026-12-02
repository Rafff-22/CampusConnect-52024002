package com.kharisma.campusconnect.domain

import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.flow.Flow

interface AnnouncementRepository {
    fun observeAnnouncements(): Flow<List<Pengumuman>>
    suspend fun refresh(): Result<Unit>
}
