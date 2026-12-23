# Project-specific rules are added when release integrations are introduced.

# Keep Room database entities and DAOs
-keep class com.farm.cattlemanager.core.database.entity.** { *; }
-keep class com.farm.cattlemanager.core.database.dao.** { *; }
-keep class com.farm.cattlemanager.core.database.FarmDatabase { *; }

# Keep Koin modules and components
-keep class com.farm.cattlemanager.core.preferences.PreferencesModule { *; }
-keep class com.farm.cattlemanager.feature.herd.HerdModule { *; }
-keep class com.farm.cattlemanager.feature.feed.FeedModule { *; }
-keep class com.farm.cattlemanager.feature.calendar.CalendarModule { *; }
-keep class com.farm.cattlemanager.feature.settings.SettingsModule { *; }
-keep class com.farm.cattlemanager.core.sync.SyncWorker { *; }

# Keep ViewModel classes and constructors for Koin injection
-keep class com.farm.cattlemanager.feature.**.*ViewModel { *; }
-keepclassmembers class com.farm.cattlemanager.feature.**.*ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep Koin ViewModel factories and definitions
-keep class org.koin.androidx.viewmodel.** { *; }
-keep class org.koin.core.module.definition.** { *; }

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Google Drive API classes
-keep class com.google.api.client.** { *; }
-keep class com.google.api.services.drive.** { *; }
-keep class com.google.auth.** { *; }
-keep class com.google.http.client.** { *; }

# Keep OpenCSV classes
-keep class com.opencsv.** { *; }

# Keep Gson classes
-keep class com.google.gson.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep RxJava (if used)
-keep class io.reactivex.rxjava3.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep WorkManager
-keep class androidx.work.** { *; }

# Keep Room runtime
-keep class androidx.room.** { *; }

# Keep Navigation
-keep class androidx.navigation.** { *; }

# Keep Lifecycle
-keep class androidx.lifecycle.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep Koin
-keep class org.koin.** { *; }

# Keep ProGuard annotations
-keep class com.farm.cattlemanager.BuildConfig { *; }

# Optimize
-optimizations !code/simplification/arithmetic,!field/*,!class/merging/*
-optimizationpasses 5

# Don't obfuscate resource references
-keepclassmembers class **.R$* {
    public static <fields>;
}

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializables
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Keep annotations
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes SourceFile
-keepattributes LineNumberTable
-keepattributes LocalVariableTable
-keepattributes LocalVariableTypeTable

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}

# Suppress missing optional dependencies from Google Auth / Apache HTTP
-dontwarn org.apache.logging.log4j.**
-dontwarn org.ietf.jgss.**
-dontwarn org.slf4j.**
-dontwarn org.apache.commons.logging.**