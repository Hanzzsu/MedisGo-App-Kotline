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
    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isBooked || isDisabledForUser -> Brush.linearGradient(
            listOf(
                Color.Gray.copy(alpha = 0.3f),
                Color.Gray.copy(alpha = 0.2f)
            )
        )

        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = when {
        isSelected -> Color.White
        isBooked || isDisabledForUser -> Color.Gray
        else -> BackButton
    }

    val displayText = when {
        isBooked -> "$time (Terisi)"
        isDisabledForUser -> "$time (Tidak tersedia)"
        else -> time
    }

    Card(
        modifier = Modifier
            .clickable(enabled = !isBooked && !isDisabledForUser) { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        border = if (!isSelected && !isBooked && !isDisabledForUser) BorderStroke(
            1.dp,
            AppToscaColor.copy(alpha = 0.3f)
        ) else null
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
                fontWeight = FontWeight.Medium,
                color = textColor
            )
        }
    }
}
