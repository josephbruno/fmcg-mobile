package com.bwi.fmcgmob.data.di

import android.content.Context
import com.bwi.fmcgmob.data.local.TokenStore
import com.bwi.fmcgmob.data.remote.AuthInterceptor
import com.bwi.fmcgmob.data.remote.FmcgApiService
import com.bwi.fmcgmob.data.repository.AttendanceRepositoryImpl
import com.bwi.fmcgmob.data.repository.AuthRepositoryImpl
import com.bwi.fmcgmob.data.repository.BeatRepositoryImpl
import com.bwi.fmcgmob.data.repository.NotificationRepositoryImpl
import com.bwi.fmcgmob.data.repository.OrderRepositoryImpl
import com.bwi.fmcgmob.data.repository.PaymentRepositoryImpl
import com.bwi.fmcgmob.data.repository.ReportRepositoryImpl
import com.bwi.fmcgmob.data.repository.TeamRepositoryImpl
import com.bwi.fmcgmob.domain.repository.AttendanceRepository
import com.bwi.fmcgmob.domain.repository.AuthRepository
import com.bwi.fmcgmob.domain.repository.BeatRepository
import com.bwi.fmcgmob.domain.repository.NotificationRepository
import com.bwi.fmcgmob.domain.repository.OrderRepository
import com.bwi.fmcgmob.domain.repository.PaymentRepository
import com.bwi.fmcgmob.domain.repository.ReportRepository
import com.bwi.fmcgmob.domain.repository.TeamRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class DataGraph(
    context: Context,
    baseUrl: String,
) {
    private val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val tokenStore: TokenStore = TokenStore(context)
    private val authInterceptor = AuthInterceptor(tokenStore)
    private val api: FmcgApiService

    val authRepository: AuthRepository
    val beatRepository: BeatRepository
    val orderRepository: OrderRepository
    val paymentRepository: PaymentRepository
    val attendanceRepository: AttendanceRepository
    val reportRepository: ReportRepository
    val notificationRepository: NotificationRepository
    val teamRepository: TeamRepository

    init {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        api = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FmcgApiService::class.java)

        authRepository = AuthRepositoryImpl(api, tokenStore)
        beatRepository = BeatRepositoryImpl(api)
        orderRepository = OrderRepositoryImpl(api)
        paymentRepository = PaymentRepositoryImpl(api)
        attendanceRepository = AttendanceRepositoryImpl(api)
        reportRepository = ReportRepositoryImpl(api)
        notificationRepository = NotificationRepositoryImpl(api)
        teamRepository = TeamRepositoryImpl(api)
    }
}
