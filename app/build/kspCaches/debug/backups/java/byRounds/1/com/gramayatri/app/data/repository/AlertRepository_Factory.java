package com.gramayatri.app.data.repository;

import com.google.firebase.database.FirebaseDatabase;
import com.gramayatri.app.data.local.AlertDao;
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
public final class AlertRepository_Factory implements Factory<AlertRepository> {
  private final Provider<FirebaseDatabase> databaseProvider;

  private final Provider<AlertDao> alertDaoProvider;

  public AlertRepository_Factory(Provider<FirebaseDatabase> databaseProvider,
      Provider<AlertDao> alertDaoProvider) {
    this.databaseProvider = databaseProvider;
    this.alertDaoProvider = alertDaoProvider;
  }

  @Override
  public AlertRepository get() {
    return newInstance(databaseProvider.get(), alertDaoProvider.get());
  }

  public static AlertRepository_Factory create(Provider<FirebaseDatabase> databaseProvider,
      Provider<AlertDao> alertDaoProvider) {
    return new AlertRepository_Factory(databaseProvider, alertDaoProvider);
  }

  public static AlertRepository newInstance(FirebaseDatabase database, AlertDao alertDao) {
    return new AlertRepository(database, alertDao);
  }
}
