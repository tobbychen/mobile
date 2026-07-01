-if class com.company.enterprise.data.model.WPSDocument
-keepnames class com.company.enterprise.data.model.WPSDocument
-if class com.company.enterprise.data.model.WPSDocument
-keep class com.company.enterprise.data.model.WPSDocumentJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
-if class com.company.enterprise.data.model.WPSDocument
-keepnames class kotlin.jvm.internal.DefaultConstructorMarker
-if class com.company.enterprise.data.model.WPSDocument
-keepclassmembers class com.company.enterprise.data.model.WPSDocument {
    public synthetic <init>(java.lang.String,java.lang.String,java.lang.String,long,long,java.lang.String,java.lang.String,int,kotlin.jvm.internal.DefaultConstructorMarker);
}
