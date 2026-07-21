# Add project specific ProGuard rules here.
# You can find more information about ProGuard in the official documentation:
# https://www.guardsquare.com/en/products/proguard/manual/usage

# Keep annotations
-keepattributes *Annotation*

# Keep default constructors of Activities, Views, etc.
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}

# Keep all classes in the 'com.google.android.material' package
-keep class com.google.android.material.** { *; }

# Keep all classes in the 'androidx' package and sub-packages
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# Keep parcelable classes
-keep class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.module.AppGlideModule {
  <init>(...);
}
-keep public enum com.bumptech.glide.load.resource.bitmap.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
  *** rewind();
}

# OkHttp / Retrofit - To fix R8 "missing classes" errors for optional dependencies
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# Keep all network models and Retrofit interfaces
-keep class com.mercusuar.alvinbasari.network.** { *; }
-keepclassmembers class com.mercusuar.alvinbasari.network.** { *; }

# Keep recipe models
-keep class com.mercusuar.alvinbasari.recipe.** { *; }
-keepclassmembers class com.mercusuar.alvinbasari.recipe.** { *; }

# Keep other models (singular and plural)
-keep class com.mercusuar.alvinbasari.model.** { *; }
-keepclassmembers class com.mercusuar.alvinbasari.model.** { *; }
-keep class com.mercusuar.alvinbasari.models.** { *; }
-keepclassmembers class com.mercusuar.alvinbasari.models.** { *; }

# Keep util classes that might be used via reflection or have serialized logic
-keep class com.mercusuar.alvinbasari.util.** { *; }

# Keep lawsuit models
-keep class com.mercusuar.alvinbasari.lawsuit.data.** { *; }
-keepclassmembers class com.mercusuar.alvinbasari.lawsuit.data.** { *; }

# Keep generic signature for Retrofit
-keepattributes Signature
-keepattributes Exceptions

# Keep models containing SerializedName
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
