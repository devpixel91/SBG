package com.vik.sbg.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vik.sbg.domain.model.ExampleCategory
import com.vik.sbg.domain.model.ShlokExample
import com.vik.sbg.ui.theme.PrimaryOrange

@Composable
fun PracticalMeaningCard(
    practicalMeaning: String,
    examples: List<ShlokExample>,
    lifeLessons: List<String>
) {
    // Only show the card if there's meaningful content
    if (practicalMeaning.isBlank() && examples.isEmpty() && lifeLessons.isEmpty()) {
        return
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Practical Meaning Section
            if (practicalMeaning.isNotBlank()) {
                Text(
                    text = "व्यावहारिक अर्थ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = practicalMeaning,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(20.dp))
            }
            
            // Life Lessons Section
            if (lifeLessons.isNotEmpty()) {
                Text(
                    text = "जीवन के सबक",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Spacer(modifier = Modifier.height(8.dp))
                lifeLessons.forEach { lesson ->
                    if (lesson.isNotBlank()) {
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = "Lesson",
                                tint = PrimaryOrange,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lesson,
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
            }
            
            // Examples Section
            if (examples.isNotEmpty()) {
                Text(
                    text = "व्यावहारिक उदाहरण",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOrange
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    examples.forEach { example ->
                        if (example.title.isNotBlank() || example.description.isNotBlank()) {
                            ExampleCard(example = example)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExampleCard(example: ShlokExample) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF5F5F5)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = getCategoryIcon(example.category),
                    contentDescription = "Category",
                    tint = getCategoryColor(example.category),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = example.title.ifEmpty { "उदाहरण" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = example.description.ifEmpty { "व्यावहारिक उदाहरण" },
                fontSize = 13.sp,
                color = Color.Gray,
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Category Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = getCategoryColor(example.category).copy(alpha = 0.2f)
            ) {
                Text(
                    text = getCategoryText(example.category),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = getCategoryColor(example.category),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun getCategoryIcon(category: ExampleCategory) = when (category) {
    ExampleCategory.PERSONAL_LIFE -> Icons.Default.Person
    ExampleCategory.PROFESSIONAL_LIFE -> Icons.Default.Work
    ExampleCategory.RELATIONSHIPS -> Icons.Default.People
    ExampleCategory.SPIRITUAL_GROWTH -> Icons.Default.SelfImprovement
    ExampleCategory.DAILY_CHALLENGES -> Icons.Default.Psychology
    ExampleCategory.LEADERSHIP -> Icons.Default.Star
    ExampleCategory.DECISION_MAKING -> Icons.Default.Assessment
    ExampleCategory.EMOTIONAL_BALANCE -> Icons.Default.Favorite
}

@Composable
private fun getCategoryColor(category: ExampleCategory) = when (category) {
    ExampleCategory.PERSONAL_LIFE -> Color(0xFF2196F3)
    ExampleCategory.PROFESSIONAL_LIFE -> Color(0xFF4CAF50)
    ExampleCategory.RELATIONSHIPS -> Color(0xFFE91E63)
    ExampleCategory.SPIRITUAL_GROWTH -> Color(0xFF9C27B0)
    ExampleCategory.DAILY_CHALLENGES -> Color(0xFFFF9800)
    ExampleCategory.LEADERSHIP -> Color(0xFFFFD700)
    ExampleCategory.DECISION_MAKING -> Color(0xFF607D8B)
    ExampleCategory.EMOTIONAL_BALANCE -> Color(0xFFFF5722)
}

@Composable
private fun getCategoryText(category: ExampleCategory) = when (category) {
    ExampleCategory.PERSONAL_LIFE -> "व्यक्तिगत जीवन"
    ExampleCategory.PROFESSIONAL_LIFE -> "पेशेवर जीवन"
    ExampleCategory.RELATIONSHIPS -> "संबंध"
    ExampleCategory.SPIRITUAL_GROWTH -> "आध्यात्मिक विकास"
    ExampleCategory.DAILY_CHALLENGES -> "दैनिक चुनौतियां"
    ExampleCategory.LEADERSHIP -> "नेतृत्व"
    ExampleCategory.DECISION_MAKING -> "निर्णय लेना"
    ExampleCategory.EMOTIONAL_BALANCE -> "भावनात्मक संतुलन"
}

@Composable
fun CategoryFilterChips(
    selectedCategories: Set<ExampleCategory>,
    onCategorySelected: (ExampleCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ExampleCategory.values()) { category ->
            FilterChip(
                selected = selectedCategories.contains(category),
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = getCategoryText(category),
                        fontSize = 12.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = getCategoryIcon(category),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = getCategoryColor(category).copy(alpha = 0.2f),
                    selectedLabelColor = getCategoryColor(category)
                )
            )
        }
    }
} 