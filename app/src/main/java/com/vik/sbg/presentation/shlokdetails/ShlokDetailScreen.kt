package com.vik.sbg.presentation.shlokdetails

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ShlokDetailScreen(
    chapter: Int,
    shlokNumber: Int,
    viewModel: ShlokDetailViewModel
) {
    val shlok by viewModel.shlok.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchShlokDetail(chapter, shlokNumber)
    }

    shlok?.let {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("श्लोक ${it.number}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(it.text, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("अर्थ:", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(it.meaning, fontSize = 16.sp)
        }
    } ?: Text("Loading...")
}
