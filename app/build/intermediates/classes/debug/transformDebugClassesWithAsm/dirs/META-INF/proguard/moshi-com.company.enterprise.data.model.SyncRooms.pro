-if class com.company.enterprise.data.model.SyncRooms
-keepnames class com.company.enterprise.data.model.SyncRooms
-if class com.company.enterprise.data.model.SyncRooms
-keep class com.company.enterprise.data.model.SyncRoomsJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.SyncRooms
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.SyncRooms
-keepclassmembers class com.company.enterprise.data.model.SyncRooms {
    public synthetic <init>(java.util.Map,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
