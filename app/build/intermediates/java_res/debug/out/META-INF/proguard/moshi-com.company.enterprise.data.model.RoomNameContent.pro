-if class com.company.enterprise.data.model.RoomNameContent
-keepnames class com.company.enterprise.data.model.RoomNameContent
-if class com.company.enterprise.data.model.RoomNameContent
-keep class com.company.enterprise.data.model.RoomNameContentJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.RoomNameContent
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.RoomNameContent
-keepclassmembers class com.company.enterprise.data.model.RoomNameContent {
    public synthetic <init>(java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
