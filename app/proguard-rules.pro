# R8 Full-Mode Obfuscation & Shrinking Rules for EdgeFirst Puzzle
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-allowaccessmodification

# Strip debug/verbose logs in release while preserving i/w/e diagnostics
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# Android entry points
-keep public class com.example.puzzle.MainActivity {
    public <init>(...);
}

# AndroidX Startup, WorkManager & Room (required by AdMob play-services-ads)
-keep public class androidx.startup.InitializationProvider {
    public <init>(...);
}
-keep class * extends androidx.startup.Initializer {
    public <init>(...);
}
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(...);
}

# Google Play Billing 7.x
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Google Mobile Ads (AdMob) & User Messaging Platform (UMP)
-keep class com.google.android.gms.ads.** { *; }
-keep public class * extends com.google.android.gms.ads.AdListener
-dontwarn com.google.android.gms.ads.**
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# MLKit Code Scanner
-keep class com.google.mlkit.vision.codescanner.** { *; }
-keep class com.google.mlkit.vision.barcode.** { *; }
-dontwarn com.google.mlkit.**

# Coroutines & Lifecycle
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-dontwarn kotlinx.atomicfu.**
-dontwarn org.jetbrains.skia.**
