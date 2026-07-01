-if class com.company.enterprise.data.model.SyncResponse
-keepnames class com.company.enterprise.data.model.SyncResponse
-if class com.company.enterprise.data.model.SyncResponse
-keep class com.company.enterprise.data.model.SyncResponseJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.SyncResponse
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.SyncResponse
-keepclassmembers class com.company.enterprise.data.model.SyncResponse {
    public synthetic <init>(java.lang.String,com.company.enterprise.data.model.SyncRooms,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
