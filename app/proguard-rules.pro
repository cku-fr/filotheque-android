# Add project specific ProGuard rules here.

# kotlinx.serialization runtime & generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep serialized models used by backup, OTA update, and local JSON seeding
-keep,includedescriptorclasses class com.filotheque.app.data.backup.**$$serializer { *; }
-keepclassmembers class com.filotheque.app.data.backup.** {
    *** Companion;
}
-keepclasseswithmembers class com.filotheque.app.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.filotheque.app.data.update.**$$serializer { *; }
-keepclassmembers class com.filotheque.app.data.update.** {
    *** Companion;
}
-keepclasseswithmembers class com.filotheque.app.data.update.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.filotheque.app.data.local.**$$serializer { *; }
-keepclassmembers class com.filotheque.app.data.local.** {
    *** Companion;
}
-keepclasseswithmembers class com.filotheque.app.data.local.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities, DAOs, and generated database classes
-keep class com.filotheque.app.data.local.entity.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Strip debug/verbose Log calls in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
