package com.company.enterprise.di;

import android.content.SharedPreferences;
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
public final class StorageModule_ProvideTokenStorageFactory implements Factory<TokenStorage> {
  private final Provider<SharedPreferences> prefsProvider;

  public StorageModule_ProvideTokenStorageFactory(Provider<SharedPreferences> prefsProvider) {
    this.prefsProvider = prefsProvider;
  }

  @Override
  public TokenStorage get() {
    return provideTokenStorage(prefsProvider.get());
  }

  public static StorageModule_ProvideTokenStorageFactory create(
      Provider<SharedPreferences> prefsProvider) {
    return new StorageModule_ProvideTokenStorageFactory(prefsProvider);
  }

  public static TokenStorage provideTokenStorage(SharedPreferences prefs) {
    return Preconditions.checkNotNullFromProvides(StorageModule.INSTANCE.provideTokenStorage(prefs));
  }
}
