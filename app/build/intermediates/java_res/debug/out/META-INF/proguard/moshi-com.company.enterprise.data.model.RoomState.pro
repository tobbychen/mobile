-if class com.company.enterprise.data.model.RoomState
-keepnames class com.company.enterprise.data.model.RoomState
-if class com.company.enterprise.data.model.RoomState
-keep class com.company.enterprise.data.model.RoomStateJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.RoomState
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.RoomState
-keepclassmembers class com.company.enterprise.data.model.RoomState {
    public synthetic <init>(java.util.List,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
