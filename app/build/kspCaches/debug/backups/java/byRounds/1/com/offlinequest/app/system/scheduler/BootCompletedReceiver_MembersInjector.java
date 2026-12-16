package com.offlinequest.app.system.scheduler;

import com.offlinequest.app.core.database.RoutineTaskDao;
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
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class BootCompletedReceiver_MembersInjector implements MembersInjector<BootCompletedReceiver> {
  private final Provider<RoutineTaskDao> routineTaskDaoProvider;

  private final Provider<RoutineReminderScheduler> reminderSchedulerProvider;

  public BootCompletedReceiver_MembersInjector(Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<RoutineReminderScheduler> reminderSchedulerProvider) {
    this.routineTaskDaoProvider = routineTaskDaoProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
  }

  public static MembersInjector<BootCompletedReceiver> create(
      Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<RoutineReminderScheduler> reminderSchedulerProvider) {
    return new BootCompletedReceiver_MembersInjector(routineTaskDaoProvider, reminderSchedulerProvider);
  }

  @Override
  public void injectMembers(BootCompletedReceiver instance) {
    injectRoutineTaskDao(instance, routineTaskDaoProvider.get());
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
  }

  @InjectedFieldSignature("com.offlinequest.app.system.scheduler.BootCompletedReceiver.routineTaskDao")
  public static void injectRoutineTaskDao(BootCompletedReceiver instance,
      RoutineTaskDao routineTaskDao) {
    instance.routineTaskDao = routineTaskDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.scheduler.BootCompletedReceiver.reminderScheduler")
  public static void injectReminderScheduler(BootCompletedReceiver instance,
      RoutineReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }
}
