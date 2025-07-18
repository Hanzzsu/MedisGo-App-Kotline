package org.d3ifcool.medisgo.ui.order

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.CoroutineScope
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus


@Composable
internal fun FullViewLayout(
    order: OrderDTO,
    context: Context,
    submissionStatus: ResponseStatus,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    Column {
        // Supporting Image Section
        AppText.Regular16(
            text = "Foto Keluhan",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                SubcomposeAsyncImage(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            MediaUtils.previewFile(
                                context,
                                order.homeImageUrl!!.toString()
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
                    model = order.supportingImageUrl.toString(),
                    contentDescription = "Client's Supporting Image",
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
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
                    }
                )
            }

            Image(
                modifier = Modifier.size(120.dp),
                painter = painterResource(R.drawable.doctor_holding_stuff),
                contentDescription = null,
                alpha = 0.8f
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        // Supporting Image Section
        AppText.Regular16(
            text = "Foto Rumah Anda",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                SubcomposeAsyncImage(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            MediaUtils.previewFile(
                                context,
                                order.homeImageUrl!!.toString()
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
                    model = order.homeImageUrl.toString(),
                    contentDescription = "Client's Supporting Image",
                    contentScale = ContentScale.Crop,
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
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
                    }
                )
            }

            Image(
                modifier = Modifier.size(120.dp),
                painter = painterResource(R.drawable.doctor_holding_stuff),
                contentDescription = null,
                alpha = 0.8f
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        ActionButtonsSection(
            order = order,
            submissionStatus = submissionStatus,
            onCancelOrder = onCancelOrder,
            onSubmitPayment = onSubmitPayment,
            onMarkAsDone = onMarkAsDone,
            onArrived = onArrived,
            onNavigateMap = onNavigateMap,
            snackbarHostState = snackbarHostState,
            coroutineScope = coroutineScope,
        )
    }
}
