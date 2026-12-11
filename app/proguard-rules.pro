# Android ProGuard/R8 rules for Thumb Curfew

# Keep core components so they aren't completely wiped out or renamed in a way that breaks Intents/Manifest declarations
-keep class com.thumbcurfew.app.MainActivity { *; }
-keep class com.thumbcurfew.app.BlockerService { *; }

# General ProGuard rules for Android Jetpack Compose & Kotlin
-keep class kotlin.Metadata { *; }
-keepclassmembers class ** {
    @androidx.compose.runtime.Composable *;
}

# Strip debug and verbose logging from release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
