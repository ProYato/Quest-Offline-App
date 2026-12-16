package com.offlinequest.app.system.ai;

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
public final class LeafyAiClient_Factory implements Factory<LeafyAiClient> {
  @Override
  public LeafyAiClient get() {
    return newInstance();
  }

  public static LeafyAiClient_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static LeafyAiClient newInstance() {
    return new LeafyAiClient();
  }

  private static final class InstanceHolder {
    private static final LeafyAiClient_Factory INSTANCE = new LeafyAiClient_Factory();
  }
}
