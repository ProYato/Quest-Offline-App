package com.offlinequest.app.core.backup;

import android.content.Context;
import com.offlinequest.app.core.database.AppBudgetDao;
import com.offlinequest.app.core.database.FocusSessionDao;
import com.offlinequest.app.core.database.HabitatDao;
import com.offlinequest.app.core.database.NoteDao;
import com.offlinequest.app.core.database.PhotoProofDao;
import com.offlinequest.app.core.database.QuestDao;
import com.offlinequest.app.core.database.RoutineTaskDao;
import com.offlinequest.app.core.database.ScheduleDao;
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
public final class LocalDataManager_Factory implements Factory<LocalDataManager> {
  private final Provider<Context> contextProvider;

  private final Provider<QuestDao> questDaoProvider;

  private final Provider<FocusSessionDao> focusSessionDaoProvider;

  private final Provider<ScheduleDao> scheduleDaoProvider;

  private final Provider<PhotoProofDao> photoProofDaoProvider;

  private final Provider<HabitatDao> habitatDaoProvider;

  private final Provider<AppBudgetDao> appBudgetDaoProvider;

  private final Provider<NoteDao> noteDaoProvider;

  private final Provider<RoutineTaskDao> routineTaskDaoProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  public LocalDataManager_Factory(Provider<Context> contextProvider,
      Provider<QuestDao> questDaoProvider, Provider<FocusSessionDao> focusSessionDaoProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<PhotoProofDao> photoProofDaoProvider,
      Provider<HabitatDao> habitatDaoProvider, Provider<AppBudgetDao> appBudgetDaoProvider,
      Provider<NoteDao> noteDaoProvider, Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    this.contextProvider = contextProvider;
    this.questDaoProvider = questDaoProvider;
    this.focusSessionDaoProvider = focusSessionDaoProvider;
    this.scheduleDaoProvider = scheduleDaoProvider;
    this.photoProofDaoProvider = photoProofDaoProvider;
    this.habitatDaoProvider = habitatDaoProvider;
    this.appBudgetDaoProvider = appBudgetDaoProvider;
    this.noteDaoProvider = noteDaoProvider;
    this.routineTaskDaoProvider = routineTaskDaoProvider;
    this.prefsRepoProvider = prefsRepoProvider;
  }

  @Override
  public LocalDataManager get() {
    return newInstance(contextProvider.get(), questDaoProvider.get(), focusSessionDaoProvider.get(), scheduleDaoProvider.get(), photoProofDaoProvider.get(), habitatDaoProvider.get(), appBudgetDaoProvider.get(), noteDaoProvider.get(), routineTaskDaoProvider.get(), prefsRepoProvider.get());
  }

  public static LocalDataManager_Factory create(Provider<Context> contextProvider,
      Provider<QuestDao> questDaoProvider, Provider<FocusSessionDao> focusSessionDaoProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<PhotoProofDao> photoProofDaoProvider,
      Provider<HabitatDao> habitatDaoProvider, Provider<AppBudgetDao> appBudgetDaoProvider,
      Provider<NoteDao> noteDaoProvider, Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    return new LocalDataManager_Factory(contextProvider, questDaoProvider, focusSessionDaoProvider, scheduleDaoProvider, photoProofDaoProvider, habitatDaoProvider, appBudgetDaoProvider, noteDaoProvider, routineTaskDaoProvider, prefsRepoProvider);
  }

  public static LocalDataManager newInstance(Context context, QuestDao questDao,
      FocusSessionDao focusSessionDao, ScheduleDao scheduleDao, PhotoProofDao photoProofDao,
      HabitatDao habitatDao, AppBudgetDao appBudgetDao, NoteDao noteDao,
      RoutineTaskDao routineTaskDao, UserPreferencesRepository prefsRepo) {
    return new LocalDataManager(context, questDao, focusSessionDao, scheduleDao, photoProofDao, habitatDao, appBudgetDao, noteDao, routineTaskDao, prefsRepo);
  }
}
