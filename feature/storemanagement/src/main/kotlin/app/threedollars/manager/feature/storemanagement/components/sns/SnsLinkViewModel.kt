package app.threedollars.manager.feature.storemanagement.components.sns

import androidx.lifecycle.viewModelScope
import app.threedollars.common.BaseViewModel
import app.threedollars.common.Resource
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.sns.SnsLinkCallback
import app.threedollars.domain.sns.SnsLinkCallbackChannel
import app.threedollars.domain.sns.SnsLinkFailure
import app.threedollars.domain.sns.SnsLinkReturnUrl
import app.threedollars.domain.usecase.ConnectSnsLinkUseCase
import app.threedollars.domain.usecase.DisconnectSnsLinkUseCase
import app.threedollars.domain.usecase.GetSnsLinksUseCase
import app.threedollars.domain.usecase.InstagramPrecheckUseCase
import app.threedollars.domain.usecase.StartSnsLinkUseCase
import app.threedollars.manager.feature.storemanagement.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class SnsLinkViewModel @Inject constructor(
    private val getSnsLinksUseCase: GetSnsLinksUseCase,
    private val startSnsLinkUseCase: StartSnsLinkUseCase,
    private val connectSnsLinkUseCase: ConnectSnsLinkUseCase,
    private val disconnectSnsLinkUseCase: DisconnectSnsLinkUseCase,
    private val instagramPrecheckUseCase: InstagramPrecheckUseCase,
    private val callbackChannel: SnsLinkCallbackChannel,
) : BaseViewModel() {

    private val _stateFlow = MutableStateFlow(SnsLinkState())
    val stateFlow: StateFlow<SnsLinkState> = _stateFlow.asStateFlow()

    private val _effectFlow = MutableSharedFlow<SnsLinkEffect>()
    val effectFlow: SharedFlow<SnsLinkEffect> = _effectFlow.asSharedFlow()

    private val returnUrl = SnsLinkReturnUrl.of(isDevBuild = BuildConfig.DEBUG)
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            callbackChannel.pending.filterNotNull().collect { consumePendingCallback() }
        }
        viewModelScope.launch {
            instagramPrecheckUseCase.isSkippedOnDevice().collect { skipped ->
                _stateFlow.update { it.copy(isInstagramPrecheckSkippedOnDevice = skipped) }
            }
        }
    }

    fun onEntered(storeId: String) {
        if (storeId.isBlank()) return
        _stateFlow.update { it.copy(storeId = storeId) }
        refresh()
        consumePendingCallback()
    }

    fun onScreenAttached() {
        callbackChannel.attachScreen()
    }

    fun onScreenDetached() {
        callbackChannel.detachScreen()
    }

    fun onScreenResumed() {
        val state = _stateFlow.value
        if (!state.isLoaded) {
            refresh()
            return
        }
        if (!state.isAwaitingAuthorization || callbackChannel.pending.value != null) return
        _stateFlow.update { it.copy(isAwaitingAuthorization = false) }
        refresh()
    }

    fun startLink(platform: SnsPlatform) {
        val state = _stateFlow.value
        if (state.storeId.isBlank() || state.isProcessing) return
        _stateFlow.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val result = startSnsLinkUseCase(storeId = state.storeId, platform = platform, returnUrl = returnUrl)
            val authorizeUrl = (result as? Resource.Success)?.data
            if (authorizeUrl != null) {
                _stateFlow.update { it.copy(isProcessing = false, isAwaitingAuthorization = true) }
                _effectFlow.emit(SnsLinkEffect.OpenAuthorization(authorizeUrl))
            } else {
                _stateFlow.update { it.copy(isProcessing = false) }
                _effectFlow.emit(SnsLinkEffect.ShowServerMessage(result.errorMessage))
                refresh()
            }
        }
    }

    fun requestConnect(platform: SnsPlatform) {
        val state = _stateFlow.value
        if (state.isProcessing) return
        if (state.needsInstagramPrecheck(platform)) {
            _stateFlow.update { it.withProGuide(SnsProGuideStep.PRECHECK) }
        } else {
            startLink(platform)
        }
    }

    fun showProfessionalSwitchGuide() {
        moveProGuide(SnsProGuideStep.GUIDE)
    }

    fun setPrecheckDontShowAgain(checked: Boolean) {
        _stateFlow.update { it.copy(isPrecheckDontShowAgainChecked = checked) }
    }

    fun confirmProfessionalAccount() {
        moveProGuide(null)
        startLink(SnsPlatform.INSTAGRAM)
    }

    fun dismissProfessionalAccountGuide() {
        moveProGuide(null)
    }

    fun retryAfterProfessionalSwitch() {
        moveProGuide(null)
        startLink(SnsPlatform.INSTAGRAM)
    }

    private fun moveProGuide(step: SnsProGuideStep?) {
        val shouldRemember = _stateFlow.value.shouldRememberPrecheckDismissal
        _stateFlow.update { it.withProGuide(step) }
        if (shouldRemember) {
            viewModelScope.launch { instagramPrecheckUseCase.markDontShowAgain() }
        }
    }

    fun onAuthorizationOpenFailed() {
        _stateFlow.update { it.copy(isAwaitingAuthorization = false) }
    }

    fun requestDisconnect(link: SnsLinkDto) {
        _stateFlow.update { it.copy(disconnectTarget = link) }
    }

    fun cancelDisconnect() {
        _stateFlow.update { it.copy(disconnectTarget = null) }
    }

    fun confirmDisconnect() {
        val state = _stateFlow.value
        val target = state.disconnectTarget ?: return
        _stateFlow.update { it.copy(disconnectTarget = null, isProcessing = true) }
        viewModelScope.launch {
            val result = disconnectSnsLinkUseCase(storeId = state.storeId, snsLinkId = target.snsLinkId)
            if (result is Resource.Success) {
                _stateFlow.update { it.withoutLink(target.snsLinkId).copy(isProcessing = false) }
                _effectFlow.emit(SnsLinkEffect.ShowNotice(SnsLinkNotice.DISCONNECTED, target.platform))
            } else {
                _stateFlow.update { it.copy(isProcessing = false) }
                _effectFlow.emit(SnsLinkEffect.ShowServerMessage(result.errorMessage))
            }
            refresh()
        }
    }

    private fun refresh() {
        val storeId = _stateFlow.value.storeId
        if (storeId.isBlank()) return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val result = getSnsLinksUseCase(storeId)
            val links = (result as? Resource.Success)?.data
            if (links != null) {
                _stateFlow.update { it.copy(links = links, isLoaded = true) }
            } else {
                _effectFlow.emit(SnsLinkEffect.ShowServerMessage(result.errorMessage))
            }
        }
    }

    private fun consumePendingCallback() {
        val storeId = _stateFlow.value.storeId
        if (storeId.isBlank()) return
        val callback = callbackChannel.take() ?: return
        _stateFlow.update { it.copy(isAwaitingAuthorization = false) }
        when (callback) {
            is SnsLinkCallback.Authorized -> connect(storeId = storeId, callback = callback)
            is SnsLinkCallback.Failed -> handleFailure(callback)
        }
    }

    private fun handleFailure(callback: SnsLinkCallback.Failed) {
        if (callback.needsProfessionalAccountGuide) {
            _stateFlow.update { it.withProGuide(SnsProGuideStep.FAILED) }
        } else {
            viewModelScope.launch {
                _effectFlow.emit(SnsLinkEffect.ShowNotice(callback.failure.toNotice(), callback.platform))
            }
        }
        refresh()
    }

    private fun connect(storeId: String, callback: SnsLinkCallback.Authorized) {
        _stateFlow.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val result = connectSnsLinkUseCase(
                storeId = storeId,
                platform = callback.platform,
                state = callback.state,
                handoff = callback.handoff,
            )
            if (result is Resource.Success) {
                val link = result.data
                _stateFlow.update { state -> (if (link != null) state.withLink(link) else state).copy(isProcessing = false) }
                if (callback.platform == SnsPlatform.INSTAGRAM) instagramPrecheckUseCase.markInstagramConnected()
                _effectFlow.emit(SnsLinkEffect.ShowNotice(SnsLinkNotice.CONNECTED, callback.platform))
            } else {
                _stateFlow.update { it.copy(isProcessing = false) }
                _effectFlow.emit(SnsLinkEffect.ShowServerMessage(result.errorMessage))
            }
            refresh()
        }
    }

    private fun SnsLinkFailure.toNotice(): SnsLinkNotice = when (this) {
        SnsLinkFailure.DENIED -> SnsLinkNotice.CANCELED
        SnsLinkFailure.EXPIRED_REQUEST -> SnsLinkNotice.EXPIRED_REQUEST
        SnsLinkFailure.FAILED -> SnsLinkNotice.FAILED
    }
}
