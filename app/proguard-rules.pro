# Hilt
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel

# metadata-extractor
-keep class com.drew.** { *; }

# hutool-core (pulled in by UVCAndroid) references desktop-JDK packages that Android does not
# have. Those code paths are never reached on Android; without these lines R8 stops the release
# build with "Missing classes detected".
-dontwarn java.awt.**
-dontwarn java.beans.**
-dontwarn javax.naming.**

# Drop verbose and debug log calls from release builds. Info, warning and error logs stay.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
