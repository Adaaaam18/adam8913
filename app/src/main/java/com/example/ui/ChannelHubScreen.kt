package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.HubTab
import com.example.ui.components.ChannelsSection
import com.example.ui.components.EditProfileBottomSheet
import com.example.ui.components.HeroSection
import com.example.ui.components.SupportSection
import com.example.ui.components.VideoPreviewBottomSheet
import com.example.ui.components.VideosSection
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutlineSubtle
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ChannelHubScreen(
    viewModel: ChannelHubViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val hubListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.savePickedAvatar(uri)
    }

    val launchAvatarPicker: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    // Return to main Hub tab on system back when viewing a focused secondary tab
    BackHandler(enabled = state.activeTab != HubTab.HUB) {
        viewModel.selectTab(HubTab.HUB)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSurfaceHigh,
                        contentColor = TextPrimary,
                        actionColor = ElectricCyan,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    HubBottomNavigationBar(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    HubNavigationRail(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentWidthModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 880.dp)

                    when (state.activeTab) {
                        HubTab.HUB -> {
                            LazyColumn(
                                state = hubListState,
                                modifier = contentWidthModifier,
                                contentPadding = PaddingValues(bottom = 32.dp),
                                verticalArrangement = Arrangement.spacedBy(28.dp),
                            ) {
                                item(key = "hero") {
                                    HeroSection(
                                        profile = state.profile,
                                        socialChannels = state.socialChannels,
                                        onPickAvatarClick = launchAvatarPicker,
                                        onEditProfileClick = viewModel::openEditProfileSheet,
                                        onJumpToAllSocials = {
                                            coroutineScope.launch {
                                                hubListState.animateScrollToItem(2)
                                            }
                                        },
                                        onFeedbackMessage = viewModel::notifyMessage,
                                    )
                                }

                                item(key = "support") {
                                    Column {
                                        HorizontalDivider(
                                            color = ObsidianOutlineSubtle,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        SupportSection(
                                            tiers = state.supportTiers,
                                            selectedTierAmount = state.selectedTierAmount,
                                            isCustomAmountSelected = state.isCustomAmountSelected,
                                            customAmountInput = state.customAmountInput,
                                            activeSupportAmountEgp = state.activeSupportAmountEgp,
                                            isQrZoomed = state.isQrZoomed,
                                            supporterNameInput = state.supporterNameInput,
                                            supporterMessageInput = state.supporterMessageInput,
                                            supporterFormError = state.supporterFormError,
                                            supporterMessages = state.supporterMessages,
                                            onSelectTier = viewModel::selectSupportTier,
                                            onSelectCustomMode = viewModel::selectCustomAmountMode,
                                            onCustomAmountChange = viewModel::onCustomAmountChanged,
                                            onSetQrZoomed = viewModel::setQrZoomed,
                                            onSupporterNameChange = viewModel::onSupporterNameChanged,
                                            onSupporterMessageChange = viewModel::onSupporterMessageChanged,
                                            onSubmitSupporterMessage = viewModel::submitSupporterMessage,
                                            onDeleteSupporterMessage = viewModel::deleteSupporterMessage,
                                        )
                                    }
                                }

                                item(key = "channels") {
                                    Column {
                                        HorizontalDivider(
                                            color = ObsidianOutlineSubtle,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        ChannelsSection(
                                            channels = state.socialChannels,
                                            onFeedbackMessage = viewModel::notifyMessage,
                                        )
                                    }
                                }

                                item(key = "videos") {
                                    Column {
                                        HorizontalDivider(
                                            color = ObsidianOutlineSubtle,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        VideosSection(
                                            videos = state.filteredVideos,
                                            selectedFilter = state.selectedVideoFilter,
                                            onSelectFilter = viewModel::selectVideoFilter,
                                            onVideoClick = viewModel::openVideoPreview,
                                        )
                                    }
                                }

                                item(key = "footer") {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        HorizontalDivider(color = ObsidianOutlineSubtle)
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "${state.profile.channelName} • Gaming & Tech Channel Hub",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted,
                                        )
                                    }
                                }
                            }
                        }

                        HubTab.SUPPORT -> {
                            Column(
                                modifier = contentWidthModifier
                                    .verticalScroll(rememberScrollState())
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(top = 16.dp, bottom = 32.dp),
                            ) {
                                SupportSection(
                                    tiers = state.supportTiers,
                                    selectedTierAmount = state.selectedTierAmount,
                                    isCustomAmountSelected = state.isCustomAmountSelected,
                                    customAmountInput = state.customAmountInput,
                                    activeSupportAmountEgp = state.activeSupportAmountEgp,
                                    isQrZoomed = state.isQrZoomed,
                                    supporterNameInput = state.supporterNameInput,
                                    supporterMessageInput = state.supporterMessageInput,
                                    supporterFormError = state.supporterFormError,
                                    supporterMessages = state.supporterMessages,
                                    onSelectTier = viewModel::selectSupportTier,
                                    onSelectCustomMode = viewModel::selectCustomAmountMode,
                                    onCustomAmountChange = viewModel::onCustomAmountChanged,
                                    onSetQrZoomed = viewModel::setQrZoomed,
                                    onSupporterNameChange = viewModel::onSupporterNameChanged,
                                    onSupporterMessageChange = viewModel::onSupporterMessageChanged,
                                    onSubmitSupporterMessage = viewModel::submitSupporterMessage,
                                    onDeleteSupporterMessage = viewModel::deleteSupporterMessage,
                                )
                            }
                        }

                        HubTab.CHANNELS -> {
                            Column(
                                modifier = contentWidthModifier
                                    .verticalScroll(rememberScrollState())
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(top = 16.dp, bottom = 32.dp),
                            ) {
                                ChannelsSection(
                                    channels = state.socialChannels,
                                    onFeedbackMessage = viewModel::notifyMessage,
                                )
                            }
                        }

                        HubTab.VIDEOS -> {
                            Column(
                                modifier = contentWidthModifier
                                    .verticalScroll(rememberScrollState())
                                    .windowInsetsPadding(WindowInsets.statusBars)
                                    .padding(top = 16.dp, bottom = 32.dp),
                            ) {
                                VideosSection(
                                    videos = state.filteredVideos,
                                    selectedFilter = state.selectedVideoFilter,
                                    onSelectFilter = viewModel::selectVideoFilter,
                                    onVideoClick = viewModel::openVideoPreview,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isEditProfileSheetOpen) {
        EditProfileBottomSheet(
            profile = state.profile,
            onPickAvatarClick = launchAvatarPicker,
            onResetAvatarClick = viewModel::resetAvatarToDefault,
            onSaveProfile = viewModel::updateChannelProfile,
            onDismiss = viewModel::dismissEditProfileSheet,
        )
    }

    state.selectedVideoForPreview?.let { video ->
        VideoPreviewBottomSheet(
            video = video,
            onDismiss = viewModel::dismissVideoPreview,
            onFeedbackMessage = viewModel::notifyMessage,
        )
    }
}

@Composable
private fun HubBottomNavigationBar(
    activeTab: HubTab,
    onSelectTab: (HubTab) -> Unit,
) {
    NavigationBar(
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars,
    ) {
        HubTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    indicatorColor = ElectricCyanContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun HubNavigationRail(
    activeTab: HubTab,
    onSelectTab: (HubTab) -> Unit,
) {
    NavigationRail(
        containerColor = ObsidianSurface,
        contentColor = TextPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        HubTab.entries.forEach { tab ->
            val selected = tab == activeTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ElectricCyan,
                    selectedTextColor = ElectricCyan,
                    indicatorColor = ElectricCyanContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

private fun tabIcon(tab: HubTab, selected: Boolean): ImageVector = when (tab) {
    HubTab.HUB -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    HubTab.SUPPORT -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    HubTab.CHANNELS -> if (selected) Icons.Filled.Share else Icons.Outlined.Share
    HubTab.VIDEOS -> if (selected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
}
