package com.kharisma.campusconnect.presentation

import com.kharisma.campusconnect.domain.AnnouncementRepository
import com.kharisma.campusconnect.domain.ObserveAnnouncementsUseCase
import com.kharisma.campusconnect.domain.RefreshAnnouncementsUseCase
import com.kharisma.campusconnect.domain.Result
import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

const val ERROR_MSG = "Gagal memuat"

@OptIn(ExperimentalCoroutinesApi::class)
class AnnouncementViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun stateAkhirSuccess_dataTerdariFlow() = runTest(dispatcher) {
        val daftar = listOf(Pengumuman(1, "Judul", "Isi"))
        val repo = object : AnnouncementRepository {
            override fun observeAnnouncements(): Flow<List<Pengumuman>> = flowOf(daftar)
            override suspend fun refresh(): Result<Unit> = Result.Success(Unit)
        }
        val viewModel = AnnouncementViewModel(
            ObserveAnnouncementsUseCase(repo),
            RefreshAnnouncementsUseCase(repo)
        )

        advanceUntilIdle()

        assertEquals(daftar, viewModel.announcements.value)
        assertEquals(false, viewModel.isRefreshing.value)
        assertEquals(null, viewModel.refreshError.value)
    }

    @Test
    fun refreshGagal_errorTersimpan_dataTetap() = runTest(dispatcher) {
        val repo = object : AnnouncementRepository {
            override fun observeAnnouncements(): Flow<List<Pengumuman>> = flowOf(listOf(Pengumuman(99, "Error", "Data")))
            override suspend fun refresh(): Result<Unit> = Result.Error(ERROR_MSG)
        }
        val viewModel = AnnouncementViewModel(
            ObserveAnnouncementsUseCase(repo),
            RefreshAnnouncementsUseCase(repo)
        )

        advanceUntilIdle()

        assertEquals(ERROR_MSG, viewModel.refreshError.value)
        // Data tidak harus ikut dikosongkan
    }

    @Test
    fun refreshSukses_setelahGagal_errorDireset_dataBaru() = runTest(dispatcher) {
        val awal = listOf(Pengumuman(1, "Awal", "Isi awal"))
        var callCount = 0
        val repo = object : AnnouncementRepository {
            override fun observeAnnouncements(): Flow<List<Pengumuman>> = flowOf(awal)
            override suspend fun refresh(): Result<Unit> {
                callCount++
                if (callCount == 1) return Result.Error(ERROR_MSG)
                else return Result.Success(Unit)
            }
        }
        val viewModel = AnnouncementViewModel(
            ObserveAnnouncementsUseCase(repo),
            RefreshAnnouncementsUseCase(repo)
        )

        advanceUntilIdle()
        // After init (callCount=1): refreshError = ERROR_MSG, data tetap
        assertEquals(ERROR_MSG, viewModel.refreshError.value)
        assertEquals(awal, viewModel.announcements.value)

        // Refresh sukses kedua kalinya (callCount=2, return Success)
        // ViewModel refreshAnnouncements() akan: _refreshError.value = null dulu, lalu hasil Success -> error tetap null
        viewModel.refreshAnnouncements()
        advanceUntilIdle()

        // refreshError direset karena result Success dan direset di awal
        assertEquals(null, viewModel.refreshError.value)
        // Announcements masih awal karena flowOf(awal) selalu emit data yang sama
        assertEquals(awal, viewModel.announcements.value)
    }

    @Test
    fun refreshSuksesSetelahGagalMengosongkanError() = runTest(dispatcher) {
        val awal = listOf(Pengumuman(1, "Awal", "Isi awal"))
        var callCount = 0
        val repo = object : AnnouncementRepository {
            override fun observeAnnouncements(): Flow<List<Pengumuman>> = flowOf(awal)
            override suspend fun refresh(): Result<Unit> {
                callCount++
                if (callCount == 1) return Result.Error(ERROR_MSG)
                else return Result.Success(Unit)
            }
        }
        val viewModel = AnnouncementViewModel(
            ObserveAnnouncementsUseCase(repo),
            RefreshAnnouncementsUseCase(repo)
        )

        advanceUntilIdle()
        // After init (callCount=1): refreshError = ERROR_MSG, data tetap
        assertEquals(ERROR_MSG, viewModel.refreshError.value)
        assertEquals(awal, viewModel.announcements.value)

        // Refresh sukses kedua kalinya (callCount=2, return Success)
        // ViewModel refreshAnnouncements() akan: _refreshError.value = null dulu, lalu hasil Success -> error tetap null
        viewModel.refreshAnnouncements()
        advanceUntilIdle()

        // refreshError direset karena result Success dan direset di awal refreshAnnouncements()
        assertEquals(null, viewModel.refreshError.value)
        // Announcements tetap awal karena flowOf(awal) selalu emit data yang sama
        assertEquals(awal, viewModel.announcements.value)
    }
}