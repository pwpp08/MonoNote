# Proguard rules for MonoNote
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
