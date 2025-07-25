package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppDoctorTypeColor
import org.d3ifcool.medisgosh.ui.theme.AppLightNavyColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals

@Composable
internal fun ItemCard(
    modifier: Modifier = Modifier,
    order: OrderDTO,
    onClick: () -> Unit,
    onFeedback: () -> Unit,
) {
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.65f), // Consistent aspect ratio like WaterResultItem
        colors = cardColors(containerColor = AppLightNavyColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Image section with consistent sizing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Takes available space like WaterResultItem
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = order.doctor?.photoUrl.toString(),
                    contentDescription = "Doctor's Profile Photo",
                    placeholder = painterResource(R.drawable.profilephoto),
                    error = painterResource(R.drawable.profilephoto),
                    contentScale = ContentScale.Crop, // Consistent with WaterResultItem
                    onLoading = {
                        imageLoadStatus = ResponseStatus.LOADING
                    },
                    onError = {
                        imageLoadStatus = ResponseStatus.FAILED
                    },
                    onSuccess = {
                        imageLoadStatus = ResponseStatus.SUCCESS
                    }
                )
            }

            // Content section with consistent padding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), // Consistent padding like WaterResultItem
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppText.Regular16(
                    text = order.doctor?.name ?: "Tenaga Medis",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                AppText.Small14(
                    text = order.doctor?.employeeData?.type ?: "Dokter",
                    color = AppDoctorTypeColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if ((order.rating ?: 0) <= 0) {
                    Button(
                        enabled = order.orderStatus == OrderStatus.COMPLETE,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onFeedback,
                        colors = buttonColors(containerColor = AppToscaColor),
                        elevation = buttonElevation(defaultElevation = 5.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        AppText.Small12(
                            text = if (order.orderStatus == OrderStatus.COMPLETE) "Tulis Ulasan" else "Pesanan dibatalkan atau ditolak",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (order.orderStatus != OrderStatus.COMPLETE)
                        AppText.Small12(
                            text = "Alasan Penolakan: ${order.rejectNote ?: "-"}",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                        )
                }
                else {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        ReadOnlyStarRatingFloat(
                            rating = order.rating!!.toFloat().roundUpTwoDecimals(),
                            starSize = 26.dp,
                        )
                    }
                }
            }
        }
    }
}