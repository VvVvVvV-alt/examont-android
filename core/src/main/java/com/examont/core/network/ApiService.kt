package com.examont.core.network

import com.examont.core.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Клиент бэкенда «Экзамент».
 * API-ключ LLM НЕ хранится в APK — только на сервере.
 * Все эндпоинты требуют Bearer JWT (кроме 공개 регистрации/входа).
 */
interface ApiService {

    // ---------- Аутентификация ----------
    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body req: RefreshRequest): Response<AuthResponse>

    @POST("auth/verify-email")
    suspend fun verifyEmail(@Body req: VerifyEmailRequest): Response<Void>

    // ---------- Контент ----------
    @GET("exams")
    suspend fun listExams(@Header("Authorization") auth: String): Response<List<Exam>>

    @GET("subjects")
    suspend fun listSubjects(
        @Header("Authorization") auth: String,
        @Query("exam") exam: String?
    ): Response<List<Subject>>

    @GET("tasks/{taskId}")
    suspend fun getTask(
        @Header("Authorization") auth: String,
        @Path("taskId") taskId: String
    ): Response<Task>

    @GET("tasks")
    suspend fun listTasks(
        @Header("Authorization") auth: String,
        @Query("subject") subject: String?,
        @Query("exam") exam: String?,
        @Query("year") year: Int?,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<List<Task>>

    // ---------- Проверка ответа (сервер — источник истины, античит) ----------
    @POST("attempts")
    suspend fun submitAttempt(
        @Header("Authorization") auth: String,
        @Body req: SubmitAttemptRequest
    ): Response<AnswerResult>

    // ---------- ИИ-подсказка «Не понял» ----------
    @POST("ai/hint")
    suspend fun requestAiHint(
        @Header("Authorization") auth: String,
        @Body req: AiHintRequest
    ): Response<AiHintResponse>

    // ---------- Профиль / подписка ----------
    @GET("users/me")
    suspend fun getProfile(@Header("Authorization") auth: String): Response<UserProfile>

    @POST("subscription/status")
    suspend fun subscriptionStatus(@Header("Authorization") auth: String): Response<SubscriptionStatus>
}

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class VerifyEmailRequest(
    val email: String,
    val token: String
)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserProfile
)

data class SubmitAttemptRequest(
    val taskId: String,
    val variantId: String
)

data class SubscriptionStatus(
    val isSubscribed: Boolean,
    val plan: String?,
    val expiresAt: String?
)

object ApiClient {
    private const val BASE_URL_PLACEHOLDER = "https://api.examont.invalid/api/"
    // В реальном проекте BASE_URL подставляется из gradle.properties / secret CI-переменной.
    // Никаких секретов в коммите и APK.
    val baseUrl: String = BASE_URL_PLACEHOLDER
}
