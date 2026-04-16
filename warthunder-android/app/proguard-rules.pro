# War Thunder Android ProGuard 규칙
# Retrofit + Gson 모델 클래스 보호
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.warthunder.app.data.model.** { *; }
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }
