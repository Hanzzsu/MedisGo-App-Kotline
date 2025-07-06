package org.d3ifcool.medisgo.navigation

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.abidzakly.essentials.geolocation.AddressResult
import com.abidzakly.essentials.geolocation.NominatimHelperClient
import com.google.firebase.auth.FirebaseUser
import com.midtrans.sdk.corekit.core.MidtransSDK
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.repository.LocationRepository
import org.d3ifcool.medisgo.repository.PaymentRepository
import org.d3ifcool.medisgo.ui.component.FullScreenMapPage
import org.d3ifcool.medisgo.ui.component.ReadOnlyMapScreen
import org.d3ifcool.medisgo.ui.component.TestFullMapScreen
import org.d3ifcool.medisgo.ui.order.OrderPaymentScreen
import org.d3ifcool.medisgo.ui.order.OrderPaymentViewModel
import org.d3ifcool.medisgo.ui.order.OrderScreen
import org.d3ifcool.medisgo.ui.order.OrderViewModel
import org.d3ifcool.medisgo.ui.profile.ProfileScreen
import org.d3ifcool.medisgo.ui.profile.ProfileViewModel
import org.d3ifcool.medisgo.ui.service.FillOrderScreen
import org.d3ifcool.medisgo.ui.service.FillOrderViewModel
import org.d3ifcool.medisgo.ui.service.ServiceDetailScreen
import org.d3ifcool.medisgo.ui.service.ServiceDetailViewModel
import org.d3ifcool.medisgo.ui.service.ServiceListScreen
import org.d3ifcool.medisgo.ui.service.ServiceListViewModel
import org.d3ifcool.medisgo.util.ViewModelFactory
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.navigation.KEY_ID_ORDER
import org.d3ifcool.medisgosh.navigation.KEY_ID_SERVICE
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.home.HomeScreen
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState

// Custom Saver for AddressResult
val AddressResultSaver = Saver<AddressResult?, Map<String, Any?>>(
    save = { addressResult ->
        if (addressResult != null) {
            mapOf(
                "name" to addressResult.name,
                "displayName" to addressResult.displayName,
                "latitude" to addressResult.latitude,
                "longitude" to addressResult.longitude
            )
        } else {
            emptyMap()
        }
    },
    restore = { savedMap ->
        if (savedMap.isEmpty()) {
            null
        } else {
            AddressResult(
                name = savedMap["name"] as String,
                displayName = savedMap["displayName"] as String,
                latitude = savedMap["latitude"] as Double,
                longitude = savedMap["longitude"] as Double
            )
        }
    }
)

@Composable
fun AuthedNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    currentUser: FirebaseUser?,
    userRepository: UserRepository,
    orderRepository: OrderRepository,
    serviceRepository: ServiceRepository,
    locationRepository: LocationRepository,
    paymentRepository: PaymentRepository,
    midtransSDK: MidtransSDK,
    nominatimHelper: NominatimHelperClient,
) {
    val context = LocalContext.current
    var isHideTopBar by remember { mutableStateOf(false) }
    var isHideBottomBar by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Use custom saver for AddressResult
    var addressResult by rememberSaveable(stateSaver = AddressResultSaver) {
        mutableStateOf<AddressResult?>(null)
    }

    // Use custom saver for AddressResult
    var selectedOrderAddressResult by rememberSaveable(stateSaver = AddressResultSaver) {
        mutableStateOf<AddressResult?>(null)
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val onAddressSynced = {
        if (hasPermission) {
            // Request location permission using a Compose function
            addressResult = AddressResult(
                name = "Loading...",
                displayName = "Loading...",
                latitude = 0.0,
                longitude = 0.0,
            )
            coroutineScope.launch {
                val result = nominatimHelper.getCurrentLocationAddress()
                result.onSuccess { address ->
                    addressResult = AddressResult(
                        name = address.name,
                        displayName = address.displayName,
                        latitude = address.latitude,
                        longitude = address.longitude,
                    )
                }
                result.onFailure { exception ->
                    Log.e("ServiceListScreen", "Error: $exception", exception)
                }
            }
        }
    }

    val factory =
        ViewModelFactory(
            app = context.applicationContext as Application,
            uid = currentUser!!.uid,
            userRepository = userRepository,
            orderRepository = orderRepository,
            serviceRepository = serviceRepository,
            locationRepository = locationRepository,
            paymentRepository = paymentRepository,
        )
    var useFab by remember { mutableStateOf(false) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = rememberSnackbarHostState()

    AppContainer.WithBottomBar(
        snackbarHost = {
            FlashMessageHelper.FlashMessageHost(
                snackbarHostState,
            )
        },
        useFab = useFab,
        isEmployee = false,
        isHideBottomBar = isHideBottomBar,
        navController = navController,
        modifier = modifier,
    ) { innerPadding ->
        LaunchedEffect(navBackStackEntry) {
            val route = currentDestination?.route

            useFab = listOf(
                Screen.General.Home.route,
                Screen.Client.ServiceList.route,
            ).contains(route)
        }
        NavHost(
            navController = navController,
            startDestination = Screen.General.ROUTE
        ) {
            navigation(
                route = Screen.General.ROUTE,
                startDestination = Screen.General.Home.route
            ) {
                composable(Screen.General.Home.route) {
                    isHideTopBar = false
                    isHideBottomBar = false

                    HomeScreen(
                        modifier = Modifier.padding(innerPadding),
                        isEmployee = false,
                        user = currentUser,
                        navController = navController
                    ) {
                        AppHelper.navigate(navController, Screen.Client.ROUTE)
                    }
                }
                composable(Screen.General.Profile.route) {
                    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
//
                    ProfileScreen(
                        navController = navController,
                        modifier = Modifier,
                        user = currentUser,
                        viewModel = profileViewModel,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                    )
                }
            }
            navigation(
                route = Screen.Client.ROUTE,
                startDestination = Screen.Client.ServiceList.route
            ) {
                composable(
                    Screen.Client.ServiceList.route,
                ) {
                    val serviceListViewModel: ServiceListViewModel = viewModel(factory = factory)
                    ServiceListScreen(
                        modifier = Modifier,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        user = currentUser,
                        viewModel = serviceListViewModel,
                        locationVm = viewModel(factory = factory),
                        navController = navController,
                        addressResult = addressResult,
                        hasPermission = hasPermission,
                        onAddressSynced = {
                            onAddressSynced()
                        },
                        onPermissionChanged = {
                            hasPermission = it
                        }
                    )
                }
                composable(
                    Screen.Client.ServiceDetail.route,
                    arguments = listOf(
                        navArgument(KEY_ID_SERVICE) {
                            type = NavType.StringType
                        },
                    )
                ) {
                    val id = it.arguments?.getString(KEY_ID_SERVICE)
                    val newFactory =
                        ViewModelFactory(serviceRepository = serviceRepository, doctorId = id)
                    val viewModel: ServiceDetailViewModel = viewModel(factory = newFactory)
                    ServiceDetailScreen(
                        modifier = Modifier,
                        navController = navController,
                        viewModel = viewModel,
                        user = currentUser,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                    )
                }
                composable(
                    Screen.Client.FillOrder.route,
                    arguments = listOf(
                        navArgument(KEY_ID_SERVICE) {
                            type = NavType.StringType
                        },
                    )
                ) {
                    val id = it.arguments?.getString(KEY_ID_SERVICE)
                    val newFactory = ViewModelFactory(
                        doctorId = id,
                        orderRepository = orderRepository,
                        userRepository = userRepository,
                    )
                    val viewModel: FillOrderViewModel = viewModel(factory = newFactory)
                    FillOrderScreen(
                        modifier = Modifier,
                        navController = navController,
                        viewModel = viewModel,
                        user = currentUser,
                        addressResult = addressResult,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                    )
                }
                composable(
                    route = Screen.Client.Orders.route,
                    deepLinks = listOf(navDeepLink { uriPattern = "medisgoapp://payment-finish" })
                ) {
                    isHideTopBar = false
                    isHideBottomBar = false
                    val orderViewModel: OrderViewModel = viewModel(factory = factory)
                    OrderScreen(
                        modifier = Modifier,
                        user = currentUser,
                        navController = navController,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        viewModel = orderViewModel,
                    ) {
                        selectedOrderAddressResult = it
                        navController.navigate(Screen.Map.ReadOnly.route)
                    }
                }
                composable(
                    Screen.Client.OrderDetail.route,
                    arguments = listOf(
                        navArgument(KEY_ID_ORDER) {
                            type = NavType.StringType
                        },
                    )
                ) {
                    val id = it.arguments?.getString(KEY_ID_ORDER)
                    isHideTopBar = false
                    isHideBottomBar = false
                    val newFactory = ViewModelFactory(
                        orderId = id,
                        orderRepository = orderRepository,
                        paymentRepository = paymentRepository,
                    )
                    Log.d("AuthedNav", "orderID: $id")
                    val viewModel: OrderPaymentViewModel = viewModel(factory = newFactory)
                    OrderPaymentScreen(
                        modifier = Modifier,
                        user = currentUser,
                        midtransSDK = midtransSDK,
                        navController = navController,
                        topPadding = innerPadding.calculateTopPadding(),
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        viewModel = viewModel,
                    )
                }
            }
            navigation(
                route = Screen.Map.ROUTE,
                startDestination = Screen.Map.Fullscreen.route
            ) {
                composable(
                    Screen.Map.Fullscreen.route,
                ) {
                    isHideTopBar = true
                    isHideBottomBar = true
                    TestFullMapScreen(
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        context = context,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onLocationSelected = {
                            addressResult = it
                        },
                        initialAddress = addressResult
                    )
                }
                composable(
                    Screen.Map.ReadOnly.route,
                ) {
                    isHideTopBar = true
                    isHideBottomBar = true
                    ReadOnlyMapScreen(
                        context = context,
                        addressResult = selectedOrderAddressResult!!,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}