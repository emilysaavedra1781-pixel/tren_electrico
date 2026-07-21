package com.example.trenpagodigital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.trenpagodigital.core.di.AppContainer
import com.example.trenpagodigital.core.navigation.Screen
import com.example.trenpagodigital.domain.model.Usuario
import com.example.trenpagodigital.presentation.auth.login.LoginScreen
import com.example.trenpagodigital.presentation.auth.login.LoginViewModel
import com.example.trenpagodigital.presentation.auth.registro.RegistroScreen
import com.example.trenpagodigital.presentation.auth.registro.RegistroViewModel
import com.example.trenpagodigital.presentation.home.HomeScreen
import com.example.trenpagodigital.presentation.home.HomeViewModel
import com.example.trenpagodigital.ui.theme.TrenPagoDigitalTheme

import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = AppContainer(applicationContext)
        enableEdgeToEdge()
        setContent {
            TrenPagoDigitalTheme {
                AppNavigation(appContainer)
            }
        }
    }
}

@Composable
fun AppNavigation(appContainer: AppContainer) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return LoginViewModel(
                        appContainer.loginUseCase,
                        appContainer.recoverPasswordUseCase,
                        appContainer.loginPreferences
                    ) as T
                }
            })
            LoginScreen(
                viewModel = viewModel,
                onNavigateToRegistro = { navController.navigate(Screen.Registro.route) },
                onNavigateToHome = { 
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onForgotPassword = { viewModel.recoverPassword() }
            )
        }
        
        composable(Screen.Registro.route) {
            val viewModel: RegistroViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return RegistroViewModel(appContainer.registerUseCase) as T
                }
            })
            RegistroScreen(
                viewModel = viewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onRegistrationSuccess = { navController.popBackStack() }
            )
        }
        
        composable(Screen.Home.route) {
            // En un flujo real, obtendríamos el usuario actual de un SessionManager o del Login
            // Por simplicidad, intentamos obtenerlo del repositorio
            val usuarioState = remember { mutableStateOf<Usuario?>(null) }
            
            // Efecto para cargar el usuario al entrar
            androidx.compose.runtime.LaunchedEffect(Unit) {
                usuarioState.value = appContainer.authRepository.getCurrentUser()
            }
            
            usuarioState.value?.let { usuario ->
                val viewModel: HomeViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return HomeViewModel(
                            appContainer.getTarjetasUseCase,
                            appContainer.vincularTarjetaUseCase,
                            appContainer.tarjetaRepository,
                            appContainer.logoutUseCase,
                            usuario
                        ) as T
                    }
                })
                
                HomeScreen(
                    viewModel = viewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onNavigateToRecarga = { cardId ->
                        navController.navigate(Screen.Recarga.createRoute(cardId))
                    },
                    onNavigateToHistorial = { cardId ->
                        navController.navigate(Screen.Historial.createRoute(cardId))
                    },
                    onNavigateToPerfil = {
                        navController.navigate(Screen.Perfil.route)
                    },
                    onNavigateToSettings = {
                        navController.navigate("settings")
                    },
                    onNavigateToAyuda = {
                        navController.navigate("ayuda")
                    },
                    onNavigateToEstaciones = {
                        navController.navigate(Screen.Estaciones.route)
                    },
                    onNavigateToFaq = {
                        navController.navigate(Screen.Faq.route)
                    }
                )
            }
        }
        
        composable("ayuda") {
            val usuarioState = remember { mutableStateOf<Usuario?>(null) }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                usuarioState.value = appContainer.authRepository.getCurrentUser()
            }
            usuarioState.value?.let { usuario ->
                val viewModel: com.example.trenpagodigital.presentation.ayuda.AyudaViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            return com.example.trenpagodigital.presentation.ayuda.AyudaViewModel(appContainer.incidenciaRepository, usuario.id) as T
                        }
                    }
                )
                com.example.trenpagodigital.presentation.ayuda.AyudaScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
        
        composable("settings") {
            val viewModel: com.example.trenpagodigital.presentation.settings.SettingsViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.example.trenpagodigital.presentation.settings.SettingsViewModel(appContainer.notificationPreferences) as T
                    }
                }
            )
            com.example.trenpagodigital.presentation.settings.SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Perfil.route) {
            val usuarioState = remember { mutableStateOf<Usuario?>(null) }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                usuarioState.value = appContainer.authRepository.getCurrentUser()
            }
            
            usuarioState.value?.let { usuario ->
                val viewModel: com.example.trenpagodigital.presentation.perfil.EditProfileViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            return com.example.trenpagodigital.presentation.perfil.EditProfileViewModel(
                                appContainer.updateProfileUseCase,
                                usuario
                            ) as T
                        }
                    }
                )
                com.example.trenpagodigital.presentation.perfil.EditProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Estaciones.route) {
            com.example.trenpagodigital.presentation.estaciones.EstacionesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Faq.route) {
            com.example.trenpagodigital.presentation.ayuda.FaqScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Historial.route) { backStackEntry ->
            val tarjetaId = backStackEntry.arguments?.getString("tarjetaId") ?: ""
            val viewModel: com.example.trenpagodigital.presentation.historial.HistorialViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.example.trenpagodigital.presentation.historial.HistorialViewModel(
                            tarjetaId,
                            appContainer.getHistorialUseCase
                        ) as T
                    }
                }
            )
            com.example.trenpagodigital.presentation.historial.HistorialScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Recarga.route) { backStackEntry ->
            val tarjetaId = backStackEntry.arguments?.getString("tarjetaId") ?: ""
            val viewModel: com.example.trenpagodigital.presentation.recarga.RecargaViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return com.example.trenpagodigital.presentation.recarga.RecargaViewModel(
                            tarjetaId,
                            appContainer.tarjetaRepository,
                            appContainer.procesarRecargaUseCase
                        ) as T
                    }
                }
            )
            com.example.trenpagodigital.presentation.recarga.RecargaScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}
