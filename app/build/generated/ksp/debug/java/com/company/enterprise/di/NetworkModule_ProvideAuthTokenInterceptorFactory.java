package com.company.enterprise.di;

import com.company.enterprise.data.network.AuthTokenInterceptor;
import com.company.enterprise.manager.TokenStorage;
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
public final class NetworkModule_ProvideAuthTokenInterceptorFactory implements Factory<AuthTokenInterceptor> {
  private final Provider<TokenStorage> tokenStorageProvider;

  public NetworkModule_ProvideAuthTokenInterceptorFactory(
      Provider<TokenStorage> tokenStorageProvider) {
    this.tokenStorageProvider = tokenStorageProvider;
  }

  @Override
  public AuthTokenInterceptor get() {
    return provideAuthTokenInterceptor(tokenStorageProvider.get());
  }

  public static NetworkModule_ProvideAuthTokenInterceptorFactory create(
      Provider<TokenStorage> tokenStorageProvider) {
    return new NetworkModule_ProvideAuthTokenInterceptorFactory(tokenStorageProvider);
  }

  public static AuthTokenInterceptor provideAuthTokenInterceptor(TokenStorage tokenStorage) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideAuthTokenInterceptor(tokenStorage));
  }
}
