-if class com.company.enterprise.data.model.MessageList
-keepnames class com.company.enterprise.data.model.MessageList
-if class com.company.enterprise.data.model.MessageList
-keep class com.company.enterprise.data.model.MessageListJsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
}
