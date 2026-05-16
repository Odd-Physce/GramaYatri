package com.gramayatri.app;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class GramaYatriApp_MembersInjector implements MembersInjector<GramaYatriApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  public GramaYatriApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  public static MembersInjector<GramaYatriApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new GramaYatriApp_MembersInjector(workerFactoryProvider);
  }

  @Override
  public void injectMembers(GramaYatriApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  @InjectedFieldSignature("com.gramayatri.app.GramaYatriApp.workerFactory")
  public static void injectWorkerFactory(GramaYatriApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
