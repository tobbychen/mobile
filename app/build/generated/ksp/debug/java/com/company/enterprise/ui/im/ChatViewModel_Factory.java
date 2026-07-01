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
public final class ChatViewModel_Factory implements Factory<ChatViewModel> {
  private final Provider<IMManager> imManagerProvider;

  public ChatViewModel_Factory(Provider<IMManager> imManagerProvider) {
    this.imManagerProvider = imManagerProvider;
  }

  @Override
  public ChatViewModel get() {
    return newInstance(imManagerProvider.get());
  }

  public static ChatViewModel_Factory create(Provider<IMManager> imManagerProvider) {
    return new ChatViewModel_Factory(imManagerProvider);
  }

  public static ChatViewModel newInstance(IMManager imManager) {
    return new ChatViewModel(imManager);
  }
}
