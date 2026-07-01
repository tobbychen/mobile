package com.company.enterprise.di;

import com.company.enterprise.manager.DocumentCache;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class StorageModule_ProvideDocumentCacheFactory implements Factory<DocumentCache> {
  @Override
  public DocumentCache get() {
    return provideDocumentCache();
  }

  public static StorageModule_ProvideDocumentCacheFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static DocumentCache provideDocumentCache() {
    return Preconditions.checkNotNullFromProvides(StorageModule.INSTANCE.provideDocumentCache());
  }

  private static final class InstanceHolder {
    private static final StorageModule_ProvideDocumentCacheFactory INSTANCE = new StorageModule_ProvideDocumentCacheFactory();
  }
}
