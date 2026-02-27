# Proguard Rules for ExpenseTracker

# Keep Room entities
-keep class com.rohan.expensetracker.data.local.entity.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel

# Google Drive API
-keep class com.google.api.** { *; }
-keep class com.google.apis.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep data classes for serialization
-keep class com.rohan.expensetracker.domain.model.** { *; }

# Keep widget providers (referenced by manifest)
-keep class com.rohan.expensetracker.widget.** { *; }
