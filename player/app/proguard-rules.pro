# FFmpeg JNI shims: class and member names must stay intact for
# FindClass / RegisterNatives / GetMethodID lookups in libffmpegJNI.so
-keep class androidx.media3.decoder.ffmpeg.** { *; }

# OkHttp / Okio (official rules)
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# Coil
-dontwarn coil.**
