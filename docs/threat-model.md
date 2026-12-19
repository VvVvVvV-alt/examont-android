# Threat model — Android-тренажёр «Экзамент» (ЕГЭ/ОГЭ)

## 1. О área защиты
Мобильное приложение на Kotlin + Jetpack Compose + бэкенд API (Ktor/Spring/Supabase).
Контент: задания ЕГЭ/ОГЭ с лицензиями. Функция «Не понял» — ИИ-подсказка через бэкенд.

## 2. Активы
| Актив | Критичность | Комментарий |
|-------|-------------|-------------|
| Ключ API LLM | Критично | Только на бэкенде. Никогда в APK. |
| JWT access/refresh | Высоко | Короткий access, ротация refresh, хранение в EncryptedSharedPreferences. |
| Ключи ответов (answer_key) | Высоко | На сервере или в зашифрованном пакете (SQLCipher + Android Keystore). |
| Пароли пользователей | Высоко | Argon2id на сервере. |
| PII (email, имя) | Средне | Минимизировать, не логировать, не в бэкапах (dataExtractionRules). |
| Контент заданий | Средне | Только лицензионный, source/license/year в БД. |
| XP/стрики/лидерборд | Средне | Проверка на сервере (античит). |

## 3. Модель угроз (STRIDE)

### Spoofing (подмена личности)
- Угрога: злоумышленник использует чужой JWT.
- Контроль:短коживущий access (5–15 мин), refresh-токен, привязка к устройству, ревокация.

### Tampering (подмена данных)
- Угрога: подмена ответа/лимита подсказок в APK.
- Контроль: проверка ответа и начисление XP только на сервере; R8/ProGuard; R8 shrinking; подпись APK.
- Угрога: SQL-инъекция.
- Контроль: prepared statements / ORM, allowlist полей сортировки/фильтра, лимиты размера ввода.

### Repudiation (отказ от ответственности)
- Угрога: пользователь отрицает попытку подсказки/ответ.
- Контроль: аудит-логи на сервере (userId, IP, эндпоинт, время, без PII).

### Information Disclosure (раскрытие информации)
- Угрога: утечка ключа LLM из APK.
- Контроль: ключ только на бэкенде; в APK только placeholder URL.
- Угрога: PII в логах/бэкапах.
- Контроль: EncryptedSharedPreferences, dataExtractionRules (exclude backup), логи без PII.
- Угрога: перехват трафика.
- Контроль: TLS 1.2+, certificate pinning, NetworkSecurityConfig (cleartextTrafficPermitted=false).

### Denial of Service (DoS)
- Угрога: исчерпание лимита ИИ-подсказок, спам запросами.
- Контроль: rate limiting на пользователя и IP, WAF/Cloudflare, лимиты размера тела запроса.

### Elevation of Privilege (повышение привилегий)
- Угрога: IDOR — доступ к чужому заданию/профилю по ID.
- Контроль: проверка прав на каждый объект на сервере.
- Угрога: несанкционированный доступ к админке.
- Контроль: отдельный админ-контур, 2FA, JWT с ролями.

## 4. Контрольные меры (итог)
- TLS + certificate pinning.
- JWT: access + refresh, Argon2id, captcha на регистрации, верификация email.
- Prepared statements, allowlist сортировок, лимиты ввода.
- EncryptedSharedPreferences / Keystore, без PII в логах.
- APK: R8/ProGuard, без секретов и URL внутренних сервисов.
- Rate limiting + WAF + аудит-логи + бэкапы.
- Админ-контур с 2FA.
- CI: зависимостей (dependency check), SAST, сборка, тесты.

## 5. Trust boundaries
- Устройство ↔ сеть (TLS, pinning).
- Клиент ↔ бэкенд (JWT, валидация).
- Бэкенд ↔ LLM (ключ серверный, кэш ai_hint_cache).
- Бэкенд ↔ БД (prepared statements, RLS при Supabase/Postgres).
- Клиент ↔ локальное хранилище (Room/SQLCipher + Keystore — наlater).

## 6. Остаточные риски
- Клиент недоверенный: XP/стрики могут быть подделаны в модифицированном APK — поэтому finais начисления только на сервере.
- Кэш подсказок на устройстве может быть извлечён root-пользователем — не содержит PII, только текст подсказки.

## 7. Связанные тесты
- Backend: SQLi, IDOR, rate limit, authZ.
- Client: R8 сжатие, отсутствие секретов в APK, certificate pinning.
Оригинальная реализация тестов — см. `android/app/src/test/...` (заглушки) и бэкенд-тесты (раздел 8).
