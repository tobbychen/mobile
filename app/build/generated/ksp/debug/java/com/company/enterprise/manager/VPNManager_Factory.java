package com.company.enterprise.manager;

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
public final class VPNManager_Factory implements Factory<VPNManager> {
  private final Provider<OpenVpnService> vpnServiceProvider;

  private final Provider<VPNConfigStorage> configStorageProvider;

  public VPNManager_Factory(Provider<OpenVpnService> vpnServiceProvider,
      Provider<VPNConfigStorage> configStorageProvider) {
    this.vpnServiceProvider = vpnServiceProvider;
    this.configStorageProvider = configStorageProvider;
  }

  @Override
  public VPNManager get() {
    return newInstance(vpnServiceProvider.get(), configStorageProvider.get());
  }

  public static VPNManager_Factory create(Provider<OpenVpnService> vpnServiceProvider,
      Provider<VPNConfigStorage> configStorageProvider) {
    return new VPNManager_Factory(vpnServiceProvider, configStorageProvider);
  }

  public static VPNManager newInstance(OpenVpnService vpnService, VPNConfigStorage configStorage) {
    return new VPNManager(vpnService, configStorage);
  }
}
