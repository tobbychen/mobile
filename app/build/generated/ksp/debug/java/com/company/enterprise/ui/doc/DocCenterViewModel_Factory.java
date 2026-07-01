package com.company.enterprise.ui.doc;

import com.company.enterprise.manager.VPNManager;
import com.company.enterprise.manager.WPSDocManager;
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
public final class DocCenterViewModel_Factory implements Factory<DocCenterViewModel> {
  private final Provider<WPSDocManager> wpsDocManagerProvider;

  private final Provider<VPNManager> vpnManagerProvider;

  public DocCenterViewModel_Factory(Provider<WPSDocManager> wpsDocManagerProvider,
      Provider<VPNManager> vpnManagerProvider) {
    this.wpsDocManagerProvider = wpsDocManagerProvider;
    this.vpnManagerProvider = vpnManagerProvider;
  }

  @Override
  public DocCenterViewModel get() {
    return newInstance(wpsDocManagerProvider.get(), vpnManagerProvider.get());
  }

  public static DocCenterViewModel_Factory create(Provider<WPSDocManager> wpsDocManagerProvider,
      Provider<VPNManager> vpnManagerProvider) {
    return new DocCenterViewModel_Factory(wpsDocManagerProvider, vpnManagerProvider);
  }

  public static DocCenterViewModel newInstance(WPSDocManager wpsDocManager, VPNManager vpnManager) {
    return new DocCenterViewModel(wpsDocManager, vpnManager);
  }
}
