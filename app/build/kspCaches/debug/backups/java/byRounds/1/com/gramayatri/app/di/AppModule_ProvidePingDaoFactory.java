package com.gramayatri.app.di;

import com.gramayatri.app.data.local.GramaYatriDatabase;
import com.gramayatri.app.data.local.PingDao;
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
public final class AppModule_ProvidePingDaoFactory implements Factory<PingDao> {
  private final Provider<GramaYatriDatabase> dbProvider;

  public AppModule_ProvidePingDaoFactory(Provider<GramaYatriDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public PingDao get() {
    return providePingDao(dbProvider.get());
  }

  public static AppModule_ProvidePingDaoFactory create(Provider<GramaYatriDatabase> dbProvider) {
    return new AppModule_ProvidePingDaoFactory(dbProvider);
  }

  public static PingDao providePingDao(GramaYatriDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePingDao(db));
  }
}
