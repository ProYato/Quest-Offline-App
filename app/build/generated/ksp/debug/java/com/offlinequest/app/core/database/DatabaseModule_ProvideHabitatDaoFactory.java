package com.offlinequest.app.core.database;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class DatabaseModule_ProvideHabitatDaoFactory implements Factory<HabitatDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideHabitatDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public HabitatDao get() {
    return provideHabitatDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideHabitatDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideHabitatDaoFactory(dbProvider);
  }

  public static HabitatDao provideHabitatDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideHabitatDao(db));
  }
}
