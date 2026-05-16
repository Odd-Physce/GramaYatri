package com.gramayatri.app.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.gramayatri.app.data.local.PingDao;
import com.gramayatri.app.data.repository.RouteRepository;
import dagger.internal.DaggerGenerated;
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
public final class SyncWorker_Factory {
  private final Provider<RouteRepository> routeRepositoryProvider;

  private final Provider<PingDao> pingDaoProvider;

  public SyncWorker_Factory(Provider<RouteRepository> routeRepositoryProvider,
      Provider<PingDao> pingDaoProvider) {
    this.routeRepositoryProvider = routeRepositoryProvider;
    this.pingDaoProvider = pingDaoProvider;
  }

  public SyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, routeRepositoryProvider.get(), pingDaoProvider.get());
  }

  public static SyncWorker_Factory create(Provider<RouteRepository> routeRepositoryProvider,
      Provider<PingDao> pingDaoProvider) {
    return new SyncWorker_Factory(routeRepositoryProvider, pingDaoProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters params,
      RouteRepository routeRepository, PingDao pingDao) {
    return new SyncWorker(context, params, routeRepository, pingDao);
  }
}
