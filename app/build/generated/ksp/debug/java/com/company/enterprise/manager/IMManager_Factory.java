package com.company.enterprise.manager;

import com.company.enterprise.data.api.MatrixApi;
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
public final class IMManager_Factory implements Factory<IMManager> {
  private final Provider<MatrixApi> matrixApiProvider;

  private final Provider<TokenStorage> tokenStorageProvider;

  public IMManager_Factory(Provider<MatrixApi> matrixApiProvider,
      Provider<TokenStorage> tokenStorageProvider) {
    this.matrixApiProvider = matrixApiProvider;
    this.tokenStorageProvider = tokenStorageProvider;
  }

  @Override
  public IMManager get() {
    return newInstance(matrixApiProvider.get(), tokenStorageProvider.get());
  }

  public static IMManager_Factory create(Provider<MatrixApi> matrixApiProvider,
      Provider<TokenStorage> tokenStorageProvider) {
    return new IMManager_Factory(matrixApiProvider, tokenStorageProvider);
  }

  public static IMManager newInstance(MatrixApi matrixApi, TokenStorage tokenStorage) {
    return new IMManager(matrixApi, tokenStorage);
  }
}
