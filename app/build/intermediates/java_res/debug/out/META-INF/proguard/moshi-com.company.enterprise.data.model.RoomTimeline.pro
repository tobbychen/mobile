-if class com.company.enterprise.data.model.RoomTimeline
-keepnames class com.company.enterprise.data.model.RoomTimeline
-if class com.company.enterprise.data.model.RoomTimeline
-keep class com.company.enterprise.data.model.RoomTimelineJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.RoomTimeline
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.RoomTimeline
-keepclassmembers class com.company.enterprise.data.model.RoomTimeline {
    public synthetic <init>(java.util.List,java.lang.String,boolean,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
