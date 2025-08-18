package org.d3ifcool.medisgo.ui.service.helper.fill_order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton

@Composable
fun TimeCard(
    time: String,
    isSelected: Boolean,
    isBooked: Boolean,
    isDisabledForUser: Boolean,
    onClick: () -> Unit
) {
    // FIXED: Enhanced state handling for better visual feedback
    val isDisabled = isBooked || isDisabledForUser

    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isDisabled -> Brush.linearGradient(
            listOf(
                Color.Gray.copy(alpha = 0.4f),
                Color.Gray.copy(alpha = 0.3f)
            )
        )
        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = when {
        isSelected -> Color.White
        isDisabled -> Color.Gray.copy(alpha = 0.7f)
        else -> BackButton
    }

    // FIXED: More specific display text based on the reason for being disabled
    val displayText = when {
        isBooked -> "$time (Terisi)"
        isDisabledForUser -> "$time (Tidak tersedia)"
        else -> time
    }

    // FIXED: Better visual indication for disabled states
    val borderStroke = when {
        isSelected -> null
        isDisabled -> BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f))
        else -> BorderStroke(1.dp, AppToscaColor.copy(alpha = 0.3f))
    }

    val elevation = when {
        isSelected -> 6.dp
        isDisabled -> 1.dp
        else -> 2.dp
    }

    Card(
        modifier = Modifier
            .clickable(enabled = !isDisabled) {
                if (!isDisabled) {
                    onClick()
                }
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        border = borderStroke
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayText,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}