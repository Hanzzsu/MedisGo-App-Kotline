package org.d3ifcool.medisgotm.ui.register

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AdlamDisplay
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppTypography
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.MedicalSpecialist
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgotm.R

@Composable
fun DoctorRegisterScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: DoctorRegisterViewModel,
    userId: String? = null,
    onVerifyRegistration: () -> Unit = {},
    onSignIn: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()

    // Initialize edit mode if userId is provided
    LaunchedEffect(userId) {
        if (!userId.isNullOrBlank() && !uiState.isEditMode) {
            viewModel.initializeForEdit(userId)
        }
    }

    LaunchedEffect(Unit) {
        val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
        savedStateHandle?.getLiveData<Boolean>("terms_accepted")?.observeForever { accepted ->
            if (accepted != null) {
                viewModel.setState(uiState.copy(isChecked = accepted))
                savedStateHandle.remove<Boolean>("terms_accepted")
            }
        }
    }

    LaunchedEffect(uiState.status) {
        when (uiState.status) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    uiState.status.message ?: if (uiState.isEditMode) "Data berhasil diperbarui" else "Berhasil",
                )
                viewModel.resetStatus()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    uiState.status.message ?: "Gagal",
                )
                viewModel.resetStatus()
            }

            else -> null
        }
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        modifier = Modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 54.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Image(
                    painter = painterResource(org.d3ifcool.medisgosh.R.drawable.app_logo_big),
                    contentDescription = null,
                )
                Spacer(Modifier.height(56.dp))
                AppText.Regular16(
                    modifier = Modifier.fillMaxWidth(),
                    text = if (uiState.isEditMode) "Edit Data Tenaga Medis" else "Daftar sebagai Tenaga Medis",
                    fontFamily = AdlamDisplay,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                AppInput.Default(
                    isTextOnly = true,
                    testTag = "fullnameField",
                    isError = uiState.usernameError,
                    value = uiState.username,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(org.d3ifcool.medisgosh.R.drawable.person_hand_up),
                            contentDescription = null,
                            tint = Color.Gray
                        )
                    },
                    placeHolder = "Your Full Name",
                    imeAction = ImeAction.Next,
                    placeHolderColor = Color.Gray.copy(alpha = .8f),
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.None
                ) {
                    viewModel.setState(uiState.copy(username = it))
                }
                Spacer(Modifier.height(8.dp))
                AppInput.Default(
                    isEmail = true,
                    imeAction = ImeAction.Next,
                    capitalization = KeyboardCapitalization.None,
                    testTag = "emailField",
                    isError = uiState.emailError,
                    value = uiState.email,
                    enabled = !uiState.isEditMode, // Disable email editing in edit mode
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = if (uiState.isEditMode) Color.Gray.copy(alpha = 0.5f) else Color.Gray
                        )
                    },
                    placeHolder = "Email",
                    placeHolderColor = Color.Gray.copy(alpha = .8f),
                    keyboardType = KeyboardType.Email
                ) {
                    if (!uiState.isEditMode) {
                        viewModel.setState(uiState.copy(email = it))
                    }
                }
                Spacer(Modifier.height(8.dp))
                AppInput.IsDigitOnly(
                    paddingGap = 8.dp,
                    imeAction = ImeAction.Next,
                    testTag = "strField",
                    isError = uiState.strNumberError,
                    value = uiState.strNumber,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.str_illust),
                            contentDescription = null,
                            tint = Color.Unspecified,
                        )
                    },
                    placeHolder = "Nomor STR",
                    placeHolderColor = Color.Gray.copy(alpha = .8f),
                ) {
                    viewModel.setState(uiState.copy(strNumber = it))
                }
                AppInput.Default(
                    imeAction = ImeAction.Next,
                    testTag = "bankField",
                    isError = uiState.bankError,
                    value = uiState.bank,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.bank_illust),
                            contentDescription = null,
                            tint = Color.Unspecified,
                        )
                    },
                    placeHolder = "Jenis Bank",
                    placeHolderColor = Color.Gray.copy(alpha = .8f),
                ) {
                    viewModel.setState(uiState.copy(bank = it))
                }
                Spacer(Modifier.height(8.dp))
                AppInput.IsDigitOnly(
                    paddingGap = 8.dp,
                    imeAction = ImeAction.Next,
                    testTag = "bankRefField",
                    isError = uiState.bankRefError,
                    value = uiState.bankRef,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.bankref_illust),
                            contentDescription = null,
                            tint = Color.Unspecified,
                        )
                    },
                    placeHolder = "Nomor Rekening",
                    placeHolderColor = Color.Gray.copy(alpha = .8f),
                ) {
                    viewModel.setState(uiState.copy(bankRef = it))
                }
                AppInput.Dropdown(
                    paddingGap = 8.dp,
                    testTag = "roleField",
                    initialValue = uiState.roleType?.displayName,
                    dropdownItems = MedicalSpecialist.entries.map { it.displayName }.toList(),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.role_illust),
                            contentDescription = null,
                            tint = Color.Unspecified,
                        )
                    },
                    placeHolder = "Peran Tenaga Medis",
                ) { item ->
                    val selectedRole =
                        MedicalSpecialist.entries.find { it.displayName == item }
                    viewModel.setState(uiState.copy(roleType = selectedRole))
                }

                // Show password field only in register mode or if user wants to change password in edit mode
                if (!uiState.isEditMode || uiState.password.isNotEmpty()) {
                    AppInput.Default(
                        capitalization = KeyboardCapitalization.None,
                        imeAction = ImeAction.Done,
                        testTag = "passwordField",
                        isError = uiState.passwordError,
                        isPassword = true,
                        value = uiState.password,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color.Gray
                            )
                        },
                        placeHolder = if (uiState.isEditMode) "New Password (optional)" else "Password",
                        placeHolderColor = Color.Gray.copy(alpha = .8f),
                    ) {
                        viewModel.setState(uiState.copy(password = it))
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Show terms and conditions section only in register mode
                if (!uiState.isEditMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val annotatedText = buildAnnotatedString {
                            append("I agree to the ")

                            pushStringAnnotation(tag = "TERMS", annotation = "TERMS")
                            withStyle(style = SpanStyle(color = Color.Blue)) {
                                append("Terms")
                            }
                            pop()

                            append(" of Service and ")

                            pushStringAnnotation(tag = "PRIVACY", annotation = "PRIVACY")
                            withStyle(style = SpanStyle(color = Color.Blue)) {
                                append("Privacy")
                            }
                            pop()

                            append(" & ")

                            pushStringAnnotation(tag = "SECURITY", annotation = "SECURITY")
                            withStyle(style = SpanStyle(color = Color.Blue)) {
                                append("Security")
                            }
                            pop()

                            append(" Policy.")
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White)
                                .size(20.dp)
                        ) {
                            Checkbox(
                                checked = uiState.isChecked,
                                onCheckedChange = null, // Make it non-clickable
                                enabled = false, // Disable interaction
                                colors = CheckboxDefaults.colors(
                                    checkedColor = if (uiState.isChecked) AppToscaColor else Color.White,
                                    uncheckedColor = Color.White,
                                    checkmarkColor = Color.White,
                                    disabledCheckedColor = if (uiState.isChecked) AppToscaColor else Color.White,
                                    disabledUncheckedColor = Color.White
                                ),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    navController.navigate(Screen.Auth.TermsService.route)
                                },
                        ) {
                            AppText.Small15Annotated(
                                text = annotatedText
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                Button(
                    enabled = uiState.status != ResponseStatus.LOADING,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (!uiState.isEditMode && !uiState.isChecked) {
                            coroutineScope.launch {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Harap setujui S&K terlebih dahulu",
                                )
                            }
                        } else if (uiState.email.isEmpty()) {
                            coroutineScope.launch {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Pastikan anda telah mengisi data yang diperlukan."
                                )
                            }
                            viewModel.setState(uiState.copy(emailError = true))
                        } else if (!uiState.email.contains("@") || !uiState.email.contains(".")) {
                            coroutineScope.launch {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Pastikan format email sudah benar."
                                )
                            }
                            viewModel.setState(uiState.copy(emailError = true))
                        } else if (!viewModel.isFormValid()) {
                            coroutineScope.launch {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Pastikan anda mengisi seluruh data yang diperlukan."
                                )
                            }
                        } else if (uiState.strNumber.length < 15) {
                            coroutineScope.launch {
                                FlashMessageHelper.showWarning(
                                    snackbarHostState, coroutineScope,
                                    "Nomor STR setidaknya harus memiliki 15 digit"
                                )
                            }
                            viewModel.setState(uiState.copy(strNumberError = true))
                        } else {
                            if (!AppHelper.isInternetAvailable(context)) {
                                coroutineScope.launch {
                                    FlashMessageHelper.showWarning(
                                        snackbarHostState, coroutineScope,
                                        "Internet tidak tersedia."
                                    )
                                }
                            } else {
                                viewModel.signUp()
                            }
                        }
                    },
                    colors = buttonColors(containerColor = AppToscaColor),
                    shape = RoundedCornerShape(8.dp),
                    elevation = buttonElevation(defaultElevation = 5.dp)
                ) {
                    if (uiState.status == ResponseStatus.LOADING)
                        AppCircularLoading(useSpacer = false)
                    else
                        AppText.Small15(
                            text = if (uiState.isEditMode) "Update Data" else "Sign Up",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                }

                // Show registration status check section only in register mode
                if (!uiState.isEditMode) {
                    Spacer(Modifier.height(16.dp))
                    ClickableText(
                        modifier = Modifier.fillMaxWidth(),
                        text = AnnotatedString(
                            text = "Check Registration Status",
                        ),
                        style = AppTypography.copy(
                            fontSize = 15.sp,
                            color = AppToscaColor,
                            textAlign = TextAlign.Center
                        )
                    ) {
                        onVerifyRegistration()
                    }
                    AppText.Small12(
                        modifier = Modifier.padding(top = 4.dp),
                        text = "Already registered? Check if your application has been approved",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(29.dp))
                    val contract = FirebaseAuthUIActivityResultContract()
                    val launcher = rememberLauncherForActivityResult(contract) { result ->
                        if (result.resultCode == Activity.RESULT_OK) {
                            // Firebase Authentication successful
                            FlashMessageHelper.showSuccess(
                                snackbarHostState, coroutineScope,
                                "Login Berhasil!",
                            )
                            viewModel.handleSignInResult()
                        } else {
                            // Handle sign-in failure
                            FlashMessageHelper.showError(
                                snackbarHostState, coroutineScope,
                                "Login Gagal.",
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppText.Small15(
                            text = "Have an Account already? ",
                            color = Color.Black.copy(alpha = .6f)
                        )
                        Spacer(Modifier.width(4.dp))
                        ClickableText(
                            text = AnnotatedString(
                                text = "Sign In",
                            ),
                            style = AppTypography.copy(fontSize = 15.sp, color = AppBlueColor)
                        ) {
                            onSignIn()
                        }
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    ClickableText(
                        modifier = Modifier.fillMaxWidth(),
                        text = AnnotatedString(
                            text = "Back to Sign In",
                        ),
                        style = AppTypography.copy(fontSize = 15.sp, color = AppBlueColor)
                    ) {
                        onSignIn()
                    }
                }
            }
        }
    }
}