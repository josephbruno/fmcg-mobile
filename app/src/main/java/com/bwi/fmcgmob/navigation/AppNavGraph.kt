package com.bwi.fmcgmob.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bwi.fmcgmob.di.LocalAppGraph
import com.bwi.fmcgmob.presentation.attendance.AttendanceScreen
import com.bwi.fmcgmob.presentation.attendance.AttendanceViewModel
import com.bwi.fmcgmob.presentation.auth.LoginScreen
import com.bwi.fmcgmob.presentation.auth.LoginViewModel
import com.bwi.fmcgmob.presentation.components.SalesmanBottomBar
import com.bwi.fmcgmob.presentation.components.SalesmanTopBar
import com.bwi.fmcgmob.presentation.dashboard.DashboardScreen
import com.bwi.fmcgmob.presentation.dashboard.DashboardViewModel
import com.bwi.fmcgmob.presentation.notifications.NotificationsScreen
import com.bwi.fmcgmob.presentation.notifications.NotificationsViewModel
import com.bwi.fmcgmob.presentation.orders.OrderDetailScreen
import com.bwi.fmcgmob.presentation.orders.OrderDetailViewModel
import com.bwi.fmcgmob.presentation.orders.OrdersListScreen
import com.bwi.fmcgmob.presentation.orders.OrdersListViewModel
import com.bwi.fmcgmob.presentation.orders.PlaceOrderScreen
import com.bwi.fmcgmob.presentation.orders.PlaceOrderViewModel
import com.bwi.fmcgmob.presentation.payments.PaymentsScreen
import com.bwi.fmcgmob.presentation.payments.PaymentsViewModel
import com.bwi.fmcgmob.presentation.report.DailyReportScreen
import com.bwi.fmcgmob.presentation.report.DailyReportViewModel
import com.bwi.fmcgmob.presentation.retailers.RetailersScreen
import com.bwi.fmcgmob.presentation.retailers.RetailersViewModel
import com.bwi.fmcgmob.presentation.visits.VisitsScreen
import com.bwi.fmcgmob.presentation.visits.VisitsViewModel
import com.bwi.fmcgmob.ui.theme.FmcgPrimary

@Composable
fun AppNavGraph(
    startDestination: String,
    rootNavController: NavHostController = rememberNavController(),
) {
    val graph = LocalAppGraph.current
    NavHost(navController = rootNavController, startDestination = startDestination) {
        composable(AppRoute.Login.route) {
            val vm: LoginViewModel = viewModel { graph.loginViewModel() }
            LaunchedEffect(vm) {
                vm.loginSuccess.collect {
                    rootNavController.navigate(AppRoute.Main.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            }
            LoginScreen(state = vm.state, onIntent = vm::onIntent)
        }
        composable(AppRoute.Main.route) {
            MainScaffold(
                onLogout = {
                    rootNavController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Main.route) { inclusive = true }
                    }
                },
            )
        }
    }
}

private val mainTabs = listOf(
    AppRoute.Dashboard,
    AppRoute.Visits,
    AppRoute.Orders,
    AppRoute.Payments,
    AppRoute.Attendance,
)

@Composable
private fun MainScaffold(onLogout: () -> Unit) {
    val graph = LocalAppGraph.current
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: AppRoute.Dashboard.route
    val showBottomBar = currentRoute in mainTabs.map { it.route }
    val shellViewModel = viewModel { graph.shellViewModel() }

    val shellBackground = if (currentRoute == AppRoute.Dashboard.route) {
        FmcgPrimary
    } else {
        MaterialTheme.colorScheme.background
    }

    Scaffold(
        containerColor = shellBackground,
        topBar = {
            SalesmanTopBar(
                currentRoute = currentRoute,
                onNavigate = { navController.navigate(it) { launchSingleTop = true } },
                onLogout = onLogout,
                shellViewModel = shellViewModel,
            )
        },
        bottomBar = {
            if (showBottomBar) {
                SalesmanBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(AppRoute.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Dashboard.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(AppRoute.Dashboard.route) {
                val vm: DashboardViewModel = viewModel { graph.dashboardViewModel() }
                DashboardScreen(
                    state = vm.state,
                    onIntent = vm::onIntent,
                    onNavigateToVisits = {
                        navController.navigate(AppRoute.Visits.route) {
                            popUpTo(AppRoute.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(AppRoute.Visits.route) {
                val vm: VisitsViewModel = viewModel { graph.visitsViewModel() }
                VisitsScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(AppRoute.Orders.route) {
                val vm: OrdersListViewModel = viewModel { graph.ordersListViewModel() }
                OrdersListScreen(
                    state = vm.state,
                    onIntent = vm::onIntent,
                    onPlaceOrder = { navController.navigate(AppRoute.PlaceOrder.route) },
                    onOpenOrder = { orderId -> navController.navigate(AppRoute.orderDetail(orderId)) },
                )
            }
            composable(AppRoute.PlaceOrder.route) {
                val vm: PlaceOrderViewModel = viewModel { graph.placeOrderViewModel() }
                LaunchedEffect(vm.state.successOrderId) {
                    val orderId = vm.state.successOrderId
                    if (orderId != null) {
                        vm.onIntent(com.bwi.fmcgmob.presentation.orders.PlaceOrderIntent.DismissSuccess)
                        navController.navigate(AppRoute.orderDetail(orderId)) {
                            popUpTo(AppRoute.Orders.route)
                        }
                    }
                }
                PlaceOrderScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(
                route = AppRoute.orderDetailPattern,
                arguments = listOf(navArgument("orderId") { type = NavType.LongType }),
            ) { entry ->
                val orderId = entry.arguments?.getLong("orderId") ?: return@composable
                val vm: OrderDetailViewModel = viewModel { graph.orderDetailViewModel(orderId) }
                OrderDetailScreen(
                    state = vm.state,
                    onIntent = vm::onIntent,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(AppRoute.Payments.route) {
                val vm: PaymentsViewModel = viewModel { graph.paymentsViewModel() }
                PaymentsScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(AppRoute.Attendance.route) {
                val vm: AttendanceViewModel = viewModel { graph.attendanceViewModel() }
                AttendanceScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(AppRoute.DailyReport.route) {
                val vm: DailyReportViewModel = viewModel { graph.dailyReportViewModel() }
                DailyReportScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(AppRoute.Notifications.route) {
                val vm: NotificationsViewModel = viewModel { graph.notificationsViewModel() }
                NotificationsScreen(state = vm.state, onIntent = vm::onIntent)
            }
            composable(AppRoute.Retailers.route) {
                val vm: RetailersViewModel = viewModel { graph.retailersViewModel() }
                RetailersScreen(state = vm.state, onIntent = vm::onIntent)
            }
        }
    }
}
