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
public final class DirectoryManager_Factory implements Factory<DirectoryManager> {
  private final Provider<MatrixApi> matrixApiProvider;

  private final Provider<TokenStorage> tokenStorageProvider;

  private final Provider<ContactCache> contactCacheProvider;

  public DirectoryManager_Factory(Provider<MatrixApi> matrixApiProvider,
      Provider<TokenStorage> tokenStorageProvider, Provider<ContactCache> contactCacheProvider) {
    this.matrixApiProvider = matrixApiProvider;
    this.tokenStorageProvider = tokenStorageProvider;
    this.contactCacheProvider = contactCacheProvider;
  }

  @Override
  public DirectoryManager get() {
    return newInstance(matrixApiProvider.get(), tokenStorageProvider.get(), contactCacheProvider.get());
  }

  public static DirectoryManager_Factory create(Provider<MatrixApi> matrixApiProvider,
      Provider<TokenStorage> tokenStorageProvider, Provider<ContactCache> contactCacheProvider) {
    return new DirectoryManager_Factory(matrixApiProvider, tokenStorageProvider, contactCacheProvider);
  }

  public static DirectoryManager newInstance(MatrixApi matrixApi, TokenStorage tokenStorage,
      ContactCache contactCache) {
    return new DirectoryManager(matrixApi, tokenStorage, contactCache);
  }
}
