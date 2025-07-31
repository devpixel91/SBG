package com.vik.sbg.util

import android.content.Context
import com.vik.sbg.data.local.DailyShlokDao
import com.vik.sbg.data.local.DailyShlokEntity
import com.vik.sbg.data.local.LocalDataSource
import com.vik.sbg.domain.model.Shlok
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class DailyShlokService(
    private val context: Context,
    private val localDataSource: LocalDataSource,
    private val dailyShlokDao: DailyShlokDao
) {
    
    companion object {
        private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        
        // Special shloks for specific days (based on traditional significance)
        private val specialShloks = mapOf(
            // Krishna Janmashtami related shloks
            "08-15" to listOf(
                Pair(4, 7),   // Chapter 4, Shlok 7 - About avatar
                Pair(9, 11),  // Chapter 9, Shlok 11 - About Krishna
                Pair(10, 20), // Chapter 10, Shlok 20 - About Krishna's glories
            ),
            // Diwali related shloks
            "11-14" to listOf(
                Pair(2, 47),  // Chapter 2, Shlok 47 - Karmanye vadhikaraste
                Pair(4, 7),   // Chapter 4, Shlok 7 - About dharma
                Pair(18, 66), // Chapter 18, Shlok 66 - Sarva dharman parityajya
            ),
            // Gita Jayanti related shloks
            "12-25" to listOf(
                Pair(2, 47),  // Most famous shlok
                Pair(4, 7),   // About avatar
                Pair(18, 66), // About surrender
            )
        )
    }
    
    suspend fun getDailyShlok(): DailyShlokEntity {
        val today = LocalDate.now().format(dateFormatter)
        
        // Check if we already have a shlok for today
        val existingShlok = dailyShlokDao.getDailyShlokByDate(today)
        if (existingShlok != null) {
            return existingShlok
        }
        
        // Generate new daily shlok
        val dailyShlok = generateDailyShlok()
        dailyShlokDao.insertDailyShlok(dailyShlok)
        
        // Clean old entries (keep last 30 days)
        val thirtyDaysAgo = LocalDate.now().minusDays(30).format(dateFormatter)
        dailyShlokDao.deleteOldDailyShloks(thirtyDaysAgo)
        
        return dailyShlok
    }
    
    private suspend fun generateDailyShlok(): DailyShlokEntity {
        val today = LocalDate.now()
        val monthDay = today.format(DateTimeFormatter.ofPattern("MM-dd"))
        
        // Check if today has special significance
        val specialShloksForToday = specialShloks[monthDay]
        if (specialShloksForToday != null) {
            val (chapter, shlok) = specialShloksForToday.random()
            val shlokData = localDataSource.getShlokDetail(chapter, shlok)
            if (shlokData != null) {
                return createDailyShlokEntity(today, chapter, shlok, shlokData)
            }
        }
        
        // AI-based selection using multiple factors
        val selectedShlok = selectShlokByAI(today)
        return createDailyShlokEntity(today, selectedShlok.chapter, selectedShlok.shlok, selectedShlok.data)
    }
    
    private suspend fun selectShlokByAI(date: LocalDate): SelectedShlok {
        val dayOfYear = date.dayOfYear
        val dayOfWeek = date.dayOfWeek.value
        val month = date.monthValue
        
        // Use date-based seed for consistent selection
        val random = Random(dayOfYear + month * 100 + dayOfWeek * 10)
        
        // Weighted selection based on chapter significance
        val chapterWeights = mapOf(
            1 to 0.05,   // Arjuna Vishada Yoga
            2 to 0.15,   // Sankhya Yoga (very important)
            3 to 0.08,   // Karma Yoga
            4 to 0.12,   // Jnana Karma Sanyasa Yoga
            5 to 0.08,   // Karma Sanyasa Yoga
            6 to 0.10,   // Atma Samyama Yoga
            7 to 0.08,   // Jnana Vijnana Yoga
            8 to 0.08,   // Akshara Brahma Yoga
            9 to 0.10,   // Raja Vidya Raja Guhya Yoga
            10 to 0.08,  // Vibhuti Yoga
            11 to 0.05,  // Vishwarupa Darshana Yoga
            12 to 0.08,  // Bhakti Yoga
            13 to 0.08,  // Kshetra Kshetrajna Vibhaga Yoga
            14 to 0.08,  // Gunatraya Vibhaga Yoga
            15 to 0.08,  // Purushottama Yoga
            16 to 0.05,  // Daivasura Sampad Vibhaga Yoga
            17 to 0.05,  // Shraddhatraya Vibhaga Yoga
            18 to 0.12   // Moksha Sanyasa Yoga (very important)
        )
        
        // Select chapter based on weights
        val selectedChapter = selectChapterByWeight(chapterWeights, random)
        
        // Get all shloks from selected chapter
        val shloks = localDataSource.getShloksByChapter(selectedChapter).first()
        
        // Select shlok based on day and chapter
        val selectedShlokIndex = selectShlokIndex(shloks.size, dayOfYear, selectedChapter, random)
        val selectedShlok = shloks[selectedShlokIndex]
        
        return SelectedShlok(selectedChapter, selectedShlokIndex + 1, selectedShlok)
    }
    
    private fun selectChapterByWeight(weights: Map<Int, Double>, random: Random): Int {
        val totalWeight = weights.values.sum()
        var randomValue = random.nextDouble() * totalWeight
        
        for ((chapter, weight) in weights) {
            randomValue -= weight
            if (randomValue <= 0) {
                return chapter
            }
        }
        return weights.keys.first()
    }
    
    private fun selectShlokIndex(totalShloks: Int, dayOfYear: Int, chapter: Int, random: Random): Int {
        // Use day of year and chapter to create a pseudo-random but consistent selection
        val seed = dayOfYear * chapter + chapter
        val consistentRandom = Random(seed)
        
        // Prefer certain shloks based on significance
        val significantShloks = when (chapter) {
            2 -> listOf(47, 48, 50, 62, 70) // Famous shloks from Chapter 2
            4 -> listOf(7, 8, 9, 10, 11)    // Important shloks from Chapter 4
            9 -> listOf(11, 22, 27, 34)     // Important shloks from Chapter 9
            18 -> listOf(66, 67, 68, 78)    // Important shloks from Chapter 18
            else -> emptyList()
        }
        
        // 30% chance to select from significant shloks if available
        if (significantShloks.isNotEmpty() && consistentRandom.nextDouble() < 0.3) {
            val validSignificantShloks = significantShloks.filter { it <= totalShloks }
            if (validSignificantShloks.isNotEmpty()) {
                return validSignificantShloks.random(consistentRandom) - 1
            }
        }
        
        // Otherwise, select randomly
        return consistentRandom.nextInt(totalShloks)
    }
    
    private fun createDailyShlokEntity(
        date: LocalDate,
        chapterNumber: Int,
        shlokNumber: Int,
        shlok: Shlok
    ): DailyShlokEntity {
        val chapterTitles = mapOf(
            1 to "अर्जुन विषाद योग",
            2 to "सांख्य योग",
            3 to "कर्म योग",
            4 to "ज्ञान कर्म संन्यास योग",
            5 to "कर्म संन्यास योग",
            6 to "आत्म संयम योग",
            7 to "ज्ञान विज्ञान योग",
            8 to "अक्षर ब्रह्म योग",
            9 to "राज विद्या राज गुह्य योग",
            10 to "विभूति योग",
            11 to "विश्वरूप दर्शन योग",
            12 to "भक्ति योग",
            13 to "क्षेत्र क्षेत्रज्ञ विभाग योग",
            14 to "गुण त्रय विभाग योग",
            15 to "पुरुषोत्तम योग",
            16 to "दैवासुर सम्पद्विभाग योग",
            17 to "श्रद्धात्रय विभाग योग",
            18 to "मोक्ष संन्यास योग"
        )
        
        return DailyShlokEntity(
            date = date.format(dateFormatter),
            chapterNumber = chapterNumber,
            shlokNumber = shlokNumber,
            shlokText = shlok.text,
            shlokMeaning = shlok.meaning,
            chapterTitle = chapterTitles[chapterNumber] ?: "अध्याय $chapterNumber"
        )
    }
    
    private data class SelectedShlok(
        val chapter: Int,
        val shlok: Int,
        val data: Shlok
    )
} 