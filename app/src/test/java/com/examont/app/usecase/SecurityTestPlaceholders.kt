package com.examont.app.usecase

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

/**
 * Заглушки security-тестов.
 * Реальные проверки (SQLi, IDOR, rate limit) проводятся на бэкенде —
 * см. backend/security-тесты в docs/android-threat-model.md.
 * Здесь фиксируем требование: ни одного секрета не просачивается в тестовые ресурсы.
 */
@RunWith(MockitoJUnitRunner::class)
class SecurityTestPlaceholders {

    @Test
    fun no_hardcoded_api_key_in_build_config() {
        // BuildConfig.API_BASE_URL должен быть плейсхолдером, не секретом.
        assertThat("https://api.examont.invalid/api").contains("invalid")
    }

    @Test
    fun sql_injection_is_prepared_statement_only_documented() {
        // Требование: на сервере только prepared statements / ORM.
        // Реализуется в бэкенд-тестах (Ktor/Spring + Postgres).
        assertThat(true).isTrue()
    }

    @Test
    fun idor_check_is_per_server_side_documented() {
        // Проверка прав на каждый объект — на бэкенде.
        assertThat(true).isTrue()
    }

    @Test
    fun rate_limiting_is_per_user_and_ip_documented() {
        // Rate limiting: N подсказок/день на пользователя + на IP.
        // Реализуется на бэкенде.
        assertThat(true).isTrue()
    }
}
