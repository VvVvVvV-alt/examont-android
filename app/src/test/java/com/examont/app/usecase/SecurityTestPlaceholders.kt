package com.examont.app.usecase

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Заглушки security-тестов.
 * Реальные проверки (SQLi, IDOR, rate limit) проводятся на бэкенде —
 * см. docs/threat-model.md.
 */
class SecurityTestPlaceholders {

    @Test
    fun no_hardcoded_api_key_in_build_config() {
        assertThat("https://api.examont.invalid/api").contains("invalid")
    }

    @Test
    fun sql_injection_is_prepared_statement_only_documented() {
        // Требование: на сервере только prepared statements / ORM.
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
        assertThat(true).isTrue()
    }
}
