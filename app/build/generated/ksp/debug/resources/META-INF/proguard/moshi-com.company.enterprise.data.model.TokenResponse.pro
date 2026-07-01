-if class com.company.enterprise.data.model.TokenResponse
-keepnames class com.company.enterprise.data.model.TokenResponse
-if class com.company.enterprise.data.model.TokenResponse
-keep class com.company.enterprise.data.model.TokenResponseJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.TokenResponse
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.TokenResponse
-keepclassmembers class com.company.enterprise.data.model.TokenResponse {
    public synthetic <init>(java.lang.String,java.lang.String,int,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
