# Retrofit / Moshi
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.deepseek.balance.data.model.** { *; }
-keepclassmembers class * {
    @com.squareup.moshi.* <methods>;
}
