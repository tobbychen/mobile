package com.company.enterprise;

import android.app.Activity;
import android.app.Service;
import android.content.SharedPreferences;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.company.enterprise.data.api.AuthApi;
import com.company.enterprise.data.api.DocApi;
import com.company.enterprise.data.api.MatrixApi;
import com.company.enterprise.data.network.AuthTokenInterceptor;
import com.company.enterprise.data.network.RetrofitServiceProvider;
import com.company.enterprise.di.NetworkModule_ProvideAuthApiFactory;
import com.company.enterprise.di.NetworkModule_ProvideAuthTokenInterceptorFactory;
import com.company.enterprise.di.NetworkModule_ProvideDocApiFactory;
import com.company.enterprise.di.NetworkModule_ProvideMatrixApiFactory;
import com.company.enterprise.di.NetworkModule_ProvideMoshiFactory;
import com.company.enterprise.di.NetworkModule_ProvideOkHttpClientFactory;
import com.company.enterprise.di.NetworkModule_ProvideRetrofitServiceProviderFactory;
import com.company.enterprise.di.StorageModule_ProvideContactCacheFactory;
import com.company.enterprise.di.StorageModule_ProvideDocumentCacheFactory;
import com.company.enterprise.di.StorageModule_ProvideSharedPreferencesFactory;
import com.company.enterprise.di.StorageModule_ProvideTokenStorageFactory;
import com.company.enterprise.di.StorageModule_ProvideVPNConfigStorageFactory;
import com.company.enterprise.di.VPNModule_ProvideOpenVpnServiceFactory;
import com.company.enterprise.manager.ContactCache;
import com.company.enterprise.manager.DirectoryManager;
import com.company.enterprise.manager.DocumentCache;
import com.company.enterprise.manager.IMManager;
import com.company.enterprise.manager.KeycloakAuthManager;
import com.company.enterprise.manager.OpenVpnService;
import com.company.enterprise.manager.TokenStorage;
import com.company.enterprise.manager.VPNConfigStorage;
import com.company.enterprise.manager.VPNManager;
import com.company.enterprise.manager.WPSDocManager;
import com.company.enterprise.ui.MainActivity;
import com.company.enterprise.ui.auth.LoginViewModel;
import com.company.enterprise.ui.auth.LoginViewModel_HiltModules;
import com.company.enterprise.ui.contacts.ContactsViewModel;
import com.company.enterprise.ui.contacts.ContactsViewModel_HiltModules;
import com.company.enterprise.ui.doc.DocCenterViewModel;
import com.company.enterprise.ui.doc.DocCenterViewModel_HiltModules;
import com.company.enterprise.ui.home.HomeViewModel;
import com.company.enterprise.ui.home.HomeViewModel_HiltModules;
import com.company.enterprise.ui.im.ChatViewModel;
import com.company.enterprise.ui.im.ChatViewModel_HiltModules;
import com.company.enterprise.ui.im.MessageListViewModel;
import com.company.enterprise.ui.im.MessageListViewModel_HiltModules;
import com.company.enterprise.ui.vpn.VPNViewModel;
import com.company.enterprise.ui.vpn.VPNViewModel_HiltModules;
import com.squareup.moshi.Moshi;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class DaggerEnterpriseApp_HiltComponents_SingletonC {
  private DaggerEnterpriseApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public EnterpriseApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements EnterpriseApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements EnterpriseApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements EnterpriseApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements EnterpriseApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements EnterpriseApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements EnterpriseApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements EnterpriseApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public EnterpriseApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends EnterpriseApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends EnterpriseApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends EnterpriseApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends EnterpriseApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(7).put(LazyClassKeyProvider.com_company_enterprise_ui_im_ChatViewModel, ChatViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_contacts_ContactsViewModel, ContactsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_doc_DocCenterViewModel, DocCenterViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_home_HomeViewModel, HomeViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_auth_LoginViewModel, LoginViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_im_MessageListViewModel, MessageListViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_company_enterprise_ui_vpn_VPNViewModel, VPNViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_company_enterprise_ui_doc_DocCenterViewModel = "com.company.enterprise.ui.doc.DocCenterViewModel";

      static String com_company_enterprise_ui_contacts_ContactsViewModel = "com.company.enterprise.ui.contacts.ContactsViewModel";

      static String com_company_enterprise_ui_im_MessageListViewModel = "com.company.enterprise.ui.im.MessageListViewModel";

      static String com_company_enterprise_ui_auth_LoginViewModel = "com.company.enterprise.ui.auth.LoginViewModel";

      static String com_company_enterprise_ui_home_HomeViewModel = "com.company.enterprise.ui.home.HomeViewModel";

      static String com_company_enterprise_ui_im_ChatViewModel = "com.company.enterprise.ui.im.ChatViewModel";

      static String com_company_enterprise_ui_vpn_VPNViewModel = "com.company.enterprise.ui.vpn.VPNViewModel";

      @KeepFieldType
      DocCenterViewModel com_company_enterprise_ui_doc_DocCenterViewModel2;

      @KeepFieldType
      ContactsViewModel com_company_enterprise_ui_contacts_ContactsViewModel2;

      @KeepFieldType
      MessageListViewModel com_company_enterprise_ui_im_MessageListViewModel2;

      @KeepFieldType
      LoginViewModel com_company_enterprise_ui_auth_LoginViewModel2;

      @KeepFieldType
      HomeViewModel com_company_enterprise_ui_home_HomeViewModel2;

      @KeepFieldType
      ChatViewModel com_company_enterprise_ui_im_ChatViewModel2;

      @KeepFieldType
      VPNViewModel com_company_enterprise_ui_vpn_VPNViewModel2;
    }
  }

  private static final class ViewModelCImpl extends EnterpriseApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<ChatViewModel> chatViewModelProvider;

    private Provider<ContactsViewModel> contactsViewModelProvider;

    private Provider<DocCenterViewModel> docCenterViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<LoginViewModel> loginViewModelProvider;

    private Provider<MessageListViewModel> messageListViewModelProvider;

    private Provider<VPNViewModel> vPNViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    private IMManager iMManager() {
      return new IMManager(singletonCImpl.provideMatrixApiProvider.get(), singletonCImpl.provideTokenStorageProvider.get());
    }

    private DirectoryManager directoryManager() {
      return new DirectoryManager(singletonCImpl.provideMatrixApiProvider.get(), singletonCImpl.provideTokenStorageProvider.get(), singletonCImpl.provideContactCacheProvider.get());
    }

    private VPNManager vPNManager() {
      return new VPNManager(singletonCImpl.provideOpenVpnServiceProvider.get(), singletonCImpl.provideVPNConfigStorageProvider.get());
    }

    private WPSDocManager wPSDocManager() {
      return new WPSDocManager(singletonCImpl.provideDocApiProvider.get(), singletonCImpl.provideDocumentCacheProvider.get(), vPNManager());
    }

    private KeycloakAuthManager keycloakAuthManager() {
      return new KeycloakAuthManager(singletonCImpl.provideAuthApiProvider.get(), singletonCImpl.provideTokenStorageProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.chatViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.contactsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.docCenterViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.loginViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.messageListViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.vPNViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(7).put(LazyClassKeyProvider.com_company_enterprise_ui_im_ChatViewModel, ((Provider) chatViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_contacts_ContactsViewModel, ((Provider) contactsViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_doc_DocCenterViewModel, ((Provider) docCenterViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_home_HomeViewModel, ((Provider) homeViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_auth_LoginViewModel, ((Provider) loginViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_im_MessageListViewModel, ((Provider) messageListViewModelProvider)).put(LazyClassKeyProvider.com_company_enterprise_ui_vpn_VPNViewModel, ((Provider) vPNViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_company_enterprise_ui_im_MessageListViewModel = "com.company.enterprise.ui.im.MessageListViewModel";

      static String com_company_enterprise_ui_auth_LoginViewModel = "com.company.enterprise.ui.auth.LoginViewModel";

      static String com_company_enterprise_ui_doc_DocCenterViewModel = "com.company.enterprise.ui.doc.DocCenterViewModel";

      static String com_company_enterprise_ui_contacts_ContactsViewModel = "com.company.enterprise.ui.contacts.ContactsViewModel";

      static String com_company_enterprise_ui_home_HomeViewModel = "com.company.enterprise.ui.home.HomeViewModel";

      static String com_company_enterprise_ui_vpn_VPNViewModel = "com.company.enterprise.ui.vpn.VPNViewModel";

      static String com_company_enterprise_ui_im_ChatViewModel = "com.company.enterprise.ui.im.ChatViewModel";

      @KeepFieldType
      MessageListViewModel com_company_enterprise_ui_im_MessageListViewModel2;

      @KeepFieldType
      LoginViewModel com_company_enterprise_ui_auth_LoginViewModel2;

      @KeepFieldType
      DocCenterViewModel com_company_enterprise_ui_doc_DocCenterViewModel2;

      @KeepFieldType
      ContactsViewModel com_company_enterprise_ui_contacts_ContactsViewModel2;

      @KeepFieldType
      HomeViewModel com_company_enterprise_ui_home_HomeViewModel2;

      @KeepFieldType
      VPNViewModel com_company_enterprise_ui_vpn_VPNViewModel2;

      @KeepFieldType
      ChatViewModel com_company_enterprise_ui_im_ChatViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.company.enterprise.ui.im.ChatViewModel 
          return (T) new ChatViewModel(viewModelCImpl.iMManager());

          case 1: // com.company.enterprise.ui.contacts.ContactsViewModel 
          return (T) new ContactsViewModel(viewModelCImpl.directoryManager());

          case 2: // com.company.enterprise.ui.doc.DocCenterViewModel 
          return (T) new DocCenterViewModel(viewModelCImpl.wPSDocManager(), viewModelCImpl.vPNManager());

          case 3: // com.company.enterprise.ui.home.HomeViewModel 
          return (T) new HomeViewModel(viewModelCImpl.keycloakAuthManager(), viewModelCImpl.vPNManager(), viewModelCImpl.iMManager());

          case 4: // com.company.enterprise.ui.auth.LoginViewModel 
          return (T) new LoginViewModel(viewModelCImpl.keycloakAuthManager());

          case 5: // com.company.enterprise.ui.im.MessageListViewModel 
          return (T) new MessageListViewModel(viewModelCImpl.iMManager());

          case 6: // com.company.enterprise.ui.vpn.VPNViewModel 
          return (T) new VPNViewModel(viewModelCImpl.vPNManager());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends EnterpriseApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends EnterpriseApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends EnterpriseApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<SharedPreferences> provideSharedPreferencesProvider;

    private Provider<TokenStorage> provideTokenStorageProvider;

    private Provider<AuthTokenInterceptor> provideAuthTokenInterceptorProvider;

    private Provider<OkHttpClient> provideOkHttpClientProvider;

    private Provider<Moshi> provideMoshiProvider;

    private Provider<RetrofitServiceProvider> provideRetrofitServiceProvider;

    private Provider<MatrixApi> provideMatrixApiProvider;

    private Provider<ContactCache> provideContactCacheProvider;

    private Provider<DocApi> provideDocApiProvider;

    private Provider<DocumentCache> provideDocumentCacheProvider;

    private Provider<OpenVpnService> provideOpenVpnServiceProvider;

    private Provider<VPNConfigStorage> provideVPNConfigStorageProvider;

    private Provider<AuthApi> provideAuthApiProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideSharedPreferencesProvider = DoubleCheck.provider(new SwitchingProvider<SharedPreferences>(singletonCImpl, 5));
      this.provideTokenStorageProvider = DoubleCheck.provider(new SwitchingProvider<TokenStorage>(singletonCImpl, 4));
      this.provideAuthTokenInterceptorProvider = DoubleCheck.provider(new SwitchingProvider<AuthTokenInterceptor>(singletonCImpl, 3));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 2));
      this.provideMoshiProvider = DoubleCheck.provider(new SwitchingProvider<Moshi>(singletonCImpl, 6));
      this.provideRetrofitServiceProvider = DoubleCheck.provider(new SwitchingProvider<RetrofitServiceProvider>(singletonCImpl, 1));
      this.provideMatrixApiProvider = DoubleCheck.provider(new SwitchingProvider<MatrixApi>(singletonCImpl, 0));
      this.provideContactCacheProvider = DoubleCheck.provider(new SwitchingProvider<ContactCache>(singletonCImpl, 7));
      this.provideDocApiProvider = DoubleCheck.provider(new SwitchingProvider<DocApi>(singletonCImpl, 8));
      this.provideDocumentCacheProvider = DoubleCheck.provider(new SwitchingProvider<DocumentCache>(singletonCImpl, 9));
      this.provideOpenVpnServiceProvider = DoubleCheck.provider(new SwitchingProvider<OpenVpnService>(singletonCImpl, 10));
      this.provideVPNConfigStorageProvider = DoubleCheck.provider(new SwitchingProvider<VPNConfigStorage>(singletonCImpl, 11));
      this.provideAuthApiProvider = DoubleCheck.provider(new SwitchingProvider<AuthApi>(singletonCImpl, 12));
    }

    @Override
    public void injectEnterpriseApp(EnterpriseApp enterpriseApp) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.company.enterprise.data.api.MatrixApi 
          return (T) NetworkModule_ProvideMatrixApiFactory.provideMatrixApi(singletonCImpl.provideRetrofitServiceProvider.get());

          case 1: // com.company.enterprise.data.network.RetrofitServiceProvider 
          return (T) NetworkModule_ProvideRetrofitServiceProviderFactory.provideRetrofitServiceProvider(singletonCImpl.provideOkHttpClientProvider.get(), singletonCImpl.provideMoshiProvider.get());

          case 2: // okhttp3.OkHttpClient 
          return (T) NetworkModule_ProvideOkHttpClientFactory.provideOkHttpClient(singletonCImpl.provideAuthTokenInterceptorProvider.get());

          case 3: // com.company.enterprise.data.network.AuthTokenInterceptor 
          return (T) NetworkModule_ProvideAuthTokenInterceptorFactory.provideAuthTokenInterceptor(singletonCImpl.provideTokenStorageProvider.get());

          case 4: // com.company.enterprise.manager.TokenStorage 
          return (T) StorageModule_ProvideTokenStorageFactory.provideTokenStorage(singletonCImpl.provideSharedPreferencesProvider.get());

          case 5: // android.content.SharedPreferences 
          return (T) StorageModule_ProvideSharedPreferencesFactory.provideSharedPreferences(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 6: // com.squareup.moshi.Moshi 
          return (T) NetworkModule_ProvideMoshiFactory.provideMoshi();

          case 7: // com.company.enterprise.manager.ContactCache 
          return (T) StorageModule_ProvideContactCacheFactory.provideContactCache();

          case 8: // com.company.enterprise.data.api.DocApi 
          return (T) NetworkModule_ProvideDocApiFactory.provideDocApi(singletonCImpl.provideRetrofitServiceProvider.get());

          case 9: // com.company.enterprise.manager.DocumentCache 
          return (T) StorageModule_ProvideDocumentCacheFactory.provideDocumentCache();

          case 10: // com.company.enterprise.manager.OpenVpnService 
          return (T) VPNModule_ProvideOpenVpnServiceFactory.provideOpenVpnService(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 11: // com.company.enterprise.manager.VPNConfigStorage 
          return (T) StorageModule_ProvideVPNConfigStorageFactory.provideVPNConfigStorage(singletonCImpl.provideSharedPreferencesProvider.get());

          case 12: // com.company.enterprise.data.api.AuthApi 
          return (T) NetworkModule_ProvideAuthApiFactory.provideAuthApi(singletonCImpl.provideRetrofitServiceProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
