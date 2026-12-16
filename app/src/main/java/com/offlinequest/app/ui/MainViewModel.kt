package com.offlinequest.app.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.offlinequest.app.core.backup.LocalDataManager
import com.offlinequest.app.core.database.AppBudgetDao
import com.offlinequest.app.core.database.AppBudgetEntity
import com.offlinequest.app.core.database.FocusSessionDao
import com.offlinequest.app.core.database.FocusSessionEntity
import com.offlinequest.app.core.database.HabitatDao
import com.offlinequest.app.core.database.HabitatItemEntity
import com.offlinequest.app.core.database.PhotoProofDao
import com.offlinequest.app.core.database.PhotoProofEntity
import com.offlinequest.app.core.database.QuestCategory
import com.offlinequest.app.core.database.QuestDao
import com.offlinequest.app.core.database.QuestEntity
import com.offlinequest.app.core.database.QuestFrequency
import com.offlinequest.app.core.database.QuestVerificationType
import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.database.ScheduleDao
import com.offlinequest.app.core.database.ScheduleEntity
import com.offlinequest.app.core.database.SeedData
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.datastore.UserPreferencesRepository
import com.offlinequest.app.core.permissions.PermissionHelper
import com.offlinequest.app.core.permissions.PermissionStatus
import com.offlinequest.app.core.theme.ThemeMode
import com.offlinequest.app.system.audio.AmbientSoundPlayer
import com.offlinequest.app.system.audio.AmbientSoundscape
import com.offlinequest.app.system.blocker.ActiveFocusState
import com.offlinequest.app.system.blocker.FocusStateHolder
import com.offlinequest.app.system.blocker.FocusTimerService
import com.offlinequest.app.system.sensors.StepTrackerManager
import com.offlinequest.app.system.usage.InstalledAppInfo
import com.offlinequest.app.system.usage.UsageAnalyticsSummary
import com.offlinequest.app.system.usage.UsageStatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefsRepo: UserPreferencesRepository,
    private val questDao: QuestDao,
    private val focusSessionDao: FocusSessionDao,
    private val scheduleDao: ScheduleDao,
    private val photoProofDao: PhotoProofDao,
    private val habitatDao: HabitatDao,
    private val appBudgetDao: AppBudgetDao,
    private val noteDao: com.offlinequest.app.core.database.NoteDao,
    private val routineTaskDao: com.offlinequest.app.core.database.RoutineTaskDao,
    private val chatMessageDao: com.offlinequest.app.core.database.ChatMessageDao,
    private val blockedWebsiteDao: com.offlinequest.app.core.database.BlockedWebsiteDao,
    private val leafyAiClient: com.offlinequest.app.system.ai.LeafyAiClient,
    private val routineReminderScheduler: com.offlinequest.app.system.scheduler.RoutineReminderScheduler,
    private val usageStatsRepository: UsageStatsRepository,
    private val focusStateHolder: FocusStateHolder,
    private val ambientSoundPlayer: AmbientSoundPlayer,
    private val stepTrackerManager: StepTrackerManager,
    private val localDataManager: LocalDataManager
) : ViewModel() {

    val userPrefs: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val quests: StateFlow<List<QuestEntity>> = questDao.observeAllQuests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<com.offlinequest.app.core.database.NoteEntity>> = noteDao.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routines: StateFlow<List<com.offlinequest.app.core.database.RoutineTaskEntity>> = routineTaskDao.observeAllRoutines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<com.offlinequest.app.core.database.ChatMessageEntity>> = chatMessageDao.observeAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedWebsites: StateFlow<List<com.offlinequest.app.core.database.BlockedWebsiteEntity>> =
        blockedWebsiteDao.observeAllWebsites()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    val schedules: StateFlow<List<ScheduleEntity>> = scheduleDao.observeAllSchedules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val photoProofs: StateFlow<List<PhotoProofEntity>> = photoProofDao.observeAllPhotos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitatItems: StateFlow<List<HabitatItemEntity>> = habitatDao.observeAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appBudgets: StateFlow<List<AppBudgetEntity>> = appBudgetDao.observeAllBudgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val focusSessions: StateFlow<List<FocusSessionEntity>> = focusSessionDao.observeAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeFocusState: StateFlow<ActiveFocusState> = focusStateHolder.state

    val todaySteps: StateFlow<Int> = stepTrackerManager.todayStepsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _permissions = MutableStateFlow(PermissionHelper.getStatus(context))
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    private val _analytics = MutableStateFlow(UsageAnalyticsSummary())
    val analytics: StateFlow<UsageAnalyticsSummary> = _analytics.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _currentSoundscape = MutableStateFlow(AmbientSoundscape.NONE)
    val currentSoundscape: StateFlow<AmbientSoundscape> = _currentSoundscape.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            seedIfEmpty()
            refreshPermissionsAndUsage(7)
            _installedApps.value = usageStatsRepository.getInstalledLaunchableApps()
        }
    }

    private suspend fun seedIfEmpty() {
        val today = LocalDate.now().toEpochDay()
        if (questDao.getAllQuestsOnce().isEmpty()) {
            questDao.insertAll(SeedData.defaultQuests)
        } else {
            questDao.resetDailyQuestsIfNeeded(today)
        }
        if (scheduleDao.getAllOnce().isEmpty()) {
            scheduleDao.insertAll(SeedData.defaultSchedules)
        }
        if (habitatDao.getAllOnce().isEmpty()) {
            habitatDao.insertAll(SeedData.defaultHabitatItems)
        }
        if (routineTaskDao.getAllOnce().isEmpty()) {
            val defaults = listOf(
                com.offlinequest.app.core.database.RoutineTaskEntity(
                    title = "Morning Sunlight & Stretch",
                    note = "Step outside for 10 mins before checking social media",
                    hour = 7,
                    minute = 30
                ),
                com.offlinequest.app.core.database.RoutineTaskEntity(
                    title = "Evening Park Walk",
                    note = "Touch some grass & get 2,000 steps",
                    hour = 17,
                    minute = 30
                )
            )
            routineTaskDao.insertAll(defaults)
        } else {
            routineTaskDao.resetDailyRoutinesIfNeeded(today)
        }
        if (noteDao.getAllOnce().isEmpty()) {
            noteDao.upsert(
                com.offlinequest.app.core.database.NoteEntity(
                    title = "Today's Offline Plan",
                    content = "1. Finish deep work sprint\n2. Park walk at 5:30 PM\n3. Read 10 pages before sleep",
                    colorTag = "SAGE",
                    isPinned = true
                )
            )
        }
        if (blockedWebsiteDao.getAllOnce().isEmpty()) {
            blockedWebsiteDao.insertAll(
                listOf(
                    com.offlinequest.app.core.database.BlockedWebsiteEntity(domain = "youtube.com", isEnabled = false, alwaysBlock = false),
                    com.offlinequest.app.core.database.BlockedWebsiteEntity(domain = "instagram.com", isEnabled = false, alwaysBlock = true),
                    com.offlinequest.app.core.database.BlockedWebsiteEntity(domain = "reddit.com", isEnabled = false, alwaysBlock = false),
                    com.offlinequest.app.core.database.BlockedWebsiteEntity(domain = "x.com", isEnabled = false, alwaysBlock = false),
                    com.offlinequest.app.core.database.BlockedWebsiteEntity(domain = "facebook.com", isEnabled = false, alwaysBlock = false)
                )
            )
        }
    }

    fun refreshPermissionsAndUsage(days: Int = 7) {
        _permissions.value = PermissionHelper.getStatus(context)
        viewModelScope.launch {
            _analytics.value = usageStatsRepository.getAnalyticsSummary(days)
        }
    }

    fun completeOnboarding(
        userName: String,
        userAge: String,
        goals: Set<String>,
        feelings: Set<String>,
        preferredTime: String,
        dailyGoalHours: Int,
        companion: String
    ) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(
                userName = userName,
                userAge = userAge,
                goals = goals,
                feelings = feelings,
                preferredTime = preferredTime,
                dailyGoalHours = dailyGoalHours,
                companion = companion
            )
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefsRepo.setUserName(name) }
    }

    fun startFocusSession(
        activity: String,
        durationMinutes: Int,
        profile: RestrictionProfile,
        restrictedPackages: Set<String>
    ) {
        viewModelScope.launch {
            val sessionId = focusSessionDao.insert(
                FocusSessionEntity(
                    activity = activity,
                    durationMinutes = durationMinutes,
                    restrictionProfile = profile,
                    restrictedPackagesCsv = restrictedPackages.joinToString(","),
                    startedAtMillis = System.currentTimeMillis()
                )
            )
            focusStateHolder.startSession(
                sessionId = sessionId,
                activityName = activity,
                durationMinutes = durationMinutes,
                profile = profile,
                restrictedPackages = restrictedPackages
            )
            val intent = Intent(context, FocusTimerService::class.java).apply {
                action = FocusTimerService.ACTION_START
            }
            context.startForegroundService(intent)
        }
    }

    fun toggleFocusPause() {
        focusStateHolder.togglePause()
    }

    fun endFocusEarly() {
        ambientSoundPlayer.stop()
        _currentSoundscape.value = AmbientSoundscape.NONE
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun acknowledgeFocusCompletion(moodTag: String? = null) {
        val sessionId = focusStateHolder.state.value.sessionId
        focusStateHolder.acknowledgeCompletion()
        if (moodTag != null && sessionId > 0) {
            viewModelScope.launch {
                focusSessionDao.getAllOnce().firstOrNull { it.id == sessionId }?.let {
                    focusSessionDao.update(it.copy(moodTag = moodTag))
                }
            }
        }
    }

    fun selectSoundscape(soundscape: AmbientSoundscape) {
        _currentSoundscape.value = soundscape
        ambientSoundPlayer.play(soundscape)
    }

    fun incrementOrCompleteQuest(quest: QuestEntity) {
        if (quest.isCompleted) return
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val nextProgress = (quest.currentProgress + 1).coerceAtMost(quest.targetValue)
            val done = nextProgress >= quest.targetValue
            questDao.update(
                quest.copy(
                    currentProgress = nextProgress,
                    isCompleted = done,
                    lastCompletedEpochDay = if (done) today else quest.lastCompletedEpochDay
                )
            )
            if (done) {
                prefsRepo.addRewards(quest.xpReward, quest.coinReward)
                _statusBanner.value = "Quest Complete! +${quest.xpReward} XP & +${quest.coinReward} Coins"
            }
        }
    }

    fun completeQuestWithPhoto(quest: QuestEntity, filePath: String, caption: String) {
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            photoProofDao.insert(
                PhotoProofEntity(
                    questId = quest.id,
                    questTitle = quest.title,
                    filePath = filePath,
                    caption = caption,
                    capturedAtMillis = System.currentTimeMillis()
                )
            )
            if (!quest.isCompleted) {
                questDao.update(
                    quest.copy(
                        currentProgress = quest.targetValue,
                        isCompleted = true,
                        lastCompletedEpochDay = today
                    )
                )
                prefsRepo.addRewards(quest.xpReward, quest.coinReward)
                _statusBanner.value = "Photo Proof Saved! +${quest.xpReward} XP & +${quest.coinReward} Coins"
            }
        }
    }

    fun completeStepQuestIfReached(quest: QuestEntity, steps: Int) {
        if (quest.isCompleted || steps < quest.targetValue) return
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            questDao.update(
                quest.copy(
                    currentProgress = steps,
                    isCompleted = true,
                    lastCompletedEpochDay = today
                )
            )
            prefsRepo.addRewards(quest.xpReward, quest.coinReward)
            _statusBanner.value = "Park Walk Complete! +${quest.xpReward} XP"
        }
    }

    fun createCustomQuest(
        title: String,
        subtitle: String,
        category: QuestCategory,
        verificationType: QuestVerificationType,
        targetValue: Int,
        frequency: QuestFrequency
    ) {
        viewModelScope.launch {
            questDao.insert(
                QuestEntity(
                    title = title.trim(),
                    subtitle = subtitle.trim().ifEmpty { "Custom offline quest" },
                    category = category,
                    frequency = frequency,
                    verificationType = verificationType,
                    targetValue = targetValue.coerceAtLeast(1),
                    xpReward = 75,
                    coinReward = 25,
                    isCustom = true,
                    iconKey = "star"
                )
            )
            _statusBanner.value = "Custom quest added!"
        }
    }

    fun buyOrToggleHabitatItem(item: HabitatItemEntity) {
        viewModelScope.launch {
            if (item.isOwned) {
                if (item.category == "COMPANION") {
                    prefsRepo.setSelectedCompanion("Sunny")
                    _statusBanner.value = "Sunny is now your active companion!"
                } else {
                    habitatDao.update(item.copy(isPlaced = !item.isPlaced))
                }
            } else {
                val paid = prefsRepo.spendCoins(item.priceCoins)
                if (paid) {
                    habitatDao.update(item.copy(isOwned = true, isPlaced = true))
                    if (item.category == "COMPANION") {
                        prefsRepo.setSelectedCompanion("Sunny")
                    }
                    _statusBanner.value = "Unlocked ${item.name}!"
                } else {
                    _statusBanner.value = "Need ${item.priceCoins} Leaf Coins to unlock ${item.name}"
                }
            }
        }
    }

    fun toggleSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch {
            scheduleDao.update(schedule.copy(isEnabled = !schedule.isEnabled))
        }
    }

    fun addSchedule(
        name: String,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        daysMask: Int,
        profile: RestrictionProfile,
        restrictedPackages: Set<String>
    ) {
        viewModelScope.launch {
            scheduleDao.insert(
                ScheduleEntity(
                    name = name.ifBlank { "Focus Window" },
                    iconKey = if (startHour >= 19 || startHour < 5) "moon" else "sun",
                    startHour = startHour,
                    startMinute = startMinute,
                    endHour = endHour,
                    endMinute = endMinute,
                    daysOfWeekMask = daysMask,
                    restrictionProfile = profile,
                    restrictedPackagesCsv = restrictedPackages.joinToString(","),
                    isEnabled = true
                )
            )
        }
    }

    fun deleteSchedule(schedule: ScheduleEntity) {
        viewModelScope.launch { scheduleDao.delete(schedule) }
    }

    fun setAppDailyBudget(packageName: String, appName: String, limitMinutes: Int) {
        viewModelScope.launch {
            appBudgetDao.upsert(AppBudgetEntity(packageName, appName, limitMinutes, isEnabled = true))
            _statusBanner.value = "$appName daily limit set to ${limitMinutes}m"
        }
    }

    fun setDailyGoalHours(hours: Int) {
        viewModelScope.launch { prefsRepo.setDailyGoalHours(hours) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) }
    }

    fun setSelectedCompanion(name: String) {
        viewModelScope.launch { prefsRepo.setSelectedCompanion(name) }
    }

    fun setProUnlocked(unlocked: Boolean) {
        viewModelScope.launch { prefsRepo.setProUnlocked(unlocked) }
    }

    fun addSimulatedSteps(delta: Int = 500) {
        viewModelScope.launch {
            prefsRepo.addSimulatedSteps(delta)
            _statusBanner.value = "Simulated +$delta steps for PC testing"
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val file = localDataManager.exportJsonBackup()
            localDataManager.shareBackupFile(file)
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            localDataManager.deleteAllData()
            seedIfEmpty()
            _statusBanner.value = "All local data cleared & reset"
        }
    }

    fun saveNote(id: Long = 0L, title: String, content: String, colorTag: String, isPinned: Boolean = false) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            noteDao.upsert(
                com.offlinequest.app.core.database.NoteEntity(
                    id = id,
                    title = title.trim().ifEmpty { "Untitled Note" },
                    content = content.trim(),
                    colorTag = colorTag,
                    isPinned = isPinned,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            _statusBanner.value = "Note saved"
        }
    }

    fun togglePinNote(note: com.offlinequest.app.core.database.NoteEntity) {
        viewModelScope.launch {
            noteDao.upsert(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: com.offlinequest.app.core.database.NoteEntity) {
        viewModelScope.launch { noteDao.delete(note) }
    }

    fun saveRoutine(
        title: String,
        note: String,
        hour: Int,
        minute: Int,
        daysMask: Int,
        notifyWithBot: Boolean
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val id = routineTaskDao.upsert(
                com.offlinequest.app.core.database.RoutineTaskEntity(
                    title = title.trim(),
                    note = note.trim(),
                    hour = hour,
                    minute = minute,
                    daysOfWeekMask = daysMask,
                    notifyWithBot = notifyWithBot,
                    isEnabled = true
                )
            )
            routineTaskDao.getById(id)?.let { routineReminderScheduler.scheduleRoutine(it) }
            _statusBanner.value = if (notifyWithBot) {
                "Routine saved! Leafy will notify you at ${com.offlinequest.app.system.scheduler.ScheduleEvaluator.formatTime(hour, minute)}"
            } else {
                "Routine saved!"
            }
        }
    }

    fun toggleRoutineCompleted(task: com.offlinequest.app.core.database.RoutineTaskEntity) {
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val nowDone = !task.isCompletedToday
            routineTaskDao.upsert(
                task.copy(
                    isCompletedToday = nowDone,
                    lastCompletedEpochDay = if (nowDone) today else task.lastCompletedEpochDay
                )
            )
            if (nowDone) {
                prefsRepo.addRewards(baseXp = 30, baseCoins = 10)
                _statusBanner.value = "Routine done! +30 XP & +10 Coins"
            }
        }
    }

    fun toggleRoutineBotNotify(task: com.offlinequest.app.core.database.RoutineTaskEntity) {
        viewModelScope.launch {
            val updated = task.copy(notifyWithBot = !task.notifyWithBot)
            routineTaskDao.upsert(updated)
            if (updated.notifyWithBot) {
                routineReminderScheduler.scheduleRoutine(updated)
                _statusBanner.value = "Leafy reminder enabled"
            } else {
                routineReminderScheduler.cancelRoutine(updated.id)
                _statusBanner.value = "Leafy reminder muted"
            }
        }
    }

    fun deleteRoutine(task: com.offlinequest.app.core.database.RoutineTaskEntity) {
        viewModelScope.launch {
            routineReminderScheduler.cancelRoutine(task.id)
            routineTaskDao.delete(task)
        }
    }

    fun setAiEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAiEnabled(enabled) }
    }

    fun setAiProvider(provider: com.offlinequest.app.core.datastore.AiProvider) {
        viewModelScope.launch { prefsRepo.setAiProvider(provider) }
    }

    fun setGeminiApiKey(key: String) {
        viewModelScope.launch {
            prefsRepo.setGeminiApiKey(key)
            _statusBanner.value = "Gemini API key saved locally"
        }
    }

    fun setOpenAiApiKey(key: String) {
        viewModelScope.launch {
            prefsRepo.setOpenAiApiKey(key)
            _statusBanner.value = "OpenAI API key saved locally"
        }
    }

    fun testAiConnection() {
        val prefs = userPrefs.value
        val key = when (prefs.aiProvider) {
            com.offlinequest.app.core.datastore.AiProvider.GEMINI -> prefs.geminiApiKey
            com.offlinequest.app.core.datastore.AiProvider.OPENAI -> prefs.openAiApiKey
            com.offlinequest.app.core.datastore.AiProvider.AUTO_DEFAULT -> ""
        }
        viewModelScope.launch {
            _isAiLoading.value = true
            val res = leafyAiClient.sendMessage(
                provider = prefs.aiProvider,
                customApiKey = key,
                userMessage = "Say a cute 1-sentence hello as Leafy the Capybara!",
                userContextSummary = "Testing connection for ${prefs.userName}"
            )
            _isAiLoading.value = false
            _statusBanner.value = if (res.success) "Connected! ${res.reply}" else res.reply
        }
    }

    fun sendAiChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _isAiLoading.value) return
        val prefs = userPrefs.value
        if (!prefs.aiEnabled) {
            _statusBanner.value = "Enable AI Mode in Settings first"
            return
        }
        val key = when (prefs.aiProvider) {
            com.offlinequest.app.core.datastore.AiProvider.GEMINI -> prefs.geminiApiKey
            com.offlinequest.app.core.datastore.AiProvider.OPENAI -> prefs.openAiApiKey
            com.offlinequest.app.core.datastore.AiProvider.AUTO_DEFAULT -> ""
        }

        viewModelScope.launch {
            chatMessageDao.insert(com.offlinequest.app.core.database.ChatMessageEntity(isUser = true, text = trimmed))
            _isAiLoading.value = true

            val minsToday = (analytics.value.todayTotalMillis / 60_000L).toInt()
            val pendingQuests = quests.value.filter { !it.isCompleted }.take(3).joinToString { it.title }
            val contextSummary = "Name: ${prefs.userName}, Age: ${prefs.userAge.ifBlank { "N/A" }}, " +
                "Preferred Language: ${prefs.appLanguage}, " +
                "Goals: ${prefs.userGoalsCsv.ifBlank { "Reduce screen time & build healthy habits" }}, " +
                "Desired feelings: ${prefs.userFeelingsCsv.ifBlank { "Healthy, calm, achieved" }}, " +
                "Preferred quest/workout time: ${prefs.preferredQuestTime}, " +
                "Level: ${prefs.level}, Streak: ${prefs.currentStreak}d, " +
                "Screen time today: ${minsToday}m / ${prefs.dailyGoalHours * 60}m goal, " +
                "Steps today: ${todaySteps.value}, Pending quests: $pendingQuests"

            val res = leafyAiClient.sendMessage(
                provider = prefs.aiProvider,
                customApiKey = key,
                userMessage = trimmed,
                userContextSummary = contextSummary
            )
            chatMessageDao.insert(com.offlinequest.app.core.database.ChatMessageEntity(isUser = false, text = res.reply))
            _isAiLoading.value = false
        }
    }

    fun clearAiChat() {
        viewModelScope.launch { chatMessageDao.deleteAll() }
    }

    fun toggleShortsReels(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBlockShortsReels(enabled) }
    }

    fun toggleWebsite(site: com.offlinequest.app.core.database.BlockedWebsiteEntity) {
        viewModelScope.launch { blockedWebsiteDao.upsert(site.copy(isEnabled = !site.isEnabled)) }
    }

    fun toggleWebsiteMode(site: com.offlinequest.app.core.database.BlockedWebsiteEntity) {
        viewModelScope.launch { blockedWebsiteDao.upsert(site.copy(alwaysBlock = !site.alwaysBlock)) }
    }

    fun addWebsite(domain: String, alwaysBlock: Boolean) {
        val clean = domain.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .trimEnd('/')
        if (clean.isEmpty()) return
        viewModelScope.launch {
            blockedWebsiteDao.upsert(
                com.offlinequest.app.core.database.BlockedWebsiteEntity(
                    domain = clean,
                    isEnabled = true,
                    alwaysBlock = alwaysBlock
                )
            )
            _statusBanner.value = "Added $clean to Website Blocker"
        }
    }

    fun deleteWebsite(site: com.offlinequest.app.core.database.BlockedWebsiteEntity) {
        viewModelScope.launch { blockedWebsiteDao.delete(site) }
    }

    fun deleteAppBudget(budget: AppBudgetEntity) {
        viewModelScope.launch { appBudgetDao.delete(budget) }
    }

    fun setAppLanguage(language: String) {
        viewModelScope.launch {
            prefsRepo.setAppLanguage(language)
            _statusBanner.value = "Language set to $language"
        }
    }

    fun shareApk() {
        viewModelScope.launch { localDataManager.shareApk() }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }
}
