-if class com.company.enterprise.data.network.TokenRequest
-keepnames class com.company.enterprise.data.network.TokenRequest
-if class com.company.enterprise.data.network.TokenRequest
-keep class com.company.enterprise.data.network.TokenRequestJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.network.TokenRequest
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.network.TokenRequest
-keepclassmembers class com.company.enterprise.data.network.TokenRequest {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
