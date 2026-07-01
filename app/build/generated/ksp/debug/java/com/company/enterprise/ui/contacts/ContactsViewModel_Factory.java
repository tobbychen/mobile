package com.company.enterprise.ui.contacts;

import com.company.enterprise.manager.DirectoryManager;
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
public final class ContactsViewModel_Factory implements Factory<ContactsViewModel> {
  private final Provider<DirectoryManager> directoryManagerProvider;

  public ContactsViewModel_Factory(Provider<DirectoryManager> directoryManagerProvider) {
    this.directoryManagerProvider = directoryManagerProvider;
  }

  @Override
  public ContactsViewModel get() {
    return newInstance(directoryManagerProvider.get());
  }

  public static ContactsViewModel_Factory create(
      Provider<DirectoryManager> directoryManagerProvider) {
    return new ContactsViewModel_Factory(directoryManagerProvider);
  }

  public static ContactsViewModel newInstance(DirectoryManager directoryManager) {
    return new ContactsViewModel(directoryManager);
  }
}
