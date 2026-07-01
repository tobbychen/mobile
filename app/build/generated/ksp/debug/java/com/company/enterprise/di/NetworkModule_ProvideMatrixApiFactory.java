package com.company.enterprise.di;

import com.company.enterprise.data.api.MatrixApi;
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
public final class NetworkModule_ProvideMatrixApiFactory implements Factory<MatrixApi> {
  private final Provider<RetrofitServiceProvider> providerProvider;

  public NetworkModule_ProvideMatrixApiFactory(Provider<RetrofitServiceProvider> providerProvider) {
    this.providerProvider = providerProvider;
  }

  @Override
  public MatrixApi get() {
    return provideMatrixApi(providerProvider.get());
  }

  public static NetworkModule_ProvideMatrixApiFactory create(
      Provider<RetrofitServiceProvider> providerProvider) {
    return new NetworkModule_ProvideMatrixApiFactory(providerProvider);
  }

  public static MatrixApi provideMatrixApi(RetrofitServiceProvider provider) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideMatrixApi(provider));
  }
}
