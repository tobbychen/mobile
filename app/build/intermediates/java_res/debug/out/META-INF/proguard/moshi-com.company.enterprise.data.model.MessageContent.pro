-if class com.company.enterprise.data.model.MessageContent
-keepnames class com.company.enterprise.data.model.MessageContent
-if class com.company.enterprise.data.model.MessageContent
-keep class com.company.enterprise.data.model.MessageContentJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
