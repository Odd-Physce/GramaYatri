package com.gramayatri.app.di;

import com.gramayatri.app.data.local.GramaYatriDatabase;
import com.gramayatri.app.data.local.RouteDao;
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
    "KotlinInternalInJava"
})
public final class AppModule_ProvideRouteDaoFactory implements Factory<RouteDao> {
  private final Provider<GramaYatriDatabase> dbProvider;

  public AppModule_ProvideRouteDaoFactory(Provider<GramaYatriDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public RouteDao get() {
    return provideRouteDao(dbProvider.get());
  }

  public static AppModule_ProvideRouteDaoFactory create(Provider<GramaYatriDatabase> dbProvider) {
    return new AppModule_ProvideRouteDaoFactory(dbProvider);
  }

  public static RouteDao provideRouteDao(GramaYatriDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideRouteDao(db));
  }
}
