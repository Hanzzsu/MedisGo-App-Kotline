package org.d3ifcool.medisgo.ui.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import com.midtrans.sdk.corekit.core.MidtransSDK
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

@Composable
fun ClientApp(
    showUi: Boolean,
    api: MidtransService,
    midtransSDK: MidtransSDK,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    locationText: String,
) {
    val viewModel: AppViewModel = viewModel()
    val currentUser by viewModel.userFlow.collectAsState()
    val db = Firebase.firestore
    val storage = Firebase.storage
    val auth = FirebaseAuth.getInstance()
    val userRepository = UserRepository(false, db, storage, auth)

    // Add effect to validate user data when currentUser changes
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            // Check if essential user data is missing and fix it
            if (user.uid.isEmpty() || user.email.isNullOrBlank()) {
                Log.w("ClientApp", "User data incomplete, attempting to fix: id=${user.uid}, email=${user.email}")
                userRepository.validateAndFixUserData()
            }
        }
    }

    LaunchedEffect(locationText) {
        Log.d("ClientApp", "location coordinates: $locationText")
    }

    when {
        currentUser == null -> {
            NavGraph(
                modifier = modifier,
                navController = navController,
                userRepository = userRepository,
            )
        }
        showUi -> {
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
                    locationText = locationText,
                )
            }
        }
        else -> {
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
                Scaffold {
                    Column(
                        modifier = Modifier.padding(it).fillMaxSize().padding(16.dp),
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