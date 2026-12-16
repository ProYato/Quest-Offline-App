package com.offlinequest.app.system.blocker;

import com.offlinequest.app.core.database.AppBudgetDao;
import com.offlinequest.app.core.database.BlockedWebsiteDao;
import com.offlinequest.app.core.database.ScheduleDao;
import com.offlinequest.app.core.datastore.UserPreferencesRepository;
import com.offlinequest.app.system.usage.UsageStatsRepository;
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
public final class FocusAccessibilityService_MembersInjector implements MembersInjector<FocusAccessibilityService> {
  private final Provider<FocusStateHolder> focusStateHolderProvider;

  private final Provider<FocusOverlayManager> overlayManagerProvider;

  private final Provider<ScheduleDao> scheduleDaoProvider;

  private final Provider<AppBudgetDao> appBudgetDaoProvider;

  private final Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<UsageStatsRepository> usageStatsRepositoryProvider;

  public FocusAccessibilityService_MembersInjector(
      Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<FocusOverlayManager> overlayManagerProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<AppBudgetDao> appBudgetDaoProvider,
      Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<UsageStatsRepository> usageStatsRepositoryProvider) {
    this.focusStateHolderProvider = focusStateHolderProvider;
    this.overlayManagerProvider = overlayManagerProvider;
    this.scheduleDaoProvider = scheduleDaoProvider;
    this.appBudgetDaoProvider = appBudgetDaoProvider;
    this.blockedWebsiteDaoProvider = blockedWebsiteDaoProvider;
    this.prefsRepoProvider = prefsRepoProvider;
    this.usageStatsRepositoryProvider = usageStatsRepositoryProvider;
  }

  public static MembersInjector<FocusAccessibilityService> create(
      Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<FocusOverlayManager> overlayManagerProvider,
      Provider<ScheduleDao> scheduleDaoProvider, Provider<AppBudgetDao> appBudgetDaoProvider,
      Provider<BlockedWebsiteDao> blockedWebsiteDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<UsageStatsRepository> usageStatsRepositoryProvider) {
    return new FocusAccessibilityService_MembersInjector(focusStateHolderProvider, overlayManagerProvider, scheduleDaoProvider, appBudgetDaoProvider, blockedWebsiteDaoProvider, prefsRepoProvider, usageStatsRepositoryProvider);
  }

  @Override
  public void injectMembers(FocusAccessibilityService instance) {
    injectFocusStateHolder(instance, focusStateHolderProvider.get());
    injectOverlayManager(instance, overlayManagerProvider.get());
    injectScheduleDao(instance, scheduleDaoProvider.get());
    injectAppBudgetDao(instance, appBudgetDaoProvider.get());
    injectBlockedWebsiteDao(instance, blockedWebsiteDaoProvider.get());
    injectPrefsRepo(instance, prefsRepoProvider.get());
    injectUsageStatsRepository(instance, usageStatsRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.focusStateHolder")
  public static void injectFocusStateHolder(FocusAccessibilityService instance,
      FocusStateHolder focusStateHolder) {
    instance.focusStateHolder = focusStateHolder;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.overlayManager")
  public static void injectOverlayManager(FocusAccessibilityService instance,
      FocusOverlayManager overlayManager) {
    instance.overlayManager = overlayManager;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.scheduleDao")
  public static void injectScheduleDao(FocusAccessibilityService instance,
      ScheduleDao scheduleDao) {
    instance.scheduleDao = scheduleDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.appBudgetDao")
  public static void injectAppBudgetDao(FocusAccessibilityService instance,
      AppBudgetDao appBudgetDao) {
    instance.appBudgetDao = appBudgetDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.blockedWebsiteDao")
  public static void injectBlockedWebsiteDao(FocusAccessibilityService instance,
      BlockedWebsiteDao blockedWebsiteDao) {
    instance.blockedWebsiteDao = blockedWebsiteDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.prefsRepo")
  public static void injectPrefsRepo(FocusAccessibilityService instance,
      UserPreferencesRepository prefsRepo) {
    instance.prefsRepo = prefsRepo;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusAccessibilityService.usageStatsRepository")
  public static void injectUsageStatsRepository(FocusAccessibilityService instance,
      UsageStatsRepository usageStatsRepository) {
    instance.usageStatsRepository = usageStatsRepository;
  }
}
