package com.gramayatri.app.di;

import android.content.Context;
import com.gramayatri.app.data.local.GramaYatriDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AppModule_ProvideGramaYatriDatabaseFactory implements Factory<GramaYatriDatabase> {
  private final Provider<Context> contextProvider;

  public AppModule_ProvideGramaYatriDatabaseFactory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public GramaYatriDatabase get() {
    return provideGramaYatriDatabase(contextProvider.get());
  }

  public static AppModule_ProvideGramaYatriDatabaseFactory create(
      Provider<Context> contextProvider) {
    return new AppModule_ProvideGramaYatriDatabaseFactory(contextProvider);
  }

  public static GramaYatriDatabase provideGramaYatriDatabase(Context context) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGramaYatriDatabase(context));
  }
}
