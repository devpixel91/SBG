package com.vik.sbg.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.domain.model.Chapter
import com.vik.sbg.ui.theme.*

@Composable
fun EnhancedChapterCard(
    chapter: Chapter,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryOrange.copy(alpha = 0.3f)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = CreamBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Chapter Image
            ChapterImageWithNumber(
                chapterNumber = chapter.chapter,
                modifier = Modifier.size(70.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Chapter Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "अध्याय ${chapter.chapter}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = chapter.title,
                    fontSize = 14.sp,
                    color = WarmBrown,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Shlok count badge
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    PrimaryOrange.copy(alpha = 0.2f),
                                    SecondaryOrange.copy(alpha = 0.2f)
                                )
                            )
                        ),
                    color = Color.Transparent
                ) {
                    Text(
                        text = "${chapter.totalShlok} श्लोक",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryOrange,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Arrow icon
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go to chapter",
                tint = PrimaryOrange,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CompactChapterCard(
    chapter: Chapter,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = CreamBackground
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChapterImageComponent(
                chapterNumber = chapter.chapter,
                modifier = Modifier.size(50.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "अध्याय ${chapter.chapter}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBrown
                )
                
                Text(
                    text = chapter.title,
                    fontSize = 12.sp,
                    color = WarmBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Text(
                text = "${chapter.totalShlok}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = PrimaryOrange
            )
        }
    }
} 