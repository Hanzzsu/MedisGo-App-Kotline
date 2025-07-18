package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppBrightRed
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.DateFormatter.Companion.formatToRupiah
import org.d3ifcool.medisgosh.util.ResponseStatus


@Composable
internal fun PaymentDetailsSection(
    order: OrderDTO,
    isSubmitPaymentDisabled: Boolean,
    submissionStatus: ResponseStatus,
    onSubmitPayment: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            AppText.Regular16(
                text = "Rincian Pembayaran",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            PaymentDetailRow(
                label = "Subtotal Transportasi",
                value = "Ditentukan di tempat",
                isVariable = true
            )

            PaymentDetailRow(
                label = "Biaya Obat",
                value = "Ditentukan di tempat",
                isVariable = true
            )

            PaymentDetailRow(
                label = "Jasa Homecare",
                value = formatToRupiah(order.amount ?: 0),
                isHighlighted = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Final Payment Section
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        AppText.Small14(
                            text = "Total Pembayaran",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                        AppText.Regular16(
                            text = formatToRupiah(order.amount ?: 0),
                            color = AppBrightRed,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        enabled = !isSubmitPaymentDisabled && submissionStatus != ResponseStatus.LOADING,
                        onClick = onSubmitPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppToscaColor,
                            disabledContainerColor = AppToscaColor.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        if (submissionStatus == ResponseStatus.LOADING) {
                            AppCircularLoading(useSpacer = false)
                        } else {
                            AppText.Small15(
                                text = if (!isSubmitPaymentDisabled) "Bayar Sekarang" else "Menunggu",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentDetailRow(
    label: String,
    value: String,
    isVariable: Boolean = false,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        AppText.Small14(
            text = "$label:",
            color = if (isHighlighted) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium
        )

        AppText.Small14(
            text = value,
            color = if (isVariable) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            else if (isHighlighted) AppBrightRed
            else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.End,
            style = if (isVariable) TextStyle(fontStyle = FontStyle.Italic) else LocalTextStyle.current
        )
    }
}
