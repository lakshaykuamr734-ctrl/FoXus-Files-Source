# FoXus Release R8 / ProGuard Configuration
# Keeps native JNI bridges (WebRTC), Room/Firestore models, Razorpay callbacks, and Crash Stacktraces.
# Official consumer ProGuard rules bundled in Firebase, Play Billing, AndroidX, OkHttp, Moshi, and
# kotlinx-serialization AARs are merged automatically by AGP/R8.

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Kotlin Metadata & Serialization
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.reflect.**

# FoXus Entry Points & System Components
-keep class com.example.FocusForestApp { *; }
-keep class com.example.MainActivity { *; }
-keep class com.example.blocking.** { *; }
-keep class com.example.notifications.** { *; }
-keep class com.example.lock.** { *; }
-keep class com.example.service.** { *; }

# Keep Android WebView JavaScript interfaces (e.g. Razorpay Checkout)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# FoXus Data Models, Room Entities/DAOs, Vouchers & Firestore Sync
-keep class com.example.data.local.FocusForestDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep class com.example.data.local.entity.** { *; }
-keep class com.example.data.local.dao.** { *; }
-keep class com.example.data.sync.** { *; }
-keep class com.example.domain.voucher.** { *; }
-keep class com.example.domain.model.** { *; }

# WebRTC (io.getstream:stream-webrtc-android — JNI C++ native bridges)
-keep class org.webrtc.** { *; }
-dontwarn org.webrtc.**

# Firebase AI Logic Live API & Ktor WebSocket internals
-keep class com.google.firebase.ai.** { *; }
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**

# Razorpay Checkout & Callbacks
-keep class com.razorpay.** { *; }
-dontwarn com.razorpay.**
-keepclassmembers class * implements com.razorpay.PaymentResultWithDataListener {
    public void onPaymentSuccess(...);
    public void onPaymentError(...);
}
-keepclassmembers class * implements com.razorpay.PaymentResultListener {
    public void onPaymentSuccess(...);
    public void onPaymentError(...);
}

# OkHttp / Retrofit / Moshi / kotlinx-serialization
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Silence benign R8 warnings from transitive annotations / desktop stubs
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.conscrypt.**
-dontwarn javax.annotation.**
-dontwarn javax.naming.**
-dontwarn java.lang.instrument.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
