package org.d3ifcool.medisgotm.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import org.d3ifcool.medisgosh.navigation.KEY_ID_ORDER
import org.d3ifcool.medisgosh.navigation.Screen
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.auth.ForgotPasswordScreen
import org.d3ifcool.medisgosh.ui.auth.ForgotPasswordViewModel
import org.d3ifcool.medisgosh.ui.auth.LoginScreen
import org.d3ifcool.medisgosh.ui.auth.LoginViewModel
import org.d3ifcool.medisgosh.ui.auth.SubmitTicketSuccess
import org.d3ifcool.medisgosh.ui.auth.VerifyAccountScreen
import org.d3ifcool.medisgosh.ui.auth.terms_service.TermsServiceScreen
import org.d3ifcool.medisgotm.ui.register.DoctorRegisterScreen
import org.d3ifcool.medisgotm.util.ViewModelFactory

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    userRepository: UserRepository,
) {
    val factory = ViewModelFactory(userRepository = userRepository)
    val loginViewModel: LoginViewModel = viewModel(factory = factory)
    val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel(factory = factory)
    NavHost(
        navController = navController,
        startDestination = Screen.Auth.ROUTE
    ) {
        navigation(
            route = Screen.Auth.ROUTE,
            startDestination = Screen.Auth.Login.route
        ) {
            composable(Screen.Auth.Login.route) {
                LoginScreen(
                    modifier = modifier,
                    isEmployee = true,
                    viewModel = loginViewModel,
                    onForgotPassword = {
                        navController.navigate(Screen.Auth.ForgotForm.route)
                    },
                    onSignUp = {
                        navController.navigate(Screen.Auth.Register.route)
                    },
                    onVerifyRegistration = {
                        navController.navigate(Screen.Auth.VerifyAccount.route)
                    },
                )
            }
            composable(Screen.Auth.Register.route) {
                DoctorRegisterScreen(
                    navController = navController,
                    modifier = modifier,
                    viewModel = viewModel(factory = factory),
                    onVerifyRegistration = {
                        navController.navigate(Screen.Auth.VerifyAccount.route)
                    },
                ) {
                    navController.navigate(Screen.Auth.Login.route) {
                        popUpTo(Screen.Auth.Login.route) {
                            inclusive = true
                        }
                    }
                }
            }
            composable(Screen.Auth.TermsService.route) {
                TermsServiceScreen(
                    navController = navController,
                    modifier = modifier,
                )
            }
            composable(Screen.Auth.VerifyAccount.route) {
                VerifyAccountScreen(
                    modifier = modifier,
                    isEmployee = true,
                    onBackToSignUp = {
                        navController.navigate(Screen.Auth.Register.route) {
                            popUpTo(Screen.Auth.Login.route) {
                                inclusive = true
                            }
                        }
                    },
                    onBackToSignIn = {
                        navController.navigate(Screen.Auth.Login.route) {
                            popUpTo(Screen.Auth.Login.route) {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToEditData = {
                        navController.navigate(Screen.Auth.EditRegister.withId(it)) {
                            popUpTo(Screen.Auth.Login.route) {
                                inclusive = true
                            }
                        }
                    },
                    viewModel = viewModel(factory = factory),
                )
            }
            composable(Screen.Auth.EditRegister.route,  arguments = listOf(
                navArgument("userId") {
                    type = NavType.StringType
                },
            )) {
                val id = it.arguments?.getString("userId")
                DoctorRegisterScreen(
                    userId = id,
                    navController = navController,
                    modifier = modifier,
                    viewModel = viewModel(factory = factory),
                    onVerifyRegistration = {
                    },
                ) {
                    navController.navigate(Screen.Auth.Login.route) {
                        popUpTo(Screen.Auth.Login.route) {
                            inclusive = true
                        }
                    }
                }
            }
            composable(Screen.Auth.ForgotForm.route) {
                ForgotPasswordScreen(
                    modifier = modifier,
                    isEmployee = true,
                    viewModel = forgotPasswordViewModel,
                    onBackToSignIn = {
                        navController.navigate(Screen.Auth.Login.route) {
                            popUpTo(Screen.Auth.Login.route) {
                                inclusive = true
                            }
                        }
                    }
                ) {
                    navController.navigate(Screen.Auth.ForgotSuccess.route)
                }
            }
            composable(Screen.Auth.ForgotSuccess.route) {
                SubmitTicketSuccess(
                    modifier = modifier
                ) {
                    navController.navigate(Screen.Auth.Login.route)
                }
            }
        }
    }
}