# R8 Full-Mode Obfuscation & Shrinking Rules for EdgeFirst Puzzle
-repackageclasses 'p'
-renamesourcefileattribute SourceFile
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-allowaccessmodification

# Strip debug/verbose logs in release while preserving i/w/e diagnostics
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# Android entry points (MainActivity & Manifest components are also kept by aapt_rules.txt)
-keep public class com.example.puzzle.MainActivity {
    public <init>(...);
}

# Google Play Billing 7.x
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Google Mobile Ads (AdMob)
-keep class com.google.android.gms.ads.** { *; }
-keep public class * extends com.google.android.gms.ads.AdListener
-dontwarn com.google.android.gms.ads.**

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
