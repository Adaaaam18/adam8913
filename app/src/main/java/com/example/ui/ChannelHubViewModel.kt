package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NexusDatabase
import com.example.data.local.SupporterMessageEntity
import com.example.data.preferences.ChannelPreferencesRepository
import com.example.data.repository.ChannelHubRepository
import com.example.model.ChannelProfile
import com.example.model.HubTab
import com.example.model.PaymentMethod
import com.example.model.SocialChannel
import com.example.model.SupportTier
import com.example.model.VideoItem
import com.example.model.VideoPlatform
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChannelHubUiState(
    val activeTab: HubTab = HubTab.HUB,
    val profile: ChannelProfile = ChannelProfile(),
    val supportTiers: List<SupportTier> = emptyList(),
    val selectedTierAmount: Int = 50,
    val isCustomAmountSelected: Boolean = false,
    val customAmountInput: String = "",
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.ORANGE_CASH,
    val isQrZoomed: Boolean = false,
    val supporterNameInput: String = "",
    val supporterMessageInput: String = "",
    val supporterFormError: String? = null,
    val supporterMessages: List<SupporterMessageEntity> = emptyList(),
    val socialChannels: List<SocialChannel> = emptyList(),
    val allVideos: List<VideoItem> = emptyList(),
    val selectedVideoFilter: VideoPlatform = VideoPlatform.ALL,
    val selectedVideoForPreview: VideoItem? = null,
    val isEditProfileSheetOpen: Boolean = false,
) {
    val activeSupportAmountEgp: Int
        get() = if (isCustomAmountSelected) {
            customAmountInput.toIntOrNull()?.coerceAtLeast(1) ?: 0
        } else {
            selectedTierAmount
        }

    val filteredVideos: List<VideoItem>
        get() = if (selectedVideoFilter == VideoPlatform.ALL) {
            allVideos
        } else {
            allVideos.filter { it.platform == selectedVideoFilter }
        }
}

private data class LocalHubDraftState(
    val activeTab: HubTab = HubTab.HUB,
    val selectedTierAmount: Int = 50,
    val isCustomAmountSelected: Boolean = false,
    val customAmountInput: String = "",
    val isQrZoomed: Boolean = false,
    val supporterNameInput: String = "",
    val supporterMessageInput: String = "",
    val supporterFormError: String? = null,
    val selectedVideoFilter: VideoPlatform = VideoPlatform.ALL,
    val selectedVideoForPreview: VideoItem? = null,
    val isEditProfileSheetOpen: Boolean = false,
)

class ChannelHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChannelHubRepository by lazy {
        val db = NexusDatabase.getInstance(application)
        val prefs = ChannelPreferencesRepository(application)
        ChannelHubRepository(db.supporterDao(), prefs)
    }

    private val draftState = MutableStateFlow(LocalHubDraftState())

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val supportTiers = repository.getSupportTiers()
    private val socialChannels = repository.getSocialChannels()
    private val featuredVideos = repository.getFeaturedVideos()

    val uiState: StateFlow<ChannelHubUiState> = combine(
        repository.channelProfile,
        repository.supporterMessages,
        draftState,
    ) { profile, messages, draft ->
        ChannelHubUiState(
            activeTab = draft.activeTab,
            profile = profile,
            supportTiers = supportTiers,
            selectedTierAmount = draft.selectedTierAmount,
            isCustomAmountSelected = draft.isCustomAmountSelected,
            customAmountInput = draft.customAmountInput,
            selectedPaymentMethod = PaymentMethod.ORANGE_CASH,
            isQrZoomed = draft.isQrZoomed,
            supporterNameInput = draft.supporterNameInput,
            supporterMessageInput = draft.supporterMessageInput,
            supporterFormError = draft.supporterFormError,
            supporterMessages = messages,
            socialChannels = socialChannels,
            allVideos = featuredVideos,
            selectedVideoFilter = draft.selectedVideoFilter,
            selectedVideoForPreview = draft.selectedVideoForPreview,
            isEditProfileSheetOpen = draft.isEditProfileSheetOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChannelHubUiState(
            supportTiers = supportTiers,
            socialChannels = socialChannels,
            allVideos = featuredVideos,
        ),
    )

    fun selectTab(tab: HubTab) {
        draftState.update { it.copy(activeTab = tab) }
    }

    fun selectSupportTier(amountEgp: Int) {
        draftState.update {
            it.copy(
                selectedTierAmount = amountEgp,
                isCustomAmountSelected = false,
                supporterFormError = null,
            )
        }
    }

    fun selectCustomAmountMode() {
        draftState.update {
            it.copy(
                isCustomAmountSelected = true,
                customAmountInput = it.customAmountInput.ifBlank { "25" },
                supporterFormError = null,
            )
        }
    }

    fun onCustomAmountChanged(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }.take(5)
        draftState.update {
            it.copy(
                isCustomAmountSelected = true,
                customAmountInput = digitsOnly,
                supporterFormError = null,
            )
        }
    }

    fun setQrZoomed(zoomed: Boolean) {
        draftState.update { it.copy(isQrZoomed = zoomed) }
    }

    fun onSupporterNameChanged(value: String) {
        draftState.update {
            it.copy(
                supporterNameInput = value.take(40),
                supporterFormError = null,
            )
        }
    }

    fun onSupporterMessageChanged(value: String) {
        draftState.update {
            it.copy(
                supporterMessageInput = value.take(220),
                supporterFormError = null,
            )
        }
    }

    fun submitSupporterMessage() {
        val current = uiState.value
        val name = current.supporterNameInput.trim()
        val message = current.supporterMessageInput.trim()
        val amount = current.activeSupportAmountEgp

        if (amount < 5) {
            draftState.update {
                it.copy(supporterFormError = "Minimum support amount is 5 EGP.")
            }
            return
        }
        if (name.isEmpty()) {
            draftState.update {
                it.copy(supporterFormError = "Please enter your name or gamer tag.")
            }
            return
        }
        if (message.isEmpty()) {
            draftState.update {
                it.copy(supporterFormError = "Add a short message for the shoutout wall.")
            }
            return
        }

        viewModelScope.launch {
            repository.addSupporterMessage(
                name = name,
                message = message,
                amountEgp = amount,
                paymentMethod = PaymentMethod.ORANGE_CASH.displayName,
            )
            draftState.update {
                it.copy(
                    supporterNameInput = "",
                    supporterMessageInput = "",
                    supporterFormError = null,
                )
            }
            _snackbarEvents.emit("GG $name! Your ${amount} EGP Orange Cash shoutout was posted.")
        }
    }

    fun deleteSupporterMessage(id: Int) {
        viewModelScope.launch {
            repository.deleteSupporterMessage(id)
            _snackbarEvents.emit("Shoutout removed.")
        }
    }

    fun selectVideoFilter(platform: VideoPlatform) {
        draftState.update { it.copy(selectedVideoFilter = platform) }
    }

    fun openVideoPreview(video: VideoItem) {
        draftState.update { it.copy(selectedVideoForPreview = video) }
    }

    fun dismissVideoPreview() {
        draftState.update { it.copy(selectedVideoForPreview = null) }
    }

    fun openEditProfileSheet() {
        draftState.update { it.copy(isEditProfileSheetOpen = true) }
    }

    fun dismissEditProfileSheet() {
        draftState.update { it.copy(isEditProfileSheetOpen = false) }
    }

    fun savePickedAvatar(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val ok = repository.saveCustomAvatar(uri)
            _snackbarEvents.emit(
                if (ok) "Channel avatar updated!" else "Could not load selected image."
            )
        }
    }

    fun resetAvatarToDefault() {
        viewModelScope.launch {
            repository.resetAvatar()
            _snackbarEvents.emit("Channel avatar reset to default emblem.")
        }
    }

    fun updateChannelProfile(
        channelName: String,
        tagline: String,
    ) {
        viewModelScope.launch {
            repository.updateChannelDetails(
                channelName = channelName,
                tagline = tagline,
            )
            draftState.update { it.copy(isEditProfileSheetOpen = false) }
            _snackbarEvents.emit("Channel hub details saved.")
        }
    }

    fun notifyMessage(msg: String) {
        viewModelScope.launch {
            _snackbarEvents.emit(msg)
        }
    }
}
