package org.d3ifcool.medisgo.ui.order

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat.startActivity
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseUser
import com.midtrans.sdk.corekit.core.MidtransSDK
import org.d3ifcool.medisgo.R
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.component.AppTopBar
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.ui.theme.AppGrayColor
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus

@Composable
fun OrderPaymentScreen(
    modifier: Modifier = Modifier,
    user: FirebaseUser,
    midtransSDK: MidtransSDK,
    navController: NavHostController,
    viewModel: OrderPaymentViewModel,
    topPadding: Dp,
    bottomPadding: Dp,
) {
    val context = LocalContext.current

    val fetchedData by viewModel.oldOrder
    val isModified by viewModel.isModified
    val token by viewModel.token
    val submitStatus by viewModel.submitStatus
    var imageLoadStatus by remember { mutableStateOf(ResponseStatus.IDLE) }

    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(isModified) {
        if (isModified) {
            FlashMessageHelper.showSuccess(
                snackbarHostState, coroutineScope,
                "Informasi: Terjadi perubahan terhadap data."
            )
            viewModel.confirmChanges()
        }
    }

    LaunchedEffect(token) {
        token?.let {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://app.sandbox.midtrans.com/snap/v2/vtweb/${token}")
            )
            startActivity(context, browserIntent, null)
        }
    }

    AppContainer.Default(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 56.dp)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 24.dp,
                            vertical = 45.dp
                        ),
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
            }
            item {
                Spacer(Modifier.height(15.dp))
                AppText.Large24(
                    modifier = Modifier.fillMaxWidth(),
                    text = "Pesanan Saya",
                    fontWeight = FontWeight.Bold,
                    color = AppGrayColor,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(32.dp))
            }
            item {
                fetchedData?.let {
                    Box() {
                        PatientOrderCard(
                            isSubmitPaymentDisabled = !token.isNullOrEmpty(),
                            submissionStatus = submitStatus,
                            order = it,
                            onCancelOrder = {},
                            onSubmitPayment = {
                                if (it.token.isNullOrEmpty())
                                    viewModel.onCheckout(it.id ?: "", 95000, user.email ?: "")
                                else
                                    viewModel.registerAvailableToken(it.token ?: "")
                            },
                            showOutline = false,
                            bottomPadding = bottomPadding,
                            onMarkAsDone = {},
                            onArrived = {},
                            snackbarHostState = snackbarHostState,
                            coroutineScope = coroutineScope,
                            onNavigateMap = {},
                        )
                    }
                    Spacer(Modifier.height(bottomPadding))
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SnapWebView(snapToken: String) {
    val context = LocalContext.current
    val url = "https://app.sandbox.midtrans.com/snap/v2/vtweb/$snapToken"

    AndroidView(
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                loadUrl(url)
            }
        },
        update = {
            it.loadUrl(url)
        }
    )
}
