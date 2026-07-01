package com.company.enterprise.ui.im;

import com.company.enterprise.manager.IMManager;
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
public final class MessageListViewModel_Factory implements Factory<MessageListViewModel> {
  private final Provider<IMManager> imManagerProvider;

  public MessageListViewModel_Factory(Provider<IMManager> imManagerProvider) {
    this.imManagerProvider = imManagerProvider;
  }

  @Override
  public MessageListViewModel get() {
    return newInstance(imManagerProvider.get());
  }

  public static MessageListViewModel_Factory create(Provider<IMManager> imManagerProvider) {
    return new MessageListViewModel_Factory(imManagerProvider);
  }

  public static MessageListViewModel newInstance(IMManager imManager) {
    return new MessageListViewModel(imManager);
  }
}
