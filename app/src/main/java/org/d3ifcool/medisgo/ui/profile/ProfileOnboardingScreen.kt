package org.d3ifcool.medisgo.ui.profile

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.abidzakly.essentials.geolocation.AddressResult
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.ui.theme.AppDanger
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.ResponseStatus

enum class PagesStep {
    firstPage,
    secondPage,
    thirdPage,
    lastPage,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileOnboardingScreen(
    context: Context,
    profileData: User? = null,
    modifier: Modifier = Modifier,
    topPadding: Dp,
    bottomPadding: Dp,
    navController: NavHostController,
    isLoading: Boolean,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel,
) {
    var currentPage by rememberSaveable { mutableStateOf(PagesStep.firstPage) }
    val state = rememberPullToRefreshState()
    val coroutineScope = rememberCoroutineScope()
    var bitmap: Bitmap? by rememberSaveable { mutableStateOf(null) }
    val submissionStatus by viewModel.submissionStatus

    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var isRefreshing by rememberSaveable { mutableStateOf(false) }
    val onRefresh: () -> Unit = {
        isRefreshing = true
        coroutineScope.launch {
            delay(300)
            isRefreshing = false
        }
    }

    var finalName by rememberSaveable { mutableStateOf("") }
    var finalDate by rememberSaveable { mutableStateOf("") }
    var finalGender by rememberSaveable { mutableStateOf("") }
    var finalContact by rememberSaveable { mutableStateOf("") }
    var finalAddress by rememberSaveable { mutableStateOf<AddressResult?>(null) }

    val snackbarHostState = rememberSnackbarHostState()

    LaunchedEffect(profileData) {
        if (profileData != null) {
            finalName = profileData.name ?: ""
        }
    }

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
            onLogout()
        }
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = state,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
            ) {
                item {
                    AppTopBar(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        imageUrl = "",
                        state = ResponseStatus.IDLE,
                        hideUserPicture = true,
                    )
                }
                item {
                    if (currentPage != PagesStep.thirdPage)
                        Spacer(Modifier.height(100.dp))
                    else
                        Spacer(Modifier.height(20.dp))
                }
                item {
                    when (currentPage) {
                        PagesStep.firstPage -> {
                            FirstPage(
                                onLogout = {
                                    showLogoutDialog = true
                                }
                            ) {
                                currentPage = PagesStep.secondPage
                            }
                        }

                        PagesStep.secondPage -> {
                            SecondPage(
                                finalName = finalName,
                                finalDate = finalDate,
                                context = context,
                                bitmap = bitmap,
                                snackbarHostState = snackbarHostState,
                                coroutineScope = coroutineScope,
                                onBitmapChanged = { bitmap = it },
                            ) { name, selectedDate ->
                                currentPage = PagesStep.thirdPage
                                finalName = name
                                finalDate = selectedDate
                            }
                        }

                        PagesStep.thirdPage -> {
                            ThirdPage(
                                snackbarHostState = snackbarHostState,
                                coroutineScope = coroutineScope,
                                finalGender = finalGender,
                                finalContact = finalContact,
                                context = context,
                                bitmap = bitmap,
                                onBitmapChanged = { bitmap = it },
                                onBack = { gender, contact ->
                                    currentPage = PagesStep.thirdPage
                                    finalGender = gender
                                    finalContact = contact
                                }
                            ) { gender, contact ->
                                currentPage = PagesStep.lastPage
                                finalGender = gender
                                finalContact = contact
                            }
                        }

                        PagesStep.lastPage -> {
                            LastPage(
                                isLoading = submissionStatus == ResponseStatus.LOADING,
                            ) {
                                val userData = User(
                                    name = finalName,
                                    dateOfBirth = finalDate,
                                    address = finalAddress?.displayName,
                                    gender = finalGender,
                                    phoneNumber = finalContact,
                                    role = User.CLIENT_ROLE,
                                    employeeData = null,
                                    hasDoneOnboarding = true,
                                )
                                viewModel.editProfile(userData, bitmap)
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(bottomPadding + 24.dp))
                }
            }
        }
    }
}

@Composable
private fun FirstPage(onLogout: () -> Unit, onNextPage: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = Modifier.size(307.dp),
            painter = painterResource(org.d3ifcool.medisgo.R.drawable.doctor_illustration),
            contentDescription = null,
        )
        Spacer(Modifier.height(32.dp))
        AppText.Small15(
            text = "Untuk menggunakan fitur ini, pastikan data profil Anda sudah lengkap. Yuk, lengkapi sekarang agar pengalaman Anda lebih optimal!",
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        CustomBerikutnyaButton(
            showLogoutButton = true,
            onLogout = onLogout,
            isCentered = true
        ) {
            onNextPage()
        }
    }
}

@Composable
private fun SecondPage(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    finalName: String,
    finalDate: String,
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
    onNextPage: (String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(finalName) }
    var selectedDate by rememberSaveable { mutableStateOf(finalDate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Profile section
        CustomProfileSection(
            context = context,
            bitmap = bitmap,
            onBitmapChanged = onBitmapChanged
        )

        Spacer(Modifier.height(20.dp))

        // Name and Date inputs
        AppInput.WithLabel(
            isTextOnly = true,
            isRequired = true,
            imeAction = ImeAction.Next,
            label = "Name",
            value = name,
            placeHolder = "Your Name",
            placeHolderColor = Color.Gray.copy(alpha = .8f),
        ) {
            name = it
        }

        Spacer(Modifier.height(12.dp))

        AppInput.DatePicker(
            isRequired = true,
            label = "Date of Birth",
            value = selectedDate,
            placeHolder = "Select Date",
            testTag = "",
            placeHolderColor = Color.Gray.copy(alpha = .8f),
        ) {
            selectedDate = it
        }

        Spacer(Modifier.height(20.dp))

        // Continue button
        CustomBerikutnyaButton(
            isEnabled = name.isNotEmpty() && selectedDate.isNotEmpty(),
            isCentered = true,
        ) {
            if (name.isNotEmpty() && selectedDate.isNotEmpty()) {
                onNextPage(name, selectedDate)
            } else {
                showWarningFlash(snackbarHostState, coroutineScope)
            }
        }
    }
}

@Composable
private fun CustomProfileSection(
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        onBitmapChanged(MediaUtils.getCroppedImage(context.contentResolver, it))
    }

    if (bitmap != null)
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
        )
    else Image(
        modifier = Modifier.size(100.dp),
        imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
        contentDescription = null
    )
    IconButton(
        onClick = {
            val options = CropImageContractOptions(
                null, CropImageOptions(
                    imageSourceIncludeGallery = true,
                    imageSourceIncludeCamera = false,
                    fixAspectRatio = true,
                    outputCompressQuality = 50,
                )
            )
            launcher.launch(options)
        }
    ) {
        Icon(
            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.camera),
            contentDescription = "Avatar Option Button",
            tint = Color.Gray,
        )
    }
}

@Composable
private fun ThirdPage(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope,
    finalGender: String,
    finalContact: String,
    context: Context,
    bitmap: Bitmap? = null,
    onBitmapChanged: (Bitmap?) -> Unit,
    onBack: (String, String) -> Unit,
    onNextPage: (String, String) -> Unit
) {
    var selectedGender by rememberSaveable { mutableStateOf(finalGender) }
    var contact by rememberSaveable { mutableStateOf(finalContact) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CustomFormWithProfile(
            enabled = selectedGender.isNotEmpty() && contact.isNotEmpty(),
            useBackButton = true,
            context = context,
            bitmap = bitmap,
            onBitmapChanged = onBitmapChanged,
            onBack = {
                onBack(selectedGender, contact)
            },
            onNextPage = {
                onNextPage(selectedGender, contact)
            }
        ) {
            AppInput.Dropdown(
                isRequired = true,
                label = "Gender",
                initialValue = selectedGender,
                dropdownItems = listOf("Male", "Female"),
                placeHolder = "Your Gender",
            ) {
                selectedGender = it
            }
            AppInput.IsDigitOnly(
                isRequired = true,
                imeAction = ImeAction.Done,
                label = "Contact",
                value = contact,
                placeHolder = "Phone Number",
                placeHolderColor = Color.Gray.copy(alpha = .8f),
            ) {
                contact = it
            }
        }
    }
}

@Composable
private fun LastPage(
    isLoading: Boolean = false,
    onNextPage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 15.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            modifier = Modifier.size(198.dp),
            painter = painterResource(R.drawable.checklist_blue),
            contentDescription = null,
        )
        Spacer(Modifier.height(32.dp))
        AppText.Small15(
            text = "Yeay! Biodata Anda berhasil disimpan. Terima kasih sudah melengkapi data Anda!",
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        CustomBerikutnyaButton(
            isLoading = isLoading,
            isCentered = true,
        ) {
            onNextPage()
        }
    }
}

@Composable
private fun CustomFormWithProfile(
    context: Context,
    bitmap: Bitmap? = null,
    useBackButton: Boolean = false,
    enabled: Boolean = false,
    onBitmapChanged: (Bitmap?) -> Unit,
    onBack: () -> Unit = {},
    onNextPage: () -> Unit,
    forms: @Composable () -> Unit,
) {
    val launcher = rememberLauncherForActivityResult(CropImageContract()) {
        onBitmapChanged(MediaUtils.getCroppedImage(context.contentResolver, it))
    }
    if (bitmap != null)
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
        )
    else Image(
        modifier = Modifier.size(100.dp),
        imageVector = ImageVector.vectorResource(id = R.drawable.account_circle),
        contentDescription = null
    )
    IconButton(
        onClick = {
            val options = CropImageContractOptions(
                null, CropImageOptions(
                    imageSourceIncludeGallery = true,
                    imageSourceIncludeCamera = false,
                    fixAspectRatio = true,
                    outputCompressQuality = 50,
                )
            )
            launcher.launch(options)
        }
    ) {
        Icon(
            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.camera),
            contentDescription = "Avatar Option Button",
            tint = Color.Gray,
        )
    }
    Spacer(Modifier.height(32.dp))
    forms()
    Spacer(Modifier.height(32.dp))
    CustomBerikutnyaButton(
        isEnabled = enabled,
        useBackButton = useBackButton,
        onBack = onBack,
    ) {
        onNextPage()
    }
}

// Modified Continue button to support enabled state
@Composable
private fun CustomBerikutnyaButton(
    showLogoutButton: Boolean = false,
    isLoading: Boolean = false,
    useBackButton: Boolean = false,
    isCentered: Boolean = false,
    isEnabled: Boolean = true,
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    onNextPage: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isCentered && !useBackButton) Arrangement.Center else Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (useBackButton) {
            Button(
                modifier = Modifier.width(130.dp),
                onClick = onBack,
                colors = buttonColors(containerColor = AppToscaColor),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                AppText.Small15(
                    text = "Kembali",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.width(20.dp))
        }
        Button(
            modifier = Modifier.width(130.dp),
            onClick = onNextPage,
            enabled = isEnabled,
            colors = buttonColors(
                containerColor = if (isEnabled) AppToscaColor else Color.Gray,
                disabledContainerColor = Color.Gray
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            if (isLoading)
                AppCircularLoading(useSpacer = false)
            else
                AppText.Small15(
                    text = "Lanjutkan",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
        }
    }
    if (showLogoutButton) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = {
                    onLogout()
                }, colors = buttonColors(containerColor = AppDanger),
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

private fun showWarningFlash(
    snackbarHostState: SnackbarHostState,
    coroutineScope: CoroutineScope
) {
    FlashMessageHelper.showWarning(
        snackbarHostState, coroutineScope,
        "Harap lengkapi semua data.",
    )
}