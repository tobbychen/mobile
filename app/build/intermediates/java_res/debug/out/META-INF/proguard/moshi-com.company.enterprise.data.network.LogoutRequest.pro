-if class com.company.enterprise.data.network.LogoutRequest
-keepnames class com.company.enterprise.data.network.LogoutRequest
-if class com.company.enterprise.data.network.LogoutRequest
-keep class com.company.enterprise.data.network.LogoutRequestJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
