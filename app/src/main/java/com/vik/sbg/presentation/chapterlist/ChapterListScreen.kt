package com.vik.sbg.presentation.chapterlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChapterListScreen(
    viewModel: ChapterListViewModel,
    onChapterClick: (Int) -> Unit
) {
    val chapters by viewModel.chapters.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchChapters()
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(chapters) { chapter ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onChapterClick(chapter.chapter) }
            ) {
                Text(
                    text = "अध्याय ${chapter.chapter}: ${chapter.title}",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 18.sp
                )
            }
        }
    }
}
