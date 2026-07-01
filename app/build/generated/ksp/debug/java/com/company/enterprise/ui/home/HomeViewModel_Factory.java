package com.company.enterprise.ui.home;

import com.company.enterprise.manager.IMManager;
import com.company.enterprise.manager.KeycloakAuthManager;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<KeycloakAuthManager> authManagerProvider;

  private final Provider<VPNManager> vpnManagerProvider;

  private final Provider<IMManager> imManagerProvider;

  public HomeViewModel_Factory(Provider<KeycloakAuthManager> authManagerProvider,
      Provider<VPNManager> vpnManagerProvider, Provider<IMManager> imManagerProvider) {
    this.authManagerProvider = authManagerProvider;
    this.vpnManagerProvider = vpnManagerProvider;
    this.imManagerProvider = imManagerProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(authManagerProvider.get(), vpnManagerProvider.get(), imManagerProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<KeycloakAuthManager> authManagerProvider,
      Provider<VPNManager> vpnManagerProvider, Provider<IMManager> imManagerProvider) {
    return new HomeViewModel_Factory(authManagerProvider, vpnManagerProvider, imManagerProvider);
  }

  public static HomeViewModel newInstance(KeycloakAuthManager authManager, VPNManager vpnManager,
      IMManager imManager) {
    return new HomeViewModel(authManager, vpnManager, imManager);
  }
}
