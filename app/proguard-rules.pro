# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep models used by Supabase and Kotlinx Serialization
-keep class com.example.trenpagodigital.domain.model.** { *; }
-keepattributes *Annotation*, EnclosingMethod, Signature
-keepnames class kotlinx.serialization.internal.EnumSerializer

# Keep Room entities and DAOs
-keep class com.example.trenpagodigital.data.local.** { *; }
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Entity
-keep class * extends androidx.room.Dao

# Supabase-kt and Ktor
-keep class io.github.jan.supabase.** { *; }
-keep class io.ktor.** { *; }
