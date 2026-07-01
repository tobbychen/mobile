package com.company.enterprise.di;

import com.company.enterprise.data.api.DocApi;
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
public final class NetworkModule_ProvideDocApiFactory implements Factory<DocApi> {
  private final Provider<RetrofitServiceProvider> providerProvider;

  public NetworkModule_ProvideDocApiFactory(Provider<RetrofitServiceProvider> providerProvider) {
    this.providerProvider = providerProvider;
  }

  @Override
  public DocApi get() {
    return provideDocApi(providerProvider.get());
  }

  public static NetworkModule_ProvideDocApiFactory create(
      Provider<RetrofitServiceProvider> providerProvider) {
    return new NetworkModule_ProvideDocApiFactory(providerProvider);
  }

  public static DocApi provideDocApi(RetrofitServiceProvider provider) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideDocApi(provider));
  }
}
