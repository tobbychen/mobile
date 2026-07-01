-if class com.company.enterprise.data.model.LoginResponse
-keepnames class com.company.enterprise.data.model.LoginResponse
-if class com.company.enterprise.data.model.LoginResponse
-keep class com.company.enterprise.data.model.LoginResponseJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
