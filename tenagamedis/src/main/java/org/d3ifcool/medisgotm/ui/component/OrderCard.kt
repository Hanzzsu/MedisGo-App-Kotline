package org.d3ifcool.medisgotm.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppGreenSuccess
import org.d3ifcool.medisgosh.ui.theme.AppLightNavyColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgotm.util.OrderDialogType


@Composable
fun OrderCard(
    modifier: Modifier = Modifier,
    order: OrderDTO,
    orderDialogType: OrderDialogType,
    isCurrentlyActive: Boolean = false, // Only used for ACTIVE_ORDER
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp),
                onClick = onClick,
                colors = cardColors(
                    containerColor = if (isCurrentlyActive) AppGreenSuccess.copy(alpha = 0.9f) else AppLightNavyColor,
                ),
                shape = RoundedCornerShape(15.dp),
                border = if (isCurrentlyActive) BorderStroke(2.dp, AppGreenSuccess) else null
            ) {
                var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (order.client?.photoUrl != null && order.client?.photoUrl!!.isEmpty() || imageLoadStatus == ResponseStatus.FAILED) {
                            Image(
                                imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
                                contentDescription = null
                            )
                        } else {
                            if (imageLoadStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(color = Color.White, size = 30.dp)
                            }
                            AsyncImage(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape),
                                model = order.client?.photoUrl.toString(),
                                contentDescription = "User's Profile Photo",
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
                        Spacer(Modifier.width(14.dp))
                        Column {
                            AppText.Small15(
                                text = order.client?.name ?: "",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            AppText.Small15(
                                text = AppHelper.hhmmFormat(order.appointmentTime) ?: "",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            AppText.Small15(
                                text = AppHelper.stripeFormat(order.appointmentTime) ?: "",
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(10.dp))

                            // Dynamic text based on OrderDialogType
                            AppText.Small15(
                                text = when (orderDialogType) {
                                    OrderDialogType.HISTORY_ORDER -> {
                                        "Pesanan ${if (order.orderStatus == OrderStatus.CANCELLED) "dibatalkan" else "diselesaikan"} pada:"
                                    }
                                    OrderDialogType.WAITING_ORDER -> "Pesanan diterima pada:"
                                    OrderDialogType.ACTIVE_ORDER -> "Pesanan diterima pada:"
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            AppText.Small15(
                                text = AppHelper.completeFormat(order.updatedAt),
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }
                    }
                    Icon(
                        modifier = Modifier.size(30.dp),
                        painter = painterResource(org.d3ifcool.medisgotm.R.drawable.order_illustration),
                        contentDescription = null,
                        tint = Color.Unspecified,
                    )
                }
            }

            // Active indicator badge
            if (isCurrentlyActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .background(
                            color = AppGreenSuccess,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = Color.White,
                                    shape = CircleShape
                                )
                        )
                        AppText.Small15(
                            text = "AKTIF",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}