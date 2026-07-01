-if class com.company.enterprise.data.model.JoinedRoom
-keepnames class com.company.enterprise.data.model.JoinedRoom
-if class com.company.enterprise.data.model.JoinedRoom
-keep class com.company.enterprise.data.model.JoinedRoomJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.JoinedRoom
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.JoinedRoom
-keepclassmembers class com.company.enterprise.data.model.JoinedRoom {
    public synthetic <init>(com.company.enterprise.data.model.RoomTimeline,com.company.enterprise.data.model.RoomState,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
