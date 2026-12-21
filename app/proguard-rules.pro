# The first stable release keeps minification disabled; retain bridge methods if enabled later.
-keepattributes JavascriptInterface
-keepclassmembers class * { @android.webkit.JavascriptInterface <methods>; }
-keepclassmembers class com.daftar.kashofat.MainActivity$AndroidBridge { public *; }
-keep class androidx.biometric.** { *; }
-dontwarn androidx.biometric.**
