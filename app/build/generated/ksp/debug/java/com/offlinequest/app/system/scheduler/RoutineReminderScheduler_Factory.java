package com.offlinequest.app.system.scheduler;

import android.content.Context;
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
public final class RoutineReminderScheduler_Factory implements Factory<RoutineReminderScheduler> {
  private final Provider<Context> contextProvider;

  public RoutineReminderScheduler_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public RoutineReminderScheduler get() {
    return newInstance(contextProvider.get());
  }

  public static RoutineReminderScheduler_Factory create(Provider<Context> contextProvider) {
    return new RoutineReminderScheduler_Factory(contextProvider);
  }

  public static RoutineReminderScheduler newInstance(Context context) {
    return new RoutineReminderScheduler(context);
  }
}
