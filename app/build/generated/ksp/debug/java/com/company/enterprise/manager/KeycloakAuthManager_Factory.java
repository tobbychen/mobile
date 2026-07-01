package com.company.enterprise.manager;

import com.company.enterprise.data.api.AuthApi;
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
public final class KeycloakAuthManager_Factory implements Factory<KeycloakAuthManager> {
  private final Provider<AuthApi> authApiProvider;

  private final Provider<TokenStorage> tokenStorageProvider;

  public KeycloakAuthManager_Factory(Provider<AuthApi> authApiProvider,
      Provider<TokenStorage> tokenStorageProvider) {
    this.authApiProvider = authApiProvider;
    this.tokenStorageProvider = tokenStorageProvider;
  }

  @Override
  public KeycloakAuthManager get() {
    return newInstance(authApiProvider.get(), tokenStorageProvider.get());
  }

  public static KeycloakAuthManager_Factory create(Provider<AuthApi> authApiProvider,
      Provider<TokenStorage> tokenStorageProvider) {
    return new KeycloakAuthManager_Factory(authApiProvider, tokenStorageProvider);
  }

  public static KeycloakAuthManager newInstance(AuthApi authApi, TokenStorage tokenStorage) {
    return new KeycloakAuthManager(authApi, tokenStorage);
  }
}
