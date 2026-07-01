package com.company.enterprise.di;

import android.content.SharedPreferences;
import com.company.enterprise.manager.VPNConfigStorage;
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
public final class StorageModule_ProvideVPNConfigStorageFactory implements Factory<VPNConfigStorage> {
  private final Provider<SharedPreferences> prefsProvider;

  public StorageModule_ProvideVPNConfigStorageFactory(Provider<SharedPreferences> prefsProvider) {
    this.prefsProvider = prefsProvider;
  }

  @Override
  public VPNConfigStorage get() {
    return provideVPNConfigStorage(prefsProvider.get());
  }

  public static StorageModule_ProvideVPNConfigStorageFactory create(
      Provider<SharedPreferences> prefsProvider) {
    return new StorageModule_ProvideVPNConfigStorageFactory(prefsProvider);
  }

  public static VPNConfigStorage provideVPNConfigStorage(SharedPreferences prefs) {
    return Preconditions.checkNotNullFromProvides(StorageModule.INSTANCE.provideVPNConfigStorage(prefs));
  }
}
