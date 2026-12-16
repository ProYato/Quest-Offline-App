package com.offlinequest.app.system.blocker;

import com.offlinequest.app.core.database.FocusSessionDao;
import com.offlinequest.app.core.datastore.UserPreferencesRepository;
import com.offlinequest.app.system.audio.AmbientSoundPlayer;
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
public final class FocusTimerService_MembersInjector implements MembersInjector<FocusTimerService> {
  private final Provider<FocusStateHolder> focusStateHolderProvider;

  private final Provider<FocusSessionDao> focusSessionDaoProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<AmbientSoundPlayer> ambientSoundPlayerProvider;

  public FocusTimerService_MembersInjector(Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<FocusSessionDao> focusSessionDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<AmbientSoundPlayer> ambientSoundPlayerProvider) {
    this.focusStateHolderProvider = focusStateHolderProvider;
    this.focusSessionDaoProvider = focusSessionDaoProvider;
    this.prefsRepoProvider = prefsRepoProvider;
    this.ambientSoundPlayerProvider = ambientSoundPlayerProvider;
  }

  public static MembersInjector<FocusTimerService> create(
      Provider<FocusStateHolder> focusStateHolderProvider,
      Provider<FocusSessionDao> focusSessionDaoProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<AmbientSoundPlayer> ambientSoundPlayerProvider) {
    return new FocusTimerService_MembersInjector(focusStateHolderProvider, focusSessionDaoProvider, prefsRepoProvider, ambientSoundPlayerProvider);
  }

  @Override
  public void injectMembers(FocusTimerService instance) {
    injectFocusStateHolder(instance, focusStateHolderProvider.get());
    injectFocusSessionDao(instance, focusSessionDaoProvider.get());
    injectPrefsRepo(instance, prefsRepoProvider.get());
    injectAmbientSoundPlayer(instance, ambientSoundPlayerProvider.get());
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusTimerService.focusStateHolder")
  public static void injectFocusStateHolder(FocusTimerService instance,
      FocusStateHolder focusStateHolder) {
    instance.focusStateHolder = focusStateHolder;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusTimerService.focusSessionDao")
  public static void injectFocusSessionDao(FocusTimerService instance,
      FocusSessionDao focusSessionDao) {
    instance.focusSessionDao = focusSessionDao;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusTimerService.prefsRepo")
  public static void injectPrefsRepo(FocusTimerService instance,
      UserPreferencesRepository prefsRepo) {
    instance.prefsRepo = prefsRepo;
  }

  @InjectedFieldSignature("com.offlinequest.app.system.blocker.FocusTimerService.ambientSoundPlayer")
  public static void injectAmbientSoundPlayer(FocusTimerService instance,
      AmbientSoundPlayer ambientSoundPlayer) {
    instance.ambientSoundPlayer = ambientSoundPlayer;
  }
}
