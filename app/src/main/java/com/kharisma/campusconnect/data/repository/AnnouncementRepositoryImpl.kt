package com.kharisma.campusconnect.data.repository

import com.kharisma.campusconnect.data.local.AnnouncementDao
import com.kharisma.campusconnect.data.local.AnnouncementEntity
import com.kharisma.campusconnect.data.remote.AnnouncementApi
import com.kharisma.campusconnect.domain.AnnouncementRepository
import com.kharisma.campusconnect.domain.Result
import com.kharisma.campusconnect.shared.Pengumuman
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException

class AnnouncementRepositoryImpl(
    private val api: AnnouncementApi,
    private val dao: AnnouncementDao
) : AnnouncementRepository {
    override fun observeAnnouncements(): Flow<List<Pengumuman>> =
        dao.observeAll().map { entities ->
            entities.map { entity ->
                Pengumuman(id = entity.serverId, judul = entity.title, isi = entity.body)
            }
        }

    override suspend fun refresh(): Result<Unit> = try {
        val entities = api.getAnnouncements().map { dto ->
            AnnouncementEntity(
                serverId = dto.id,
                title = dto.title,
                body = dto.body,
                cachedAt = System.currentTimeMillis()
            )
        }
        dao.replaceAll(entities)
        Result.Success(Unit)
    } catch (e: IOException) {
        Result.Error("Tidak dapat terhubung ke server. Periksa koneksi internet.")
    } catch (e: HttpException) {
        Result.Error("Server mengembalikan error HTTP ${e.code()}.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error("Gagal memuat pengumuman: ${e.message ?: "Kesalahan tidak diketahui"}")
    }
}
