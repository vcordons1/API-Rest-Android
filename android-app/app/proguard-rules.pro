# Proguard rules
-keepattributes *Annotation*
-keepattributes Signature
-keepclassmembers class com.example.tareasapp.data.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
