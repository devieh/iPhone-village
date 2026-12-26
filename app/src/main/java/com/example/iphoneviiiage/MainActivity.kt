package com.example.iphoneviiiage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.iphoneviiiage.model.PhoneItem
import com.example.iphoneviiiage.ui.screens.*
import com.example.iphoneviiiage.ui.theme.IPhoneViiiageTheme
import com.example.iphoneviiiage.viewmodel.iPhoneViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.example.iphoneviiiage.data.iPhoneRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            IPhoneViiiageTheme {
                val viewModel: iPhoneViewModel = viewModel()
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                val currentUser by viewModel.currentUser.collectAsState()
                val phones by viewModel.phones.collectAsState()
                val sales by viewModel.sales.collectAsState()

                var phoneToEdit by remember { mutableStateOf<PhoneItem?>(null) }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        DrawerContent(
                            user = currentUser,
                            currentRoute = "dashboard",
                            onNavigate = { route ->
                                scope.launch { drawerState.close() }
                                navController.navigate(route) {
                                    popUpTo("dashboard")
                                }
                            },
                            onLogout = {
                                viewModel.logout()
                                scope.launch { drawerState.close() }
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onSplashFinished = {
                                    val destination = if (currentUser.email.isNotEmpty()) "dashboard" else "login"
                                    navController.navigate(destination) {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } },
                                onNavigateToRegister = { navController.navigate("register") },
                                onLogin = { email, pass, onResult -> viewModel.login(email, pass, onResult) }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } },
                                onNavigateToLogin = { navController.popBackStack() },
                                onRegister = { name, email, pass, onResult -> viewModel.register(name, email, pass, onResult) }
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                user = currentUser,
                                totalPhones = phones.sumOf { it.quantity },
                                totalSalesCount = sales.size,
                                lowStockCount = phones.count { it.quantity <= 2 },
                                onNavigate = { route -> navController.navigate(route) },
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onLogout = { 
                                    viewModel.logout()
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } } 
                                }
                            )
                        }
                        composable("manage_phones") {
                            ManagePhonesScreen(
                                phones = phones,
                                onBack = { navController.popBackStack() },
                                onAddPhone = {
                                    phoneToEdit = null
                                    navController.navigate("add_edit_phone")
                                },
                                onEditPhone = { phone ->
                                    phoneToEdit = phone
                                    navController.navigate("add_edit_phone")
                                },
                                onDeletePhone = { id ->
                                    viewModel.deletePhone(id)
                                }
                            )
                        }
                        composable("add_edit_phone") {
                            AddEditPhoneScreen(
                                phoneToEdit = phoneToEdit,
                                onBack = { navController.popBackStack() },
                                onSave = { name, storage, buyPrice, sellPrice, qty, imageUrl ->
                                    if (phoneToEdit == null) {
                                        viewModel.addPhone(name, storage, buyPrice, sellPrice, qty, "New", imageUrl)
                                    } else {
                                        viewModel.updatePhone(
                                            phoneToEdit!!.copy(
                                                name = name,
                                                storage = storage,
                                                buyingPrice = buyPrice,
                                                sellingPrice = sellPrice,
                                                quantity = qty,
                                                imageUrl = imageUrl
                                            )
                                        )
                                    }
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("record_sales") {
                            RecordSalesScreen(
                                phones = phones,
                                onBack = { navController.popBackStack() },
                                onRecordSale = { phoneId, qty, customer ->
                                    viewModel.recordSale(phoneId, qty, customer)
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("view_profit") {
                            ViewProfitScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("low_stock") {
                            LowStockAlertsScreen(
                                phones = phones,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("users_account") {
                            UsersAccountScreen(
                                user = currentUser,
                                onBack = { navController.popBackStack() },
                                onUpdateUser = { name, email ->
                                    viewModel.updateUser(name, email)
                                }
                            )
                        }
                        composable("settings") {
                            UsersAccountScreen(
                                user = currentUser,
                                onBack = { navController.popBackStack() },
                                onUpdateUser = { name, email ->
                                    viewModel.updateUser(name, email)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
