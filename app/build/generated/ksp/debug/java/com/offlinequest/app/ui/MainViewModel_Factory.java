package com.offlinequest.app.ui;

import android.content.Context;
import com.offlinequest.app.core.backup.LocalDataManager;
import com.offlinequest.app.core.database.AppBudgetDao;
import com.offlinequest.app.core.database.BlockedWebsiteDao;
import com.offlinequest.app.core.database.ChatMessageDao;
import com.offlinequest.app.core.database.FocusSessionDao;
import com.offlinequest.app.core.database.HabitatDao;
import com.offlinequest.app.core.database.NoteDao;
import com.offlinequest.app.core.database.PhotoProofDao;
import com.offlinequest.app.core.database.QuestDao;
import com.offlinequest.app.core.database.RoutineTaskDao;
import com.offlinequest.app.core.database.ScheduleDao;
import com.offlinequest.app.core.datastore.UserPreferencesRepository;
import com.offlinequest.app.system.ai.LeafyAiClient;
import com.offlinequest.app.system.audio.AmbientSoundPlayer;
import com.offlinequest.app.system.blocker.FocusStateHolder;
import com.offlinequest.app.system.scheduler.RoutineReminderScheduler;
import com.offlinequest.app.system.sensors.StepTrackerManager;
import com.offlinequest.app.system.usage.UsageStatsRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<QuestDao> questDaoProvider;

  private final Provider<FocusSessionDao> focusSessionDaoProvider;

  private final Provider<ScheduleDao> scheduleDaoProvider;

  private final Provider<PhotoProofDao> photoProofDaoProvider;

  private final Provider<HabitatDao> habitatDaoProvider;

  private final Provider<AppBudgetDao> appBudgetDaoProvider;

  private final Provider<NoteDao> noteDaoProvider;

  private final Provider<RoutineTaskDao> routineTaskDaoProvider;

  private final Provider<ChatMessageDao> chatMessageDaoProvider;

  private final Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider;

  private final Provider<LeafyAiClient> leafyAiClientProvider;

  private final Provider<RoutineReminderScheduler> routineReminderSchedulerProvider;

  private final Provider<UsageStatsRepository> usageStatsRepositoryProvider;

  private final Provider<FocusStateHolder> focusStateHolderProvider;

  private final Provider<AmbientSoundPlayer> ambientSoundPlayerProvider;

  private final Provider<StepTrackerManager> stepTrackerManagerProvider;

  private final Provider<LocalDataManager> localDataManagerProvider;

  public MainViewModel_Factory(Provider<Context> contextProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider, Provider<QuestDao> questDaoProvider,
      Provider<FocusSessionDao> focusSessionDaoProvider, Provider<ScheduleDao> scheduleDaoProvider,
      Provider<PhotoProofDao> photoProofDaoProvider, Provider<HabitatDao> habitatDaoProvider,
      Provider<AppBudgetDao> appBudgetDaoProvider, Provider<NoteDao> noteDaoProvider,
      Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<ChatMessageDao> chatMessageDaoProvider,
      Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider,
      Provider<LeafyAiClient> leafyAiClientProvider,
      Provider<RoutineReminderScheduler> routineReminderSchedulerProvider,
      Provider<UsageStatsRepository> usageStatsRepositoryProvider,
      Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<AmbientSoundPlayer> ambientSoundPlayerProvider,
      Provider<StepTrackerManager> stepTrackerManagerProvider,
      Provider<LocalDataManager> localDataManagerProvider) {
    this.contextProvider = contextProvider;
    this.prefsRepoProvider = prefsRepoProvider;
    this.questDaoProvider = questDaoProvider;
    this.focusSessionDaoProvider = focusSessionDaoProvider;
    this.scheduleDaoProvider = scheduleDaoProvider;
    this.photoProofDaoProvider = photoProofDaoProvider;
    this.habitatDaoProvider = habitatDaoProvider;
    this.appBudgetDaoProvider = appBudgetDaoProvider;
    this.noteDaoProvider = noteDaoProvider;
    this.routineTaskDaoProvider = routineTaskDaoProvider;
    this.chatMessageDaoProvider = chatMessageDaoProvider;
    this.blockedWebsiteDaoProvider = blockedWebsiteDaoProvider;
    this.leafyAiClientProvider = leafyAiClientProvider;
    this.routineReminderSchedulerProvider = routineReminderSchedulerProvider;
    this.usageStatsRepositoryProvider = usageStatsRepositoryProvider;
    this.focusStateHolderProvider = focusStateHolderProvider;
    this.ambientSoundPlayerProvider = ambientSoundPlayerProvider;
    this.stepTrackerManagerProvider = stepTrackerManagerProvider;
    this.localDataManagerProvider = localDataManagerProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(contextProvider.get(), prefsRepoProvider.get(), questDaoProvider.get(), focusSessionDaoProvider.get(), scheduleDaoProvider.get(), photoProofDaoProvider.get(), habitatDaoProvider.get(), appBudgetDaoProvider.get(), noteDaoProvider.get(), routineTaskDaoProvider.get(), chatMessageDaoProvider.get(), blockedWebsiteDaoProvider.get(), leafyAiClientProvider.get(), routineReminderSchedulerProvider.get(), usageStatsRepositoryProvider.get(), focusStateHolderProvider.get(), ambientSoundPlayerProvider.get(), stepTrackerManagerProvider.get(), localDataManagerProvider.get());
  }

  public static MainViewModel_Factory create(Provider<Context> contextProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider, Provider<QuestDao> questDaoProvider,
      Provider<FocusSessionDao> focusSessionDaoProvider, Provider<ScheduleDao> scheduleDaoProvider,
      Provider<PhotoProofDao> photoProofDaoProvider, Provider<HabitatDao> habitatDaoProvider,
      Provider<AppBudgetDao> appBudgetDaoProvider, Provider<NoteDao> noteDaoProvider,
      Provider<RoutineTaskDao> routineTaskDaoProvider,
      Provider<ChatMessageDao> chatMessageDaoProvider,
      Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider,
      Provider<LeafyAiClient> leafyAiClientProvider,
      Provider<RoutineReminderScheduler> routineReminderSchedulerProvider,
      Provider<UsageStatsRepository> usageStatsRepositoryProvider,
      Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<AmbientSoundPlayer> ambientSoundPlayerProvider,
      Provider<StepTrackerManager> stepTrackerManagerProvider,
      Provider<LocalDataManager> localDataManagerProvider) {
    return new MainViewModel_Factory(contextProvider, prefsRepoProvider, questDaoProvider, focusSessionDaoProvider, scheduleDaoProvider, photoProofDaoProvider, habitatDaoProvider, appBudgetDaoProvider, noteDaoProvider, routineTaskDaoProvider, chatMessageDaoProvider, blockedWebsiteDaoProvider, leafyAiClientProvider, routineReminderSchedulerProvider, usageStatsRepositoryProvider, focusStateHolderProvider, ambientSoundPlayerProvider, stepTrackerManagerProvider, localDataManagerProvider);
  }

  public static MainViewModel newInstance(Context context, UserPreferencesRepository prefsRepo,
      QuestDao questDao, FocusSessionDao focusSessionDao, ScheduleDao scheduleDao,
      PhotoProofDao photoProofDao, HabitatDao habitatDao, AppBudgetDao appBudgetDao,
      NoteDao noteDao, RoutineTaskDao routineTaskDao, ChatMessageDao chatMessageDao,
      BlockedWebsiteDao blockedWebsiteDao, LeafyAiClient leafyAiClient,
      RoutineReminderScheduler routineReminderScheduler, UsageStatsRepository usageStatsRepository,
      FocusStateHolder focusStateHolder, AmbientSoundPlayer ambientSoundPlayer,
      StepTrackerManager stepTrackerManager, LocalDataManager localDataManager) {
    return new MainViewModel(context, prefsRepo, questDao, focusSessionDao, scheduleDao, photoProofDao, habitatDao, appBudgetDao, noteDao, routineTaskDao, chatMessageDao, blockedWebsiteDao, leafyAiClient, routineReminderScheduler, usageStatsRepository, focusStateHolder, ambientSoundPlayer, stepTrackerManager, localDataManager);
  }
}
