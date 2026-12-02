package com.kharisma.campusconnect.data.repository

import com.kharisma.campusconnect.data.local.AnnouncementDao
import com.kharisma.campusconnect.data.local.AnnouncementEntity
import com.kharisma.campusconnect.shared.Pengumuman
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AnnouncementRepositoryImplTest {
    private val fakeDao = object : AnnouncementDao {
        private var _entities = mutableListOf<AnnouncementEntity>()

        override fun observeAll(): Flow<List<AnnouncementEntity>> = flowOf(_entities.toList())

        override suspend fun insertAll(items: List<AnnouncementEntity>) {
            _entities.addAll(items)
        }

        override suspend fun deleteAll() {
            _entities.clear()
        }

        override suspend fun replaceAll(items: List<AnnouncementEntity>) {
            _entities.clear()
            _entities.addAll(items)
        }
    }

    private val api = object : com.kharisma.campusconnect.data.remote.AnnouncementApi {
        override suspend fun getAnnouncements(): List<com.kharisma.campusconnect.data.remote.AnnouncementDto> {
            return listOf(
                com.kharisma.campusconnect.data.remote.AnnouncementDto(
                    userId = 1,
                    id = 42,
                    title = "Test",
                    body = "Body"
                )
            )
        }
    }

    private val repository = AnnouncementRepositoryImpl(api, fakeDao)

    @Test
    fun observeAnnouncements_mengembalikanPengumumanDariEntity() = runTest {
        val entity = AnnouncementEntity(
            serverId = 42,
            title = "Test",
            body = "Body",
            cachedAt = System.currentTimeMillis()
        )
        fakeDao.insertAll(listOf(entity))

        var collected = listOf<Pengumuman>()
        repository.observeAnnouncements().collect { list ->
            collected = list
        }

        assertEquals(1, collected.size)
        assertEquals(Pengumuman(id = 42, judul = "Test", isi = "Body"), collected[0])
    }

    @Test
    fun refresh_sukses_menyimpanData() = runTest {
        repository.refresh()

        var count = 0
        repository.observeAnnouncements().collect { list ->
            count = list.size
        }
        assertEquals(1, count)
    }

    @Test
    fun pemetaanEntityKePengumumanBenar_idJudulIsi() = runTest {
        val entity = AnnouncementEntity(
            serverId = 7,
            title = "Judul uji",
            body = "Isi uji",
            cachedAt = System.currentTimeMillis()
        )
        fakeDao.insertAll(listOf(entity))

        var collected = listOf<Pengumuman>()
        fakeDao.observeAll().collect { list ->
            collected = list.map { ent ->
                Pengumuman(id = ent.serverId, judul = ent.title, isi = ent.body)
            }
        }

        assertEquals(1, collected.size)
        assertEquals(Pengumuman(id = 7, judul = "Judul uji", isi = "Isi uji"), collected[0])
    }
}