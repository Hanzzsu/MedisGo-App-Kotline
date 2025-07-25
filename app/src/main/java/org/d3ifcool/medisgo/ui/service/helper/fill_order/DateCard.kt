package org.d3ifcool.medisgo.ui.service.helper.fill_order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import java.util.Calendar
import java.util.Locale

@Composable
fun DateCard(
    date: Calendar,
    isSelected: Boolean,
    isDisabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> Brush.linearGradient(listOf(AppToscaColor, AppMediumLightBlueColor))
        isDisabled -> Brush.linearGradient(
            listOf(
                Color.Gray.copy(alpha = 0.3f),
                Color.Gray.copy(alpha = 0.2f)
            )
        )

        else -> Brush.linearGradient(listOf(Color.White, Color.White))
    }

    val textColor = if (isSelected) Color.White else if (isDisabled) Color.Gray else Color.Black

    Card(
        modifier = Modifier
            .size(70.dp)
            .clickable(enabled = !isDisabled) { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = date.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.ENGLISH)
                        ?: "?",
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    color = textColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = date.get(Calendar.DAY_OF_MONTH).toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}
