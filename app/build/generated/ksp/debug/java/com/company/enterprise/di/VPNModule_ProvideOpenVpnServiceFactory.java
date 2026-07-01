package com.company.enterprise.di;

import android.content.Context;
import com.company.enterprise.manager.OpenVpnService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class VPNModule_ProvideOpenVpnServiceFactory implements Factory<OpenVpnService> {
  private final Provider<Context> contextProvider;

  public VPNModule_ProvideOpenVpnServiceFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public OpenVpnService get() {
    return provideOpenVpnService(contextProvider.get());
  }

  public static VPNModule_ProvideOpenVpnServiceFactory create(Provider<Context> contextProvider) {
    return new VPNModule_ProvideOpenVpnServiceFactory(contextProvider);
  }

  public static OpenVpnService provideOpenVpnService(Context context) {
    return Preconditions.checkNotNullFromProvides(VPNModule.INSTANCE.provideOpenVpnService(context));
  }
}
