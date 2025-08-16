package com.vik.sbg.di

import android.content.Context
import com.vik.sbg.data.local.AppDatabase
import com.vik.sbg.data.local.FavoriteShlokDao
import com.vik.sbg.data.local.DailyShlokDao
import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.data.remote.ProfileFirebaseService
import com.vik.sbg.data.repository.ChapterRepositoryImpl
import com.vik.sbg.data.repository.FavoritesRepositoryImpl
import com.vik.sbg.data.repository.ShlokRepositoryImpl
import com.vik.sbg.domain.repository.ChapterRepository
import com.vik.sbg.domain.repository.FavoritesRepository
import com.vik.sbg.domain.repository.ShlokRepository
import com.vik.sbg.domain.usecase.*
import com.vik.sbg.util.DailyShlokService
import com.vik.sbg.util.NotificationService
import com.vik.sbg.util.AudioFileManager
import com.vik.sbg.util.TTSAudioManager
import com.vik.sbg.util.GeetaDataCache

import com.vik.sbg.util.AuthManager
import com.vik.sbg.util.ReadingProgressService
import androidx.media3.exoplayer.ExoPlayer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideLocalDataSource(
        @ApplicationContext context: Context
    ): LocalDataSource {
        return LocalDataSource(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseDataSource(
        @ApplicationContext context: Context
    ): FirebaseDataSource {
        return FirebaseDataSource(context)
    }

    @Provides
    @Singleton
    fun provideChapterRepository(
        localDataSource: LocalDataSource,
        firebaseDataSource: FirebaseDataSource
    ): ChapterRepository {
        return ChapterRepositoryImpl(localDataSource, firebaseDataSource)
    }

    @Provides
    @Singleton
    fun provideShlokRepository(
        localDataSource: LocalDataSource,
        firebaseDataSource: FirebaseDataSource
    ): ShlokRepository {
        return ShlokRepositoryImpl(localDataSource, firebaseDataSource)
    }

    @Provides
    @Singleton
    fun provideFavoriteShlokDao(database: AppDatabase): FavoriteShlokDao {
        return database.favoriteShlokDao()
    }

    @Provides
    @Singleton
    fun provideFavoritesRepository(
        favoriteShlokDao: FavoriteShlokDao
    ): FavoritesRepository {
        return FavoritesRepositoryImpl(favoriteShlokDao)
    }

    @Provides
    @Singleton
    fun provideDailyShlokDao(database: AppDatabase): DailyShlokDao {
        return database.dailyShlokDao()
    }

    @Provides
    @Singleton
    fun provideDailyShlokService(
        @ApplicationContext context: Context,
        localDataSource: LocalDataSource,
        dailyShlokDao: DailyShlokDao
    ): DailyShlokService {
        return DailyShlokService(context, localDataSource, dailyShlokDao)
    }

    @Provides
    @Singleton
    fun provideGetChaptersUseCase(
        repository: ChapterRepository
    ): GetChaptersUseCase {
        return GetChaptersUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetShloksUseCase(
        repository: ShlokRepository
    ): GetShloksUseCase {
        return GetShloksUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetShlokDetailUseCase(
        repository: ShlokRepository
    ): GetShlokDetailUseCase {
        return GetShlokDetailUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetDailyShlokUseCase(
        dailyShlokService: DailyShlokService
    ): GetDailyShlokUseCase {
        return GetDailyShlokUseCase(dailyShlokService)
    }

    @Provides
    @Singleton
    fun provideAddToFavoritesUseCase(
        repository: FavoritesRepository
    ): AddToFavoritesUseCase {
        return AddToFavoritesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideRemoveFromFavoritesUseCase(
        repository: FavoritesRepository
    ): RemoveFromFavoritesUseCase {
        return RemoveFromFavoritesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFavoritesUseCase(
        repository: FavoritesRepository
    ): GetFavoritesUseCase {
        return GetFavoritesUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideIsFavoriteUseCase(
        repository: FavoritesRepository
    ): IsFavoriteUseCase {
        return IsFavoriteUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideNotificationService(@ApplicationContext context: Context): NotificationService {
        return NotificationService(context)
    }

    @Provides
    @Singleton
    fun provideAudioFileManager(@ApplicationContext context: Context): AudioFileManager {
        return AudioFileManager(context)
    }

    @Provides
    @Singleton
    fun provideTTSAudioManager(@ApplicationContext context: Context): TTSAudioManager {
        return TTSAudioManager(context)
    }

    @Provides
    @Singleton
    fun provideExoPlayer(@ApplicationContext context: Context): ExoPlayer {
        return ExoPlayer.Builder(context).build()
    }



    @Provides
    @Singleton
    fun provideAuthManager(
        @ApplicationContext context: Context
    ): AuthManager {
        return AuthManager(context)
    }
    
    @Provides
    @Singleton
    fun provideProfileFirebaseService(
        authManager: AuthManager
    ): ProfileFirebaseService {
        return ProfileFirebaseService(authManager)
    }
    
    @Provides
    @Singleton
    fun provideReadingProgressService(
        @ApplicationContext context: Context
    ): ReadingProgressService {
        return ReadingProgressService(context)
    }
    
    @Provides
    @Singleton
    fun provideGeetaDataCache(
        @ApplicationContext context: Context
    ): GeetaDataCache {
        return GeetaDataCache(context)
    }
}
