-if class com.company.enterprise.data.model.MessageEvent
-keepnames class com.company.enterprise.data.model.MessageEvent
-if class com.company.enterprise.data.model.MessageEvent
-keep class com.company.enterprise.data.model.MessageEventJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.MessageEvent
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.MessageEvent
-keepclassmembers class com.company.enterprise.data.model.MessageEvent {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,com.company.enterprise.data.model.MessageContent,long,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
