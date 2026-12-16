package com.offlinequest.app.system.sensors;

import android.content.Context;
import com.offlinequest.app.core.datastore.UserPreferencesRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class StepTrackerManager_Factory implements Factory<StepTrackerManager> {
  private final Provider<Context> contextProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  public StepTrackerManager_Factory(Provider<Context> contextProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    this.contextProvider = contextProvider;
    this.prefsRepoProvider = prefsRepoProvider;
  }

  @Override
  public StepTrackerManager get() {
    return newInstance(contextProvider.get(), prefsRepoProvider.get());
  }

  public static StepTrackerManager_Factory create(Provider<Context> contextProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    return new StepTrackerManager_Factory(contextProvider, prefsRepoProvider);
  }

  public static StepTrackerManager newInstance(Context context,
      UserPreferencesRepository prefsRepo) {
    return new StepTrackerManager(context, prefsRepo);
  }
}
