# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Firestore DTO annotations
-keepattributes *Annotation*
-keep class com.kutirakone.data.remote.firestore.dto.** { *; }
-keep class com.kutirakone.data.local.room.entity.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-dontwarn com.google.gson.**

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class com.kutirakone.**$\ { *; }
-keepclassmembers class com.kutirakone.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Coil
-keep class coil3.** { *; }
-dontwarn coil3.**

# Coroutines
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
