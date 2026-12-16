package com.offlinequest.app.system.blocker;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class FocusOverlayManager_Factory implements Factory<FocusOverlayManager> {
  private final Provider<Context> contextProvider;

  private final Provider<FocusStateHolder> focusStateHolderProvider;

  public FocusOverlayManager_Factory(Provider<Context> contextProvider,
      Provider<FocusStateHolder> focusStateHolderProvider) {
    this.contextProvider = contextProvider;
    this.focusStateHolderProvider = focusStateHolderProvider;
  }

  @Override
  public FocusOverlayManager get() {
    return newInstance(contextProvider.get(), focusStateHolderProvider.get());
  }

  public static FocusOverlayManager_Factory create(Provider<Context> contextProvider,
      Provider<FocusStateHolder> focusStateHolderProvider) {
    return new FocusOverlayManager_Factory(contextProvider, focusStateHolderProvider);
  }

  public static FocusOverlayManager newInstance(Context context,
      FocusStateHolder focusStateHolder) {
    return new FocusOverlayManager(context, focusStateHolder);
  }
}
