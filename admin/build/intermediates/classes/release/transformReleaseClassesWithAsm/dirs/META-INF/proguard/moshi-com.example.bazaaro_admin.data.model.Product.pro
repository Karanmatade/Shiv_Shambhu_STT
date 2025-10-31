-if class com.example.bazaaro_admin.data.model.Product
-keepnames class com.example.bazaaro_admin.data.model.Product
-if class com.example.bazaaro_admin.data.model.Product
-keep class com.example.bazaaro_admin.data.model.ProductJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
