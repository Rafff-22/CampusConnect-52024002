package com.kharisma.campusconnect.domain

import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveAnnouncementsUseCaseTest {
    private val expected = listOf(
        Pengumuman(1, "Pengumuman pertama", "Isi pertama"),
        Pengumuman(2, "Pengumuman kedua", "Isi kedua")
    )
    private val fakeRepo = object : AnnouncementRepository {
        override fun observeAnnouncements(): Flow<List<Pengumuman>> = flowOf(expected)
        override suspend fun refresh(): Result<Unit> = Result.Success(Unit)
    }
    private val useCase = ObserveAnnouncementsUseCase(fakeRepo)

    @Test
    fun invoke_mengembalikanHasilDariRepository() = runTest {
        val resultFlow = useCase()
        var collected: List<Pengumuman> = listOf()
        resultFlow.collect { collected = it }
        assertEquals(expected, collected)
    }
}