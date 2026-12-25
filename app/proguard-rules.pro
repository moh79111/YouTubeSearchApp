# ProGuard rules for the release build.
# Gson uses reflection to map JSON fields to model classes; keep those models.
-keep class com.example.youtubevideosearch.models.** { *; }

# Retrofit / OkHttp / Glide ship their own consumer ProGuard rules.
