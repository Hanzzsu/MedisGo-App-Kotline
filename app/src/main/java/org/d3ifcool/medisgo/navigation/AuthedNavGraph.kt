package org.d3ifcool.medisgo.navigation

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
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
import org.d3ifcool.medisgo.ui.component.MapPickerScreen
import org.d3ifcool.medisgo.ui.order.OrderPaymentScreen
import org.d3ifcool.medisgo.ui.order.OrderPaymentViewModel
import org.d3ifcool.medisgo.ui.order.PatientOrderScreen
import org.d3ifcool.medisgo.ui.order.OrderViewModel
import org.d3ifcool.medisgo.ui.profile.ClientProfileScreen
import org.d3ifcool.medisgo.ui.profile.ProfileViewModel
import org.d3ifcool.medisgo.ui.service.AddressConfirmationDialog
import org.d3ifcool.medisgo.ui.service.FillOrderScreen
import org.d3ifcool.medisgo.ui.service.FillOrderViewModel
import org.d3ifcool.medisgo.ui.service.ServiceDetailScreen
import org.d3ifcool.medisgo.ui.service.ServiceDetailViewModel
import org.d3ifcool.medisgo.ui.service.ServiceListScreen
import org.d3ifcool.medisgo.ui.service.ServiceListViewModel
import org.d3ifcool.medisgo.ui.view_doctor.ReadOnlyMapScreen
import org.d3ifcool.medisgo.util.ViewModelFactory
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.component.AppPopUp
import org.d3ifcool.medisgosh.navigation.KEY_ID_ORDER
import org.d3ifcool.medisgosh.navigation.KEY_ID_SERVICE
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.SharedUtil.LocalSnackbarHostState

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

// Data class to define bar visibility configuration for each screen
data class BarVisibilityConfig(
    val hideTopBar: Boolean = false,
    val hideBottomBar: Boolean = false,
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
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var showAddressConfirmationDialog by remember { mutableStateOf(false to "") }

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

    // Address confirmation dialog before proceeding to fill order
    if (showAddressConfirmationDialog.first) {
        AddressConfirmationDialog(
            addressResult = addressResult,
            onConfirm = {
                showAddressConfirmationDialog.second?.let { orderId ->
                    navController.navigate(
                        Screen.Client.FillOrder.withData(id = orderId)
                    )
                }
                showAddressConfirmationDialog = false to ""
            },
            onDismiss = {
                showAddressConfirmationDialog = false to ""
            },
            onChangeAddress = {
                showAddressConfirmationDialog = false to ""
                navController.navigate(Screen.General.Fullscreen.route)
            }
        )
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
            coroutineScope.launch {
                userRepository.signOut()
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

    // Define bar visibility configuration for each screen
    val getBarVisibilityConfig: (String?) -> BarVisibilityConfig = { route ->
        when (route) {
            // General screens - show both bars
            Screen.General.Profile.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = false
            )

            // Client screens - show both bars
            Screen.Client.ServiceList.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = false
            )

            Screen.Client.ServiceDetail.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = true,
            )

            Screen.Client.FillOrder.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = true,
            )

            Screen.Client.Orders.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = false
            )

            Screen.Client.OrderDetail.route -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = false
            )

            // Map screens - hide both bars for fullscreen experience
            Screen.General.Fullscreen.route -> BarVisibilityConfig(
                hideTopBar = true,
                hideBottomBar = true
            )

            Screen.General.ReadOnly.route -> BarVisibilityConfig(
                hideTopBar = true,
                hideBottomBar = true
            )

            // Default configuration
            else -> BarVisibilityConfig(
                hideTopBar = false,
                hideBottomBar = false
            )
        }
    }

    // Screens that show bottom bar (use slide animations)
    val bottomBarScreens = setOf(
        Screen.General.Profile.route,
        Screen.Client.ServiceList.route,
        Screen.Client.Orders.route,
        Screen.Client.OrderDetail.route
    )

    // Function to determine if screen shows bottom bar
    val showsBottomBar: (String?) -> Boolean = { route ->
        bottomBarScreens.contains(route)
    }

    // Custom animation specs
    val slideAnimationSpec = tween<IntOffset>(400)
    val zoomAnimationSpec = tween<Float>(300)

    // Update bar visibility based on current route
    LaunchedEffect(navBackStackEntry) {
        val route = currentDestination?.route
        val config = getBarVisibilityConfig(route)

        isHideTopBar = config.hideTopBar
        isHideBottomBar = config.hideBottomBar

        // Update FAB visibility
        useFab = listOf(
            Screen.Client.ServiceList.route,
        ).contains(route)

        Log.d(
            "AuthedNavGraph",
            "Route: $route, TopBar: ${config.hideTopBar}, BottomBar: ${config.hideBottomBar}"
        )
    }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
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

            NavHost(
                navController = navController,
                startDestination = Screen.Client.ROUTE,
                // Dynamic animations based on target destination
                enterTransition = {
                    val targetRoute = targetState.destination.route
                    if (showsBottomBar(targetRoute)) {
                        // Slide from right for bottom bar screens
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> fullWidth },
                            animationSpec = slideAnimationSpec
                        ) + fadeIn(animationSpec = tween(200))
                    } else {
                        // Zoom in for non-bottom bar screens
                        scaleIn(
                            initialScale = 0.8f,
                            animationSpec = zoomAnimationSpec
                        ) + fadeIn(animationSpec = zoomAnimationSpec)
                    }
                },
                exitTransition = {
                    val targetRoute = targetState.destination.route
                    if (showsBottomBar(initialState.destination.route)) {
                        // Slide to left when exiting from bottom bar screens
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> -fullWidth },
                            animationSpec = slideAnimationSpec
                        ) + fadeOut(animationSpec = tween(200))
                    } else {
                        // Zoom out for non-bottom bar screens
                        scaleOut(
                            targetScale = 1.2f,
                            animationSpec = zoomAnimationSpec
                        ) + fadeOut(animationSpec = zoomAnimationSpec)
                    }
                },
                popEnterTransition = {
                    val targetRoute = targetState.destination.route
                    if (showsBottomBar(targetRoute)) {
                        // Slide from left when returning to bottom bar screens
                        slideInHorizontally(
                            initialOffsetX = { fullWidth -> -fullWidth },
                            animationSpec = slideAnimationSpec
                        ) + fadeIn(animationSpec = tween(200))
                    } else {
                        // Zoom in for non-bottom bar screens
                        scaleIn(
                            initialScale = 1.2f,
                            animationSpec = zoomAnimationSpec
                        ) + fadeIn(animationSpec = zoomAnimationSpec)
                    }
                },
                popExitTransition = {
                    if (showsBottomBar(initialState.destination.route)) {
                        // Slide to right when popping from bottom bar screens
                        slideOutHorizontally(
                            targetOffsetX = { fullWidth -> fullWidth },
                            animationSpec = slideAnimationSpec
                        ) + fadeOut(animationSpec = tween(200))
                    } else {
                        // Zoom out for non-bottom bar screens
                        scaleOut(
                            targetScale = 0.8f,
                            animationSpec = zoomAnimationSpec
                        ) + fadeOut(animationSpec = zoomAnimationSpec)
                    }
                }
            ) {
                navigation(
                    route = Screen.General.ROUTE,
                    startDestination = Screen.General.Profile.route
                ) {
                    composable(Screen.General.Profile.route) {
                        val profileViewModel: ProfileViewModel = viewModel(factory = factory)

                        ClientProfileScreen(
                            navController = navController,
                            modifier = Modifier,
                            user = currentUser,
                            viewModel = profileViewModel,
                            topPadding = innerPadding.calculateTopPadding(),
                            bottomPadding = innerPadding.calculateBottomPadding(),
                        )
                    }
                    composable(Screen.General.Fullscreen.route) {
                        MapPickerScreen(
                            bottomPadding = innerPadding.calculateBottomPadding(),
                            context = context,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onLocationSelected = {
                                addressResult = it
                                navController.popBackStack()
                            },
                            initialAddress = addressResult
                        )
                    }
                    composable(
                        Screen.General.ReadOnly.route,
                        arguments = listOf(
                            navArgument(KEY_ID_ORDER) {
                                type = NavType.StringType
                            },
                        )
                    ) {
                        val id = it.arguments?.getString(KEY_ID_ORDER)
                        val newFactory = ViewModelFactory(
                            orderId = id,
                            orderRepository = orderRepository,
                        )
                        Log.d("AuthedNav", "orderID: $id")
                        ReadOnlyMapScreen(
                            context = context,
                            viewModel = viewModel(factory = newFactory),
                            bottomPadding = innerPadding.calculateBottomPadding(),
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                        )
                    }
                }
                navigation(
                    route = Screen.Client.ROUTE,
                    startDestination = Screen.Client.ServiceList.route
                ) {
                    composable(Screen.Client.ServiceList.route) {
                        val serviceListViewModel: ServiceListViewModel =
                            viewModel(factory = factory)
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
                            onLogout = {
                                showLogoutDialog = true
                            },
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
                            ViewModelFactory(
                                serviceRepository = serviceRepository,
                                userRepository = userRepository,
                                doctorId = id,
                                uid = currentUser.uid,
                            )
                        val viewModel: ServiceDetailViewModel = viewModel(factory = newFactory)
                        ServiceDetailScreen(
                            modifier = Modifier,
                            navController = navController,
                            viewModel = viewModel,
                            user = currentUser,
                            topPadding = innerPadding.calculateTopPadding(),
                            bottomPadding = innerPadding.calculateBottomPadding(),
                        ) { doctorId ->
                            showAddressConfirmationDialog = true to doctorId
                        }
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
                        deepLinks = listOf(navDeepLink {
                            uriPattern = "medisgoapp://payment-finish"
                        })
                    ) {
                        val orderViewModel: OrderViewModel = viewModel(factory = factory)
                        PatientOrderScreen(
                            modifier = Modifier,
                            user = currentUser,
                            navController = navController,
                            topPadding = innerPadding.calculateTopPadding(),
                            bottomPadding = innerPadding.calculateBottomPadding(),
                            viewModel = orderViewModel,
                        ) {
                            selectedOrderAddressResult = it
                            navController.navigate(Screen.General.ReadOnly.route)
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
            }
        }
    }
}