package com.company.enterprise.di;

import com.company.enterprise.data.api.AuthApi;
import com.company.enterprise.data.network.RetrofitServiceProvider;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class NetworkModule_ProvideAuthApiFactory implements Factory<AuthApi> {
  private final Provider<RetrofitServiceProvider> providerProvider;

  public NetworkModule_ProvideAuthApiFactory(Provider<RetrofitServiceProvider> providerProvider) {
    this.providerProvider = providerProvider;
  }

  @Override
  public AuthApi get() {
    return provideAuthApi(providerProvider.get());
  }

  public static NetworkModule_ProvideAuthApiFactory create(
      Provider<RetrofitServiceProvider> providerProvider) {
    return new NetworkModule_ProvideAuthApiFactory(providerProvider);
  }

  public static AuthApi provideAuthApi(RetrofitServiceProvider provider) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideAuthApi(provider));
  }
}
