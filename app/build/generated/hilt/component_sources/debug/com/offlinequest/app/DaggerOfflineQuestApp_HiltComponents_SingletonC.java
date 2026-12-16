package com.offlinequest.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.offlinequest.app.core.backup.LocalDataManager;
import com.offlinequest.app.core.database.AppBudgetDao;
import com.offlinequest.app.core.database.AppDatabase;
import com.offlinequest.app.core.database.BlockedWebsiteDao;
import com.offlinequest.app.core.database.ChatMessageDao;
import com.offlinequest.app.core.database.DatabaseModule_ProvideAppBudgetDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideAppDatabaseFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideBlockedWebsiteDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideChatMessageDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideFocusSessionDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideHabitatDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideNoteDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvidePhotoProofDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideQuestDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideRoutineTaskDaoFactory;
import com.offlinequest.app.core.database.DatabaseModule_ProvideScheduleDaoFactory;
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
import com.offlinequest.app.system.blocker.FocusAccessibilityService;
import com.offlinequest.app.system.blocker.FocusAccessibilityService_MembersInjector;
import com.offlinequest.app.system.blocker.FocusOverlayManager;
import com.offlinequest.app.system.blocker.FocusStateHolder;
import com.offlinequest.app.system.blocker.FocusTimerService;
import com.offlinequest.app.system.blocker.FocusTimerService_MembersInjector;
import com.offlinequest.app.system.scheduler.BootCompletedReceiver;
import com.offlinequest.app.system.scheduler.BootCompletedReceiver_MembersInjector;
import com.offlinequest.app.system.scheduler.RoutineReminderScheduler;
import com.offlinequest.app.system.scheduler.ScheduleAlarmReceiver;
import com.offlinequest.app.system.scheduler.ScheduleAlarmReceiver_MembersInjector;
import com.offlinequest.app.system.sensors.StepTrackerManager;
import com.offlinequest.app.system.usage.UsageStatsRepository;
import com.offlinequest.app.ui.MainViewModel;
import com.offlinequest.app.ui.MainViewModel_HiltModules;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerOfflineQuestApp_HiltComponents_SingletonC {
  private DaggerOfflineQuestApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public OfflineQuestApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements OfflineQuestApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements OfflineQuestApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements OfflineQuestApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements OfflineQuestApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements OfflineQuestApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements OfflineQuestApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements OfflineQuestApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public OfflineQuestApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends OfflineQuestApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends OfflineQuestApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends OfflineQuestApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends OfflineQuestApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(Collections.<String, Boolean>singletonMap(LazyClassKeyProvider.com_offlinequest_app_ui_MainViewModel, MainViewModel_HiltModules.KeyModule.provide()));
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_offlinequest_app_ui_MainViewModel = "com.offlinequest.app.ui.MainViewModel";

      @KeepFieldType
      MainViewModel com_offlinequest_app_ui_MainViewModel2;
    }
  }

  private static final class ViewModelCImpl extends OfflineQuestApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<MainViewModel> mainViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.mainViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(Collections.<String, javax.inject.Provider<ViewModel>>singletonMap(LazyClassKeyProvider.com_offlinequest_app_ui_MainViewModel, ((Provider) mainViewModelProvider)));
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_offlinequest_app_ui_MainViewModel = "com.offlinequest.app.ui.MainViewModel";

      @KeepFieldType
      MainViewModel com_offlinequest_app_ui_MainViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.offlinequest.app.ui.MainViewModel 
          return (T) new MainViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.userPreferencesRepositoryProvider.get(), singletonCImpl.questDao(), singletonCImpl.focusSessionDao(), singletonCImpl.scheduleDao(), singletonCImpl.photoProofDao(), singletonCImpl.habitatDao(), singletonCImpl.appBudgetDao(), singletonCImpl.noteDao(), singletonCImpl.routineTaskDao(), singletonCImpl.chatMessageDao(), singletonCImpl.blockedWebsiteDao(), singletonCImpl.leafyAiClientProvider.get(), singletonCImpl.routineReminderSchedulerProvider.get(), singletonCImpl.usageStatsRepositoryProvider.get(), singletonCImpl.focusStateHolderProvider.get(), singletonCImpl.ambientSoundPlayerProvider.get(), singletonCImpl.stepTrackerManagerProvider.get(), singletonCImpl.localDataManagerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends OfflineQuestApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends OfflineQuestApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectFocusAccessibilityService(
        FocusAccessibilityService focusAccessibilityService) {
      injectFocusAccessibilityService2(focusAccessibilityService);
    }

    @Override
    public void injectFocusTimerService(FocusTimerService focusTimerService) {
      injectFocusTimerService2(focusTimerService);
    }

    private FocusAccessibilityService injectFocusAccessibilityService2(
        FocusAccessibilityService instance) {
      FocusAccessibilityService_MembersInjector.injectFocusStateHolder(instance, singletonCImpl.focusStateHolderProvider.get());
      FocusAccessibilityService_MembersInjector.injectOverlayManager(instance, singletonCImpl.focusOverlayManagerProvider.get());
      FocusAccessibilityService_MembersInjector.injectScheduleDao(instance, singletonCImpl.scheduleDao());
      FocusAccessibilityService_MembersInjector.injectAppBudgetDao(instance, singletonCImpl.appBudgetDao());
      FocusAccessibilityService_MembersInjector.injectBlockedWebsiteDao(instance, singletonCImpl.blockedWebsiteDao());
      FocusAccessibilityService_MembersInjector.injectPrefsRepo(instance, singletonCImpl.userPreferencesRepositoryProvider.get());
      FocusAccessibilityService_MembersInjector.injectUsageStatsRepository(instance, singletonCImpl.usageStatsRepositoryProvider.get());
      return instance;
    }

    private FocusTimerService injectFocusTimerService2(FocusTimerService instance2) {
      FocusTimerService_MembersInjector.injectFocusStateHolder(instance2, singletonCImpl.focusStateHolderProvider.get());
      FocusTimerService_MembersInjector.injectFocusSessionDao(instance2, singletonCImpl.focusSessionDao());
      FocusTimerService_MembersInjector.injectPrefsRepo(instance2, singletonCImpl.userPreferencesRepositoryProvider.get());
      FocusTimerService_MembersInjector.injectAmbientSoundPlayer(instance2, singletonCImpl.ambientSoundPlayerProvider.get());
      return instance2;
    }
  }

  private static final class SingletonCImpl extends OfflineQuestApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<AppDatabase> provideAppDatabaseProvider;

    private Provider<RoutineReminderScheduler> routineReminderSchedulerProvider;

    private Provider<UserPreferencesRepository> userPreferencesRepositoryProvider;

    private Provider<LeafyAiClient> leafyAiClientProvider;

    private Provider<UsageStatsRepository> usageStatsRepositoryProvider;

    private Provider<FocusStateHolder> focusStateHolderProvider;

    private Provider<AmbientSoundPlayer> ambientSoundPlayerProvider;

    private Provider<StepTrackerManager> stepTrackerManagerProvider;

    private Provider<LocalDataManager> localDataManagerProvider;

    private Provider<FocusOverlayManager> focusOverlayManagerProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private RoutineTaskDao routineTaskDao() {
      return DatabaseModule_ProvideRoutineTaskDaoFactory.provideRoutineTaskDao(provideAppDatabaseProvider.get());
    }

    private QuestDao questDao() {
      return DatabaseModule_ProvideQuestDaoFactory.provideQuestDao(provideAppDatabaseProvider.get());
    }

    private FocusSessionDao focusSessionDao() {
      return DatabaseModule_ProvideFocusSessionDaoFactory.provideFocusSessionDao(provideAppDatabaseProvider.get());
    }

    private ScheduleDao scheduleDao() {
      return DatabaseModule_ProvideScheduleDaoFactory.provideScheduleDao(provideAppDatabaseProvider.get());
    }

    private PhotoProofDao photoProofDao() {
      return DatabaseModule_ProvidePhotoProofDaoFactory.providePhotoProofDao(provideAppDatabaseProvider.get());
    }

    private HabitatDao habitatDao() {
      return DatabaseModule_ProvideHabitatDaoFactory.provideHabitatDao(provideAppDatabaseProvider.get());
    }

    private AppBudgetDao appBudgetDao() {
      return DatabaseModule_ProvideAppBudgetDaoFactory.provideAppBudgetDao(provideAppDatabaseProvider.get());
    }

    private NoteDao noteDao() {
      return DatabaseModule_ProvideNoteDaoFactory.provideNoteDao(provideAppDatabaseProvider.get());
    }

    private ChatMessageDao chatMessageDao() {
      return DatabaseModule_ProvideChatMessageDaoFactory.provideChatMessageDao(provideAppDatabaseProvider.get());
    }

    private BlockedWebsiteDao blockedWebsiteDao() {
      return DatabaseModule_ProvideBlockedWebsiteDaoFactory.provideBlockedWebsiteDao(provideAppDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideAppDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 0));
      this.routineReminderSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<RoutineReminderScheduler>(singletonCImpl, 1));
      this.userPreferencesRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<UserPreferencesRepository>(singletonCImpl, 2));
      this.leafyAiClientProvider = DoubleCheck.provider(new SwitchingProvider<LeafyAiClient>(singletonCImpl, 3));
      this.usageStatsRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<UsageStatsRepository>(singletonCImpl, 4));
      this.focusStateHolderProvider = DoubleCheck.provider(new SwitchingProvider<FocusStateHolder>(singletonCImpl, 5));
      this.ambientSoundPlayerProvider = DoubleCheck.provider(new SwitchingProvider<AmbientSoundPlayer>(singletonCImpl, 6));
      this.stepTrackerManagerProvider = DoubleCheck.provider(new SwitchingProvider<StepTrackerManager>(singletonCImpl, 7));
      this.localDataManagerProvider = DoubleCheck.provider(new SwitchingProvider<LocalDataManager>(singletonCImpl, 8));
      this.focusOverlayManagerProvider = DoubleCheck.provider(new SwitchingProvider<FocusOverlayManager>(singletonCImpl, 9));
    }

    @Override
    public void injectOfflineQuestApp(OfflineQuestApp offlineQuestApp) {
    }

    @Override
    public void injectBootCompletedReceiver(BootCompletedReceiver bootCompletedReceiver) {
      injectBootCompletedReceiver2(bootCompletedReceiver);
    }

    @Override
    public void injectScheduleAlarmReceiver(ScheduleAlarmReceiver scheduleAlarmReceiver) {
      injectScheduleAlarmReceiver2(scheduleAlarmReceiver);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private BootCompletedReceiver injectBootCompletedReceiver2(BootCompletedReceiver instance) {
      BootCompletedReceiver_MembersInjector.injectRoutineTaskDao(instance, routineTaskDao());
      BootCompletedReceiver_MembersInjector.injectReminderScheduler(instance, routineReminderSchedulerProvider.get());
      return instance;
    }

    private ScheduleAlarmReceiver injectScheduleAlarmReceiver2(ScheduleAlarmReceiver instance2) {
      ScheduleAlarmReceiver_MembersInjector.injectRoutineTaskDao(instance2, routineTaskDao());
      ScheduleAlarmReceiver_MembersInjector.injectReminderScheduler(instance2, routineReminderSchedulerProvider.get());
      return instance2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.offlinequest.app.core.database.AppDatabase 
          return (T) DatabaseModule_ProvideAppDatabaseFactory.provideAppDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.offlinequest.app.system.scheduler.RoutineReminderScheduler 
          return (T) new RoutineReminderScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.offlinequest.app.core.datastore.UserPreferencesRepository 
          return (T) new UserPreferencesRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.offlinequest.app.system.ai.LeafyAiClient 
          return (T) new LeafyAiClient();

          case 4: // com.offlinequest.app.system.usage.UsageStatsRepository 
          return (T) new UsageStatsRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 5: // com.offlinequest.app.system.blocker.FocusStateHolder 
          return (T) new FocusStateHolder();

          case 6: // com.offlinequest.app.system.audio.AmbientSoundPlayer 
          return (T) new AmbientSoundPlayer();

          case 7: // com.offlinequest.app.system.sensors.StepTrackerManager 
          return (T) new StepTrackerManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 8: // com.offlinequest.app.core.backup.LocalDataManager 
          return (T) new LocalDataManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.questDao(), singletonCImpl.focusSessionDao(), singletonCImpl.scheduleDao(), singletonCImpl.photoProofDao(), singletonCImpl.habitatDao(), singletonCImpl.appBudgetDao(), singletonCImpl.noteDao(), singletonCImpl.routineTaskDao(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 9: // com.offlinequest.app.system.blocker.FocusOverlayManager 
          return (T) new FocusOverlayManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.focusStateHolderProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
