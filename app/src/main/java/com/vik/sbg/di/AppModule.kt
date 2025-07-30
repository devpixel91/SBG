package com.vik.sbg.di


import com.vik.sbg.data.remote.FirebaseDataSource
import com.vik.sbg.data.repository.ChapterRepositoryImpl
import com.vik.sbg.data.repository.ShlokRepositoryImpl
import com.vik.sbg.domain.repository.ChapterRepository
import com.vik.sbg.domain.repository.ShlokRepository
import com.vik.sbg.domain.usecase.GetChaptersUseCase
import com.vik.sbg.domain.usecase.GetShlokDetailUseCase
import com.vik.sbg.domain.usecase.GetShloksUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.content.Context
import com.vik.sbg.data.local.LocalDataSource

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
}
