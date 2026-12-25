# EventBus
-keepattributes *Annotation*
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep enum org.greenrobot.eventbus.ThreadMode { *; }

-keep class androidx.compose.runtime.** { *; }

# Keep Fossify Commons models that are serialized with Gson by reflection, so their field names
# (the JSON keys) stay the same as in earlier builds.
-keep class org.fossify.commons.models.AlarmSound { *; }
-keep class org.fossify.commons.models.PhoneNumber { *; }
-keep class org.fossify.commons.models.contacts.Email { *; }
-keep class org.fossify.commons.models.contacts.Address { *; }
-keep class org.fossify.commons.models.contacts.Event { *; }
-keep class org.fossify.commons.models.contacts.IM { *; }
