# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.pama.plant2.mechanics.domain.model.**$$serializer { *; }
-keepclassmembers class com.pama.plant2.mechanics.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.pama.plant2.mechanics.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit2 & OkHttp3
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Signature
-keepattributes Exceptions
-keep class com.pama.plant2.mechanics.data.remote.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Hilt / WorkManager
-keep class * extends androidx.work.CoroutineWorker { *; }
