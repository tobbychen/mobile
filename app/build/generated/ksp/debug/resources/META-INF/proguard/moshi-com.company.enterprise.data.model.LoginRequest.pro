-if class com.company.enterprise.data.model.LoginRequest
-keepnames class com.company.enterprise.data.model.LoginRequest
-if class com.company.enterprise.data.model.LoginRequest
-keep class com.company.enterprise.data.model.LoginRequestJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.LoginRequest
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.LoginRequest
-keepclassmembers class com.company.enterprise.data.model.LoginRequest {
    public synthetic <init>(java.lang.String,com.company.enterprise.data.model.UserIdentifier,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
