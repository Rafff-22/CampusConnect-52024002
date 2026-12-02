package com.kharisma.campusconnect.di

import com.kharisma.campusconnect.domain.AnnouncementRepository
import com.kharisma.campusconnect.domain.ObserveAnnouncementsUseCase
import com.kharisma.campusconnect.domain.RefreshAnnouncementsUseCase
import com.kharisma.campusconnect.domain.GetCountriesUseCase
import com.kharisma.campusconnect.domain.GetCoursesUseCase
import com.kharisma.campusconnect.domain.InfoMitraRepository
import com.kharisma.campusconnect.shared.CourseRepository
import com.kharisma.campusconnect.shared.CourseRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun provideCourseRepository(): CourseRepository = CourseRepositoryImpl()

    @Provides
    fun provideGetCoursesUseCase(repo: CourseRepository): GetCoursesUseCase =
        GetCoursesUseCase(repo)

    @Provides
    fun provideObserveAnnouncementsUseCase(repo: AnnouncementRepository): ObserveAnnouncementsUseCase =
        ObserveAnnouncementsUseCase(repo)

    @Provides
    fun provideRefreshAnnouncementsUseCase(repo: AnnouncementRepository): RefreshAnnouncementsUseCase =
        RefreshAnnouncementsUseCase(repo)

    @Provides
    fun provideGetCountriesUseCase(repo: InfoMitraRepository): GetCountriesUseCase =
        GetCountriesUseCase(repo)
}
