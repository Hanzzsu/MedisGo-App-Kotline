package org.d3ifcool.medisgo.ui.order

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus


@Composable
internal fun CompactViewLayout(
    order: OrderDTO,
    context: Context,
    imageLoadStatus: ResponseStatus,
    isSubmitPaymentDisabled: Boolean,
    submissionStatus: ResponseStatus,
    onSubmitPayment: () -> Unit,
    onImageStatusChange: (ResponseStatus) -> Unit
) {
    Column {
        // Supporting Image
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            SubcomposeAsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        MediaUtils.previewFile(
                            context,
                            order.supportingImageUrl!!.toString()
                        ) {
                            Toast
                                .makeText(
                                    context,
                                    "No app found to open this file type",
                                    Toast.LENGTH_SHORT
                                )
                                .show()
                        }
                    },
                model = ImageRequest.Builder(LocalContext.current)
                    .data(order.supportingImageUrl.toString())
                    .crossfade(true)
                    .build(),
                contentDescription = "Client's Supporting Image",
                contentScale = ContentScale.Crop,
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        AppCircularLoading(
                            color = AppToscaColor,
                            size = 40.dp,
                            useSpacer = false
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_broken_image_24),
                            contentDescription = "Error loading image",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                onLoading = {
                    Log.w(TAG, "(loading) content log: $it")
                    onImageStatusChange(ResponseStatus.LOADING)
                },
                onError = {
                    Log.w(TAG, "(error) content log: $it")
                    onImageStatusChange(ResponseStatus.FAILED)
                },
                onSuccess = {
                    Log.w(TAG, "(success) content log: $it")
                    onImageStatusChange(ResponseStatus.SUCCESS)
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Payment Details Section
        PaymentDetailsSection(
            order = order,
            isSubmitPaymentDisabled = isSubmitPaymentDisabled,
            submissionStatus = submissionStatus,
            onSubmitPayment = onSubmitPayment
        )
    }
}