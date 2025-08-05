package org.d3ifcool.medisgo.ui.service

import android.content.Context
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlue3Color
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppSoftWhite
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.Archivo
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.LocalSnackbarHostState
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ServiceDetailScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser,
    navController: NavHostController,
    viewModel: ServiceDetailViewModel,
    topPadding: Dp,
    bottomPadding: Dp,
    onOrderDoctor: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val fetchedData by viewModel.fetchedData
    val reviews by viewModel.reviews
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }
    var isReviewExpanded by remember { mutableStateOf(false) }
    val userProfileData by viewModel.userProfileData
    val snackbarHostState = LocalSnackbarHostState.current
    val coroutineScope = rememberCoroutineScope()

    AppContainer.Default(
        modifier = modifier.padding(bottom = bottomPadding),
        bottomBar = {
            Button(
                onClick = {
                    if (userProfileData?.hasDoneOnboarding == true)
                        onOrderDoctor(fetchedData?.id!!)
                    else {
                        coroutineScope.launch {
                            FlashMessageHelper.showWarning(
                                snackbarHostState, coroutineScope,
                                "Harap isi data diri kamu dulu, yaa!"
                            )
                            delay(1000L)
                            AppHelper.navigate(
                                navController,
                                Screen.General.Profile.route
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 32.dp)
                    .padding(bottom = 16.dp)
                    .shadow(8.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppToscaColor,
                )
            ) {
                Text(
                    text = "Buat Janji",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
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
            // Bagian Latar Belakang
            item {
                Text(
                    text = "Latar Belakang Dokter",
                    fontSize = 20.sp
                )
                Spacer(Modifier.height(20.dp))
                // Display Mode
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = cardColors(
                        containerColor = AppSoftWhite
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Tempat Kerja
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tempat Kerja:",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = fetchedData?.employeeData?.workPlace?.takeIf { it.isNotEmpty() }
                                    ?: "-",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Universitas Lulusan
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Lulusan:",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = fetchedData?.employeeData?.graduateAt?.takeIf { it.isNotEmpty() }
                                    ?: "-",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Pengalaman
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pengalaman:",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = fetchedData?.employeeData?.experienceYear?.takeIf { it.isNotEmpty() }
                                    ?: "-",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        // Gelar Terakhir
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Gelar Terakhir:",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = fetchedData?.employeeData?.lastDegree?.takeIf { it.isNotEmpty() }
                                    ?: "-",
                                fontSize = 14.sp,
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(42.dp))
            }
            item {
                Text(
                    text = "Rating",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor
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
                    text = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals()
                        .toString().replace('.', ','),
                    fontSize = 96.sp,
                    fontFamily = Archivo,
                    fontWeight = FontWeight.Bold,
                    color = AppDarkBlueColor,
                )
                ReadOnlyStarRatingFloat(
                    rating = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals()
                        ?: 0f,
                    maxRating = 5,
                )
                Spacer(Modifier.height(42.dp))
            }
            if (!reviews.isNullOrEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .border(
                                1.dp,
                                Color.Black.copy(alpha = .5f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 20.dp, horizontal = 5.dp)
                        ) {
                            Text(
                                "Ulasan Pelanggan",
                                fontSize = 18.sp,
                                color = AppDarkBlueColor,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(32.dp))
                            if (!isReviewExpanded) {
                                reviews!!.take(2).forEach {
                                    CompleteOrderItem(context, it)
                                    Spacer(Modifier.height(32.dp))
                                }
                                if ((reviews?.size ?: 0) > 2)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isReviewExpanded = true
                                            },
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("Lihat Semua")
                                        Spacer(Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = Color.Black,
                                        )
                                    }
                            } else {
                                reviews!!.forEach {
                                    CompleteOrderItem(context, it)
                                    Spacer(Modifier.height(32.dp))
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            isReviewExpanded = false
                                        },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("Lihat lebih sedikit..")
                                }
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

@Composable
fun CompleteOrderItem(context: Context, it: CompletedOrderDTO) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = cardColors(containerColor = Color.Transparent)
    ) {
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
        }
        Spacer(Modifier.height(10.dp))
        ReadOnlyStarRatingFloat(
            rating = it.rating?.toFloat()?.roundUpTwoDecimals()
                ?: 0f
        )
        Spacer(Modifier.height(10.dp))
        Text(
            it.feedback ?: "-",
            modifier = Modifier.padding(start = 8.dp),
        )
        Spacer(Modifier.height(10.dp))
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
                placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.loading_img),
                error = painterResource(org.d3ifcool.medisgosh.R.drawable.baseline_broken_image_24),
            )
        }
    }
}
