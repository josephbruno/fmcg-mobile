package com.bwi.fmcgmob.data.remote

import com.bwi.fmcgmob.data.remote.dto.ApiResponse
import com.bwi.fmcgmob.data.remote.dto.AttendanceDto
import com.bwi.fmcgmob.data.remote.dto.CheckInRequestDto
import com.bwi.fmcgmob.data.remote.dto.CreateRetailerRequestDto
import com.bwi.fmcgmob.data.remote.dto.DailyReportDto
import com.bwi.fmcgmob.data.remote.dto.LaravelPageDto
import com.bwi.fmcgmob.data.remote.dto.LoginDataDto
import com.bwi.fmcgmob.data.remote.dto.LoginRequestDto
import com.bwi.fmcgmob.data.remote.dto.NotificationDto
import com.bwi.fmcgmob.data.remote.dto.OrderDto
import com.bwi.fmcgmob.data.remote.dto.PaginatedDto
import com.bwi.fmcgmob.data.remote.dto.PaymentRequestDto
import com.bwi.fmcgmob.data.remote.dto.PlaceOrderRequestDto
import com.bwi.fmcgmob.data.remote.dto.ProductDto
import com.bwi.fmcgmob.data.remote.dto.RecordDeliveryRequestDto
import com.bwi.fmcgmob.data.remote.dto.RetailerDto
import com.bwi.fmcgmob.data.remote.dto.TeamRetailerDto
import com.bwi.fmcgmob.data.remote.dto.UnreadCountDto
import com.bwi.fmcgmob.data.remote.dto.UserDto
import com.bwi.fmcgmob.data.remote.dto.VisitRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FmcgApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): ApiResponse<LoginDataDto>

    @POST("auth/logout")
    suspend fun logout(): ApiResponse<Any?>

    @GET("auth/me")
    suspend fun me(): ApiResponse<UserDto>

    @GET("beat-plans/today")
    suspend fun todayBeat(): ApiResponse<List<RetailerDto>>

    @POST("visits")
    suspend fun markVisit(@Body body: VisitRequestDto): ApiResponse<Any?>

    @POST("attendance/check-in")
    suspend fun checkIn(@Body body: CheckInRequestDto): ApiResponse<AttendanceDto>

    @POST("attendance/check-out")
    suspend fun checkOut(): ApiResponse<AttendanceDto>

    @GET("daily-report")
    suspend fun dailyReport(): ApiResponse<DailyReportDto>

    @GET("retailer/products")
    suspend fun retailerProducts(
        @Query("search") search: String? = null,
        @Query("page") page: Int = 1,
    ): ApiResponse<PaginatedDto<ProductDto>>

    @POST("orders")
    suspend fun placeOrder(@Body body: PlaceOrderRequestDto): ApiResponse<OrderDto>

    @GET("salesman/orders")
    suspend fun salesmanOrders(
        @Query("page") page: Int = 1,
        @Query("date") date: String? = null,
        @Query("order_status") orderStatus: String? = null,
        @Query("payment_status") paymentStatus: String? = null,
        @Query("retailer_id") retailerId: Long? = null,
    ): ApiResponse<LaravelPageDto<OrderDto>>

    @GET("salesman/orders/{id}")
    suspend fun salesmanOrderDetail(@Path("id") id: Long): ApiResponse<OrderDto>

    @POST("salesman/orders/{id}/delivery")
    suspend fun recordDelivery(
        @Path("id") id: Long,
        @Body body: RecordDeliveryRequestDto,
    ): ApiResponse<OrderDto>

    @GET("salesman/pending-orders")
    suspend fun pendingOrders(@Query("retailer_id") retailerId: Long): ApiResponse<List<OrderDto>>

    @GET("salesman/retailers")
    suspend fun myRetailers(): ApiResponse<List<TeamRetailerDto>>

    @POST("salesman/retailers")
    suspend fun createRetailer(@Body body: CreateRetailerRequestDto): ApiResponse<TeamRetailerDto>

    @POST("payments")
    suspend fun recordPayment(@Body body: PaymentRequestDto): ApiResponse<Any?>

    @GET("notifications")
    suspend fun notifications(): ApiResponse<PaginatedDto<NotificationDto>>

    @GET("notifications/unread-count")
    suspend fun unreadCount(): ApiResponse<UnreadCountDto>

    @POST("notifications/mark-read")
    suspend fun markRead(): ApiResponse<Any?>
}
