package org.d3ifcool.medisgotm.ui.rating

import org.d3ifcool.medisgotm.ui.profile.ProfileViewModel

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.ReadOnlyStarRatingFloat
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.ui.theme.AppDarkBlueColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.SharedUtil.roundUpTwoDecimals

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingsScreen(
    navController: NavController,
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reviews by viewModel.reviews
    val fetchedData by viewModel.profileData

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = AppDarkBlueColor
                        )
                    }
                    Text(
                        text = "Ulasan Pelanggan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppDarkBlueColor
                    )
                    IconButton(
                        enabled = false,
                        onClick = { }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Transparent
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
            // Header with rating summary
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals().toString()
                            .replace('.', ','),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppDarkBlueColor,
                    )
                    ReadOnlyStarRatingFloat(
                        rating = fetchedData?.employeeData?.rating?.toFloat()?.roundUpTwoDecimals() ?: 0f,
                        maxRating = 5,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Berdasarkan ${reviews?.size ?: 0} ulasan",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                Spacer(Modifier.height(24.dp))
            }

            // Reviews list
            if (!reviews.isNullOrEmpty()) {
                items(reviews!!) { review ->
                    ReviewItem(context = context, review = review)
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada ulasan",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
}

@Composable
fun ReviewItem(context: Context, review: CompletedOrderDTO) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.Black.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ),
        colors = cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Customer info
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    modifier = Modifier.size(32.dp),
                    painter = painterResource(org.d3ifcool.medisgosh.R.drawable.gg_profile),
                    contentDescription = null,
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = review.client?.name ?: "Customer",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    ReadOnlyStarRatingFloat(
                        rating = review.rating?.toFloat()?.roundUpTwoDecimals() ?: 0f,
                        maxRating = 5,
                        starSize = 16.dp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Review text
            Text(
                text = review.feedback ?: "-",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.Black.copy(alpha = 0.8f)
            )

            // Supporting image if available
            if (!review.supportingImageUrl.isNullOrEmpty()) {
                Spacer(Modifier.height(12.dp))
                AsyncImage(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            MediaUtils.previewFile(
                                context,
                                review.supportingImageUrl!!.toString()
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
                    model = review.supportingImageUrl.toString(),
                    contentDescription = "Feedback Image",
                    placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.loading_img),
                    error = painterResource(org.d3ifcool.medisgosh.R.drawable.baseline_broken_image_24),
                )
            }
        }
    }
}