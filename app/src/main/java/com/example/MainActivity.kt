package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Screen
import com.example.ui.screens.audit.AuditLogScreen
import com.example.ui.screens.backup.BackupScreen
import com.example.ui.screens.onboarding.OnboardingScreen
import com.example.ui.screens.onboarding.isOnboardingCompleted
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.screens.tutorial.TutorialScreen
import com.example.ui.screens.sync.SyncStatusScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.category.CategoryScreen
import com.example.ui.screens.customer.CustomerScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.expense.ExpenseScreen
import com.example.ui.screens.pos.PosScreen
import com.example.ui.screens.printer.PrinterScreen
import com.example.ui.screens.product.ProductListScreen
import com.example.ui.screens.report.ReportScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.stock.StockScreen
import com.example.ui.screens.supplier.SupplierScreen
import com.example.ui.screens.transaction.TransactionHistoryScreen
import com.example.ui.theme.KasirCellulerTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.KasirViewModel

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val kasirViewModel: KasirViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by kasirViewModel.isDarkMode.collectAsState()

            KasirCellulerTheme(darkTheme = isDarkMode) {
                MainAppNavHost(
                    authViewModel = authViewModel,
                    kasirViewModel = kasirViewModel
                )
            }
        }
    }
}

@Composable
fun MainAppNavHost(
    authViewModel: AuthViewModel,
    kasirViewModel: KasirViewModel
) {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val authState by authViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = { target ->
                    val destination = if (target == "onboarding") {
                        Screen.Onboarding.route
                    } else if (authState.currentUser != null) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Login.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                authViewModel = authViewModel,
                kasirViewModel = kasirViewModel,
                onNavigate = { route ->
                    navController.navigate(route)
                }
            )
        }

        composable(Screen.Pos.route) {
            PosScreen(
                authViewModel = authViewModel,
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Products.route) {
            ProductListScreen(
                authViewModel = authViewModel,
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Categories.route) {
            CategoryScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Customers.route) {
            CustomerScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Suppliers.route) {
            SupplierScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Stock.route) {
            StockScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Expenses.route) {
            ExpenseScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            ReportScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            TransactionHistoryScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Printer.route) {
            PrinterScreen(
                kasirViewModel = kasirViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                authViewModel = authViewModel,
                kasirViewModel = kasirViewModel,
                onNavigateToAuditLog = { navController.navigate(Screen.AuditLog.route) },
                onNavigateToSyncStatus = { navController.navigate(Screen.SyncStatus.route) },
                onNavigateToBackup = { navController.navigate(Screen.Backup.route) },
                onNavigateToTutorial = { navController.navigate(Screen.Tutorial.route) },
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AuditLog.route) {
            AuditLogScreen(
                authViewModel = authViewModel,
                kasirViewModel = kasirViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SyncStatus.route) {
            SyncStatusScreen(
                kasirViewModel = kasirViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Backup.route) {
            BackupScreen(
                kasirViewModel = kasirViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinishOnboarding = {
                    val nextRoute = if (authState.currentUser != null) Screen.Dashboard.route else Screen.Login.route
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Tutorial.route) {
            TutorialScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
