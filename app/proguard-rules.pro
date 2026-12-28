# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.gambittree.**$$serializer { *; }
-keepclassmembers class com.northfield.gambittree.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.gambittree.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room & AndroidViewModel
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Firebase AI Logic & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.firestore.** { *; }
