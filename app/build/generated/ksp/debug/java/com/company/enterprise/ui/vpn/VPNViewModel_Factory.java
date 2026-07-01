package com.company.enterprise.ui.vpn;

import com.company.enterprise.manager.VPNManager;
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
public final class VPNViewModel_Factory implements Factory<VPNViewModel> {
  private final Provider<VPNManager> vpnManagerProvider;

  public VPNViewModel_Factory(Provider<VPNManager> vpnManagerProvider) {
    this.vpnManagerProvider = vpnManagerProvider;
  }

  @Override
  public VPNViewModel get() {
    return newInstance(vpnManagerProvider.get());
  }

  public static VPNViewModel_Factory create(Provider<VPNManager> vpnManagerProvider) {
    return new VPNViewModel_Factory(vpnManagerProvider);
  }

  public static VPNViewModel newInstance(VPNManager vpnManager) {
    return new VPNViewModel(vpnManager);
  }
}
