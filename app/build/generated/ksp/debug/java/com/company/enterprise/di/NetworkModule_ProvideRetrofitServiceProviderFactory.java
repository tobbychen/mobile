package com.company.enterprise.di;

import com.company.enterprise.data.network.RetrofitServiceProvider;
import com.squareup.moshi.Moshi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;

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
public final class NetworkModule_ProvideRetrofitServiceProviderFactory implements Factory<RetrofitServiceProvider> {
  private final Provider<OkHttpClient> okHttpClientProvider;

  private final Provider<Moshi> moshiProvider;

  public NetworkModule_ProvideRetrofitServiceProviderFactory(
      Provider<OkHttpClient> okHttpClientProvider, Provider<Moshi> moshiProvider) {
    this.okHttpClientProvider = okHttpClientProvider;
    this.moshiProvider = moshiProvider;
  }

  @Override
  public RetrofitServiceProvider get() {
    return provideRetrofitServiceProvider(okHttpClientProvider.get(), moshiProvider.get());
  }

  public static NetworkModule_ProvideRetrofitServiceProviderFactory create(
      Provider<OkHttpClient> okHttpClientProvider, Provider<Moshi> moshiProvider) {
    return new NetworkModule_ProvideRetrofitServiceProviderFactory(okHttpClientProvider, moshiProvider);
  }

  public static RetrofitServiceProvider provideRetrofitServiceProvider(OkHttpClient okHttpClient,
      Moshi moshi) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideRetrofitServiceProvider(okHttpClient, moshi));
  }
}
