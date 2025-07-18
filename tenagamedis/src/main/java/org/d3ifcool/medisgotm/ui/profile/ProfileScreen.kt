package org.d3ifcool.medisgotm.ui.profile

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

            Text(
                text = "Jadwal Ketersediaan",
                fontSize = 20.sp
            )
            Spacer(Modifier.height(20.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEach { day ->
                    val color =
                        if (day == "Sabtu" || day == "Minggu") Color.Red.copy(alpha = .51f) else AppDarkToscaColor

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