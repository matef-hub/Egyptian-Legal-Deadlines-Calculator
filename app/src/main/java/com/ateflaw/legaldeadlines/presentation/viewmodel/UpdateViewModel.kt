package com.ateflaw.legaldeadlines.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ateflaw.legaldeadlines.BuildConfig
import com.ateflaw.legaldeadlines.data.preferences.UpdatePromptStore
import com.ateflaw.legaldeadlines.data.service.ReleaseUpdateService
import com.ateflaw.legaldeadlines.domain.model.AppRelease
import com.ateflaw.legaldeadlines.utils.AppVersion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What a manual «تحقق من التحديث» attempt ended with. */
enum class ManualUpdateResult { NONE, UP_TO_DATE, NEWER, FAILED }

data class UpdateUiState(
    val available: AppRelease? = null,
    val isChecking: Boolean = false,
    val manualResult: ManualUpdateResult = ManualUpdateResult.NONE
)

/**
 * Checks GitHub Releases for a newer version. The launch check is silent: it
 * never shows an error, never blocks the UI, and never repeats a version the
 * user already dismissed.
 */
class UpdateViewModel(
    private val releaseUpdateService: ReleaseUpdateService,
    private val promptStore: UpdatePromptStore,
    private val currentVersionName: String = BuildConfig.VERSION_NAME
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateUiState())
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    private var launchCheckStarted = false

    fun checkOnLaunch() {
        if (launchCheckStarted) return
        launchCheckStarted = true
        viewModelScope.launch {
            val release = releaseUpdateService.latestRelease() ?: return@launch
            if (!AppVersion.isNewer(release.versionName, currentVersionName)) return@launch
            if (promptStore.dismissedVersion() == release.versionName) return@launch
            _state.update { it.copy(available = release) }
        }
    }

    fun checkManually() {
        if (_state.value.isChecking) return
        _state.update { it.copy(isChecking = true, manualResult = ManualUpdateResult.NONE) }
        viewModelScope.launch {
            val release = releaseUpdateService.latestRelease()
            _state.update { current ->
                when {
                    release == null ->
                        current.copy(isChecking = false, manualResult = ManualUpdateResult.FAILED)
                    AppVersion.isNewer(release.versionName, currentVersionName) ->
                        current.copy(
                            isChecking = false,
                            manualResult = ManualUpdateResult.NEWER,
                            available = release
                        )
                    else ->
                        current.copy(isChecking = false, manualResult = ManualUpdateResult.UP_TO_DATE)
                }
            }
        }
    }

    /** The user closed the prompt: do not show this version again. */
    fun dismissPrompt() {
        val version = _state.value.available?.versionName ?: return
        promptStore.setDismissedVersion(version)
        _state.update { it.copy(available = null) }
    }

    /** The release page was opened in the browser; close the prompt only. */
    fun onReleaseOpened() {
        _state.update { it.copy(available = null) }
    }

    companion object {
        fun provideFactory(
            releaseUpdateService: ReleaseUpdateService,
            promptStore: UpdatePromptStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UpdateViewModel(releaseUpdateService, promptStore) as T
            }
        }
    }
}
