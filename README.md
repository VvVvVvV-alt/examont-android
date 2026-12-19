# Экзамент — Android-тренажёр ЕГЭ/ОГЭ

Оригинальный тренажёр для подготовки к ЕГЭ и ОГЭ по всем предметам в духе短ких сессий, геймификации и прогресса — но со своим брендом, визуалом, маскотом и текстами.

**Важно:** приложение не использует название, логотип, сову-маскота, звуки, шрифты и тексты Duolingo. Бренд «Duolingo» не упоминается в названии, описании, ключевых словах или иконке.

> БД (Room / SQLCipher) пока не подключена — будет добавлена отдельно. Реализована архитектура, экраны, DI, сеть, заглушки репозиториев и логика ИИ-подсказки «Не понял».

## Бренд (оригинальный)

- **Название:** Экзамент
- **Пакет:** `com.examont.app`
- **Маскот:** бобр **Бобрсвет** в выпускной шапке и очках (`res/drawable/ic_bobrsvet.xml`). Никаких сов.
- **Палитра:** индиго-фиолетовый `#5B4AEC` + оранжевый `#F6A700` + кремовый фон `#FCFAFF`. Никаких зелёных оттенков Duolingo.
- **Шрифт:** Roboto (системный / Google Fonts), не шрифт Duolingo.
- **Тексты:** собственные, на русском языке.

## Стек

- Kotlin, Jetpack Compose, Material 3
- MVVM / MVI, Hilt DI, Coroutines + Flow
- Navigation Compose
- Retrofit + Gson, OkHttp (логгирование только в debug)
- WorkManager (напоминания — на later)
- EncryptedSharedPreferences / Android Keystore (заготовка)
- Room / SQLCipher — отложены по запросу

## Структура (android/)

```
android/
├── build.gradle.kts           корневой Gradle-скрипт
├── settings.gradle.kts        модули :app, :core
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   ├── src/main/AndroidManifest.xml
│   ├── src/main/res/...       ресурсы бренда, цвета, тема, маскот, network_security_config
│   ├── src/main/java/com/examont/app/
│   │   ├── di/                Hilt (ExamontApplication, NetworkModule)
│   │   ├── theme/             Color, Type, Theme
│   │   ├── ui/
│   │   │   ├── MainActivity.kt
│   │   │   ├── onboarding/OnboardingScreen.kt
│   │   │   ├── home/HomeScreen.kt, HomeViewModel.kt
│   │   │   ├── task/TaskScreen.kt, TaskViewModel.kt   ← экран с кнопкой «Не понял»
│   │   │   ├── profile/ProfileScreen.kt
│   │   │   ├── subscription/SubscriptionScreen.kt
│   │   │   ├── navigation/Navigation.kt
│   │   │   └── common/TaskCard.kt, LoadingScreen.kt, ErrorScreen.kt
│   │   └── proguard-rules.pro
│   ├── src/test/...           юнит-тесты (логика подсказок, репозиторий, security-заглушки)
│   └── src/androidTest/...    Compose UI-тесты
├── core/
│   ├── build.gradle.kts
│   └── src/main/java/com/examont/core/
│       ├── model/             Task, Variant, Subject, UserProfile, Hint, AnswerResult
│       ├── network/ApiService.kt, ApiClient.kt
│       ├── repository/        TaskRepository (stub), AiHintRepository (stub)
│       └── usecase/           RequestAiHintUseCase, SubmitAttemptUseCase
├── backend/
│   └── openapi.yaml           спецификация REST API бэкенда
├── docs/
│   ├── threat-model.md        STRIDE threat model
│   ├── masvs-checklist.md     OWASP MASVS чек-лист
│   ├── content-import.md      схема импорта JSON/CSV, валидация, админка
│   └── license-registry.md    лицензионный реестр заданий (source/license/year)
└── .github/workflows/android-ci.yml   CI: сборка, тесты, lint, scan зависимостей
```

## Ключевая фича: кнопка «Не понял»

На экране задания, после выбора варианта, пользователь нажимает **«Не понял»**:

1. Клиент шлёт запрос на бэкенд `/ai/hint` с текстом задания и выбранным вариантом.
2. Бэкенд формирует промт: *«Дай короткую подсказку в 2–4 предложения, как решать задание, не давай готовый ответ»* + текст задания + вариант.
3. Ключ LLM **не хранится в APK** — только на бэкенде.
4. Ответ кэшируется в `ai_hint_cache` по `task_id` + тип подсказки (скорость и экономия).
5. Лимит: N бесплатных подсказок в день, дальше — подписка/реклама. Rate limiting на пользователя и IP.
6. Если LLM недоступен — fallback на статическую подсказку (`Task.staticHint`).

## Запуск

Требуется Android Studio (Giraffe или новее) и Android SDK.

```powershell
# Клонировать репозиторий
cd android

# Собрать отладочный APK
./gradlew :app:assembleDebug

# Запустить юнит-тесты
./gradlew :app:testDebugUnitTest

# Запустить lint
./gradlew :app:lintDebug
```

`BuildConfig.API_BASE_URL` подставляется при сборке. Для разработки используется placeholder `https://api.examont.invalid/api` — реальный URL и секреты поднимаются на сервере сборки / через `local.properties`, **не коммитятся и не попадают в APK**.

## Конфиденциальность

- PII не собирается сверх необходимого (email, имя — опционально).
- Логи не содержат PII.
- Резервное копирование приложения отключено (`android:allowBackup="false"`, `dataExtractionRules`).
- Ключ LLM не покидает бэкенд.
- Полная политика конфиденциальности — см. раздел ниже.

## Политика конфициальности (кратко)

1. Мы собираем только данные, необходимые для работы приложения: имя, email (опционально), прогресс, XP,シリーズ.
2. Данные хранятся на сервере с шифрованием и на устройстве в защищённом хранилище.
3. Мы не передаём персональные данные третьим лицам, кроме как необходимо для работы сервиса.
4. Ключ ИИ-модели не доступен в приложении; подсказки запрашиваются через наш бэкенд.
5. Вы можете запросить удаление профиля и всех связанных данных.

## Безопасность

- TLS, certificate pinning.
- JWT: краткий access + refresh, Argon2id для паролей, captcha на регистрации.
- Проверка ответов и начисление XP — только на сервере (античит).
- Prepared statements / ORM, allowlist сортировок, лимиты ввода.
- R8/ProGuard, нет секретов в APK.
- Rate limiting, WAF, аудит-логи, бэкапы.
- Админ-контур с 2FA.

## CI

В `.github/workflows/android-ci.yml`:
- сборка `:app:assembleDebug`
- юнит-тесты `:app:testDebugUnitTest`
- lint `:app:lintDebug`
- отчёт зависимостей (сканирование уязвимостей)

## Планы (по запросу)

- Подключение Room + SQLCipher (БД, оффлайн-кеш).
- Реальный бэкенд (Ktor / Spring Boot / Supabase) с PostgreSQL и RLS.
- WorkManager + уведомления, стрики, лиги, достижения.
- Админка с 2FA и импортом контента.
- Интеграционные и security-тесты бэкенда (SQLi, IDOR, rate limit).
