-if class com.company.enterprise.data.model.RoomInfo
-keepnames class com.company.enterprise.data.model.RoomInfo
-if class com.company.enterprise.data.model.RoomInfo
-keep class com.company.enterprise.data.model.RoomInfoJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.RoomInfo
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.RoomInfo
-keepclassmembers class com.company.enterprise.data.model.RoomInfo {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
