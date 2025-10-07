# Keep Fragment classes and their members
-keep class androidx.fragment.app.Fragment { *; }

# Keep Fragment state classes and their members
-keep class androidx.fragment.app.FragmentState { *; }
-keep class androidx.fragment.app.FragmentManagerState { *; }
# Remove this line as androidx.fragment.app.FragmentStatePager doesn't exist
# -keep class androidx.fragment.app.FragmentStatePager { *; }
-keep class androidx.fragment.app.FragmentManagerImpl { *; }

# Keep Parcelable implementations used by Fragments
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity {
    *;
}

# Keep all classes and methods related to SharedPreferences
-keep class android.app.** { *; }
-keep class android.content.SharedPreferences* { *; }


# ── Gson / Firebase Remote-Config models ─────────────────────────────
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity.** { *; }
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues { *; }

# Keep generic signatures and annotations that Gson needs
-keepattributes Signature
-keepattributes *Annotation*

# Keep TypeToken's generic info
-keep class com.google.gson.reflect.TypeToken

-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keep @androidx.annotation.Keep interface * { *; }



# Keep model class
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.onboarding.entity.OnBoardingPageModel { *; }

# Keep Gson generic types (optional but useful)
-keep class com.google.gson.reflect.TypeToken



# Keep all classes and methods related to onSharedPreferenceChanged method in the specified package
-keepclassmembers class com.google.android.* {
    *;
}

# Keep all classes and methods related to MobileAds initialization
-keep class com.google.android.gms.ads.MobileAds {
    *;
}

# Keep all classes and methods related to your SplashActivity
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash {
    *;
}

-keepclassmembers class com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash {
    *;
}

-keepclassmembers class com.hangoverstudios.faceswap.ai.art.avatar.generator.data.ImageUtils{
    *;
}
-keepclassmembers class com.hangoverstudios.faceswap.ai.art.avatar.generator.data.PhotoData{
    *;
}


# Keep all classes related to SharedPreferences
-keep class android.content.SharedPreferences* {
    *;
}

# Keep all classes related to SharedPreferences.Editor
-keep class android.content.SharedPreferences$Editor {
    *;
}

# Keep all methods related to SharedPreferences
-keepclassmembers class android.content.SharedPreferences* {
    *;
}

# Keep all methods related to SharedPreferences.Editor
-keepclassmembers class android.content.SharedPreferences$Editor {
    *;
}


# Keep Fragment tags used in FragmentTransactions
-keepclassmembers class * {
    @androidx.fragment.app.FragmentTransaction$* <fields>;
}


-assumenosideeffects class java.io.PrintStream {
    public void println(%);
    public void print(%);
}

# Keep methods related to Fragment lifecycle
-keepclassmembers class * {
    @androidx.fragment.app.* <methods>;
}

# Keep SavedState classes for Fragments
-keep class androidx.fragment.app.Fragment$SavedState { *; }

# Optimization options
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-dontpreverify
-verbose

# Obfuscation options
-keepattributes *Annotation*

# Renaming options
-useuniqueclassmembernames
-flattenpackagehierarchy ''
-repackageclasses ''

# Remove all logs from the project
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** e(...);
    public static *** i(...);
    public static *** v(...);
    public static *** w(...);
    public static *** wtf(...);
}

# Keep AndroidX classes and their members
-keep class androidx.** {
    *;
}

-keepclassmembers class **.R$* {
    public static <fields>;
}
-keep class **.R$*


# Keep support library classes and their members
-keep class android.support.** {
    *;
}

# Keep no classes and members
-keep class * {}

-dontwarn android.support.design.**
-dontwarn com.androidquery.auth.**
-keep class android.support.design.** { *; }
-keep interface android.support.design.** { *; }
-keep public class android.support.design.R$* { *; }
-dontwarn com.google.android.gms.**
-keep class com.google.android.gms.**
-dontwarn okio.**
-keep class com.google.ads.**


# Remove commented lines
-optimizations !code/removelocomments

-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.SimpleBootReciver {
    <init>();
    <methods>;
}


# Keep FCM classes
-keep class com.google.firebase.messaging.** { *; }
-keep class com.google.firebase.iid.** { *; }

# Keep FCM service
-keepclassmembers class com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.MyFirebaseMessagingService {
  public void onMessageReceived(com.google.firebase.messaging.RemoteMessage);
}

# Keep any custom service extending FirebaseMessagingService
-keepclassmembers class com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.MyFirebaseMessagingService {
  public void onMessageReceived(com.google.firebase.messaging.RemoteMessage);
}

# Keep FCM analytics classes
-keep class com.google.android.gms.measurement.AppMeasurementReceiver { *; }
-keep class com.google.android.gms.measurement.AppMeasurementService { *; }


# Keep BillingClient classes and methods
-keep class com.android.billingclient.** { *; }
# Keep InAppBillingService classes and methods
-keep class com.android.vending.billing.** { *; }
# Keep specific classes in your app package
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP.iap.** { *; }

 # Keep Android core classes
-keep class android.** { *; }

# Keep other necessary classes and methods
-keep class * extends android.app.Activity { *; }
-keep class * extends android.app.Application { *; }
-keep class * extends android.app.Service { *; }
-keep class * extends android.content.BroadcastReceiver { *; }
-keep class * extends android.content.ContentProvider { *; }
# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
# Keep classes that implement Parcelable
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.** extends android.content.BroadcastReceiver {
    *;
}


# Keep all classes and methods related to MobileAds initialization
-keep class com.google.android.gms.ads.MobileAds {
    *;
}

# Keep all classes and methods related to FCM analytics
-keep class com.google.android.gms.measurement.AppMeasurementReceiver { *; }
-keep class com.google.android.gms.measurement.AppMeasurementService { *; }

# Keep classes for In-App Billing
-keep class com.android.billingclient.** { *; }
-keep class com.android.vending.billing.** { *; }

# Keep classes for face detection
-keep class com.google.android.gms.vision.** { *; }
-keep class com.google.firebase.ml.vision.** { *; }

# Keep classes for Glide
-keep class com.bumptech.glide.** { *; }
-keepclassmembers class * implements com.bumptech.glide.module.GlideModule {
  public void applyOptions(android.content.Context, com.bumptech.glide.GlideBuilder);
}
-keep public class * implements com.bumptech.glide.module.GlideModule {
  public void applyOptions(android.content.Context, com.bumptech.glide.GlideBuilder);
  public void registerComponents(android.content.Context, com.bumptech.glide.Glide, com.bumptech.glide.Registry);
}

# Keep classes for Firebase App Check
-keep class com.google.firebase.appcheck.** { *; }

# Keep classes for User Messaging Platform (UMP)
-keep class com.google.android.ump.** { *; }

# Keep AndroidX Navigation classes
-keep class androidx.navigation.** { *; }
-keep class androidx.navigation.fragment.** { *; }
-keep class androidx.navigation.ui.** { *; }


-keep class android.content.SharedPreferences {
    public *;
}

# Optimization and Obfuscation
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-allowaccessmodification
-keepattributes *Annotation*

# Preserve specific third-party libraries (add more as needed)
-keep class com.google.android.gms.** { *; }

# Ignore warnings about missing resources
-dontwarn android.**
-dontwarn androidx.**


#######################################################################################################################################

#General WebView and Chromium-Based Rendering Engine

# Keep the WebView class and its methods
-keepclassmembers class * extends android.webkit.WebView {
    public *;
    protected *;
}

# Keep classes related to Chromium rendering engine (WebView/Chrome)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep inner classes of WebView for Chromium rendering engine
-keep class android.webkit.** { *; }

# Prevent stripping of any Chromium-related classes
-keep class org.chromium.** { *; }

# Keep native library references
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}



#Facebook Audience Network

# Facebook Audience Network Proguard rules
-keep class com.facebook.** { *; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn com.facebook.**
-keep class * extends android.content.BroadcastReceiver {
    <init>(...);
    void onReceive(...);
}



# AppLovin Audience Network

# AppLovin Proguard rules
-keep class com.applovin.** { *; }
-dontwarn com.applovin.**
-keepattributes *Annotation*

# Keep AppLovin SDK components
-keepclassmembers class * {
    public void onReceive(android.content.Context, android.content.Intent);
}

#Pangle (ByteDance Ad Network)


# Pangle SDK Proguard rules
-keep class com.bytedance.sdk.openadsdk.** { *; }
-keep class com.pangle.** { *; }
-dontwarn com.bytedance.sdk.openadsdk.**
-keepattributes *Annotation*
-keep class com.bytedance.sdk.** { *; }


#Additional Rules

# Preserve Parcelable implementations
-keepclassmembers class * implements android.os.Parcelable {
    static ** CREATOR;
}

# Keep classes that are used via reflection
-keepclassmembers class * {
    *** get*(...);
    *** set*(...);
}

# Keep native methods intact
-keepclasseswithmembernames class * {
    native <methods>;
}



#FCM

# Keep Firebase Messaging related classes
-keep class com.google.firebase.messaging.** { *; }

# Keep any custom methods or classes used for handling notifications
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.** { *; }


# Preserve WebView classes
-keep class * extends android.webkit.WebView { *; }

# Preserve Chromium WebView internals
-keep class org.chromium.android_webview.** { *; }

# Prevent WebView reflection stripping
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep AdMob Native Ad related classes
-keep class com.google.android.gms.ads.** { *; }

# Keep WebView's native libraries
-keep class android.webkit.** { *; }
-dontwarn android.webkit.**

# Avoid issues with WebView file locks
-dontwarn sun.nio.ch.**

# Keep RecyclerView and related layout manager classes
-keep class androidx.recyclerview.widget.RecyclerView$** { *; }
-keep class androidx.recyclerview.widget.StaggeredGridLayoutManager { *; }

# Keep all related classes in the RecyclerView package
-keep class androidx.recyclerview.widget.* { *; }

# Prevent obfuscation of the layout manager and view-related methods
-keepclassmembers class * extends androidx.recyclerview.widget.RecyclerView$LayoutManager {
    public <init>(...);
    public void onLayoutChildren(...);
}

# Preserve the Google UMP SDK classes and methods required for consent gathering.
-keep class com.google.android.ump.** { *; }

# Preserve your custom GoogleMobileAdsConsentManager class and its methods.
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.GoogleMobileAdsConsentManager { *; }

# Preserve any inner interfaces like OnConsentGatheringCompleteListener and other inner classes.
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.AppopenAD.GoogleMobileAdsConsentManager$* { *; }

# Prevent obfuscation of ConsentInformation enums and their methods.
-keepclassmembers enum com.google.android.ump.ConsentInformation$PrivacyOptionsRequirementStatus { *; }

# Keep lambda expressions for UMP callback usages (since UMP uses listeners).
-keepclassmembers class * {
    @com.google.android.ump.* <methods>;
}

# Retain the Splash activity if referenced dynamically (optional but recommended if involved in consent flow).
-keep class com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash { *; }





