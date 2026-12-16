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
public final class DatabaseModule_ProvideAppBudgetDaoFactory implements Factory<AppBudgetDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideAppBudgetDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppBudgetDao get() {
    return provideAppBudgetDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideAppBudgetDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideAppBudgetDaoFactory(dbProvider);
  }

  public static AppBudgetDao provideAppBudgetDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideAppBudgetDao(db));
  }
}
