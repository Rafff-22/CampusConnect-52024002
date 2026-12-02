package com.kharisma.campusconnect.domain

class RefreshAnnouncementsUseCase(private val repository: AnnouncementRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}
