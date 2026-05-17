# Reglas ProGuard del módulo app.
# El build release no usa minify; estas reglas quedan como referencia.

# Moshi: conservar los adaptadores generados.
-keep class com.martinez.reportes.data.remote.dto.** { *; }
-keepclassmembers class ** {
    @com.squareup.moshi.Json <fields>;
}
