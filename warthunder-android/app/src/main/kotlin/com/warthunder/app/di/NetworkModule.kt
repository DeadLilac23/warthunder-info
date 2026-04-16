package com.warthunder.app.di

import com.warthunder.app.data.api.VehicleApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt 네트워크 모듈.
 * OkHttpClient → Retrofit → VehicleApiService 순서로 싱글톤 인스턴스를 제공한다.
 *
 * BASE_URL: 에뮬레이터에서 호스트 PC의 localhost를 가리키는 특수 주소 10.0.2.2 사용.
 * (실기기에서 테스트 시에는 PC의 실제 로컬 IP로 변경 필요)
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 에뮬레이터 → 호스트 PC localhost 매핑 주소
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // 디버그 빌드에서 HTTP 요청/응답 전체를 로그로 출력
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideVehicleApiService(retrofit: Retrofit): VehicleApiService {
        return retrofit.create(VehicleApiService::class.java)
    }
}
