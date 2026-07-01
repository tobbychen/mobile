package com.company.enterprise.manager;

import com.company.enterprise.data.api.DocApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class WPSDocManager_Factory implements Factory<WPSDocManager> {
  private final Provider<DocApi> docApiProvider;

  private final Provider<DocumentCache> docCacheProvider;

  private final Provider<VPNManager> vpnManagerProvider;

  public WPSDocManager_Factory(Provider<DocApi> docApiProvider,
      Provider<DocumentCache> docCacheProvider, Provider<VPNManager> vpnManagerProvider) {
    this.docApiProvider = docApiProvider;
    this.docCacheProvider = docCacheProvider;
    this.vpnManagerProvider = vpnManagerProvider;
  }

  @Override
  public WPSDocManager get() {
    return newInstance(docApiProvider.get(), docCacheProvider.get(), vpnManagerProvider.get());
  }

  public static WPSDocManager_Factory create(Provider<DocApi> docApiProvider,
      Provider<DocumentCache> docCacheProvider, Provider<VPNManager> vpnManagerProvider) {
    return new WPSDocManager_Factory(docApiProvider, docCacheProvider, vpnManagerProvider);
  }

  public static WPSDocManager newInstance(DocApi docApi, DocumentCache docCache,
      VPNManager vpnManager) {
    return new WPSDocManager(docApi, docCache, vpnManager);
  }
}
