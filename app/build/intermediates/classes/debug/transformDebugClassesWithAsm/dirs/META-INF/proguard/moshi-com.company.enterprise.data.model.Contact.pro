-if class com.company.enterprise.data.model.Contact
-keepnames class com.company.enterprise.data.model.Contact
-if class com.company.enterprise.data.model.Contact
-keep class com.company.enterprise.data.model.ContactJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.Contact
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.Contact
-keepclassmembers class com.company.enterprise.data.model.Contact {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
