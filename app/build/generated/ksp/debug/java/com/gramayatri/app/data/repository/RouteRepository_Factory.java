package com.gramayatri.app.data.repository;

import com.google.firebase.database.FirebaseDatabase;
import com.gramayatri.app.data.local.PingDao;
import com.gramayatri.app.data.local.RouteDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
    "KotlinInternalInJava"
})
public final class RouteRepository_Factory implements Factory<RouteRepository> {
  private final Provider<FirebaseDatabase> databaseProvider;

  private final Provider<RouteDao> routeDaoProvider;

  private final Provider<PingDao> pingDaoProvider;

  public RouteRepository_Factory(Provider<FirebaseDatabase> databaseProvider,
      Provider<RouteDao> routeDaoProvider, Provider<PingDao> pingDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.routeDaoProvider = routeDaoProvider;
    this.pingDaoProvider = pingDaoProvider;
  }

  @Override
  public RouteRepository get() {
    return newInstance(databaseProvider.get(), routeDaoProvider.get(), pingDaoProvider.get());
  }

  public static RouteRepository_Factory create(Provider<FirebaseDatabase> databaseProvider,
      Provider<RouteDao> routeDaoProvider, Provider<PingDao> pingDaoProvider) {
    return new RouteRepository_Factory(databaseProvider, routeDaoProvider, pingDaoProvider);
  }

  public static RouteRepository newInstance(FirebaseDatabase database, RouteDao routeDao,
      PingDao pingDao) {
    return new RouteRepository(database, routeDao, pingDao);
  }
}
