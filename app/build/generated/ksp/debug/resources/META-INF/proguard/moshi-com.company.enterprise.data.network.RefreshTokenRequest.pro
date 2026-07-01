-if class com.company.enterprise.data.network.RefreshTokenRequest
-keepnames class com.company.enterprise.data.network.RefreshTokenRequest
-if class com.company.enterprise.data.network.RefreshTokenRequest
-keep class com.company.enterprise.data.network.RefreshTokenRequestJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.network.RefreshTokenRequest
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.network.RefreshTokenRequest
-keepclassmembers class com.company.enterprise.data.network.RefreshTokenRequest {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
