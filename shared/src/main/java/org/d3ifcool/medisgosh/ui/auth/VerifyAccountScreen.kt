package org.d3ifcool.medisgosh.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.component.AppCircularLoading
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppInput
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.ui.theme.AppBlueColor
import org.d3ifcool.medisgosh.ui.theme.AppDarkToscaColor
import org.d3ifcool.medisgosh.ui.theme.AppTypography
import org.d3ifcool.medisgosh.util.AccountStatus
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus

@Composable
fun VerifyAccountScreen(
    modifier: Modifier = Modifier,
    isEmployee: Boolean,
    viewModel: VerifyAccountViewModel,
    onBackToSignUp: () -> Unit = {},
    onBackToSignIn: () -> Unit,
    onNavigateToEditData: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val status by viewModel.status
    val accountCheckStatus by viewModel.accountCheckStatus
    val userAccountStatus by viewModel.userAccountStatus

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var showAccountStatus by remember { mutableStateOf(false) }

    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(status) {
        when (status) {
            ResponseStatus.SUCCESS -> {
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    status.message ?: "-"
                )
//                delay(2000)
//                viewModel.resetStatus()
//                onSubmitSuccess()
            }

            ResponseStatus.FAILED -> {
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    status.message ?: "-"
                )
                viewModel.resetStatus()
            }

            else -> null
        }
    }

    LaunchedEffect(accountCheckStatus) {
        when (accountCheckStatus) {
            ResponseStatus.SUCCESS -> {
                showAccountStatus = true
                FlashMessageHelper.showSuccess(
                    snackbarHostState, coroutineScope,
                    "Account status retrieved successfully"
                )
            }

            ResponseStatus.FAILED -> {
                showAccountStatus = false
                FlashMessageHelper.showError(
                    snackbarHostState, coroutineScope,
                    accountCheckStatus.message ?: "Failed to check account status"
                )
            }

            else -> null
        }
    }

    LaunchedEffect(Unit) {
        FlashMessageHelper.showSuccess(
            snackbarHostState, coroutineScope,
            "Menggunakan format @gmail.com"
        )
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 54.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.app_logo_big),
                contentDescription = null,
            )
            Spacer(Modifier.height(56.dp))

            AppInput.Default(
                isEmail = true,
                capitalization = KeyboardCapitalization.None,
                testTag = "emailField",
                isError = emailError,
                value = email,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Mail,
                        contentDescription = null,
                        tint = Color.Gray
                    )
                },
                placeHolder = "Email",
                placeHolderColor = Color.Gray.copy(alpha = .8f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppBlueColor,
                    unfocusedBorderColor = AppBlueColor
                ),
                keyboardType = KeyboardType.Email
            ) {
                email = it
                emailError = false
                showAccountStatus = false
                viewModel.resetAccountCheckStatus()
            }

            Spacer(Modifier.height(16.dp))

            // Check Account Status Button
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (email.isEmpty()) {
                        coroutineScope.launch {
                            FlashMessageHelper.showWarning(
                                snackbarHostState, coroutineScope,
                                "Please enter your email address."
                            )
                        }
                        emailError = true
                    } else if (!email.contains("@") || !email.contains(".")) {
                        coroutineScope.launch {
                            FlashMessageHelper.showWarning(
                                snackbarHostState, coroutineScope,
                                "Please enter a valid email format."
                            )
                        }
                        emailError = true
                    } else {
                        emailError = false
                        viewModel.checkAccountStatus(email)
                    }
                },
                colors = buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = AppBlueColor
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (accountCheckStatus == ResponseStatus.LOADING) {
                    AppCircularLoading(color = AppBlueColor)
                    Spacer(Modifier.width(8.dp))
                }
                AppText.Small15(
                    text = "Check Account Status",
                    color = AppBlueColor,
                    fontWeight = FontWeight.Medium
                )
            }

            // Account Status Display
            if (showAccountStatus && userAccountStatus != null) {
                Spacer(Modifier.height(16.dp))
                AccountStatusCard(
                    user = userAccountStatus!!,
                    onEditData = { onNavigateToEditData(userAccountStatus!!.id ?: "") }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (!isEmployee) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClickableText(
                        text = AnnotatedString(
                            text = "Back to Sign In",
                        ),
                        style = AppTypography.copy(fontSize = 15.sp, color = AppBlueColor)
                    ) {
                        onBackToSignIn()
                    }
                    Spacer(Modifier.width(8.dp))
                    VerticalDivider(
                        modifier = Modifier.height(16.dp),
                        thickness = 2.dp,
                        color = Color.Black
                    )
                    Spacer(Modifier.width(8.dp))
                    ClickableText(
                        text = AnnotatedString(
                            text = "Back to Sign Up",
                        ),
                        style = AppTypography.copy(fontSize = 15.sp, color = AppBlueColor)
                    ) {
                        onBackToSignUp()
                    }
                }
            } else {
                ClickableText(
                    modifier = Modifier.fillMaxWidth(),
                    text = AnnotatedString(
                        text = "Back to Sign In",
                    ),
                    style = AppTypography.copy(fontSize = 15.sp, color = AppBlueColor, textAlign = TextAlign.Center)
                ) {
                    onBackToSignIn()
                }
            }

            Spacer(Modifier.height(26.dp))

            Image(
                modifier = Modifier.size(280.dp),
                painter = painterResource(R.drawable.doctor_holding_stuff),
                contentDescription = null,
            )
        }
    }
}

@Composable
private fun AccountStatusCard(
    user: User,
    onEditData: () -> Unit
) {
    val (statusColor, statusIcon, statusText) = when (user.confirmation) {
        AccountStatus.PENDING -> Triple(
            Color(0xFFFF9800),
            Icons.Default.HourglassEmpty,
            "Account Pending Approval"
        )
        AccountStatus.ACCEPTED -> Triple(
            Color(0xFF4CAF50),
            Icons.Default.CheckCircle,
            "Account Approved"
        )
        AccountStatus.REJECTED -> Triple(
            Color(0xFFF44336),
            Icons.Default.Error,
            "Account Rejected"
        )
        AccountStatus.REVISE -> Triple(
            Color(0xFFFF5722),
            Icons.Default.Warning,
            "Account Needs Revision"
        )
        else -> Triple(
            Color.Gray,
            Icons.Default.HourglassEmpty,
            "Status Unknown"
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                AppText.Small15(
                    text = statusText,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))

            AppText.Small14(
                text = "Account: ${user.email}",
                color = Color.Gray
            )

            // Show note for rejected accounts
            if (user.confirmation == AccountStatus.REJECTED && !user.note.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF44336).copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        AppText.Small14(
                            text = "Rejection Reason:",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF44336)
                        )
                        Spacer(Modifier.height(4.dp))
                        AppText.Small14(
                            text = user.note!!,
                            color = Color(0xFFF44336)
                        )
                    }
                }
            }

            // Show revise note and edit button for revise status
            if (user.confirmation == AccountStatus.REVISE) {
                if (!user.reviseNote.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFF5722).copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            AppText.Small14(
                                text = "Revision Required:",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF5722)
                            )
                            Spacer(Modifier.height(4.dp))
                            AppText.Small14(
                                text = user.reviseNote!!,
                                color = Color(0xFFFF5722)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = onEditData,
                    colors = buttonColors(containerColor = Color(0xFFFF5722)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppText.Small15(
                        text = "Edit Account Data",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
