package com.offlinequest.app.core.database

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.create(context)

    @Provides
    fun provideQuestDao(db: AppDatabase): QuestDao = db.questDao()

    @Provides
    fun provideFocusSessionDao(db: AppDatabase): FocusSessionDao = db.focusSessionDao()

    @Provides
    fun provideScheduleDao(db: AppDatabase): ScheduleDao = db.scheduleDao()

    @Provides
    fun providePhotoProofDao(db: AppDatabase): PhotoProofDao = db.photoProofDao()

    @Provides
    fun provideHabitatDao(db: AppDatabase): HabitatDao = db.habitatDao()

    @Provides
    fun provideAppBudgetDao(db: AppDatabase): AppBudgetDao = db.appBudgetDao()

    @Provides
    fun provideNoteDao(db: AppDatabase): NoteDao = db.noteDao()

    @Provides
    fun provideRoutineTaskDao(db: AppDatabase): RoutineTaskDao = db.routineTaskDao()

    @Provides
    fun provideChatMessageDao(db: AppDatabase): ChatMessageDao = db.chatMessageDao()

    @Provides
    fun provideBlockedWebsiteDao(db: AppDatabase): BlockedWebsiteDao = db.blockedWebsiteDao()
}
