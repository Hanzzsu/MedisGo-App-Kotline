package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.PaymentStatus


@Composable
internal fun OrderDetailsSection(order: OrderDTO) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (order.paymentStatus != null && order.paymentStatus!! != PaymentStatus.PLACEHOLDER) {
            DetailItem(
                label = "Status Pembayaran",
                value = order.paymentStatus?.label ?: "-",
                valueColor = when (order.paymentStatus) {
                    PaymentStatus.SUCCESS -> Color(0xFF4CAF50)
                    PaymentStatus.PENDING -> Color(0xFFFF9800)
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        if (!order.paymentMethod.isNullOrEmpty()) {
            DetailItem(
                label = "Metode Pembayaran",
                value = order.paymentMethod ?: "-"
            )
        }

        DetailItem(
            label = "Keluhan",
            value = order.description ?: "-",
            maxLines = 3
        )

        DetailItem(
            label = "Alamat",
            value = order.patientLocation?.displayName ?: "-",
            maxLines = 2,
            tooltipText = order.patientLocation?.displayName ?: "-",
            showTooltip = true,
        )

        DetailItem(
            label = "No Telepon",
            value = order.client?.phoneNumber ?: "-"
        )

        DetailItem(
            label = "Waktu Janji",
            value = AppHelper.completeFormat(order.appointmentTime),
            valueColor = AppToscaColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DetailItem(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = 1,
    showTooltip: Boolean = true,
    tooltipText: String? = value,
) {
    val content = @Composable {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            AppText.Small14(
                text = label,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            AppText.Regular16(
                text = value,
                color = valueColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (showTooltip && tooltipText != null) {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = {
                PlainTooltip {
                    Text(tooltipText, color = Color.White)
                }
            },
            state = rememberTooltipState()
        ) {
            content()
        }
    } else {
        content()
    }
}
