package com.examont.app.di

import com.examont.core.network.ApiService
import com.examont.core.network.ApiClient
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.squareup.okhttp3.OkHttpClient
import com.squareup.okhttp3.logging.HttpLoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext as AppCtx

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @AppCtx context: android.content.Context
    ): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            // Тела запросов/ответов логируются только уровня NONE в релизе — защита от утечки данных.
            // В debug можно поднять до Level.BODY в модуле DI приложения.
            level = HttpLoggingInterceptor.Level.NONE
        }
        // TODO: добавить Certificate Pinning для домена бэкенда (NetworkSecurityConfig + OkHttp CertificatePinner).
        // Секреты и ключи pinning не хранятся в коде — подгружаются из зашифрованных ресурсов/сервера сборки.
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .serializeNulls()
            .create()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiClient.baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}

/**
 * Безопасный десериализатор дат — защита от смещения типов (type confusion) при парсинге JSON.
 */
internal object SafeDateDeserializer : com.google.gson.JsonDeserializer<java.time.LocalDate> {
    override fun deserialize(
        json: com.google.gson.JsonElement,
        typeOfT: com.google.gson.reflect.TypeToken<*>.Type,
        context: com.google.gson.JsonDeserializationContext
    ): java.time.LocalDate {
        if (!json.isJsonPrimitive || !json.asJsonPrimitive.isString) {
            throw JsonSyntaxException("Ожидалась строка даты, получено: $json")
        }
        return java.time.LocalDate.parse(json.asJsonPrimitive.asString)
    }
}

/**
 * Централизованный обработчик исключений корутин — лог без PII.
 */
internal val coroutineExceptionHandler = CoroutineExceptionHandler { _, exception ->
    // Логируем только тип сообщения, без пользовательских данных.
    android.util.Log.w("ExamontCoroutine", "Необработанное исключение: ${exception::class.simpleName}")
}
