package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.util.ResponseStatus


@Composable
internal fun PatientOrderCard(
    isSubmitPaymentDisabled: Boolean = false,
    modifier: Modifier = Modifier,
    order: OrderDTO,
    showOutline: Boolean = true,
    bottomPadding: Dp = 0.dp,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    submissionStatus: ResponseStatus = ResponseStatus.IDLE,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    val context = LocalContext.current
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = bottomPadding),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (showOutline) Color.White else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (showOutline) 8.dp else 4.dp
        ),
        border = if (showOutline) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        ) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Doctor Info Section
            DoctorInfoSection(
                order = order,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Order Details Section
            OrderDetailsSection(order = order)

            Spacer(modifier = Modifier.height(20.dp))

            if (showOutline) {
                // Full View Layout
                FullViewLayout(
                    order = order,
                    context = context,
                    submissionStatus = submissionStatus,
                    onCancelOrder = onCancelOrder,
                    onSubmitPayment = onSubmitPayment,
                    onMarkAsDone = onMarkAsDone,
                    onArrived = onArrived,
                    onNavigateMap = onNavigateMap,
                    snackbarHostState = snackbarHostState,
                    coroutineScope = coroutineScope,
                )
            } else {
                // Compact View Layout
                CompactViewLayout(
                    order = order,
                    context = context,
                    imageLoadStatus = imageLoadStatus,
                    isSubmitPaymentDisabled = isSubmitPaymentDisabled,
                    submissionStatus = submissionStatus,
                    onSubmitPayment = onSubmitPayment,
                    onImageStatusChange = { imageLoadStatus = it },
                )
            }
        }
    }
}
