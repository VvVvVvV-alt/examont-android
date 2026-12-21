# Экзамент — Android-тренажёр ЕГЭ/ОГЭ

Оригинальный тренажёр для подготовки к ЕГЭ и ОГЭ по всем предметам: короткие сессии, геймификация (XP, серия дней, дневная цель) и ИИ-подсказка «Не понял». У приложения собственный бренд, визуал, маскот и тексты.

> БД (Room / SQLCipher) пока не подключена — будет добавлена отдельно. Сейчас реализованы экраны, навигация, DI, сетевой слой, заглушки репозиториев и полная логика подсказки «Не понял».

## Скриншоты (реальные, с эмулятора Android 37)

| Онбординг | Главная (XP, серия, цель) | Задание |
|---|---|---|
| ![Онбординг](screenshots/01-onboarding.png) | ![Главная](screenshots/02-home.png) | ![Задание](screenshots/03-task.png) |

| Выбран ответ | Подсказка «Не понял» | Проверка ответа |
|---|---|---|
| ![Выбран ответ](screenshots/04-task-selected.png) | ![Подсказка](screenshots/05-hint.png) | ![Результат](screenshots/06-result.png) |

## Бренд (оригинальный)

- **Название:** Экзамент
- **Пакет:** `com.examont.app`
- **Маскот:** бобр **Бобрсвет** в выпускной шапке и очках (`res/drawable/ic_bobrsvet.xml`, только векторные `<path>`).
- **Палитра:** индиго-фиолетовый `#5B4AEC` + оранжевый `#F6A700` + кремовый фон `#FCFAFF`.
- **Шрифт:** системный шрифт Android (без сторонних шрифтов).
- **Тексты:** собственные, на русском языке.

## Стек

- Kotlin 1.9.24, Jetpack Compose (BOM 2024.06.00), Material 3
- MVVM, Hilt DI, Coroutines + Flow
- Navigation Compose
- Retrofit 2.11 + Gson + OkHttp 4.12
- Room / SQLCipher — отложены по запросу

## Что уже работает в демо-режиме (без бэкенда)

- Онбординг с маскотом → главная с карточками **XP / Серия / Цель** и списком предметов.
- Экран задания: вопрос, 4 варианта ответа, выбор варианта.
- **«Не понял»** — показывает короткую подсказку (2–4 предложения, без готового ответа) с указанием источника (`llm_cache`). При недоступности ИИ — fallback на статическую подсказку `Task.staticHint`.
- **«Проверить»** — проверка ответа, объяснение и начисление XP (в демо — локальная заглушка `SubmitAttemptUseCase`; в продакшене проверка только на сервере).
- Каждое задание содержит `source`, `license`, `year` (ФИПИ / демо-примеры).

## Структура (android/)

```
android/
├── build.gradle.kts           корневой Gradle-скрипт (AGP 8.5.2, Kotlin 1.9.24, Hilt 2.51.1)
├── settings.gradle.kts        модули :app, :core
├── gradle.properties          + android.overridePathCheck=true (кириллица в пути)
├── gradlew / gradlew.bat      Gradle wrapper 8.9
├── app/
│   ├── build.gradle.kts
│   ├── src/main/AndroidManifest.xml
│   ├── src/main/res/...       бренд, цвета, тема, маскот, network_security_config
│   ├── src/main/java/com/examont/app/
│   │   ├── di/                Hilt: ExamontApplication, NetworkModule, AppModule
│   │   ├── theme/             Color, Type, Theme
│   │   ├── ui/
│   │   │   ├── MainActivity.kt              NavHost + маршруты
│   │   │   ├── onboarding/OnboardingScreen.kt
│   │   │   ├── home/HomeScreen.kt, HomeViewModel.kt
│   │   │   ├── task/TaskScreen.kt, TaskViewModel.kt   ← кнопка «Не понял»
│   │   │   ├── profile/ProfileScreen.kt
│   │   │   ├── subscription/SubscriptionScreen.kt
│   │   │   └── common/TaskCard.kt, LoadingScreen.kt, ErrorScreen.kt
│   │   └── proguard-rules.pro
│   ├── src/test/...           юнит-тесты (логика подсказок, репозиторий, security-заглушки)
│   └── src/androidTest/...    Compose UI-тест TaskCard
├── core/
│   ├── build.gradle.kts
│   └── src/main/java/com/examont/core/
│       ├── model/             Task, Variant, Hint, AnswerResult, ApiModels
│       ├── network/ApiService.kt, ApiClient.kt
│       ├── repository/        TaskRepository (stub), AiHintRepository (stub)
│       └── usecase/           RequestAiHintUseCase, SubmitAttemptUseCase
├── backend/openapi.yaml       спецификация REST API бэкенда
├── docs/                      threat-model, masvs-checklist, content-import, license-registry
├── screenshots/               реальные скриншоты с эмулятора
├── dist/examont-1.0.0-debug.apk   собранный debug-APK (в .gitignore)
└── .github/workflows/android-ci.yml   CI: сборка APK + юнит-тесты
```

## Ключевая фича: кнопка «Не понял»

На экране задания, после выбора варианта, пользователь нажимает **«Не понял»**:

1. Клиент шлёт запрос на бэкенд `/ai/hint` с текстом задания и выбранным вариантом.
2. Бэкенд формирует промт: *«Дай короткую подсказку в 2–4 предложения, как решать задание, не давай готовый ответ»* + текст задания + вариант.
3. Ключ LLM **не хранится в APK** — только на бэкенде.
4. Ответ кэшируется в `ai_hint_cache` по `task_id`.
5. Лимит: N бесплатных подсказок в день, дальше — подписка. Rate limiting на пользователя и IP.
6. Если LLM недоступен — fallback на статическую подсказку (`Task.staticHint`).

В демо-режиме `AiHintRepositoryStub` возвращает заготовленную подсказку с источником `llm_cache`.

## Запуск

Требуется JDK 17 и Android SDK (platform `android-34`, build-tools `34.0.0`). Android Studio — Giraffe или новее.

```powershell
cd android

# Собрать отладочный APK
.\gradlew.bat :app:assembleDebug

# Юнит-тесты
.\gradlew.bat :app:testDebugUnitTest

# Lint
.\gradlew.bat :app:lintDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`. Готовый файл также лежит в `dist/examont-1.0.0-debug.apk`.

`local.properties` (путь к SDK) в репозиторий не коммитится — Android Studio создаёт его сама, либо укажите `sdk.dir` вручную. `BuildConfig.API_BASE_URL` подставляется при сборке; для разработки используется placeholder `https://api.examont.invalid/api` — реальный URL и секреты задаются на сервере сборки, **не коммитятся и не попадают в APK**.

### Если проект лежит в папке с кириллицей

AGP блокирует не-ASCII пути, поэтому в `gradle.properties` добавлено `android.overridePathCheck=true` — сборка APK работает. Единственное известное ограничение: JUnit-воркер Gradle на Windows не находит классы тестов по кириллическому пути (`ClassNotFoundException`). Обход — прогнать тесты из копии проекта в ASCII-пути (например, `%TEMP%\examont-test`) или включить в Windows «Beta: Use Unicode UTF-8 for worldwide language support».

## Как установить APK на телефон

1. Скопируйте `dist/examont-1.0.0-debug.apk` на телефон (USB, облако, Telegram «Избранное»).
2. Откройте файл на телефоне и разрешите установку из неизвестных источников.
3. Либо через USB с включённой отладкой:
   ```powershell
   adb install -r dist\examont-1.0.0-debug.apk
   ```

## Конфиденциальность

- PII не собирается сверх необходимого (email, имя — опционально).
- Логи не содержат PII.
- Резервное копирование приложения отключено (`android:allowBackup="false"`, `dataExtractionRules`).
- Ключ LLM не покидает бэкенд.

## Политика конфиденциальности (кратко)

1. Мы собираем только данные, необходимые для работы приложения: имя, email (опционально), прогресс, XP, серия дней.
2. Данные хранятся на сервере с шифрованием и на устройстве в защищённом хранилище.
3. Мы не передаём персональные данные третьим лицам, кроме как необходимо для работы сервиса.
4. Ключ ИИ-модели не доступен в приложении; подсказки запрашиваются через наш бэкенд.
5. Вы можете запросить удаление профиля и всех связанных данных.

## Безопасность (проектные требования)

- TLS; certificate pinning — при подключении реального бэкенда.
- JWT: краткий access + refresh, Argon2id для паролей, captcha на регистрации.
- Проверка ответов и начисление XP — только на сервере (античит).
- Prepared statements / ORM, allowlist сортировок, лимиты ввода.
- Нет секретов в APK; для release включаются R8/ProGuard и подпись.
- Rate limiting, WAF, аудит-логи, бэкапы.
- Админ-контур с 2FA.

Подробнее — `docs/threat-model.md` и `docs/masvs-checklist.md`.

## CI

`.github/workflows/android-ci.yml` (запускается из корня репозитория `android/`):
- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- выгрузка `app-debug.apk` как артефакта

## Планы

- Подключение Room + SQLCipher (БД, оффлайн-кеш).
- Реальный бэкенд (Ktor / Spring Boot / Supabase) с PostgreSQL и RLS.
- WorkManager + уведомления, стрики, лиги, достижения.
- Админка с 2FA и импортом контента.
- Интеграционные и security-тесты бэкенда (SQLi, IDOR, rate limit).
