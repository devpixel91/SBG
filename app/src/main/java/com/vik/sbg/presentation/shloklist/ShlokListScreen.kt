package com.vik.sbg.presentation.shloklist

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
fun ShlokListScreen(
    chapter: Int,
    viewModel: ShlokListViewModel,
    onShlokClick: (Int) -> Unit
) {
    val shloks by viewModel.shloks.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchShloks(chapter)
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(shloks) { shlok ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onShlokClick(shlok.number) }
            ) {
                Text(
                    text = "श्लोक ${shlok.number}: ${shlok.text.take(30)}...",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 16.sp
                )
            }
        }
    }
}
