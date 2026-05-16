package com.gramayatri.app.viewmodel;

import com.gramayatri.app.data.repository.AuthRepository;
import com.gramayatri.app.data.repository.RouteRepository;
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
    "KotlinInternalInJava"
})
public final class BusViewModel_Factory implements Factory<BusViewModel> {
  private final Provider<RouteRepository> routeRepositoryProvider;

  private final Provider<AuthRepository> authRepositoryProvider;

  public BusViewModel_Factory(Provider<RouteRepository> routeRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    this.routeRepositoryProvider = routeRepositoryProvider;
    this.authRepositoryProvider = authRepositoryProvider;
  }

  @Override
  public BusViewModel get() {
    return newInstance(routeRepositoryProvider.get(), authRepositoryProvider.get());
  }

  public static BusViewModel_Factory create(Provider<RouteRepository> routeRepositoryProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    return new BusViewModel_Factory(routeRepositoryProvider, authRepositoryProvider);
  }

  public static BusViewModel newInstance(RouteRepository routeRepository,
      AuthRepository authRepository) {
    return new BusViewModel(routeRepository, authRepository);
  }
}
