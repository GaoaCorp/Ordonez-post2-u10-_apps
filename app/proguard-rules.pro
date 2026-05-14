# Reglas de ProGuard
-dontwarn org.jetbrains.annotations.**
-keep class com.example.myapp.** { *; }

# Firebase Remote Config
-keep class com.google.firebase.remoteconfig.** { *; }
