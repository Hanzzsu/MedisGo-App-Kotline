package org.d3ifcool.medisgo.ui.component

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.StarRatingBar
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.ui.theme.AppMediumLightBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.BackButton
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.MediaUtils

@Composable
fun FeedbackDialog(
    isLoading: Boolean = false,
    doctorData: User? = null,
    snackbarHostState: SnackbarHostState,
    onDismiss: () -> Unit = {},
    onSubmitFeedback: (Int, String, Bitmap) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var rating by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var bitmap: Bitmap? by remember { mutableStateOf(null) }
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        bitmap = MediaUtils.getCroppedImage(context.contentResolver, it)
    }
    val missingFields = mutableListOf<String>()

    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(131.dp)
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        AsyncImage(
                            modifier = Modifier
                                .size(140.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            model = doctorData?.photoUrl.toString(),
                            contentDescription = "Doctor's Profile Photo",
                            placeholder = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                            error = painterResource(org.d3ifcool.medisgosh.R.drawable.profilephoto),
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Column(
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = doctorData?.name ?: "-",
                            fontSize = 24.sp,
                            color = BackButton,
                            fontWeight = FontWeight.Bold
                        )
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            thickness = 2.dp,
                            color = BackButton
                        )
                        Text(
                            text = doctorData?.employeeData?.type ?: "-",
                            fontSize = 15.sp,
                            color = AppMediumLightBlueColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                StarRatingBar(
                    rating = rating,
                    onRatingChanged = { value ->
                        rating = value
                    },
                )
                Spacer(Modifier.height(20.dp))
                Text("Tulis Ulasan", modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    placeholder = {
                        Text(
                            text = "Sampaikan pendapat anda",
                            color = Color.Black.copy(alpha = .5f)
                        )
                    },
                    value = feedback,
                    textStyle = TextStyle(fontSize = 16.sp),
                    onValueChange = {
                        feedback = it
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .heightIn(max = 100.dp),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    )
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        val options = CropImageContractOptions(
                            null, CropImageOptions(
                                imageSourceIncludeGallery = true,
                                imageSourceIncludeCamera = true,
                                fixAspectRatio = true,
                                outputCompressQuality = 50,
                            )
                        )
                        launcher.launch(options)
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 36.dp)
                            .height(150.dp)
                            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
                            .padding(16.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.Transparent),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape = RoundedCornerShape(20.dp))
                                    .aspectRatio(1f)
                                    .clickable {
                                        val options = CropImageContractOptions(
                                            null, CropImageOptions(
                                                imageSourceIncludeGallery = true,
                                                imageSourceIncludeCamera = true,
                                                fixAspectRatio = true
                                            )
                                        )
                                        launcher.launch(options)
                                    }
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.media),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(75.dp)
                                    .padding(20.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            AppText.Regular16(
                                text = "Tambahkan foto",
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        // Create a list to collect missing fields

                        // Check each required field and add to missing list if empty
                        if (rating <= 0) {
                            missingFields.add("rating")
                        }
                        if (feedback.isEmpty()) {
                            missingFields.add("ulasan")
                        }
                        if (bitmap == null) {
                            missingFields.add("foto pendukung")
                        }

                        if (missingFields.isEmpty()) {
//                            coroutineScope.launch {
//                                FlashMessageHelper.showWarning(
//                                    snackbarHostState, coroutineScope,
//                                    "Menunggu"
//                                )
//                            }
                            // All fields are filled, proceed with submission
                            onSubmitFeedback(rating, feedback, bitmap!!)
                        } else {
                            // Show specific missing fields
//                            val message = when (missingFields.size) {
//                                1 -> "Harap isi ${missingFields[0]} terlebih dahulu!"
//                                2 -> "Harap isi ${missingFields[0]} dan ${missingFields[1]} terlebih dahulu!"
//                                else -> "Harap isi ${
//                                    missingFields.dropLast(1).joinToString(", ")
//                                } dan ${missingFields.last()} terlebih dahulu!"
//                            }

//                            coroutineScope.launch {
//                                FlashMessageHelper.showWarning(
//                                    snackbarHostState, coroutineScope,
//                                    message
//                                )
//                            }
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppToscaColor
                    ),
                    elevation = buttonElevation(defaultElevation = 4.dp)
                ) {
                    if (isLoading) {
                        AppCircularLoading(useSpacer = false)
                    } else {
                        AppText.Small14(
                            text = "Kirim",
                            textAlign = TextAlign.Center,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}