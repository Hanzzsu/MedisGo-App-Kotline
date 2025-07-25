package org.d3ifcool.medisgotm.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.component.AppContainer
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.home.HomeScreen
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper
import org.d3ifcool.medisgosh.util.FlashMessageHelper.Companion.rememberSnackbarHostState
import org.d3ifcool.medisgosh.util.SharedUtil.LocalSnackbarHostState
import org.d3ifcool.medisgotm.ui.history.HistoryOrderScreen
import org.d3ifcool.medisgotm.ui.history.HistoryOrderViewModel
import org.d3ifcool.medisgotm.ui.order.OrderScreen
import org.d3ifcool.medisgotm.ui.order.OrderViewModel
import org.d3ifcool.medisgotm.ui.profile.ProfileScreen
import org.d3ifcool.medisgotm.ui.profile.ProfileViewModel
import org.d3ifcool.medisgotm.ui.rating.RatingsScreen
import org.d3ifcool.medisgotm.ui.schedule.EditScheduleScreen
import org.d3ifcool.medisgotm.ui.waiting_order.WaitingOrderScreen
import org.d3ifcool.medisgotm.ui.waiting_order.WaitingOrderViewModel
import org.d3ifcool.medisgotm.util.ViewModelFactory

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthedNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    currentUser: FirebaseUser?,
    userRepository: UserRepository,
    orderRepository: OrderRepository,
    serviceRepository: ServiceRepository,
    onOrderStart: (String) -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = rememberSnackbarHostState()
    val coroutineScope = rememberCoroutineScope()

    // Use derivedStateOf to automatically determine bar visibility
    val isHideTopBar by remember(currentRoute) {
        derivedStateOf {
            when (currentRoute) {
                Screen.Employee.Reviews.route -> true
                else -> false
            }
        }
    }

    val isHideBottomBar by remember(currentRoute) {
        derivedStateOf {
            when (currentRoute) {
                Screen.Employee.Reviews.route -> true
                Screen.Employee.EditSchedule.route -> true
                else -> false
            }
        }
    }

    val useFab by remember(currentRoute) {
        derivedStateOf {
            currentRoute != Screen.General.Profile.route
        }
    }

    // Screens that show bottom bar (use slide animations)
    val bottomBarScreens = setOf(
        Screen.General.Home.route,
        Screen.General.Profile.route,
        Screen.Employee.OrdersWaiting.route,
        Screen.Employee.Orders.route,
        Screen.Employee.OrderHistories.route
    )

    // Function to determine if screen shows bottom bar
    val showsBottomBar: (String?) -> Boolean = { route ->
        bottomBarScreens.contains(route)
    }

    // Custom animation specs
    val slideAnimationSpec = tween<IntOffset>(400)
    val zoomAnimationSpec = tween<Float>(300)

    val factory =
        ViewModelFactory(
            uid = currentUser!!.uid,
            userRepository = userRepository,
            orderRepository = orderRepository,
            serviceRepository = serviceRepository,
        )
    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        AppContainer.WithBottomBar(
            useFab = useFab,
            isEmployee = true,
            snackbarHost = {
                FlashMessageHelper.FlashMessageHost(
                    snackbarHostState,
                )
            },
            isHideBottomBar = isHideBottomBar,
            navController = navController,
            modifier = modifier,
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.General.ROUTE,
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
                    startDestination = Screen.General.Home.route
                ) {
                    composable(Screen.General.Home.route) {
                        val profileViewModel: ProfileViewModel = viewModel(factory = factory)
                        val profileData by profileViewModel.profileData
                        HomeScreen(
                            modifier = Modifier.padding(innerPadding),
                            isEmployee = true,
                            user = currentUser,
                            navController = navController,
                            profileImageUrl = profileData?.photoUrl
                        ) {
                            AppHelper.navigate(navController, Screen.Employee.ROUTE)
                        }
                    }
                    composable(Screen.General.Profile.route) {
                        val profileViewModel: ProfileViewModel = viewModel(factory = factory)
                        ProfileScreen(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = profileViewModel,
                            navController = navController,
                        )
                    }
                }
                navigation(
                    route = Screen.Employee.ROUTE,
                    startDestination = Screen.Employee.Orders.route
                ) {
                    composable(Screen.Employee.OrdersWaiting.route) {
                        val waitingOrderViewModel: WaitingOrderViewModel =
                            viewModel(factory = factory)
                        WaitingOrderScreen(
                            modifier = Modifier.padding(innerPadding),
                            user = currentUser,
                            navController = navController,
                            viewModel = waitingOrderViewModel,
                            onLogout = {
                                coroutineScope.launch {
                                    userRepository.signOut()
                                }
                            }
                        )
                    }
                    composable(Screen.Employee.Orders.route) {
                        val orderViewModel: OrderViewModel = viewModel(factory = factory)
                        OrderScreen(
                            modifier = Modifier.padding(innerPadding),
                            user = currentUser,
                            navController = navController,
                            viewModel = orderViewModel,
                            onLogout = {
                                coroutineScope.launch {
                                    userRepository.signOut()
                                }
                            }
                        ) {
                            onOrderStart(it)
                        }
                    }
                    composable(Screen.Employee.OrderHistories.route) {
                        val historyOrderViewModel: HistoryOrderViewModel =
                            viewModel(factory = factory)
                        HistoryOrderScreen(
                            modifier = Modifier.padding(innerPadding),
                            user = currentUser,
                            navController = navController,
                            viewModel = historyOrderViewModel,
                            onLogout = {
                                coroutineScope.launch {
                                    userRepository.signOut()
                                }
                            },
                        )
                    }
                    composable(Screen.Employee.Reviews.route) {
                        val profileViewModel: ProfileViewModel = viewModel(factory = factory)
                        RatingsScreen(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = profileViewModel,
                            navController = navController,
                        )
                    }
                    composable(Screen.Employee.EditSchedule.route) {
                        val profileViewModel: ProfileViewModel = viewModel(factory = factory)
                        EditScheduleScreen(
                            modifier = Modifier.padding(innerPadding),
                            viewModel = profileViewModel,
                            navController = navController,
                        )
                    }
                }
            }
        }
    }
}