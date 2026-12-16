package com.offlinequest.app.system.blocker;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class FocusStateHolder_Factory implements Factory<FocusStateHolder> {
  @Override
  public FocusStateHolder get() {
    return newInstance();
  }

  public static FocusStateHolder_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static FocusStateHolder newInstance() {
    return new FocusStateHolder();
  }

  private static final class InstanceHolder {
    private static final FocusStateHolder_Factory INSTANCE = new FocusStateHolder_Factory();
  }
}
