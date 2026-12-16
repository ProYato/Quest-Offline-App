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
public final class DatabaseModule_ProvideBlockedWebsiteDaoFactory implements Factory<BlockedWebsiteDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvideBlockedWebsiteDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public BlockedWebsiteDao get() {
    return provideBlockedWebsiteDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideBlockedWebsiteDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvideBlockedWebsiteDaoFactory(dbProvider);
  }

  public static BlockedWebsiteDao provideBlockedWebsiteDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideBlockedWebsiteDao(db));
  }
}
