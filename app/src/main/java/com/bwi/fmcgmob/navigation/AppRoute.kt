package com.bwi.fmcgmob.navigation

sealed class AppRoute(val route: String) {
    data object Login : AppRoute("login")
    data object Main : AppRoute("main")
    data object Dashboard : AppRoute("dashboard")
    data object Visits : AppRoute("visits")
    data object Orders : AppRoute("orders")
    data object PlaceOrder : AppRoute("place_order")
    data object Payments : AppRoute("payments")
    data object Attendance : AppRoute("attendance")
    data object DailyReport : AppRoute("daily_report")
    data object Notifications : AppRoute("notifications")
    data object Retailers : AppRoute("retailers")

    companion object {
        const val orderDetailPattern = "orders/{orderId}"

        fun orderDetail(orderId: Long) = "orders/$orderId"
    }
}
