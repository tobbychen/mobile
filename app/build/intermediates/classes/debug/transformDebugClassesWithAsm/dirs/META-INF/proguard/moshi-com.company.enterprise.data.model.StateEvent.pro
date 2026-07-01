-if class com.company.enterprise.data.model.StateEvent
-keepnames class com.company.enterprise.data.model.StateEvent
-if class com.company.enterprise.data.model.StateEvent
-keep class com.company.enterprise.data.model.StateEventJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.StateEvent
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.StateEvent
-keepclassmembers class com.company.enterprise.data.model.StateEvent {
    public synthetic <init>(java.lang.String,java.lang.String,com.company.enterprise.data.model.RoomNameContent,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
