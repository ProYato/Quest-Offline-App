package com.offlinequest.app.system.audio;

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
public final class AmbientSoundPlayer_Factory implements Factory<AmbientSoundPlayer> {
  @Override
  public AmbientSoundPlayer get() {
    return newInstance();
  }

  public static AmbientSoundPlayer_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AmbientSoundPlayer newInstance() {
    return new AmbientSoundPlayer();
  }

  private static final class InstanceHolder {
    private static final AmbientSoundPlayer_Factory INSTANCE = new AmbientSoundPlayer_Factory();
  }
}
