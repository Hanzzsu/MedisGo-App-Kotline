package org.d3ifcool.medisgo.ui.app

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.firebase.ui.auth.AuthUI
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import com.midtrans.sdk.corekit.core.MidtransSDK
import org.d3ifcool.medisgo.model.AddressResult
import org.d3ifcool.medisgo.navigation.AuthedNavGraph
import org.d3ifcool.medisgo.navigation.NavGraph
import org.d3ifcool.medisgo.network.MidtransService
import org.d3ifcool.medisgo.repository.LocationRepository
import org.d3ifcool.medisgo.repository.PaymentRepository
import org.d3ifcool.medisgosh.component.AppText
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.theme.AppLightBlueColor
import org.d3ifcool.medisgosh.util.ResponseStatus

@Composable
fun ClientApp(
    context: Context,
    showUi: Boolean,
    api: MidtransService,
    midtransSDK: MidtransSDK,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    addressResult: AddressResult,
    authUi: AuthUI,
    onAddressSynced: () -> Unit,
) {
    val viewModel: AppViewModel = viewModel()
    val currentUser by viewModel.userFlow.collectAsState()
    val db = Firebase.firestore
    val storage = Firebase.storage
    val auth = FirebaseAuth.getInstance()
    val userRepository = UserRepository(
        isEmployee = false,
        db = db,
        storage = storage,
        auth = auth,
        context = context,
        authUI = authUi
    )

    // State to track if user synchronization is complete
    var isUserSynced by remember { mutableStateOf(false) }
    var syncError by remember { mutableStateOf<String?>(null) }

    // Effect to ensure user exists in Firestore when currentUser changes
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            Log.d("ClientApp", "User detected: ${user.uid}, email: ${user.email}")

            try {
                val syncResult = userRepository.ensureUserExistsInFirestore()
                when (syncResult) {
                    ResponseStatus.SUCCESS -> {
                        Log.d("ClientApp", "User successfully synced to Firestore")
                        isUserSynced = true
                        syncError = null
                    }

                    ResponseStatus.FAILED -> {
                        Log.e("ClientApp", "User sync failed: ${syncResult.message}")
                        syncError = syncResult.message
                        isUserSynced = false
                    }

                    else -> null
                }
            } catch (e: Exception) {
                Log.e("ClientApp", "Error syncing user to Firestore: ${e.message}", e)
                syncError = e.message
                isUserSynced = false
            }
        } ?: run {
            // Reset sync state when user becomes null
            isUserSynced = false
            syncError = null
        }
    }

    LaunchedEffect(addressResult) {
        Log.d("ClientApp", "fetched location: $addressResult")
    }

    when {
        currentUser == null -> {
            // User not authenticated - show auth screens
            NavGraph(
                modifier = modifier,
                navController = navController,
                userRepository = userRepository,
                authUI = authUi,
            )
        }

        showUi && isUserSynced -> {
            // User authenticated and synced - show main app
            currentUser?.let { user ->
                val orderRepository = OrderRepository(db, auth, user.uid, storage)
                val serviceRepository = ServiceRepository(db, auth, user.uid)
                val locationRepository = LocationRepository(db, auth)
                val paymentRepository = PaymentRepository(db, api)

                AuthedNavGraph(
                    modifier = modifier,
                    navController = navController,
                    currentUser = user,
                    userRepository = userRepository,
                    orderRepository = orderRepository,
                    serviceRepository = serviceRepository,
                    locationRepository = locationRepository,
                    paymentRepository = paymentRepository,
                    midtransSDK = midtransSDK,
                    addressResult = addressResult,
                    onAddressSynced = onAddressSynced,
                )
            }
        }

        currentUser != null && !isUserSynced -> {
            // User authenticated but not synced yet - show loading/syncing state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                AppLightBlueColor
                            )
                        )
                    )
            ) {
                Scaffold { paddingValues ->
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (syncError != null) {
                            AppText.Regular16(
                                text = "Terjadi kesalahan saat menyinkronkan data pengguna: $syncError"
                            )
                        } else {
                            AppText.Regular16(
                                text = "Menyinkronkan data pengguna..."
                            )
                        }
                    }
                }
            }
        }

        else -> {
            // Location permission not granted
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                AppLightBlueColor
                            )
                        )
                    )
            ) {
                Scaffold { paddingValues ->
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        AppText.Regular16(
                            text = "Harap beri izin lokasi untuk menggunakan fitur aplikasi."
                        )
                    }
                }
            }
        }
    }
}