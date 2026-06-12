package com.bwi.fmcgmob.di

import android.content.Context
import com.bwi.fmcgmob.BuildConfig
import com.bwi.fmcgmob.data.di.DataGraph
import com.bwi.fmcgmob.domain.usecase.attendance.CheckInUseCase
import com.bwi.fmcgmob.domain.usecase.attendance.CheckOutUseCase
import com.bwi.fmcgmob.domain.usecase.auth.GetSessionUseCase
import com.bwi.fmcgmob.domain.usecase.auth.LoginUseCase
import com.bwi.fmcgmob.domain.usecase.auth.LogoutUseCase
import com.bwi.fmcgmob.domain.usecase.beat.GetTodayBeatUseCase
import com.bwi.fmcgmob.domain.usecase.beat.MarkVisitUseCase
import com.bwi.fmcgmob.domain.usecase.notification.GetNotificationsUseCase
import com.bwi.fmcgmob.domain.usecase.notification.GetUnreadCountUseCase
import com.bwi.fmcgmob.domain.usecase.notification.MarkNotificationsReadUseCase
import com.bwi.fmcgmob.domain.usecase.order.GetOrderDetailUseCase
import com.bwi.fmcgmob.domain.usecase.order.GetProductsUseCase
import com.bwi.fmcgmob.domain.usecase.order.GetSalesmanOrdersUseCase
import com.bwi.fmcgmob.domain.usecase.order.PlaceOrderUseCase
import com.bwi.fmcgmob.domain.usecase.order.RecordDeliveryUseCase
import com.bwi.fmcgmob.domain.usecase.payment.GetPendingOrdersUseCase
import com.bwi.fmcgmob.domain.usecase.payment.RecordPaymentUseCase
import com.bwi.fmcgmob.domain.usecase.report.GetDailyReportUseCase
import com.bwi.fmcgmob.domain.usecase.team.CreateRetailerUseCase
import com.bwi.fmcgmob.domain.usecase.team.GetMyRetailersUseCase
import com.bwi.fmcgmob.presentation.attendance.AttendanceViewModel
import com.bwi.fmcgmob.presentation.auth.LoginViewModel
import com.bwi.fmcgmob.presentation.auth.SplashViewModel
import com.bwi.fmcgmob.presentation.dashboard.DashboardViewModel
import com.bwi.fmcgmob.presentation.notifications.NotificationsViewModel
import com.bwi.fmcgmob.presentation.orders.OrderDetailViewModel
import com.bwi.fmcgmob.presentation.orders.OrdersListViewModel
import com.bwi.fmcgmob.presentation.orders.PlaceOrderViewModel
import com.bwi.fmcgmob.presentation.payments.PaymentsViewModel
import com.bwi.fmcgmob.presentation.report.DailyReportViewModel
import com.bwi.fmcgmob.presentation.retailers.RetailersViewModel
import com.bwi.fmcgmob.presentation.shell.ShellViewModel
import com.bwi.fmcgmob.presentation.visits.VisitsViewModel

class AppGraph(context: Context) {
    private val data = DataGraph(context.applicationContext, BuildConfig.API_BASE_URL)

    val loginUseCase = LoginUseCase(data.authRepository)
    val logoutUseCase = LogoutUseCase(data.authRepository)
    val getSessionUseCase = GetSessionUseCase(data.authRepository)
    val getTodayBeatUseCase = GetTodayBeatUseCase(data.beatRepository)
    val markVisitUseCase = MarkVisitUseCase(data.beatRepository)
    val getProductsUseCase = GetProductsUseCase(data.orderRepository)
    val placeOrderUseCase = PlaceOrderUseCase(data.orderRepository)
    val getSalesmanOrdersUseCase = GetSalesmanOrdersUseCase(data.orderRepository)
    val getOrderDetailUseCase = GetOrderDetailUseCase(data.orderRepository)
    val recordDeliveryUseCase = RecordDeliveryUseCase(data.orderRepository)
    val recordPaymentUseCase = RecordPaymentUseCase(data.paymentRepository)
    val getPendingOrdersUseCase = GetPendingOrdersUseCase(data.paymentRepository)
    val checkInUseCase = CheckInUseCase(data.attendanceRepository)
    val checkOutUseCase = CheckOutUseCase(data.attendanceRepository)
    val getDailyReportUseCase = GetDailyReportUseCase(data.reportRepository)
    val getNotificationsUseCase = GetNotificationsUseCase(data.notificationRepository)
    val getUnreadCountUseCase = GetUnreadCountUseCase(data.notificationRepository)
    val markNotificationsReadUseCase = MarkNotificationsReadUseCase(data.notificationRepository)
    val getMyRetailersUseCase = GetMyRetailersUseCase(data.teamRepository)
    val createRetailerUseCase = CreateRetailerUseCase(data.teamRepository)

    fun splashViewModel() = SplashViewModel(getSessionUseCase)
    fun loginViewModel() = LoginViewModel(loginUseCase)
    fun dashboardViewModel() = DashboardViewModel(getDailyReportUseCase, getTodayBeatUseCase)
    fun visitsViewModel() = VisitsViewModel(getTodayBeatUseCase, markVisitUseCase)
    fun ordersListViewModel() = OrdersListViewModel(getSalesmanOrdersUseCase)
    fun placeOrderViewModel() = PlaceOrderViewModel(getTodayBeatUseCase, getProductsUseCase, placeOrderUseCase)
    fun orderDetailViewModel(orderId: Long) = OrderDetailViewModel(
        orderId,
        getOrderDetailUseCase,
        recordPaymentUseCase,
        recordDeliveryUseCase,
    )
    fun paymentsViewModel() = PaymentsViewModel(getTodayBeatUseCase, getPendingOrdersUseCase, recordPaymentUseCase)
    fun attendanceViewModel() = AttendanceViewModel(checkInUseCase, checkOutUseCase)
    fun dailyReportViewModel() = DailyReportViewModel(getDailyReportUseCase)
    fun notificationsViewModel() = NotificationsViewModel(getNotificationsUseCase, markNotificationsReadUseCase)
    fun retailersViewModel() = RetailersViewModel(getMyRetailersUseCase, createRetailerUseCase)
    fun shellViewModel() = ShellViewModel(getUnreadCountUseCase, logoutUseCase)
}
