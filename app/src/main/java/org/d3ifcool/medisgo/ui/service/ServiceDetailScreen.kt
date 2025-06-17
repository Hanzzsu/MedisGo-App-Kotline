package org.d3ifcool.medisgo.ui.service

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseUser
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.Archivo
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ServiceDetailScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser,
    navController: NavHostController,
    viewModel: ServiceDetailViewModel,
    topPadding: Dp,
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val fetchedData by viewModel.fetchedData
    val reviews by viewModel.reviews
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
    AppContainer.Default(
        modifier = modifier.padding(),
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp),
            contentPadding = PaddingValues(top = 32.dp, bottom = 24.dp)
        ) {
            item {
                Spacer(Modifier.height(topPadding))
                AppTopBar(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    imageUrl = user.photoUrl.toString(),
                    state = imageLoadStatus,
                    onStateChange = { imageLoadStatus = it }
                ) {
                    AppHelper.navigate(navController, Screen.General.Profile.route)
                }
            }
            item {
                Spacer(Modifier.height(42.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.back_big),
                            contentDescription = "Back Button",
                            tint = Color.Unspecified
                        )
                    }
                }
                Spacer(Modifier.height(42.dp))
            }
            // Bagian Profil
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        model = fetchedData?.photoUrl.toString(),
                        contentDescription = "User's Profile Photo",
                        placeholder = painterResource(R.drawable.profilephoto),
                        error = painterResource(R.drawable.profilephoto),
                        contentScale = ContentScale.Crop,
                    )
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
                Spacer(Modifier.height(42.dp))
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
                        painter = painterResource(R.drawable.garuda),
                        contentDescription = "Garuda",
                    )
                    Text(
                        text = fetchedData?.employeeData?.strNumber ?: "-",
                        fontSize = 20.sp
                    )
                }
                Spacer(Modifier.height(42.dp))
            }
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
                        // Logika menentukan warna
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
                    Spacer(Modifier.height(8.dp))
                }
                Text(
                    text = fetchedData?.employeeData?.rating.toString().replace('.', ','),
                    fontSize = 96.sp,
                    fontFamily = Archivo,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xff2D3962),
                )
                ReadOnlyStarRatingFloat(
                    rating = fetchedData?.employeeData?.rating?.toFloat()!!,
                    maxRating = 5,
                )
                Spacer(Modifier.height(42.dp))
            }
            if (!reviews.isNullOrEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .border(1.dp, Color.Black.copy(alpha = .5f))
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                "Ulasan Pelanggan"
                            )
                            Spacer(Modifier.height(32.dp))
                            reviews!!.take(2).forEach {
                                Card {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            modifier = Modifier.size(24.dp),
                                            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.gg_profile),
                                            contentDescription = null,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            it.client?.name ?: "Customer",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        ReadOnlyStarRatingFloat(rating = it.rating?.toFloat() ?: 0f)
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            it.feedback ?: "-",
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        if (!it.supportingImageUrl.isNullOrEmpty()) {
                                            AsyncImage(
                                                modifier = Modifier
                                                    .size(200.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .clickable {
                                                        MediaUtils.previewFile(
                                                            context,
                                                            it.supportingImageUrl!!.toString()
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
                                                model = it.supportingImageUrl.toString(),
                                                contentDescription = "Feedback Image",
                                                placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.baseline_broken_image_24),
                                                error = painterResource(org.d3ifcool.medisgosh.R.drawable.baseline_broken_image_24),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(32.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text("Lihat Semua")
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.Black,
                                )
                            }
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(bottomPadding))
            }
        }
    }
}