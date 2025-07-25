package org.d3ifcool.medisgo.ui.order

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus


@Composable
internal fun ActionButtonsSection(
    order: OrderDTO,
    submissionStatus: ResponseStatus,
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    onCancelOrder: () -> Unit,
    onSubmitPayment: () -> Unit,
    onMarkAsDone: () -> Unit,
    onArrived: () -> Unit,
    onNavigateMap: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (order.orderStatus) {
            OrderStatus.ACCEPTED -> {
                OutlinedButton(
                    onClick = onCancelOrder,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (submissionStatus == ResponseStatus.LOADING) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        AppText.Small15(
                            text = "Batalkan",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = onSubmitPayment,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppToscaColor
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
                            text = "Administrasi",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            OrderStatus.DOCTOR_COMPLETE -> {
                Button(
                    onClick = onMarkAsDone,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    if (submissionStatus == ResponseStatus.LOADING) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AppText.Small15(
                                text = "Konfirmasi",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            OrderStatus.UNPAID -> {
                Column {
                    DetailItem(
                        label = "Status Order",
                        value = "Menunggu Persetujuan Dokter",
                        maxLines = Int.MAX_VALUE,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        OutlinedButton(
                            onClick = onCancelOrder,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                AppText.Small15(
                                    text = "Batalkan",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            OrderStatus.ON_THE_WAY -> {
                Column {
                    DetailItem(
                        label = "Status Order",
                        value = "Tenaga medis sedang menuju rumah anda",
                        maxLines = Int.MAX_VALUE,
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (order.doctorLocation != null)
                                    onNavigateMap()
                                else
                                    FlashMessageHelper.showWarning(
                                        snackbarHostState, coroutineScope,
                                        "Data lokasi doktor belum tersedia, coba lagi nanti yaa"
                                    )
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = BackButton
                            ),
                            border = BorderStroke(1.dp, BackButton),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                AppText.Small15(
                                    text = "Lihat posisi dokter",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onArrived,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 4.dp
                            )
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    AppText.Small15(
                                        text = "Tandai telah tiba",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OrderStatus.ONGOING -> {
                Column {
                    DetailItem(
                        label = "Status Order",
                        value = "Pembayaran terkonfirmasi, menunggu dokter memulai perjalanan.",
                        maxLines = Int.MAX_VALUE,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                AppHelper.openWhatsAppWithTemplate(
                                    context = context,
                                    phoneNumber = "+6285723375324",
                                    message = "Order ID: ${order.id}\n" +
                                            "Halo, saya memiliki masalah dengan order saya."
                                )
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (submissionStatus == ResponseStatus.LOADING) {
                                AppCircularLoading(useSpacer = false)
                            } else {
                                AppText.Small15(
                                    text = "Order bermasalah?",
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            OrderStatus.CANCELLED -> {

            }
            OrderStatus.ARRIVED -> {
                DetailItem(
                    label = "Status Order",
                    value = "Anda mengonfirmasi bahwa dokter telah tiba.",
                    maxLines = Int.MAX_VALUE,
                )
            }

            else -> null
        }
    }
}