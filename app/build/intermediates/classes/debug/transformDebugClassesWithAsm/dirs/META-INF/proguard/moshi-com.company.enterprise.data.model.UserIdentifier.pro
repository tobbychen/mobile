-if class com.company.enterprise.data.model.UserIdentifier
-keepnames class com.company.enterprise.data.model.UserIdentifier
-if class com.company.enterprise.data.model.UserIdentifier
-keep class com.company.enterprise.data.model.UserIdentifierJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.UserIdentifier
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.UserIdentifier
-keepclassmembers class com.company.enterprise.data.model.UserIdentifier {
    public synthetic <init>(java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
