package com.vik.sbg.data.local

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.vik.sbg.data.PracticalExamplesDatabase
import com.vik.sbg.data.model.ChaptersListWrapper
import com.vik.sbg.data.model.ShlokListWrapper
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.domain.model.Shlok
import com.vik.sbg.util.loadJsonFromAssets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class LocalDataSource(private val context: Context) {

    suspend fun getChapters(): Flow<List<Chapter>> = flow {
        val type = object : TypeToken<ChaptersListWrapper>() {}.type
        val chapters: ChaptersListWrapper = loadJsonFromAssets(
            context = context,
            fileName = "chapters.json",
            type = type
        )
        emit(chapters.chapters)
    }

    suspend fun getShloksByChapter(chapter: Int): Flow<List<Shlok>> = flow {
        val type = object : TypeToken<ShlokListWrapper>() {}.type
        val wrapper: ShlokListWrapper = loadJsonFromAssets(context, "chapter_$chapter.json", type)
        
        // Enhance shloks with practical meaning
        val enhancedShloks = wrapper.shlokas.map { shlok ->
            shlok.copy(
                practicalMeaning = PracticalExamplesDatabase.getPracticalMeaningForShlok(chapter, shlok.number),
                examples = PracticalExamplesDatabase.getExamplesForShlok(chapter, shlok.number),
                lifeLessons = PracticalExamplesDatabase.getLifeLessonsForShlok(chapter, shlok.number)
            )
        }
        
        emit(enhancedShloks)
    }

    suspend fun getShlokDetail(chapter: Int, number: Int): Shlok? {
        return getShloksByChapter(chapter).first().find { it.number == number }
    }
}
