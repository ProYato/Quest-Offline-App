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
public final class DatabaseModule_ProvideQuestDaoFactory implements Factory<QuestDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideQuestDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public QuestDao get() {
    return provideQuestDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideQuestDaoFactory create(Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideQuestDaoFactory(dbProvider);
  }

  public static QuestDao provideQuestDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideQuestDao(db));
  }
}
