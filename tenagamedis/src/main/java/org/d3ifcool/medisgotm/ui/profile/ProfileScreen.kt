package org.d3ifcool.medisgotm.ui.profile

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.Archivo
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals
import org.d3ifcool.medisgotm.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel,
    navController: NavHostController
) {
    val fetchedData by viewModel.profileData
    val reviews by viewModel.reviews
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEditScheduleDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AppPopUp.CustomDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            label = "Apakah anda yakin ingin keluar?",
            negativeLabel = "Tidak",
            positiveLabel = "Ya",
            submissionStatus = ResponseStatus.IDLE,
        ) {
            viewModel.logout()
        }
    }

    if (showEditScheduleDialog) {
        EditScheduleDialog(
            currentHariLibur = fetchedData?.employeeData?.hariLibur ?: emptyList(),
            onDismissRequest = {
                showEditScheduleDialog = false
            },
            onSave = { updatedHariLibur ->
                viewModel.updateHariLibur(updatedHariLibur)
                showEditScheduleDialog = false
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentPadding = PaddingValues(top = 32.dp, bottom = 24.dp)
    ) {
        // Bagian Profil
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.clip(RoundedCornerShape(42.dp))) {
                    if (fetchedData != null && !fetchedData!!.photoUrl.isNullOrEmpty()) {
                        AsyncImage(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            model = fetchedData?.photoUrl.toString(),
                            contentDescription = "User's Profile Photo",
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Image(
                            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                            contentDescription = "Profile Tenaga Medis",
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = fetchedData?.name ?: "-",
                    fontSize = 36.sp,
                    color = BackButton,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = fetchedData?.employeeData?.type ?: "-",
                    fontSize = 20.sp,
                    color = AppMediumLightBlueColor,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 21.sp
                )
            }
            Spacer(Modifier.height(34.dp))
        }

        // Bagian Spesialis
        item {
            Text(
                text = "Spesialis",
                fontSize = 20.sp
            )
            Spacer(Modifier.height(15.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(AppDarkToscaColor)
                        .padding(6.dp)
                ) {
                    Text(
                        text = fetchedData?.employeeData?.type ?: "-",
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(42.dp))
        }

        // Bagian STR
        item {
            Text(
                text = "STR (Surat Tanda Registrasi)",
                fontSize = 20.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    modifier = Modifier.size(33.dp),
                    painter = painterResource(org.d3ifcool.medisgosh.R.drawable.garuda),
                    contentDescription = "Garuda",
                )
                Text(
                    text = fetchedData?.employeeData?.strNumber ?: "-",
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.height(42.dp))
        }

        // Bagian Jadwal Ketersediaan
        item {
            val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
            val hariLibur = fetchedData?.employeeData?.hariLibur ?: emptyList()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jadwal Ketersediaan",
                    fontSize = 20.sp
                )
                IconButton(
                    onClick = {
                        showEditScheduleDialog = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Schedule",
                        tint = AppDarkBlueColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEach { day ->
                    val isOffDay = hariLibur.contains(day)
                    val color = if (isOffDay) {
                        Color.Red.copy(alpha = .51f)
                    } else {
                        AppDarkToscaColor
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp, 30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(color),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            fontSize = 16.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(42.dp))
        }

        // Bagian Rating
        item {
            Text(
                text = "Rating",
                fontSize = 20.sp
            )
            Spacer(Modifier.height(8.dp))
            if ((fetchedData?.employeeData?.transactionComplete ?: 0) > 0) {
                Text(
                    text = "${fetchedData?.employeeData?.transactionComplete} transaksi diselesaikan",
                    fontSize = 15.sp
                )
                if (!reviews.isNullOrEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${reviews?.size} ulasan",
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals().toString()
                    .replace('.', ','),
                fontSize = 96.sp,
                fontFamily = Archivo,
                fontWeight = FontWeight.Bold,
                color = Color(0xff2D3962),
            )
            ReadOnlyStarRatingFloat(
                rating = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals() ?: 0f,
                maxRating = 5,
            )

            // Button to navigate to ratings screen
            if (!reviews.isNullOrEmpty()) {
                Spacer(Modifier.height(16.dp))
                TextButton(
                    onClick = {
                        navController.navigate(Screen.Employee.Reviews.route)
                    }
                ) {
                    Text(
                        text = "Lihat ulasan",
                        color = AppDarkBlueColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AppDarkBlueColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(42.dp))
        }

        // Logout Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        showLogoutDialog = true
                    },
                    colors = buttonColors(containerColor = AppDanger),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    AppText.Small15(
                        text = "Log-Out",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditScheduleDialog(
    currentHariLibur: List<String>,
    onDismissRequest: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    var selectedOffDays by remember { mutableStateOf(currentHariLibur.toMutableList()) }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF8F9FA),
                                Color.White
                            )
                        )
                    )
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Jadwal Ketersediaan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppDarkBlueColor
                    )
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Divider
                Divider(
                    color = Color.Gray.copy(alpha = 0.3f),
                    thickness = 1.dp
                )

                Spacer(Modifier.height(20.dp))

                // Instruction
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = AppDarkBlueColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Pilih hari libur:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = AppDarkBlueColor
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Days Selection
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = 3,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    days.forEach { day ->
                        val isSelected = selectedOffDays.contains(day)

                        OutlinedButton(
                            onClick = {
                                if (isSelected) {
                                    selectedOffDays.remove(day)
                                } else {
                                    selectedOffDays.add(day)
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) {
                                    AppDanger.copy(alpha = 0.15f)
                                } else {
                                    Color.Transparent
                                },
                                contentColor = if (isSelected) AppDanger else AppDarkBlueColor
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) AppDanger else AppDarkBlueColor.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .height(45.dp)
                                .animateContentSize(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = AppDanger,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = day,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Info text
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color(0xFFF0F8FF),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(org.d3ifcool.medisgosh.R.drawable.schedule),
                        contentDescription = null,
                        tint = AppDarkBlueColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Hari yang dipilih akan ditandai sebagai hari libur",
                        fontSize = 12.sp,
                        color = AppDarkBlueColor.copy(alpha = 0.8f),
                        fontStyle = FontStyle.Italic
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel Button
                    OutlinedButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = AppDanger
                        ),
                        border = BorderStroke(1.dp, AppDanger),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Batal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Save Button
                    Button(
                        onClick = {
                            onSave(selectedOffDays.toList())
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppDarkBlueColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 8.dp
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Simpan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}