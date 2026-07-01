# Keep PDFBox classes
-keep class com.tom_roush.pdfbox.** { *; }
-dontwarn com.tom_roush.pdfbox.**

# Keep OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Keep JSON serialization
-keepattributes *Annotation*
-keep class com.aininja.app.data.network.** { *; }
