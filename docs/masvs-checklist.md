# Чек-лист OWASP MASVS (мобильная безопасность)

Статус: **планируется / частично реализовано**. БД (Room/SQLCipher) подключается отдельно — см. раздел «БД пока не добавлена».

## MSTG-STORAGE (хранение данных)
- [ ] MSTG-STORAGE-1: Нет конфиденциальных данных в логах (Logcat без PII).
- [ ] MSTG-STORAGE-2: Credentials/ключи не хранятся в SharedPreferences в открытом виде — EncryptedSharedPreferences + Android Keystore.
- [ ] MSTG-STORAGE-3: Нет конфиденциальных данных в резервных копиях — `android:allowBackup="false"`, `dataExtractionRules` exclude.
- [ ] MSTG-STORAGE-4: БД зашифрована SQLCipher + ключ из Android Keystore (на later — после подключения Room).
- [ ] MSTG-STORAGE-5: Кэш ИИ-подсказок не содержит PII.

## MSTG-CRYPTO (криптография)
- [ ] MSTG-CRYPTO-1: TLS 1.2+ для всего сетевого трафика.
- [ ] MSTG-CRYPTO-2: Certificate pinning для домена бэкенда (NetworkSecurityConfig + OkHttp CertificatePinner — pin подставляется на сервере сборки).
- [ ] MSTG-CRYPTO-3: Пароли хешируются Argon2id на сервере.
- [ ] MSTG-CRYPTO-4: JWT подписан стойким алгоритмом (RS256/HS256 с высокой энтропией),短коживущий access.

## MSTG-AUTH (аутентификация и сессия)
- [ ] MSTG-AUTH-1: Email/пароль + соцсети, верификация email.
- [ ] MSTG-AUTH-2: Captcha на регистрации.
- [ ] MSTG-AUTH-3: Короткий access + refresh-токен, ротация, ревокация.
- [ ] MSTG-AUTH-4: Токены хранятся в защищённом хранилище (EncryptedSharedPreferences/Keystore).

## MSTG-NETWORK (сеть)
- [ ] MSTG-NETWORK-1: Весь трафик через TLS, cleartext запрещён.
- [ ] MSTG-NETWORK-2: Сертификат сервера проверяется (pinning).
- [ ] MSTG-NETWORK-3: API-ключ LLM только на сервере, клиент не знает URL внутренних LLM-сервисов.

## MSTG-PLATFORM (платформа)
- [ ] MSTG-PLATFORM-1: Нет уязвимых IPC/экспортированных компонентов без необходимости.
- [ ] MSTG-PLATFORM-2: Рекомендованные permissions (INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS).

## MSTG-CODE (код и компиляция)
- [ ] MSTG-CODE-1: R8/ProGuard включён в release, обфускация.
- [ ] MSTG-CODE-2: Нет секретов/ключей/URL внутренних сервисов в APK (проверка на CI).
- [ ] MSTG-CODE-3: Prepared statements / ORM — только на бэкенде (клиент не выполняет SQL).
- [ ] MSTG-CODE-4: Allowlist для сортировок/фильтров; лимиты на размер входных данных.

## MSTG-RESILIENCE (устойчивость кreverse engineering)
- [ ] MSTG-RESILIENCE-1: Проверка на отладочную сборку (debug) в release-логике, где нужно.
- [ ] MSTG-RESILIENCE-2: Контроль целостности (опционально SafetyNet/App Check — на later).

## MSTG-PRIVACY (конфиденциальность)
- [ ] MSTG-PRIVACY-1: Минимизация сбора PII.
- [ ] MSTG-PRIVACY-2: Политика конфиденциальности (см. android/README.md).
- [ ] MSTG-PRIVACY-3: Пользователь может удалить профиль и данные.

## Статус по項目
| Управление | Статус | Комментарий |
|------------|--------|-------------|
| TLS + pinning | Планировано | NetworkSecurityConfig создан; pin — на сервере сборки |
| EncryptedSharedPreferences | Заготовка | Зависимость подключена, использование — на later |
| SQLCipher + Room | Не добавлено | БД отложена по запросу |
| R8/ProGuard | Настроено | proguard-rules.pro создан |
| Секреты вне APK | Настроено | placeholder URL, секрет на CI/сервере |
