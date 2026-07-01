-if class com.company.enterprise.data.model.UserInfo
-keepnames class com.company.enterprise.data.model.UserInfo
-if class com.company.enterprise.data.model.UserInfo
-keep class com.company.enterprise.data.model.UserInfoJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.UserInfo
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.UserInfo
-keepclassmembers class com.company.enterprise.data.model.UserInfo {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
