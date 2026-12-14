# proguard-rules.pro — правила R8/ProGuard для release-сборки.
# Подключается в buildTypes.release.proguardFiles(...).
# R8 обфусцирует, сжимает и оптимизирует код.
# Consumer-правила Hilt/Room/Compose подключаются автоматически из AAR.

# Сохраняем информацию о строках кода — для отладки стектрейсов release.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Сохраняем аннотации (нужно для reflection в некоторых библиотеках).
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepattributes *Annotation*

# --- Заготовки под будущие библиотеки (раскомментируй при добавлении) ---

# kotlinx.serialization:
# -keepattributes *Annotation*, InnerClasses
# -dontnote kotlinx.serialization.AnnotationsKt
# -keep,includedescriptorclasses class com.acetools.finance.**$$serializer { *; }
# -keepclassmembers class com.acetools.finance.** { *** Companion; }
# -keepclasseswithmembers class com.acetools.finance.** {
#     kotlinx.serialization.KSerializer serializer(...);
# }

# Retrofit / OkHttp:
# -dontwarn okhttp3.**
# -dontwarn okio.**
# -dontwarn retrofit2.**
# -keepclasseswithmembers class * { @retrofit2.http.* <methods>; }