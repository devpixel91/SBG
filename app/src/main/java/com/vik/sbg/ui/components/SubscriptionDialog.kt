package com.vik.sbg.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vik.sbg.ui.theme.PrimaryOrange
import com.vik.sbg.util.PaymentManager

@Composable
fun SubscriptionDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onSubscribe: () -> Unit,
    paymentStatus: PaymentManager.PaymentStatus,
    isPremiumUser: Boolean
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            SubscriptionDialogContent(
                onDismiss = onDismiss,
                onSubscribe = onSubscribe,
                paymentStatus = paymentStatus,
                isPremiumUser = isPremiumUser
            )
        }
    }
}

@Composable
private fun SubscriptionDialogContent(
    onDismiss: () -> Unit,
    onSubscribe: () -> Unit,
    paymentStatus: PaymentManager.PaymentStatus,
    isPremiumUser: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with Premium Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = PrimaryOrange.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(40.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Premium",
                    tint = PrimaryOrange,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Title
            Text(
                text = if (isPremiumUser) "🎉 Premium Activated!" else "Upgrade to Premium",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Description
            Text(
                text = if (isPremiumUser) {
                    "You now have an ad-free experience! Enjoy uninterrupted reading of the Bhagavad Gita."
                } else {
                    "Get rid of all ads and enjoy an uninterrupted spiritual journey with the Bhagavad Gita."
                },
                fontSize = 16.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Features List
            if (!isPremiumUser) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeatureItem(
                        icon = Icons.Default.Block,
                        text = "No more advertisements"
                    )
                    FeatureItem(
                        icon = Icons.Default.Star,
                        text = "Premium content access"
                    )
                    FeatureItem(
                        icon = Icons.Default.Download,
                        text = "Offline reading capability"
                    )
                    FeatureItem(
                        icon = Icons.Default.Settings,
                        text = "Advanced customization options"
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Price Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryOrange.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "₹29",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryOrange
                            )
                            Text(
                                text = "per month",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Cancel anytime",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "7-day free trial",
                                fontSize = 12.sp,
                                color = PrimaryOrange,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Subscribe Button
                Button(
                    onClick = onSubscribe,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryOrange
                    ),
                    shape = RoundedCornerShape(16.dp),
                    enabled = paymentStatus !is PaymentManager.PaymentStatus.Loading
                ) {
                    if (paymentStatus is PaymentManager.PaymentStatus.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payment,
                                contentDescription = "Payment",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Subscribe Now",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Cancel Button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Maybe Later",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            } else {
                // Premium User Content
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryOrange
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Continue",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            
            // Payment Status Messages
            when (paymentStatus) {
                is PaymentManager.PaymentStatus.Success -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "✅ Payment successful! Welcome to Premium!",
                        fontSize = 14.sp,
                        color = Color.Green,
                        textAlign = TextAlign.Center
                    )
                }
                is PaymentManager.PaymentStatus.Error -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "❌ ${paymentStatus.message}",
                        fontSize = 14.sp,
                        color = Color.Red,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.DarkGray
        )
    }
} 