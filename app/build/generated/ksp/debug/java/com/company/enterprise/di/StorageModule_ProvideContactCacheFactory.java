package com.company.enterprise.di;

import com.company.enterprise.manager.ContactCache;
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
public final class StorageModule_ProvideContactCacheFactory implements Factory<ContactCache> {
  @Override
  public ContactCache get() {
    return provideContactCache();
  }

  public static StorageModule_ProvideContactCacheFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ContactCache provideContactCache() {
    return Preconditions.checkNotNullFromProvides(StorageModule.INSTANCE.provideContactCache());
  }

  private static final class InstanceHolder {
    private static final StorageModule_ProvideContactCacheFactory INSTANCE = new StorageModule_ProvideContactCacheFactory();
  }
}
