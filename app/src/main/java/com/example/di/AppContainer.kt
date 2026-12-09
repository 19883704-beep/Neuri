package com.example.di

import android.content.Context
import android.provider.Settings
import com.example.core.model.DeviceLiveTelemetry
import com.example.core.sandbox.SandboxSupervisor
import com.example.core.util.DeviceTelemetrySampler
import com.example.data.local.LumaCineDatabase
import com.example.data.local.PreferencesDataStore
import com.example.data.repository.MediaLibraryRepository
import com.example.sandbox.metadata.GeminiRestClient
import com.example.sandbox.metadata.MetadataAgentOrchestrator
import com.example.sandbox.metadata.OpenCatalogClient
import com.example.sandbox.player.PlayerSandbox
import com.example.sandbox.storage.FolderScannerSandbox
import com.example.sandbox.storage.SafFileManagerSandbox
import com.example.sandbox.subtitles.OfflineLiveSubtitleSandbox
import com.example.sandbox.subtitles.SubtitleSandbox
import com.example.sandbox.thumbnail.ThumbnailSandbox
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val containerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val supervisor: SandboxSupervisor = SandboxSupervisor()
    val telemetrySampler: DeviceTelemetrySampler = DeviceTelemetrySampler(appContext)
    val database: LumaCineDatabase = LumaCineDatabase.getInstance(appContext)
    val preferences: PreferencesDataStore = PreferencesDataStore(appContext)

    val liveTelemetry: StateFlow<DeviceLiveTelemetry> = flow {
        while (currentCoroutineContext().isActive) {
            emit(telemetrySampler.sample())
            delay(2500L)
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = containerScope,
            started = SharingStarted.WhileSubscribed(3500L),
            initialValue = telemetrySampler.sample(),
        )

    fun isSystemReduceAnimationsEnabled(): Boolean {
        return runCatching {
            Settings.Global.getFloat(
                appContext.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f,
            ) == 0f
        }.getOrDefault(false)
    }

    val folderScanner: FolderScannerSandbox = FolderScannerSandbox(appContext, supervisor)
    val playerSandbox: PlayerSandbox = PlayerSandbox(appContext, supervisor)
    val thumbnailSandbox: ThumbnailSandbox = ThumbnailSandbox(
        context = appContext,
        supervisor = supervisor,
        isPlaybackActive = { playerSandbox.state.value.isPlaying },
    )
    val subtitleSandbox: SubtitleSandbox = SubtitleSandbox(appContext, supervisor)
    val offlineLiveSubtitleSandbox: OfflineLiveSubtitleSandbox = OfflineLiveSubtitleSandbox(
        context = appContext,
        supervisor = supervisor,
        pcmRingBuffer = playerSandbox.getAudioTapBuffer(),
    )
    val openCatalogClient: OpenCatalogClient = OpenCatalogClient()
    val geminiRestClient: GeminiRestClient = GeminiRestClient(supervisor)
    val safFileManager: SafFileManagerSandbox = SafFileManagerSandbox(appContext, supervisor)
    val metadataOrchestrator: MetadataAgentOrchestrator = MetadataAgentOrchestrator(
        context = appContext,
        openCatalog = openCatalogClient,
        geminiClient = geminiRestClient,
        supervisor = supervisor,
    )

    val libraryRepository: MediaLibraryRepository = MediaLibraryRepository(
        dao = database.lumaCineDao(),
        folderScanner = folderScanner,
        thumbnailSandbox = thumbnailSandbox,
        subtitleSandbox = subtitleSandbox,
        safFileManager = safFileManager,
        metadataOrchestrator = metadataOrchestrator,
        geminiClient = geminiRestClient,
        supervisor = supervisor,
    )
}
