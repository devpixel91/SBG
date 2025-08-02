package com.vik.sbg.di


import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.data.repository.ChapterRepositoryImpl
import com.vik.sbg.data.repository.ShlokRepositoryImpl
import com.vik.sbg.data.repository.FavoritesRepositoryImpl
import com.vik.sbg.domain.repository.ChapterRepository
import com.vik.sbg.domain.repository.ShlokRepository
import com.vik.sbg.domain.repository.FavoritesRepository
import com.vik.sbg.domain.usecase.GetChaptersUseCase
import com.vik.sbg.domain.usecase.GetShlokDetailUseCase
import com.vik.sbg.domain.usecase.GetShloksUseCase
import com.vik.sbg.domain.usecase.GetFavoritesUseCase
import com.vik.sbg.domain.usecase.AddToFavoritesUseCase
import com.vik.sbg.domain.usecase.RemoveFromFavoritesUseCase
import com.vik.sbg.domain.usecase.IsFavoriteUseCase
import com.vik.sbg.domain.usecase.GetDailyShlokUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.content.Context
import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.data.local.AppDatabase
import com.vik.sbg.data.local.FavoriteShlokDao
import com.vik.sbg.data.local.DailyShlokDao
import com.vik.sbg.util.DailyShlokService
import com.vik.sbg.util.NotificationService
import com.vik.sbg.util.AudioFileManager
import com.vik.sbg.util.TTSAudioManager
import androidx.media3.exoplayer.ExoPlayer

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLocalStorage(@ApplicationContext context: Context): LocalDataSource {
        return LocalDataSource(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseDataSource(): FirebaseDataSource = FirebaseDataSource()

    @Provides
    @Singleton
    fun provideChapterRepository(firebaseDataSource: LocalDataSource): ChapterRepository =
        ChapterRepositoryImpl(firebaseDataSource)

    @Provides
    @Singleton
    fun provideShlokRepository(firebaseDataSource: LocalDataSource): ShlokRepository =
        ShlokRepositoryImpl(firebaseDataSource)
        
    @Provides
    @Singleton
    fun provideFavoritesRepository(favoriteShlokDao: FavoriteShlokDao): FavoritesRepository =
        FavoritesRepositoryImpl(favoriteShlokDao)

    @Provides
    @Singleton
    fun provideGetChaptersUseCase(repository: ChapterRepository): GetChaptersUseCase =
        GetChaptersUseCase(repository)

    @Provides
    @Singleton
    fun provideGetShloksUseCase(repository: ShlokRepository): GetShloksUseCase =
        GetShloksUseCase(repository)

    @Provides
    @Singleton
    fun provideGetShlokDetailUseCase(repository: ShlokRepository): GetShlokDetailUseCase =
        GetShlokDetailUseCase(repository)
        
    @Provides
    @Singleton
    fun provideGetFavoritesUseCase(repository: FavoritesRepository): GetFavoritesUseCase =
        GetFavoritesUseCase(repository)
        
    @Provides
    @Singleton
    fun provideAddToFavoritesUseCase(repository: FavoritesRepository): AddToFavoritesUseCase =
        AddToFavoritesUseCase(repository)
        
    @Provides
    @Singleton
    fun provideRemoveFromFavoritesUseCase(repository: FavoritesRepository): RemoveFromFavoritesUseCase =
        RemoveFromFavoritesUseCase(repository)
        
    @Provides
    @Singleton
    fun provideIsFavoriteUseCase(repository: FavoritesRepository): IsFavoriteUseCase =
        IsFavoriteUseCase(repository)
        
    @Provides
    @Singleton
    fun provideGetDailyShlokUseCase(dailyShlokService: DailyShlokService): GetDailyShlokUseCase =
        GetDailyShlokUseCase(dailyShlokService)
        
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }
    
    @Provides
    @Singleton
    fun provideFavoriteShlokDao(database: AppDatabase): FavoriteShlokDao {
        return database.favoriteShlokDao()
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
}
