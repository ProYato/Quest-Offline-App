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
public final class DatabaseModule_ProvidePhotoProofDaoFactory implements Factory<PhotoProofDao> {
  private final Provider<AppDatabase> dbProvider;

  public DatabaseModule_ProvidePhotoProofDaoFactory(Provider<AppDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public PhotoProofDao get() {
    return providePhotoProofDao(dbProvider.get());
  }

  public static DatabaseModule_ProvidePhotoProofDaoFactory create(
      Provider<AppDatabase> dbProvider) {
    return new DatabaseModule_ProvidePhotoProofDaoFactory(dbProvider);
  }

  public static PhotoProofDao providePhotoProofDao(AppDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.providePhotoProofDao(db));
  }
}
