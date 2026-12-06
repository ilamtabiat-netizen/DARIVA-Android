
# DARIVA Android App
# ProGuard configuration

# Keep application activity
-keep public class com.dariva.app.MainActivity {
    public *;
}

# Keep JavaScript interfaces used by WebView
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Preserve WebView-related classes
-keep class android.webkit.** { *; }
