# Р8/ProGuard для release-сборки.
# Не добавлять здесь ключи, токены и URL внутренних сервисов.

-keep class com.examont.app.BuildConfig { *; }
-keep class com.examont.core.model.** { *; }

# Сохранять модели для Gson
-keepattributes Signature
-keepattributes *Annotation*

-keep class com.examont.core.model.* { *; }

# Hilt
-keep class com.examont.app.di.** { *; }
-keep class * extends com.examont.app.di.Hilt_** { *; }
-dontwarn com.examont.app.di.Hilt_*
-dontwarn androidx.hilt.**

# Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
