package com.gramayatri.app.di;

import com.gramayatri.app.data.local.AlertDao;
import com.gramayatri.app.data.local.GramaYatriDatabase;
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
public final class AppModule_ProvideAlertDaoFactory implements Factory<AlertDao> {
  private final Provider<GramaYatriDatabase> dbProvider;

  public AppModule_ProvideAlertDaoFactory(Provider<GramaYatriDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AlertDao get() {
    return provideAlertDao(dbProvider.get());
  }

  public static AppModule_ProvideAlertDaoFactory create(Provider<GramaYatriDatabase> dbProvider) {
    return new AppModule_ProvideAlertDaoFactory(dbProvider);
  }

  public static AlertDao provideAlertDao(GramaYatriDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAlertDao(db));
  }
}
