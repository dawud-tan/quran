# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Play Console's edge-to-edge check looks for a call to androidx.activity.EdgeToEdge.enable()
# in the shipped dex. Unkept, R8 inlines it into MainActivity.onCreate and renames the
# class, and Play then reports that the app may not display edge-to-edge.
-keep class androidx.activity.EdgeToEdge {
    public static void enable(...);
}
# ...and with its parameter types unrenamed, so the call reads enable(ComponentActivity).
-keepnames class androidx.activity.ComponentActivity
-keepnames class androidx.activity.SystemBarStyle

# EdgeToEdge.enable() (every androidx.activity version, and WindowCompat.enableEdgeToEdge)
# still calls these two, which Android 15 deprecated and Play flags. They do nothing on
# API 35+ for an app targeting 35+; below that, Base.Theme.Suara (values/themes.xml and
# values-night/themes.xml) supplies the bar colours instead. This strips them from every
# library, not just androidx.activity.
-assumenosideeffects class android.view.Window {
    public void setStatusBarColor(int);
    public void setNavigationBarColor(int);
}
