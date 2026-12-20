# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.gmvp.parayan.**$$serializer { *; }
-keepclassmembers class com.gmvp.parayan.data.model.** {
    *** Companion;
    <fields>;
}

# Firebase Firestore POJOs
-keepclassmembers class com.gmvp.parayan.data.model.** {
    public <init>();
    public *** get*(...);
    public void set*(...);
}
