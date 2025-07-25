package org.d3ifcool.medisgotm.ui.component

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppGray2Color
import org.d3ifcool.medisgosh.ui.theme.AppGreenSuccess
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.AppHelper.Companion.openGoogleMapsWithNavigation
import org.d3ifcool.medisgosh.util.AppHelper.Companion.openWhatsAppWithTemplate
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgotm.util.OrderDialogType

@Composable
fun OrderDialog(
    dialogType: OrderDialogType,
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    order: OrderDTO,
    submissionStatus: ResponseStatus = ResponseStatus.IDLE,
    onTheWayOrderIds: List<String> = emptyList(),
    onCancel: ((String) -> Unit)? = null,
    onMarkAsDone: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var showRejectionField by remember { mutableStateOf(false) }
    var rejectionReason by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Card(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .clickable(enabled = false) { }, // Prevent card from being clickable
            shape = RoundedCornerShape(24.dp), // More rounded corners
            colors = cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(Modifier.height(24.dp))
                }
                // Header Section
                item {
                    when (dialogType) {
                        OrderDialogType.HISTORY_ORDER -> {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppText.Large24(
                                        text = "Detail Pesanan",
                                        color = BackButton,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = onDismissRequest,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                Color.Gray.copy(alpha = 0.1f),
                                                CircleShape
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Color.Gray
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Column {
                                    EnhancedInfoItem(
                                        icon = Icons.Default.Info,
                                        label = "Status Order",
                                        value = order.orderStatus?.label ?: "-"
                                    )
                                    if (order.orderStatus == OrderStatus.CANCELLED)
                                        AppText.Small15(
                                            text = "Alasan: ${order.rejectNote}",
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Medium
                                        )
                                }
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    AppText.Large24(
                                        text = "Detail Pesanan",
                                        color = BackButton,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (onTheWayOrderIds.isNotEmpty() && onTheWayOrderIds.contains(
                                            order.id
                                        )
                                    ) {

                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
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
                                IconButton(
                                    onClick = onDismissRequest,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            Color.Gray.copy(alpha = 0.1f),
                                            CircleShape
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                // Client Profile Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Profile Image with better loading states
                            Box(
                                modifier = Modifier.size(80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    order.client?.photoUrl.isNullOrEmpty() || imageLoadStatus == ResponseStatus.FAILED -> {
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .background(
                                                    AppToscaColor.copy(alpha = 0.1f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
                                                contentDescription = null,
                                                tint = AppToscaColor,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                    }

                                    imageLoadStatus == ResponseStatus.LOADING -> {
                                        AppCircularLoading(
                                            color = AppToscaColor,
                                            size = 24.dp,
                                            useSpacer = false
                                        )
                                    }

                                    else -> {
                                        AsyncImage(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    2.dp,
                                                    AppToscaColor.copy(alpha = 0.3f),
                                                    CircleShape
                                                ),
                                            model = order.client?.photoUrl.toString(),
                                            contentDescription = "Client's Profile Photo",
                                            contentScale = ContentScale.Crop,
                                            onLoading = {
                                                imageLoadStatus = ResponseStatus.LOADING
                                            },
                                            onError = { imageLoadStatus = ResponseStatus.FAILED },
                                            onSuccess = { imageLoadStatus = ResponseStatus.SUCCESS }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                AppText.Large24(
                                    text = order.client?.name ?: "-",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = AppMediumLightBlueColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    AppText.Semi20(
                                        text = "${
                                            if (order.client?.dateOfBirth != null) AppHelper.calculateAge(
                                                order.client?.dateOfBirth!!
                                            ) else "-"
                                        } Tahun",
                                        color = AppMediumLightBlueColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Information Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EnhancedInfoItem(
                                icon = Icons.Default.Face,
                                label = "Keluhan",
                                value = order.description ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.LocationOn,
                                label = "Alamat",
                                value = order.patientLocation?.displayName ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.Phone,
                                label = "No Telepon",
                                value = order.client?.phoneNumber ?: "-"
                            )

                            EnhancedInfoItem(
                                icon = Icons.Default.DateRange,
                                label = "Waktu Janji",
                                value = AppHelper.completeFormat(order.appointmentTime)
                            )
                        }
                    }
                }

                // Supporting Image Section (Foto Keluhan)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.camera),
                                    contentDescription = null,
                                    tint = AppToscaColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                AppText.Semi20(
                                    text = "Foto Keluhan",
                                    color = BackButton,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    modifier = Modifier
                                        .size(160.dp)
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
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    AsyncImage(
                                        modifier = Modifier.fillMaxSize(),
                                        model = order.supportingImageUrl.toString(),
                                        contentDescription = "Client's Supporting Image",
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(R.drawable.loading_img),
                                        error = painterResource(R.drawable.baseline_broken_image_24)
                                    )
                                }

                                if (imageLoadStatus == ResponseStatus.SUCCESS) {
                                    Image(
                                        painter = painterResource(R.drawable.doctor_holding_stuff),
                                        contentDescription = null,
                                        modifier = Modifier.size(120.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Home Image Section (Foto Rumah Pasien) - Only for WAITING_ORDER and ACTIVE_ORDER
                if (dialogType == OrderDialogType.WAITING_ORDER || dialogType == OrderDialogType.ACTIVE_ORDER) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = cardColors(containerColor = Color.Gray.copy(alpha = 0.05f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.camera),
                                        contentDescription = null,
                                        tint = AppToscaColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    AppText.Semi20(
                                        text = "Foto Rumah Pasien",
                                        color = BackButton,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Card(
                                        modifier = Modifier
                                            .size(160.dp)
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
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                    ) {
                                        AsyncImage(
                                            modifier = Modifier.fillMaxSize(),
                                            model = order.homeImageUrl.toString(),
                                            contentDescription = "Client's Home Image",
                                            contentScale = ContentScale.Crop,
                                            placeholder = painterResource(R.drawable.loading_img),
                                            error = painterResource(R.drawable.baseline_broken_image_24)
                                        )
                                    }

                                    if (imageLoadStatus == ResponseStatus.SUCCESS) {
                                        Image(
                                            painter = painterResource(R.drawable.doctor_holding_stuff),
                                            contentDescription = null,
                                            modifier = Modifier.size(120.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Action Buttons Section
                when (dialogType) {
                    OrderDialogType.HISTORY_ORDER -> {
                        // No action buttons for history
                    }

                    OrderDialogType.WAITING_ORDER -> {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    enabled = submissionStatus != ResponseStatus.LOADING,
                                    onClick = onDismissRequest,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AppToscaColor),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = AppToscaColor
                                    )
                                ) {
                                    AppText.Small14(
                                        text = "Tutup",
                                        color = AppToscaColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Button(
                                    enabled = submissionStatus != ResponseStatus.LOADING,
                                    onClick = { onMarkAsDone?.invoke() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = buttonColors(containerColor = AppToscaColor),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 6.dp
                                    )
                                ) {
                                    if (submissionStatus == ResponseStatus.LOADING) {
                                        AppCircularLoading(
                                            useSpacer = false,
                                            color = Color.White,
                                            size = 20.dp
                                        )
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AppText.Small14(
                                                text = "Terima pesanan",
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedButton(
                                        enabled = submissionStatus != ResponseStatus.LOADING,
                                        onClick = {
                                            if (showRejectionField && rejectionReason.isNotBlank()) {
                                                onCancel?.invoke(rejectionReason)
                                            } else {
                                                showRejectionField = !showRejectionField
                                                if (!showRejectionField) rejectionReason = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (submissionStatus == ResponseStatus.LOADING)
                                            AppCircularLoading(
                                                useSpacer = false,
                                                color = MaterialTheme.colorScheme.error,
                                                size = 20.dp
                                            )
                                        else
                                            AppText.Small14(
                                                text = if (showRejectionField && rejectionReason.isNotBlank()) "Konfirmasi Tolak" else "Tolak Pesanan",
                                                color = MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                    }
                                }

                                if (showRejectionField) {
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = rejectionReason,
                                        onValueChange = { rejectionReason = it },
                                        label = { Text("Alasan Penolakan") },
                                        placeholder = { Text("Rumah terlalu jauh", color = AppGray2Color, fontSize = 14.sp) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.error,
                                            focusedLabelColor = MaterialTheme.colorScheme.error,
                                        ),
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }

                    OrderDialogType.ACTIVE_ORDER -> {
                        if (order.orderStatus == OrderStatus.ONGOING || order.orderStatus == OrderStatus.ARRIVED) {
                            if (onTheWayOrderIds.isNotEmpty() && !onTheWayOrderIds.contains(order.id)) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        AppText.Small14(
                                            text = "Kamu memiliki order yang sedang aktif.\nHarap selesaikan order aktif terlebih dahulu.",
                                            color = BackButton,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            } else {
                                // Action Buttons for ongoing/arrived orders
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = onDismissRequest,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, AppToscaColor),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = AppToscaColor
                                            )
                                        ) {
                                            AppText.Small14(
                                                text = "Tutup",
                                                color = AppToscaColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        Button(
                                            enabled = submissionStatus != ResponseStatus.LOADING,
                                            onClick = { onMarkAsDone?.invoke() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = buttonColors(containerColor = AppToscaColor),
                                            elevation = ButtonDefaults.buttonElevation(
                                                defaultElevation = 6.dp
                                            )
                                        ) {
                                            if (submissionStatus == ResponseStatus.LOADING) {
                                                AppCircularLoading(
                                                    useSpacer = false,
                                                    color = Color.White,
                                                    size = 20.dp
                                                )
                                            } else {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (order.orderStatus == OrderStatus.ARRIVED) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                    }
                                                    AppText.Small14(
                                                        text = if (order.orderStatus == OrderStatus.ONGOING) "Start Perjalanan" else "Selesai",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Other order statuses - Contact patient and view location buttons
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedButton(
                                        enabled = submissionStatus != ResponseStatus.LOADING,
                                        onClick = {
                                            openWhatsAppWithTemplate(
                                                context,
                                                order.client!!.phoneNumber!!,
                                                message = "Selamat pagi/siang/sore Pak/Bu. Saya tenaga medis dari MedisGo ingin mengkonfirmasi, apakah alamat sudah sesuai?"
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, AppToscaColor),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = AppToscaColor
                                        )
                                    ) {
                                        AppText.Small14(
                                            text = "Hubungi Pasien",
                                            color = AppToscaColor,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Icon(
                                            painter = painterResource(R.drawable.whatsapp),
                                            contentDescription = "Open WhatsApp",
                                            tint = Color(0xff25D366),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Button(
                                        enabled = submissionStatus != ResponseStatus.LOADING,
                                        onClick = {
                                            val locationToShow =
                                                order.patientLocation ?: order.doctorLocation

                                            locationToShow?.let { location ->
                                                openGoogleMapsWithNavigation(context, location)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = buttonColors(containerColor = AppToscaColor),
                                        elevation = ButtonDefaults.buttonElevation(
                                            defaultElevation = 6.dp
                                        )
                                    ) {
                                        if (submissionStatus == ResponseStatus.LOADING) {
                                            AppCircularLoading(
                                                useSpacer = false,
                                                color = Color.White,
                                                size = 20.dp
                                            )
                                        } else {
                                            AppText.Small14(
                                                text = "Lihat lokasi",
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}


@Composable
private fun EnhancedInfoItem(
    icon: ImageVector,
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppToscaColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            AppText.Small15(
                text = label,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            AppText.Semi20(
                text = value,
                color = BackButton,
                fontWeight = FontWeight.Normal
            )
        }
    }
}