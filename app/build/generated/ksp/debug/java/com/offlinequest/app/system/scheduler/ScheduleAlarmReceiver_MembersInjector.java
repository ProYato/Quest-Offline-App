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
public final class ScheduleAlarmReceiver_MembersInjector implements MembersInjector<ScheduleAlarmReceiver> {
  private final Provider<RoutineTaskDao> routineTaskDaoProvider;

  private final Provider<RoutineReminderScheduler> reminderSchedulerProvider;

  public ScheduleAlarmReceiver_MembersInjector(Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<RoutineReminderScheduler> reminderSchedulerProvider) {
    this.routineTaskDaoProvider = routineTaskDaoProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
  }

  public static MembersInjector<ScheduleAlarmReceiver> create(
      Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<RoutineReminderScheduler> reminderSchedulerProvider) {
    return new ScheduleAlarmReceiver_MembersInjector(routineTaskDaoProvider, reminderSchedulerProvider);
  }

  @Override
  public void injectMembers(ScheduleAlarmReceiver instance) {
    injectRoutineTaskDao(instance, routineTaskDaoProvider.get());
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
  }

  @InjectedFieldSignature("com.offlinequest.app.system.scheduler.ScheduleAlarmReceiver.routineTaskDao")
  public static void injectRoutineTaskDao(ScheduleAlarmReceiver instance,
      RoutineTaskDao routineTaskDao) {
    instance.routineTaskDao = routineTaskDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.scheduler.ScheduleAlarmReceiver.reminderScheduler")
  public static void injectReminderScheduler(ScheduleAlarmReceiver instance,
      RoutineReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }
}
