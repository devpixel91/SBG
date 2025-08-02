package com.vik.sbg.presentation.test

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vik.sbg.R

@Composable
fun ImageWithOverlayActions(
    imageRes: Painter,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(180.dp) // Adjust size as needed
            .clip(RoundedCornerShape(12.dp))
            .background(Color.LightGray)
    ) {
        Image(
            painter = imageRes,
            contentDescription = "Krishna Arjun",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White.copy(alpha = 0.8f), shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White.copy(alpha = 0.8f), shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun KrishnaImagePreview() {
    val imagePainter = painterResource(id = R.drawable.krishna_arjuna) // Replace with actual drawable

    ImageWithOverlayActions(
        imageRes = imagePainter,
        onEditClick = { Log.d("ImagePreview", "Edit clicked") },
        onDeleteClick = { Log.d("ImagePreview", "Delete clicked") }
    )
}
