package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudinaryRepository
import com.example.data.PreferencesManager
import com.example.data.SolveReelsFirestoreRepository
import com.example.data.UserPrivateProfile
import com.example.model.ActionType
import com.example.model.AdminChatMessage
import com.example.model.AdminChatSenderRole
import com.example.model.AdminChatThread
import com.example.model.AffiliateBanner
import com.example.model.AppLanguage
import com.example.model.CommentValidationResult
import com.example.model.CreatorAccount
import com.example.model.CreatorNotification
import com.example.model.CreditPackage
import com.example.model.DEFAULT_RATE_PER_1000_VIEWS_USD
import com.example.model.DailyUploadQuota
import com.example.model.GuideArticle
import com.example.model.LegalSection
import com.example.model.MainFeedTab
import com.example.model.ManagedUserAccount
import com.example.model.ReelCategory
import com.example.model.ReelComment
import com.example.model.ReelVideo
import com.example.model.ReelsFeedTab
import com.example.model.ReportReason
import com.example.model.rankReelsForFeed
import com.example.model.ReportSubmissionResult
import com.example.model.RewardType
import com.example.model.SupportRequest
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.UserSession
import com.example.model.VerificationStatus
import com.example.model.VideoReport
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequest
import com.example.model.buildAdvertiserContactActionUrl
import com.example.model.calculateDailyUploadQuota
import com.example.model.inferCategoryFromTag
import com.example.model.isSuperAdminEmail
import com.example.model.isValidHttpsUrl
import com.example.model.normalizeTrustedDomainInput
import com.example.model.validateCommentText
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReelsUiState(
    val language: AppLanguage = AppLanguage.AR,
    val selectedCountry: TargetCountry = TargetCountry.ALL,
    val selectedCategory: ReelCategory = ReelCategory.ALL,
    val activeReelsFeedTab: ReelsFeedTab = ReelsFeedTab.FOR_YOU,
    val isLoadingFeed: Boolean = true,
    val feedErrorMessage: String? = null,
    val allVideos: List<ReelVideo> = emptyList(),
    val filteredVideos: List<ReelVideo> = emptyList(),
    val creatorAccounts: Map<String, CreatorAccount> = emptyMap(),
    val creatorAccountsByUid: Map<String, CreatorAccount> = emptyMap(),
    val likedVideoIds: Set<String> = emptySet(),
    val savedVideoIds: Set<String> = emptySet(),
    val clickedVideoIds: Set<String> = emptySet(),
    val reportedVideoIds: Set<String> = emptySet(),
    val followingUids: Set<String> = emptySet(),
    val uploadTimestampEntries: Set<String> = emptySet(),
    val userSession: UserSession = UserSession(),
    val isSuperAdminAccount: Boolean = false,
    val isAdminAccount: Boolean = false,
    val isAdminMode: Boolean = false,
    val managedUsers: List<ManagedUserAccount> = emptyList(),
    val activeProductSheetVideoId: String? = null,
    val activeCommentsVideoId: String? = null,
    val activeComments: List<ReelComment> = emptyList(),
    val activeBrowserVideoId: String? = null,
    val activeAdminVideoId: String? = null,
    val activeReportVideoId: String? = null,
    val showCreatePostModal: Boolean = false,
    val showProfileScreen: Boolean = false,
    val showEditProfileModal: Boolean = false,
    val viewedCreatorHandle: String? = null,
    val showSearchModal: Boolean = false,
    val showPackagesModal: Boolean = false,
    val showAdminPanelModal: Boolean = false,
    val showNotificationsModal: Boolean = false,
    val showTermsModal: Boolean = false,
    val showAuthModal: Boolean = false,
    val showWithdrawModal: Boolean = false,
    val notifications: List<CreatorNotification> = emptyList(),
    val reports: List<VideoReport> = emptyList(),
    val supportRequests: List<SupportRequest> = emptyList(),
    val withdrawalRequests: List<WithdrawalRequest> = emptyList(),
    val ratePer1000ViewsUsd: Double = DEFAULT_RATE_PER_1000_VIEWS_USD,
    val trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    val isMuted: Boolean = false,
    val scrollToTopTrigger: Int = 0,
    val targetScrollVideoId: String? = null,
    val activeMainTab: MainFeedTab = MainFeedTab.REELS,
    val allGuides: List<GuideArticle> = emptyList(),
    val filteredGuides: List<GuideArticle> = emptyList(),
    val activeGuideId: String? = null,
    val activeGuideBannerSheetId: String? = null,
    val activeGuideBrowserId: String? = null,
    val clickedGuideIds: Set<String> = emptySet(),
    val showPostTypeChooser: Boolean = false,
    val showCreateGuideModal: Boolean = false,
    val activeLegalSection: LegalSection = LegalSection.PRIVACY_POLICY,
    val myAdminChatThread: AdminChatThread? = null,
    val adminChatThreads: List<AdminChatThread> = emptyList(),
    val activeAdminChatUserId: String? = null,
    val activeAdminChatAsAdmin: Boolean = false,
    val activeAdminChatMessages: List<AdminChatMessage> = emptyList()
) {
    val unreadUserAdminChatCount: Int
        get() = myAdminChatThread?.unreadByUser ?: 0

    val unreadAdminChatsCount: Int
        get() = adminChatThreads.sumOf { it.unreadByAdmin }
    val publicGuides: List<GuideArticle>
        get() = allGuides.filterNot { it.isUnderReview }

    val activeGuide: GuideArticle?
        get() = allGuides.find { it.id == activeGuideId }

    val activeGuideBannerSheet: GuideArticle?
        get() = allGuides.find { it.id == activeGuideBannerSheetId }

    val activeGuideBrowser: GuideArticle?
        get() = allGuides.find { it.id == activeGuideBrowserId }
    val activeProductSheetVideo: ReelVideo?
        get() = allVideos.find { it.id == activeProductSheetVideoId }

    val activeCommentsVideo: ReelVideo?
        get() = allVideos.find { it.id == activeCommentsVideoId }

    val activeBrowserVideo: ReelVideo?
        get() = allVideos.find { it.id == activeBrowserVideoId }

    val activeAdminVideo: ReelVideo?
        get() = allVideos.find { it.id == activeAdminVideoId }

    val activeReportVideo: ReelVideo?
        get() = allVideos.find { it.id == activeReportVideoId }

    val publicVideos: List<ReelVideo>
        get() = allVideos.filterNot { it.isUnderReview }

    val savedVideos: List<ReelVideo>
        get() = allVideos.filter { !it.isUnderReview && savedVideoIds.contains(it.id) }

    val currentUserNotifications: List<CreatorNotification>
        get() = notifications

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }

    fun hasCurrentUserReported(videoId: String): Boolean =
        reportedVideoIds.contains(videoId) || reports.any { it.videoId == videoId }

    val currentDailyUploadQuota: DailyUploadQuota
        get() {
            val handle = userSession.handle.ifBlank { "@creator" }
            val isVip = creatorAccounts[handle]?.isVip == true
            return calculateDailyUploadQuota(
                handle = handle,
                isVip = isVip,
                isAdminMode = isAdminAccount || isAdminMode,
                recordedEntries = uploadTimestampEntries
            )
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReelsViewModel(
    private val repository: SolveReelsFirestoreRepository,
    private val cloudinaryRepo: CloudinaryRepository,
    private val prefs: PreferencesManager,
    private val currentUid: String,
    private val currentEmail: String,
    isEmailVerified: Boolean,
    private val currentDisplayName: String
) : ViewModel() {

    private val isAuthenticated: Boolean = currentUid.isNotBlank()
    private val isSuperAdminAccount: Boolean = isAuthenticated && isSuperAdminEmail(currentEmail, isEmailVerified)

    private val _selectedCategory = MutableStateFlow(ReelCategory.ALL)
    private val _activeReelsFeedTab = MutableStateFlow(ReelsFeedTab.FOR_YOU)
    private val _isLoadingFeed = MutableStateFlow(true)
    private val _feedError = MutableStateFlow<String?>(null)
    private val _isAdminOverlayActive = MutableStateFlow(isSuperAdminAccount)

    private val _activeProductSheetVideoId = MutableStateFlow<String?>(null)
    private val _activeCommentsVideoId = MutableStateFlow<String?>(null)
    private val _activeBrowserVideoId = MutableStateFlow<String?>(null)
    private val _activeAdminVideoId = MutableStateFlow<String?>(null)
    private val _activeReportVideoId = MutableStateFlow<String?>(null)

    private val _showCreatePostModal = MutableStateFlow(false)
    private val _showProfileScreen = MutableStateFlow(false)
    private val _showEditProfileModal = MutableStateFlow(false)
    private val _viewedCreatorHandle = MutableStateFlow<String?>(null)
    private val _showSearchModal = MutableStateFlow(false)
    private val _showPackagesModal = MutableStateFlow(false)
    private val _showAdminPanelModal = MutableStateFlow(false)
    private val _showNotificationsModal = MutableStateFlow(false)
    private val _showTermsModal = MutableStateFlow(false)
    private val _showAuthModal = MutableStateFlow(false)
    private val _showWithdrawModal = MutableStateFlow(false)
    private val _activeMainTab = MutableStateFlow(MainFeedTab.REELS)
    private val _activeGuideId = MutableStateFlow<String?>(null)
    private val _activeGuideBannerSheetId = MutableStateFlow<String?>(null)
    private val _activeGuideBrowserId = MutableStateFlow<String?>(null)
    private val _clickedGuideIds = MutableStateFlow<Set<String>>(emptySet())
    private val _showPostTypeChooser = MutableStateFlow(false)
    private val _showCreateGuideModal = MutableStateFlow(false)
    private val _activeLegalSection = MutableStateFlow(LegalSection.PRIVACY_POLICY)
    private val _activeAdminChatUserId = MutableStateFlow<String?>(null)
    private val _activeAdminChatAsAdmin = MutableStateFlow(false)
    private val inFlightViewIds = mutableSetOf<String>()
    private val inFlightGuideViewIds = mutableSetOf<String>()
    private val sessionViewedGuideIds = mutableSetOf<String>()

    private val _isMuted = MutableStateFlow(false)
    private val _scrollToTopTrigger = MutableStateFlow(0)
    private val _targetScrollVideoId = MutableStateFlow<String?>(null)

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val userProfileFlow: StateFlow<UserPrivateProfile?> = repository
        .observeUserPrivateProfile(currentUid)
        .catch { err ->
            val firestoreEx = unwrapFirestoreException(err)
            if (firestoreEx != null) {
                _feedError.value = firestoreEx.localizedMessage
                emit(null)
            } else {
                throw err
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val isAdminAccountFlow: StateFlow<Boolean> = userProfileFlow
        .map { profile -> isSuperAdminAccount || (isAuthenticated && profile?.isAdmin == true) }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, isSuperAdminAccount)

    private val currentHasAdminAccess: Boolean
        get() = isAdminAccountFlow.value

    init {
        if (isAuthenticated) {
            viewModelScope.launch {
                repository.ensureUserAndCreatorBootstrap(
                    uid = currentUid,
                    email = currentEmail,
                    displayName = currentDisplayName
                ).onFailure { err ->
                    _feedError.value = err.localizedMessage ?: "Account setup error"
                }
            }
            viewModelScope.launch {
                var previous = isAdminAccountFlow.value
                isAdminAccountFlow.collect { hasAdmin ->
                    if (!previous && hasAdmin) {
                        _isAdminOverlayActive.value = true
                    } else if (previous && !hasAdmin) {
                        _isAdminOverlayActive.value = false
                        _activeAdminVideoId.value = null
                        _showAdminPanelModal.value = false
                    }
                    previous = hasAdmin
                }
            }
        }
    }

    private val creatorsListFlow: StateFlow<List<CreatorAccount>> = repository
        .observeCreators()
        .catch { err ->
            val firestoreEx = unwrapFirestoreException(err)
            if (firestoreEx != null) {
                emit(emptyList())
            } else {
                throw err
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val reelsFlow: StateFlow<List<ReelVideo>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeReels(currentUid, hasAdmin)
                .onEach {
                    _isLoadingFeed.value = false
                    _feedError.value = null
                }
                .catch { err ->
                    val firestoreEx = unwrapFirestoreException(err)
                    if (firestoreEx != null) {
                        _isLoadingFeed.value = false
                        _feedError.value = firestoreEx.localizedMessage
                        emit(emptyList())
                    } else {
                        throw err
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val guidesFlow: StateFlow<List<GuideArticle>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeGuides(currentUid, hasAdmin)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val activeCommentsFlow: StateFlow<List<ReelComment>> = _activeCommentsVideoId
        .flatMapLatest { reelId ->
            if (reelId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeCommentsForReel(reelId, currentUid)
                    .catch { err ->
                        if (unwrapFirestoreException(err) != null) emit(emptyList())
                        else throw err
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val reportsFlow: StateFlow<List<VideoReport>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeReports(currentUid, hasAdmin)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val notificationsFlow: StateFlow<List<CreatorNotification>> = repository
        .observeNotifications(currentUid)
        .catch { err ->
            if (unwrapFirestoreException(err) != null) emit(emptyList())
            else throw err
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val supportRequestsFlow: StateFlow<List<SupportRequest>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeSupportRequests(currentUid, hasAdmin)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val managedUsersFlow: StateFlow<List<ManagedUserAccount>> = repository
        .observeManagedUsers(isSuperAdminAccount)
        .catch { err ->
            if (unwrapFirestoreException(err) != null) emit(emptyList())
            else throw err
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val ratePer1000ViewsUsdFlow: StateFlow<Double> = repository
        .observeRatePer1000ViewsUsd()
        .catch { err ->
            if (unwrapFirestoreException(err) != null) emit(DEFAULT_RATE_PER_1000_VIEWS_USD)
            else throw err
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DEFAULT_RATE_PER_1000_VIEWS_USD)

    private val trustedDomainsFlow: StateFlow<TrustedDomainsConfig> = repository
        .observeTrustedDomainsConfig()
        .catch { err ->
            if (unwrapFirestoreException(err) != null) emit(TrustedDomainsConfig())
            else throw err
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrustedDomainsConfig())

    private val withdrawalRequestsFlow: StateFlow<List<WithdrawalRequest>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeWithdrawalRequests(currentUid, hasAdmin)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val myAdminChatThreadFlow: StateFlow<AdminChatThread?> = repository
        .observeUserAdminChatThread(currentUid)
        .catch { err ->
            if (unwrapFirestoreException(err) != null) emit(null)
            else throw err
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val adminChatThreadsFlow: StateFlow<List<AdminChatThread>> = isAdminAccountFlow
        .flatMapLatest { hasAdmin ->
            repository.observeAllAdminChatThreads(hasAdmin)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val activeAdminChatMessagesFlow: StateFlow<List<AdminChatMessage>> = _activeAdminChatUserId
        .flatMapLatest { chatUserId ->
            if (chatUserId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeAdminChatMessages(chatUserId)
                .catch { err ->
                    if (unwrapFirestoreException(err) != null) emit(emptyList())
                    else throw err
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val deviceViewedVideoIdsFlow: StateFlow<Set<String>> = prefs
        .viewedVideoIdsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val sheetAndBrowserFlow = combine(
        _activeProductSheetVideoId,
        _activeCommentsVideoId,
        _activeBrowserVideoId,
        _activeAdminVideoId,
        _activeReportVideoId
    ) { sheetId, commentsId, browserId, adminVideoId, reportVideoId ->
        ActiveModalIds(sheetId, commentsId, browserId, adminVideoId, reportVideoId)
    }

    private val adminRoleFlagsFlow = combine(
        isAdminAccountFlow,
        _isAdminOverlayActive
    ) { hasAdmin, overlayActive ->
        hasAdmin to (hasAdmin && overlayActive)
    }

    private val screenFlagsFlow = combine(
        _showCreatePostModal,
        _showProfileScreen,
        _viewedCreatorHandle,
        _isMuted,
        adminRoleFlagsFlow
    ) { create, profile, viewedHandle, muted, (hasAdmin, adminModeActive) ->
        ScreenFlags(
            showCreate = create,
            showProfile = profile,
            viewedCreatorHandle = viewedHandle,
            isMuted = muted,
            isAdminAccount = hasAdmin,
            isAdminMode = adminModeActive
        )
    }

    private val featureModalsFlow = combine(
        _showSearchModal,
        _showPackagesModal,
        _showAdminPanelModal,
        _showNotificationsModal,
        _showTermsModal,
        _showAuthModal,
        _showEditProfileModal,
        _showWithdrawModal
    ) { values ->
        FeatureModalFlags(
            showSearch = values[0],
            showPackages = values[1],
            showAdminPanel = values[2],
            showNotifications = values[3],
            showTerms = values[4],
            showAuth = values[5],
            showEditProfile = values[6],
            showWithdraw = values[7]
        )
    }

    private val modalStateFlow = combine(
        sheetAndBrowserFlow,
        screenFlagsFlow,
        featureModalsFlow,
        activeCommentsFlow,
        _targetScrollVideoId
    ) { ids, screenFlags, featureFlags, activeComments, targetVideoId ->
        ModalSnapshot(
            sheetVideoId = ids.sheetId,
            commentsVideoId = ids.commentsId,
            activeComments = activeComments,
            browserVideoId = ids.browserId,
            adminVideoId = ids.adminVideoId,
            reportVideoId = ids.reportVideoId,
            showCreate = screenFlags.showCreate,
            showProfile = screenFlags.showProfile,
            viewedCreatorHandle = screenFlags.viewedCreatorHandle,
            isMuted = screenFlags.isMuted,
            isAdminAccount = screenFlags.isAdminAccount,
            isAdminMode = screenFlags.isAdminMode,
            showSearch = featureFlags.showSearch,
            showPackages = featureFlags.showPackages,
            showAdminPanel = featureFlags.showAdminPanel,
            showNotifications = featureFlags.showNotifications,
            showTerms = featureFlags.showTerms,
            showAuth = featureFlags.showAuth,
            showEditProfile = featureFlags.showEditProfile,
            showWithdraw = featureFlags.showWithdraw,
            targetScrollVideoId = targetVideoId
        )
    }

    private val filterSelectionFlow = combine(
        prefs.languageFlow,
        prefs.countryFlow,
        _selectedCategory,
        _activeReelsFeedTab
    ) { language, country, category, feedTab ->
        FilterSelection(language, country, category, feedTab)
    }

    private val filterConfigFlow = combine(
        filterSelectionFlow,
        _isLoadingFeed,
        _feedError
    ) { selection, loading, err ->
        FilterAndStatus(
            language = selection.language,
            country = selection.country,
            category = selection.category,
            feedTab = selection.feedTab,
            isLoading = loading,
            errorMessage = err
        )
    }

    private val appConfigFlow = combine(
        ratePer1000ViewsUsdFlow,
        trustedDomainsFlow
    ) { rate, trustedDomains ->
        rate to trustedDomains
    }

    private val adminQueuesFlow = combine(
        reportsFlow,
        supportRequestsFlow,
        managedUsersFlow,
        withdrawalRequestsFlow,
        appConfigFlow
    ) { reports, supportRequests, managedUsers, withdrawalRequests, (ratePer1000ViewsUsd, trustedDomains) ->
        AdminQueuesSnapshot(
            reports = reports,
            supportRequests = supportRequests,
            managedUsers = managedUsers,
            withdrawalRequests = withdrawalRequests,
            ratePer1000ViewsUsd = ratePer1000ViewsUsd,
            trustedDomains = trustedDomains
        )
    }

    private val contentStateFlow = combine(
        reelsFlow,
        creatorsListFlow,
        notificationsFlow,
        adminQueuesFlow
    ) { videos, creatorsList, notifications, adminQueues ->
        ContentSnapshot(
            videos = videos,
            accountsByHandle = creatorsList.associateBy { it.handle },
            accountsByUid = creatorsList.associateBy { it.uid },
            notifications = notifications,
            reports = adminQueues.reports,
            supportRequests = adminQueues.supportRequests,
            managedUsers = adminQueues.managedUsers,
            withdrawalRequests = adminQueues.withdrawalRequests,
            ratePer1000ViewsUsd = adminQueues.ratePer1000ViewsUsd,
            trustedDomains = adminQueues.trustedDomains
        )
    }

    private val guideModalsFlow = combine(
        _activeMainTab,
        _activeGuideId,
        _activeGuideBannerSheetId,
        _activeGuideBrowserId,
        _clickedGuideIds
    ) { mainTab, guideId, sheetId, browserId, clickedIds ->
        GuideModalsPart(mainTab, guideId, sheetId, browserId, clickedIds)
    }

    private val guideAndLegalFlagsFlow = combine(
        _showPostTypeChooser,
        _showCreateGuideModal,
        _activeLegalSection,
        guidesFlow,
        guideModalsFlow
    ) { showChooser, showCreateGuide, legalSection, guides, guideModals ->
        GuidesSnapshot(
            guides = guides,
            activeMainTab = guideModals.activeMainTab,
            activeGuideId = guideModals.activeGuideId,
            activeGuideBannerSheetId = guideModals.activeGuideBannerSheetId,
            activeGuideBrowserId = guideModals.activeGuideBrowserId,
            clickedGuideIds = guideModals.clickedGuideIds,
            showPostTypeChooser = showChooser,
            showCreateGuideModal = showCreateGuide,
            activeLegalSection = legalSection
        )
    }

    private val baseUiStateFlow = combine(
        filterConfigFlow,
        contentStateFlow,
        userProfileFlow,
        modalStateFlow,
        _scrollToTopTrigger
    ) { filterConfig, content, profile, modals, scrollTrigger ->
        BaseUiBundle(filterConfig, content, profile, modals, scrollTrigger)
    }

    private val directChatsFlow = combine(
        myAdminChatThreadFlow,
        adminChatThreadsFlow,
        _activeAdminChatUserId,
        _activeAdminChatAsAdmin,
        activeAdminChatMessagesFlow
    ) { myThread, allThreads, activeUid, asAdmin, messages ->
        DirectChatsSnapshot(myThread, allThreads, activeUid, asAdmin, messages)
    }

    val uiState: StateFlow<ReelsUiState> = combine(
        baseUiStateFlow,
        guideAndLegalFlagsFlow,
        directChatsFlow
    ) { base, guidesSnap, chatsSnap ->
        val filterConfig = base.filterConfig
        val content = base.content
        val profile = base.profile
        val modals = base.modals
        val scrollTrigger = base.scrollTrigger
        val followingUids = profile?.followingUids ?: emptySet()
        val filtered = rankReelsForFeed(
            videos = content.videos,
            feedTab = filterConfig.feedTab,
            selectedCountry = filterConfig.country,
            selectedCategory = filterConfig.category,
            followedCreatorUids = followingUids
        )

        val session = if (isAuthenticated) {
            val fallbackHandle = currentEmail.substringBefore("@")
                .lowercase()
                .replace(Regex("[^a-z0-9_]"), "_")
                .let { if (it.length >= 2) "@$it" else "@creator" }
            val resolvedHandle = profile?.handle?.ifBlank { fallbackHandle } ?: fallbackHandle
            val resolvedAvatar = profile?.avatarUrl?.ifBlank {
                content.accountsByUid[currentUid]?.avatarUrl.orEmpty()
            } ?: content.accountsByUid[currentUid]?.avatarUrl.orEmpty()
            UserSession(
                isLoggedIn = true,
                uid = currentUid,
                email = currentEmail,
                handle = resolvedHandle,
                displayName = profile?.displayName?.ifBlank { currentDisplayName }
                    ?: currentDisplayName.ifBlank { fallbackHandle },
                avatarUrl = resolvedAvatar
            )
        } else {
            UserSession(isLoggedIn = false)
        }

        val filteredGuides = guidesSnap.guides
            .filter { guide ->
                val countryMatch = filterConfig.country == TargetCountry.ALL ||
                    guide.targetCountry == filterConfig.country ||
                    guide.targetCountry == TargetCountry.ALL
                !guide.isUnderReview && countryMatch
            }
            .sortedWith(
                compareByDescending<GuideArticle> { it.isPinned }
                    .thenByDescending { it.createdAtMillis }
            )

        ReelsUiState(
            language = filterConfig.language,
            selectedCountry = filterConfig.country,
            selectedCategory = filterConfig.category,
            activeReelsFeedTab = filterConfig.feedTab,
            isLoadingFeed = filterConfig.isLoading,
            feedErrorMessage = filterConfig.errorMessage,
            allVideos = content.videos,
            filteredVideos = filtered,
            creatorAccounts = content.accountsByHandle,
            creatorAccountsByUid = content.accountsByUid,
            likedVideoIds = profile?.likedVideoIds ?: emptySet(),
            savedVideoIds = profile?.savedVideoIds ?: emptySet(),
            clickedVideoIds = profile?.clickedVideoIds ?: emptySet(),
            reportedVideoIds = profile?.reportedVideoIds ?: emptySet(),
            followingUids = followingUids,
            uploadTimestampEntries = profile?.uploadTimestamps ?: emptySet(),
            userSession = session,
            isSuperAdminAccount = isSuperAdminAccount,
            isAdminAccount = modals.isAdminAccount,
            isAdminMode = modals.isAdminMode,
            managedUsers = content.managedUsers,
            activeProductSheetVideoId = modals.sheetVideoId,
            activeCommentsVideoId = modals.commentsVideoId,
            activeComments = modals.activeComments,
            activeBrowserVideoId = modals.browserVideoId,
            activeAdminVideoId = modals.adminVideoId,
            activeReportVideoId = modals.reportVideoId,
            showCreatePostModal = modals.showCreate,
            showProfileScreen = modals.showProfile,
            showEditProfileModal = modals.showEditProfile,
            viewedCreatorHandle = modals.viewedCreatorHandle,
            showSearchModal = modals.showSearch,
            showPackagesModal = modals.showPackages,
            showAdminPanelModal = modals.showAdminPanel,
            showNotificationsModal = modals.showNotifications,
            showTermsModal = modals.showTerms,
            showAuthModal = modals.showAuth,
            showWithdrawModal = modals.showWithdraw,
            notifications = content.notifications,
            reports = content.reports,
            supportRequests = content.supportRequests,
            withdrawalRequests = content.withdrawalRequests,
            ratePer1000ViewsUsd = content.ratePer1000ViewsUsd,
            trustedDomains = content.trustedDomains,
            isMuted = modals.isMuted,
            scrollToTopTrigger = scrollTrigger,
            targetScrollVideoId = modals.targetScrollVideoId,
            activeMainTab = guidesSnap.activeMainTab,
            allGuides = guidesSnap.guides,
            filteredGuides = filteredGuides,
            activeGuideId = guidesSnap.activeGuideId,
            activeGuideBannerSheetId = guidesSnap.activeGuideBannerSheetId,
            activeGuideBrowserId = guidesSnap.activeGuideBrowserId,
            clickedGuideIds = guidesSnap.clickedGuideIds,
            showPostTypeChooser = guidesSnap.showPostTypeChooser,
            showCreateGuideModal = guidesSnap.showCreateGuideModal,
            activeLegalSection = guidesSnap.activeLegalSection,
            myAdminChatThread = chatsSnap.myThread,
            adminChatThreads = chatsSnap.allThreads,
            activeAdminChatUserId = chatsSnap.activeChatUserId,
            activeAdminChatAsAdmin = chatsSnap.asAdmin,
            activeAdminChatMessages = chatsSnap.messages
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReelsUiState(
            isSuperAdminAccount = isSuperAdminAccount,
            isAdminAccount = isSuperAdminAccount,
            isAdminMode = isSuperAdminAccount
        )
    )

    fun toggleLanguage() {
        val next = if (uiState.value.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        viewModelScope.launch { prefs.setLanguage(next) }
    }

    fun selectCountry(country: TargetCountry) {
        viewModelScope.launch {
            prefs.setCountry(country)
            _scrollToTopTrigger.update { it + 1 }
        }
    }

    fun selectReelsFeedTab(tab: ReelsFeedTab) {
        if (_activeReelsFeedTab.value != tab) {
            _activeReelsFeedTab.value = tab
            _scrollToTopTrigger.update { it + 1 }
        }
    }

    fun selectCategory(category: ReelCategory) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
            _scrollToTopTrigger.update { it + 1 }
        }
    }

    fun resetAllFilters() {
        _selectedCategory.value = ReelCategory.ALL
        _activeReelsFeedTab.value = ReelsFeedTab.FOR_YOU
        viewModelScope.launch {
            prefs.setCountry(TargetCountry.ALL)
            _scrollToTopTrigger.update { it + 1 }
        }
    }

    fun toggleMute() {
        _isMuted.update { !it }
    }

    fun toggleFollowCreator(
        targetCreatorUid: String,
        targetCreatorLabel: String,
        followedToastFormat: String,
        unfollowedToastFormat: String,
        failedToast: String
    ) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        if (targetCreatorUid.isBlank() || targetCreatorUid == currentUid) return
        viewModelScope.launch {
            repository.toggleFollowCreator(
                followerUid = currentUid,
                targetCreatorUid = targetCreatorUid
            ).onSuccess { nowFollowing ->
                val format = if (nowFollowing) followedToastFormat else unfollowedToastFormat
                _toastEvents.tryEmit(String.format(java.util.Locale.US, format, targetCreatorLabel))
            }.onFailure {
                _toastEvents.tryEmit(failedToast)
            }
        }
    }

    fun toggleLike(videoId: String) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        viewModelScope.launch {
            repository.toggleLike(currentUid, videoId).onFailure {
                _toastEvents.tryEmit(it.localizedMessage ?: "Failed to update like")
            }
        }
    }

    fun toggleSave(videoId: String, onCompleted: (Boolean) -> Unit = {}) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        viewModelScope.launch {
            repository.toggleSave(currentUid, videoId)
                .onSuccess { nowSaved -> onCompleted(nowSaved) }
                .onFailure { _toastEvents.tryEmit(it.localizedMessage ?: "Failed to update bookmark") }
        }
    }

    fun openProfile() {
        _viewedCreatorHandle.value = null
        _showProfileScreen.value = true
    }

    fun openCreatorProfile(handle: String) {
        val cleanHandle = handle.trim().let { raw ->
            if (raw.isBlank()) return
            if (raw.startsWith("@")) raw else "@$raw"
        }
        val state = uiState.value
        val resolvedHandle = state.creatorAccounts.keys.firstOrNull {
            it.equals(cleanHandle, ignoreCase = true)
        } ?: cleanHandle
        _showSearchModal.value = false
        _viewedCreatorHandle.value = if (
            state.userSession.isLoggedIn &&
            state.userSession.handle.equals(resolvedHandle, ignoreCase = true)
        ) {
            null
        } else {
            resolvedHandle
        }
        _showProfileScreen.value = true
    }

    fun closeProfile() {
        _showProfileScreen.value = false
        _viewedCreatorHandle.value = null
    }

    fun openEditProfileModal() {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        _showEditProfileModal.value = true
    }

    fun closeEditProfileModal() {
        _showEditProfileModal.value = false
    }

    suspend fun updateProfile(
        context: Context,
        displayName: String,
        rawHandle: String,
        selectedAvatarUri: String?,
        onProgress: (Float) -> Unit
    ): Result<Unit> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        val finalAvatarUrl = if (!selectedAvatarUri.isNullOrBlank()) {
            val uploadResult = cloudinaryRepo.uploadMedia(
                context = context,
                uriString = selectedAvatarUri,
                isVideo = false
            ) { p ->
                onProgress(p * 0.72f)
            }
            uploadResult.getOrElse { return Result.failure(it) }
        } else {
            uiState.value.userSession.avatarUrl
        }
        onProgress(0.82f)
        val result = repository.updateUserProfileAndPropagate(
            uid = currentUid,
            displayName = displayName,
            handle = rawHandle,
            avatarUrl = finalAvatarUrl,
            existingUploadTimestamps = uiState.value.uploadTimestampEntries,
            knownReelIds = uiState.value.allVideos.map { it.id }
        )
        return result.map {
            onProgress(1f)
            _showEditProfileModal.value = false
        }
    }

    fun openSearchModal() {
        _showSearchModal.value = true
    }

    fun closeSearchModal() {
        _showSearchModal.value = false
    }

    fun openPackagesModal() {
        _showPackagesModal.value = true
    }

    fun closePackagesModal() {
        _showPackagesModal.value = false
    }

    suspend fun uploadReceiptImage(
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ): Result<String> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        return cloudinaryRepo.uploadMedia(
            context = context,
            uriString = uriString,
            isVideo = false,
            onProgress = onProgress
        )
    }

    suspend fun submitSupportRequest(
        selectedPackage: CreditPackage,
        message: String,
        receiptImageUrl: String
    ): Result<String> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        val handle = uiState.value.userSession.handle.ifBlank { "@creator" }
        return repository.submitSupportRequest(
            creatorUid = currentUid,
            creatorHandle = handle,
            selectedPackage = selectedPackage,
            message = message,
            receiptImageUrl = receiptImageUrl
        )
    }

    fun openUserAdminChat() {
        if (!isAuthenticated) {
            _showAuthModal.value = true
            return
        }
        _activeAdminChatAsAdmin.value = false
        _activeAdminChatUserId.value = currentUid
        viewModelScope.launch {
            repository.markAdminChatRead(currentUid, asAdmin = false)
        }
    }

    fun openAdminChatAsAdmin(targetUserId: String) {
        if (!currentHasAdminAccess || targetUserId.isBlank()) return
        _activeAdminChatAsAdmin.value = true
        _activeAdminChatUserId.value = targetUserId
        viewModelScope.launch {
            repository.markAdminChatRead(targetUserId, asAdmin = true)
        }
    }

    fun closeAdminChat() {
        _activeAdminChatUserId.value = null
    }

    suspend fun uploadAdminChatImage(
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ): Result<String> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        return cloudinaryRepo.uploadMedia(
            context = context,
            uriString = uriString,
            isVideo = false,
            onProgress = onProgress
        )
    }

    suspend fun sendAdminChatMessage(
        targetUserId: String,
        text: String,
        imageUrl: String,
        asAdmin: Boolean
    ): Result<Unit> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        if (asAdmin && !currentHasAdminAccess) {
            return Result.failure(IllegalStateException("Admin permission required"))
        }
        val state = uiState.value
        val chatOwnerUid = if (asAdmin) targetUserId else currentUid
        val existingThread = state.adminChatThreads.find { it.userId == chatOwnerUid }
            ?: state.myAdminChatThread?.takeIf { it.userId == chatOwnerUid }
        val creator = state.creatorAccountsByUid[chatOwnerUid]
        val managedUser = state.managedUsers.find { it.uid == chatOwnerUid }

        val memberHandle = when {
            !asAdmin -> state.userSession.handle.ifBlank { "@member" }
            !existingThread?.userHandle.isNullOrBlank() -> existingThread!!.userHandle
            !creator?.handle.isNullOrBlank() -> creator!!.handle
            !managedUser?.handle.isNullOrBlank() -> managedUser!!.handle
            else -> "@member"
        }
        val memberDisplayName = when {
            !asAdmin -> state.userSession.displayName.ifBlank { memberHandle }
            !existingThread?.userDisplayName.isNullOrBlank() -> existingThread!!.userDisplayName
            !creator?.displayName.isNullOrBlank() -> creator!!.displayName
            !managedUser?.displayName.isNullOrBlank() -> managedUser!!.displayName
            else -> memberHandle
        }
        val memberInitials = when {
            !existingThread?.userAvatarInitials.isNullOrBlank() -> existingThread!!.userAvatarInitials
            !creator?.avatarInitials.isNullOrBlank() -> creator!!.avatarInitials
            else -> memberDisplayName.removePrefix("@").filter { it.isLetterOrDigit() }.take(2).uppercase().ifBlank { "SR" }
        }
        val memberAvatarUrl = when {
            !asAdmin -> state.userSession.avatarUrl
            !existingThread?.userAvatarUrl.isNullOrBlank() -> existingThread!!.userAvatarUrl
            !creator?.avatarUrl.isNullOrBlank() -> creator!!.avatarUrl
            else -> managedUser?.avatarUrl.orEmpty()
        }

        val senderRole = if (asAdmin) AdminChatSenderRole.ADMIN else AdminChatSenderRole.USER
        val senderHandle = state.userSession.handle.ifBlank { if (asAdmin) "@admin" else memberHandle }

        return repository.sendAdminChatMessage(
            chatUserId = chatOwnerUid,
            memberHandle = memberHandle,
            memberDisplayName = memberDisplayName,
            memberAvatarInitials = memberInitials,
            memberAvatarUrl = memberAvatarUrl,
            senderUid = currentUid,
            senderHandle = senderHandle,
            senderRole = senderRole,
            text = text,
            imageUrl = imageUrl
        )
    }

    fun openAdminPanel() {
        if (!currentHasAdminAccess) return
        _activeAdminVideoId.value = null
        _showAdminPanelModal.value = true
    }

    fun closeAdminPanel() {
        _showAdminPanelModal.value = false
    }

    fun openNotificationsModal() {
        _showNotificationsModal.value = true
    }

    fun closeNotificationsModal() {
        _showNotificationsModal.value = false
        markCurrentUserNotificationsRead()
    }

    fun openTermsModal(section: LegalSection = LegalSection.PRIVACY_POLICY) {
        _activeLegalSection.value = section
        _showTermsModal.value = true
    }

    fun closeTermsModal() {
        _showTermsModal.value = false
    }

    fun selectMainTab(tab: MainFeedTab) {
        _activeMainTab.value = tab
    }

    fun openGuide(guideId: String) {
        _showSearchModal.value = false
        _activeGuideId.value = guideId
        recordGuideUniqueViewOnce(guideId)
    }

    private fun recordGuideUniqueViewOnce(guideId: String) {
        if (!isAuthenticated || currentUid.isBlank() || guideId.isBlank()) return
        if (sessionViewedGuideIds.contains(guideId)) return
        if (!inFlightGuideViewIds.add(guideId)) return
        viewModelScope.launch {
            try {
                val deviceId = prefs.getOrCreateDeviceId()
                repository.recordGuideUniqueView(
                    viewerUid = currentUid,
                    deviceId = deviceId,
                    guideId = guideId
                ).onSuccess {
                    sessionViewedGuideIds.add(guideId)
                }
            } finally {
                inFlightGuideViewIds.remove(guideId)
            }
        }
    }

    fun closeGuide() {
        _activeGuideId.value = null
    }

    fun openGuideBannerSheet(guideId: String) {
        _activeGuideBannerSheetId.value = guideId
    }

    fun closeGuideBannerSheet() {
        _activeGuideBannerSheetId.value = null
    }

    fun openGuideInAppBrowserAndTrackClick(guideId: String) {
        _activeGuideBrowserId.value = guideId
        recordGuideBannerClickOnly(guideId)
    }

    fun recordGuideBannerClickOnly(guideId: String) {
        _clickedGuideIds.update { it + guideId }
        if (!isAuthenticated) return
        viewModelScope.launch {
            repository.recordGuideUniqueClick(currentUid, guideId)
        }
    }

    fun closeGuideInAppBrowser() {
        _activeGuideBrowserId.value = null
    }

    fun incrementGuideShareCount(guideId: String) {
        if (!isAuthenticated) return
        viewModelScope.launch {
            repository.incrementGuideShareCount(guideId)
        }
    }

    fun adminDeleteGuide(guideId: String) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            repository.adminDeleteGuide(guideId)
            if (_activeGuideId.value == guideId) {
                _activeGuideId.value = null
            }
        }
    }

    suspend fun updateOwnReel(
        reel: ReelVideo,
        title: String,
        onVideoText: String,
        category: ReelCategory,
        targetCountry: TargetCountry,
        enableBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceUsd: Double,
        rewardText: String,
        rewardType: RewardType,
        promoCode: String,
        bannerUrl: String
    ): Result<Unit> {
        if (!isAuthenticated) return Result.failure(IllegalStateException("Authentication required"))
        val isOwnerOrAdmin = reel.creatorUid == currentUid || currentHasAdminAccess
        if (!isOwnerOrAdmin) return Result.failure(IllegalAccessException("Not allowed"))

        val updatedBanner = if (enableBanner || reel.affiliateBanner != null) {
            val base = reel.affiliateBanner
            val cleanName = productName.trim().take(150).ifBlank {
                base?.productNameAr?.ifBlank { title.trim().take(150) } ?: title.trim().take(150)
            }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = cleanName,
                productNameEn = cleanName,
                descriptionAr = base?.descriptionAr ?: cleanName,
                descriptionEn = base?.descriptionEn ?: cleanName,
                priceUsd = if (actionType == ActionType.PAID_TASK) 0.0 else priceUsd.coerceAtLeast(0.0),
                url = bannerUrl.trim().take(1000),
                realClicks = base?.realClicks ?: 0,
                productImageUri = base?.productImageUri,
                freeClicksLimit = base?.freeClicksLimit ?: 25,
                isManuallyVerifiedStore = base?.isManuallyVerifiedStore ?: false,
                isEnabledByAdmin = base?.isEnabledByAdmin ?: true,
                rewardText = if (actionType == ActionType.PAID_TASK) rewardText.trim().take(300) else "",
                rewardType = if (actionType == ActionType.PAID_TASK) rewardType else null,
                advertiserContact = base?.advertiserContact.orEmpty(),
                promoCode = promoCode.trim().take(40)
            )
        } else {
            null
        }
        return repository.updateReelContentAndBanner(
            reelId = reel.id,
            title = title,
            onVideoText = onVideoText,
            category = category,
            targetCountry = targetCountry,
            banner = updatedBanner
        )
    }

    suspend fun updateOwnGuide(
        guide: GuideArticle,
        title: String,
        content: String,
        targetCountry: TargetCountry,
        enableBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceUsd: Double,
        rewardText: String,
        rewardType: RewardType,
        promoCode: String,
        bannerUrl: String
    ): Result<Unit> {
        if (!isAuthenticated) return Result.failure(IllegalStateException("Authentication required"))
        val isOwnerOrAdmin = guide.creatorUid == currentUid || currentHasAdminAccess
        if (!isOwnerOrAdmin) return Result.failure(IllegalAccessException("Not allowed"))

        val updatedBanner = if (enableBanner || guide.affiliateBanner != null) {
            val base = guide.affiliateBanner
            val cleanName = productName.trim().take(150).ifBlank {
                base?.productNameAr?.ifBlank { title.trim().take(150) } ?: title.trim().take(150)
            }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = cleanName,
                productNameEn = cleanName,
                descriptionAr = base?.descriptionAr ?: cleanName,
                descriptionEn = base?.descriptionEn ?: cleanName,
                priceUsd = if (actionType == ActionType.PAID_TASK) 0.0 else priceUsd.coerceAtLeast(0.0),
                url = bannerUrl.trim().take(1000),
                realClicks = base?.realClicks ?: 0,
                productImageUri = base?.productImageUri,
                freeClicksLimit = base?.freeClicksLimit ?: 25,
                isManuallyVerifiedStore = base?.isManuallyVerifiedStore ?: false,
                isEnabledByAdmin = base?.isEnabledByAdmin ?: true,
                rewardText = if (actionType == ActionType.PAID_TASK) rewardText.trim().take(300) else "",
                rewardType = if (actionType == ActionType.PAID_TASK) rewardType else null,
                advertiserContact = base?.advertiserContact.orEmpty(),
                promoCode = promoCode.trim().take(40)
            )
        } else {
            null
        }
        return repository.updateGuideContentAndBanner(
            guideId = guide.id,
            title = title,
            content = content,
            targetCountry = targetCountry,
            banner = updatedBanner
        )
    }

    fun deleteOwnReel(videoId: String, onSuccess: () -> Unit = {}, onError: () -> Unit = {}) {
        if (!isAuthenticated) return
        viewModelScope.launch {
            val result = if (currentHasAdminAccess) {
                repository.adminDeleteVideo(videoId)
            } else {
                repository.deleteOwnVideo(videoId)
            }
            result.onSuccess {
                if (_activeProductSheetVideoId.value == videoId) _activeProductSheetVideoId.value = null
                if (_activeCommentsVideoId.value == videoId) _activeCommentsVideoId.value = null
                onSuccess()
            }.onFailure {
                onError()
            }
        }
    }

    fun deleteOwnGuide(guideId: String, onSuccess: () -> Unit = {}, onError: () -> Unit = {}) {
        if (!isAuthenticated) return
        viewModelScope.launch {
            repository.adminDeleteGuide(guideId).onSuccess {
                if (_activeGuideId.value == guideId) _activeGuideId.value = null
                onSuccess()
            }.onFailure {
                onError()
            }
        }
    }

    fun dismissPostTypeChooser() {
        _showPostTypeChooser.value = false
    }

    fun choosePostTypeReel() {
        _showPostTypeChooser.value = false
        _showCreatePostModal.value = true
    }

    fun choosePostTypeGuide() {
        _showPostTypeChooser.value = false
        _showCreateGuideModal.value = true
    }

    fun openCreateGuideModal() {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        val handle = uiState.value.userSession.handle
        val isBanned = uiState.value.creatorAccounts[handle]?.isBanned == true
        if (!isBanned) {
            _showCreateGuideModal.value = true
        }
    }

    fun dismissCreateGuideModal() {
        _showCreateGuideModal.value = false
    }

    suspend fun uploadAndPublishGuide(
        context: Context,
        title: String,
        content: String,
        coverImageUri: String,
        targetCountry: TargetCountry,
        includeBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceInput: String,
        affiliateUrl: String,
        productImageUri: String?,
        rewardText: String,
        rewardType: RewardType?,
        advertiserContact: String,
        promoCode: String = "",
        onStageAndProgress: (stageIndex: Int, progress: Float) -> Unit
    ): Result<Unit> {
        val session = uiState.value.userSession
        val handle = session.handle.ifBlank { "@creator" }
        val creator = uiState.value.creatorAccountsByUid[currentUid] ?: uiState.value.creatorAccounts[handle]
        if (creator?.isBanned == true) {
            return Result.failure(IllegalStateException("Account is banned from publishing"))
        }

        val isPaidTask = actionType == ActionType.PAID_TASK
        if (includeBanner && !isPaidTask && !isValidHttpsUrl(affiliateUrl)) {
            return Result.failure(IllegalArgumentException("Link must start with https://"))
        }

        onStageAndProgress(0, 0.1f)
        val coverUploadResult = cloudinaryRepo.uploadMedia(
            context = context,
            uriString = coverImageUri,
            isVideo = false
        ) { p ->
            onStageAndProgress(0, 0.1f + p * 0.55f)
        }
        val uploadedCoverUrl = coverUploadResult.getOrElse { return Result.failure(it) }

        var uploadedProductImageUrl: String? = null
        if (includeBanner && !productImageUri.isNullOrBlank()) {
            onStageAndProgress(1, 0.68f)
            val imgResult = cloudinaryRepo.uploadMedia(
                context = context,
                uriString = productImageUri,
                isVideo = false
            ) { p ->
                onStageAndProgress(1, 0.68f + p * 0.22f)
            }
            uploadedProductImageUrl = imgResult.getOrElse { return Result.failure(it) }
        }

        onStageAndProgress(2, 0.92f)

        val parsedLocalPrice = priceInput.toDoubleOrNull() ?: 0.0
        val usdPrice = if (actionType == ActionType.REGISTER || actionType == ActionType.PAID_TASK) {
            0.0
        } else {
            val rate = if (targetCountry == TargetCountry.ALL) 1.0 else targetCountry.usdRate
            (parsedLocalPrice / rate).coerceAtLeast(0.0)
        }

        val hasValidBannerInputs = if (isPaidTask) {
            productName.isNotBlank() && rewardText.isNotBlank() && advertiserContact.isNotBlank()
        } else {
            productName.isNotBlank() && affiliateUrl.isNotBlank() && isValidHttpsUrl(affiliateUrl)
        }

        val banner = if (includeBanner && hasValidBannerInputs) {
            val formattedUrl = if (isPaidTask) {
                buildAdvertiserContactActionUrl(advertiserContact) ?: ""
            } else {
                affiliateUrl.trim()
            }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = productName.trim(),
                productNameEn = productName.trim(),
                descriptionAr = title.trim(),
                descriptionEn = title.trim(),
                priceUsd = usdPrice,
                url = formattedUrl,
                realClicks = 0,
                productImageRes = null,
                productImageUri = uploadedProductImageUrl,
                freeClicksLimit = 25,
                rewardText = if (isPaidTask) rewardText.trim() else "",
                rewardType = if (isPaidTask) rewardType else null,
                advertiserContact = if (isPaidTask) advertiserContact.trim() else "",
                promoCode = promoCode.trim().take(40)
            )
        } else {
            null
        }

        val initials = creator?.avatarInitials?.ifBlank {
            handle.removePrefix("@").take(2).uppercase()
        } ?: handle.removePrefix("@").take(2).uppercase().ifBlank { "SR" }

        val publishResult = repository.publishGuide(
            creatorUid = currentUid,
            creatorHandle = handle,
            creatorDisplayName = session.displayName.ifBlank { handle },
            creatorInitials = initials,
            creatorAvatarUrl = session.avatarUrl,
            creatorVerified = creator?.isVerified == true,
            title = title,
            coverImageUrl = uploadedCoverUrl,
            content = content,
            targetCountry = targetCountry,
            banner = banner
        )

        return publishResult.map {
            onStageAndProgress(2, 1f)
            _showCreateGuideModal.value = false
            _activeMainTab.value = MainFeedTab.GUIDES
            val currentFilter = uiState.value.selectedCountry
            if (currentFilter != TargetCountry.ALL &&
                targetCountry != TargetCountry.ALL &&
                targetCountry != currentFilter
            ) {
                prefs.setCountry(targetCountry)
            }
        }
    }

    fun openAuthModal() {
        _showAuthModal.value = true
    }

    fun dismissAuthModal() {
        _showAuthModal.value = false
    }

    fun openWithdrawModal() {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        _showWithdrawModal.value = true
    }

    fun closeWithdrawModal() {
        _showWithdrawModal.value = false
    }

    fun onVideoQualifiedView(videoId: String) {
        if (!isAuthenticated || currentUid.isBlank() || videoId.isBlank()) return
        if (deviceViewedVideoIdsFlow.value.contains(videoId)) return
        if (!inFlightViewIds.add(videoId)) return
        viewModelScope.launch {
            try {
                val deviceId = prefs.getOrCreateDeviceId()
                repository.recordQualifiedUniqueView(
                    viewerUid = currentUid,
                    deviceId = deviceId,
                    reelId = videoId
                ).onSuccess {
                    prefs.markVideoViewedOnDevice(videoId)
                }
            } finally {
                inFlightViewIds.remove(videoId)
            }
        }
    }

    suspend fun uploadWithdrawalImage(
        context: Context,
        uriString: String,
        onProgress: (Float) -> Unit
    ): Result<String> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        return cloudinaryRepo.uploadMedia(
            context = context,
            uriString = uriString,
            isVideo = false,
            onProgress = onProgress
        )
    }

    suspend fun submitWithdrawalRequest(
        amountUsd: Double,
        paymentMethod: WithdrawalMethod,
        fullName: String,
        accountOrWallet: String,
        attachmentImageUrl: String
    ): Result<String> {
        if (!isAuthenticated) {
            return Result.failure(IllegalStateException("Sign in required"))
        }
        val handle = uiState.value.userSession.handle.ifBlank { "@creator" }
        return repository.submitWithdrawalRequest(
            creatorUid = currentUid,
            creatorHandle = handle,
            amountUsd = amountUsd,
            paymentMethod = paymentMethod,
            fullName = fullName,
            accountOrWallet = accountOrWallet,
            attachmentImageUrl = attachmentImageUrl
        ).onSuccess {
            _showWithdrawModal.value = false
        }
    }

    fun adminUpdateRatePer1000Views(rateUsd: Double, onCompleted: (Result<Unit>) -> Unit) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            val result = repository.adminUpdateRatePer1000Views(currentUid, rateUsd)
            onCompleted(result)
        }
    }

    fun adminAddTrustedDomain(
        rawDomain: String,
        category: VerificationStatus,
        onCompleted: (Result<String>) -> Unit
    ) {
        if (!currentHasAdminAccess) return
        val cleanDomain = normalizeTrustedDomainInput(rawDomain)
        if (cleanDomain.isEmpty()) {
            onCompleted(Result.failure(IllegalArgumentException("Invalid domain")))
            return
        }
        val updatedConfig = trustedDomainsFlow.value.withDomainAdded(cleanDomain, category)
        viewModelScope.launch {
            val result = repository.adminUpdateTrustedDomainsConfig(currentUid, updatedConfig)
            onCompleted(result.map { cleanDomain })
        }
    }

    fun adminRemoveTrustedDomain(
        domain: String,
        category: VerificationStatus,
        onCompleted: (Result<Unit>) -> Unit
    ) {
        if (!currentHasAdminAccess) return
        val updatedConfig = trustedDomainsFlow.value.withDomainRemoved(domain, category)
        viewModelScope.launch {
            val result = repository.adminUpdateTrustedDomainsConfig(currentUid, updatedConfig)
            onCompleted(result)
        }
    }

    suspend fun adminConfirmWithdrawalPayout(
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentProofImageUrl: String
    ): Result<Unit> {
        if (!currentHasAdminAccess) {
            return Result.failure(IllegalStateException("Admin access required"))
        }
        val targetUid = creatorUid.ifBlank { resolveCreatorUid(creatorHandle).orEmpty() }
        return repository.adminConfirmWithdrawalPayout(
            requestId = requestId,
            creatorUid = targetUid,
            creatorHandle = creatorHandle,
            amountUsd = amountUsd,
            paymentProofImageUrl = paymentProofImageUrl
        )
    }

    fun markCurrentUserNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead(currentUid)
        }
    }

    fun enterAdminMode() {
        if (currentHasAdminAccess) {
            _isAdminOverlayActive.value = true
        }
    }

    fun exitAdminMode() {
        _isAdminOverlayActive.value = false
        _activeAdminVideoId.value = null
        _showAdminPanelModal.value = false
    }

    fun openAdminControls(videoId: String) {
        if (currentHasAdminAccess) {
            _activeAdminVideoId.value = videoId
        }
    }

    fun closeAdminControls() {
        _activeAdminVideoId.value = null
    }

    fun adminToggleBanner(videoId: String) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            repository.adminToggleBanner(videoId)
        }
    }

    fun adminToggleManualVerify(videoId: String) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            repository.adminToggleManualVerify(videoId)
        }
    }

    fun adminTogglePin(videoId: String) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            repository.adminTogglePin(videoId)
        }
    }

    fun openReportSheet(videoId: String) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        _activeReportVideoId.value = videoId
    }

    fun closeReportSheet() {
        _activeReportVideoId.value = null
    }

    fun submitVideoReport(videoId: String, reason: ReportReason, onResult: (Boolean) -> Unit) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        val handle = uiState.value.userSession.handle.ifBlank { "@viewer" }
        viewModelScope.launch {
            repository.submitVideoReport(
                uid = currentUid,
                reporterHandle = handle,
                videoId = videoId,
                reason = reason
            ).onSuccess { result ->
                when (result) {
                    is ReportSubmissionResult.Accepted -> {
                        _activeReportVideoId.value = null
                        onResult(true)
                    }
                    is ReportSubmissionResult.AlreadyReported -> {
                        onResult(false)
                    }
                }
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to submit report")
            }
        }
    }

    fun adminDeleteVideo(videoId: String) {
        if (!currentHasAdminAccess) return
        if (_activeAdminVideoId.value == videoId) _activeAdminVideoId.value = null
        if (_activeProductSheetVideoId.value == videoId) _activeProductSheetVideoId.value = null
        if (_activeCommentsVideoId.value == videoId) _activeCommentsVideoId.value = null
        if (_activeBrowserVideoId.value == videoId) _activeBrowserVideoId.value = null
        if (_activeReportVideoId.value == videoId) _activeReportVideoId.value = null
        viewModelScope.launch {
            repository.adminDeleteVideo(videoId)
        }
    }

    fun adminDeleteVideoAndBanCreator(videoId: String, handle: String) {
        if (!currentHasAdminAccess) return
        val videoUid = uiState.value.allVideos.find { it.id == videoId }?.creatorUid
            ?: resolveCreatorUid(handle)
        viewModelScope.launch {
            if (!videoUid.isNullOrBlank()) {
                repository.adminSetCreatorBanned(videoUid, true)
            }
            repository.adminDeleteVideo(videoId)
        }
    }

    fun adminDismissReportsAndRestoreVideo(videoId: String) {
        if (!currentHasAdminAccess) return
        viewModelScope.launch {
            repository.adminDismissReportsAndRestoreVideo(videoId)
        }
    }

    fun adminBanCreator(handle: String, creatorUid: String = "") {
        if (!currentHasAdminAccess) return
        val uid = creatorUid.ifBlank { resolveCreatorUid(handle).orEmpty() }
        if (uid.isBlank()) return
        _activeAdminVideoId.value = null
        viewModelScope.launch {
            repository.adminSetCreatorBanned(uid, true)
        }
    }

    fun adminUnbanCreator(handle: String) {
        if (!currentHasAdminAccess) return
        val uid = resolveCreatorUid(handle) ?: return
        viewModelScope.launch {
            repository.adminSetCreatorBanned(uid, false)
        }
    }

    fun adminAddCredits(handle: String, amount: Int) {
        if (!currentHasAdminAccess) return
        val uid = resolveCreatorUid(handle) ?: return
        viewModelScope.launch {
            repository.adminAddCreditsAndNotify(uid, handle, amount)
        }
    }

    fun adminActivateVip(handle: String) {
        if (!currentHasAdminAccess) return
        val uid = resolveCreatorUid(handle) ?: return
        viewModelScope.launch {
            repository.adminToggleVipAndNotify(uid, handle)
        }
    }

    fun adminRechargeAndReactivateVideo(videoId: String, handle: String, amount: Int = 200) {
        if (!currentHasAdminAccess) return
        val uid = uiState.value.allVideos.find { it.id == videoId }?.creatorUid
            ?.ifBlank { resolveCreatorUid(handle).orEmpty() }
            ?: resolveCreatorUid(handle).orEmpty()
        viewModelScope.launch {
            repository.adminRechargeAndReactivateVideo(videoId, uid, handle, amount)
        }
    }

    fun adminFulfillSupportRequestCredits(
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amount: Int
    ) {
        if (!currentHasAdminAccess) return
        val targetUid = creatorUid.ifBlank { resolveCreatorUid(creatorHandle).orEmpty() }
        if (targetUid.isBlank() || amount <= 0) return
        viewModelScope.launch {
            repository.adminAddCreditsAndNotify(
                creatorUid = targetUid,
                creatorHandle = creatorHandle,
                amount = amount,
                supportRequestId = requestId
            ).onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to add credits")
            }
        }
    }

    fun adminFulfillSupportRequestVip(
        requestId: String,
        creatorUid: String,
        creatorHandle: String
    ) {
        if (!currentHasAdminAccess) return
        val targetUid = creatorUid.ifBlank { resolveCreatorUid(creatorHandle).orEmpty() }
        if (targetUid.isBlank()) return
        viewModelScope.launch {
            repository.adminToggleVipAndNotify(
                creatorUid = targetUid,
                creatorHandle = creatorHandle,
                forceActivate = true,
                supportRequestId = requestId
            ).onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to activate VIP")
            }
        }
    }

    fun adminReplyToSupportRequest(
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        replyText: String
    ) {
        if (!currentHasAdminAccess) return
        val targetUid = creatorUid.ifBlank { resolveCreatorUid(creatorHandle).orEmpty() }
        if (targetUid.isBlank() || replyText.isBlank()) return
        viewModelScope.launch {
            repository.adminReplyToSupportRequest(
                requestId = requestId,
                creatorUid = targetUid,
                creatorHandle = creatorHandle,
                replyText = replyText
            ).onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to send reply")
            }
        }
    }

    fun superAdminSetUserAdminStatus(
        targetUid: String,
        targetEmail: String,
        makeAdmin: Boolean,
        onSuccess: () -> Unit = {}
    ) {
        if (!isSuperAdminAccount) return
        viewModelScope.launch {
            repository.superAdminSetUserAdminStatus(
                targetUid = targetUid,
                targetEmail = targetEmail,
                makeAdmin = makeAdmin
            ).onSuccess {
                onSuccess()
            }.onFailure { err ->
                _toastEvents.tryEmit(err.localizedMessage ?: "Failed to update admin status")
            }
        }
    }

    private fun resolveCreatorUid(handle: String): String? {
        return uiState.value.creatorAccounts[handle]?.uid?.takeIf { it.isNotBlank() }
            ?: uiState.value.allVideos.firstOrNull {
                it.creatorHandle.equals(handle, ignoreCase = true) && it.creatorUid.isNotBlank()
            }?.creatorUid
    }

    fun jumpToVideo(videoId: String) {
        val video = uiState.value.allVideos.find { it.id == videoId }
        val currentCountry = uiState.value.selectedCountry
        val currentCategory = uiState.value.selectedCategory

        if (video != null) {
            if (currentCategory != ReelCategory.ALL && video.category != currentCategory) {
                _selectedCategory.value = ReelCategory.ALL
            }
            if (currentCountry != TargetCountry.ALL &&
                video.targetCountry != TargetCountry.ALL &&
                video.targetCountry != currentCountry
            ) {
                viewModelScope.launch { prefs.setCountry(TargetCountry.ALL) }
            }
        }

        _targetScrollVideoId.value = videoId
        _activeMainTab.value = MainFeedTab.REELS
        _showProfileScreen.value = false
        _viewedCreatorHandle.value = null
        _showSearchModal.value = false
    }

    fun clearTargetScrollVideo() {
        _targetScrollVideoId.value = null
    }

    fun incrementShareCount(videoId: String) {
        if (!isAuthenticated) return
        viewModelScope.launch {
            repository.incrementShareCount(videoId)
        }
    }

    fun openProductSheet(videoId: String) {
        _activeProductSheetVideoId.value = videoId
    }

    fun closeProductSheet() {
        _activeProductSheetVideoId.value = null
    }

    fun openCommentsSheet(videoId: String) {
        _activeCommentsVideoId.value = videoId
    }

    fun closeCommentsSheet() {
        _activeCommentsVideoId.value = null
    }

    fun toggleCommentLike(videoId: String, commentId: String) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        viewModelScope.launch {
            repository.toggleCommentLike(currentUid, videoId, commentId)
        }
    }

    fun submitComment(videoId: String, rawText: String): CommentValidationResult {
        if (!isAuthenticated) {
            openAuthModal()
            return CommentValidationResult.Empty
        }
        val result = validateCommentText(rawText)
        if (result is CommentValidationResult.Valid) {
            val session = uiState.value.userSession
            val handle = session.handle.ifBlank { "@creator" }
            val initials = uiState.value.creatorAccounts[handle]?.avatarInitials
                ?.ifBlank { handle.removePrefix("@").take(2).uppercase() }
                ?: "SR"
            viewModelScope.launch {
                repository.submitComment(
                    uid = currentUid,
                    authorHandle = handle,
                    authorInitials = initials,
                    authorAvatarUrl = session.avatarUrl,
                    reelId = videoId,
                    cleanText = result.cleanText
                ).onFailure { err ->
                    _toastEvents.tryEmit(err.localizedMessage ?: "Failed to post comment")
                }
            }
        }
        return result
    }

    fun openInAppBrowserAndTrackClick(videoId: String) {
        _activeBrowserVideoId.value = videoId
        recordBannerClickOnly(videoId)
    }

    fun recordBannerClickOnly(videoId: String) {
        if (!isAuthenticated) return
        viewModelScope.launch {
            repository.recordUniqueClick(currentUid, videoId)
        }
    }

    fun closeInAppBrowser() {
        _activeBrowserVideoId.value = null
    }

    fun onCreateButtonClicked(onBannedCreator: () -> Unit = {}) {
        if (!isAuthenticated) {
            openAuthModal()
            return
        }
        val handle = uiState.value.userSession.handle
        val isBanned = uiState.value.creatorAccounts[handle]?.isBanned == true
        if (isBanned) {
            onBannedCreator()
        } else {
            _showPostTypeChooser.value = true
        }
    }

    fun dismissCreatePostModal() {
        _showCreatePostModal.value = false
    }

    suspend fun uploadAndPublishReel(
        context: Context,
        title: String,
        onVideoText: String,
        tag: String,
        durationSeconds: Int,
        targetCountry: TargetCountry,
        localVideoUri: String,
        includeBanner: Boolean,
        actionType: ActionType,
        productName: String,
        priceInput: String,
        affiliateUrl: String,
        productImageUri: String?,
        rewardText: String,
        rewardType: RewardType?,
        advertiserContact: String,
        promoCode: String = "",
        onStageAndProgress: (stageIndex: Int, progress: Float) -> Unit
    ): Result<Unit> {
        val session = uiState.value.userSession
        val handle = session.handle.ifBlank { "@creator" }
        val creator = uiState.value.creatorAccountsByUid[currentUid] ?: uiState.value.creatorAccounts[handle]
        if (creator?.isBanned == true) {
            return Result.failure(IllegalStateException("Account is banned from publishing"))
        }
        if (uiState.value.currentDailyUploadQuota.isExhausted) {
            return Result.failure(IllegalStateException("Daily upload quota reached"))
        }

        val videoUploadResult = cloudinaryRepo.uploadMedia(
            context = context,
            uriString = localVideoUri,
            isVideo = true
        ) { p ->
            onStageAndProgress(0, p * 0.65f)
        }
        val uploadedVideoUrl = videoUploadResult.getOrElse { return Result.failure(it) }

        var uploadedImageUrl: String? = null
        if (includeBanner && !productImageUri.isNullOrBlank()) {
            onStageAndProgress(1, 0.70f)
            val imageUploadResult = cloudinaryRepo.uploadMedia(
                context = context,
                uriString = productImageUri,
                isVideo = false
            ) { p ->
                onStageAndProgress(1, 0.70f + p * 0.20f)
            }
            uploadedImageUrl = imageUploadResult.getOrElse { return Result.failure(it) }
        }

        onStageAndProgress(2, 0.92f)

        val parsedLocalPrice = priceInput.toDoubleOrNull() ?: 0.0
        val usdPrice = if (actionType == ActionType.REGISTER || actionType == ActionType.PAID_TASK) {
            0.0
        } else {
            val rate = if (targetCountry == TargetCountry.ALL) 1.0 else targetCountry.usdRate
            (parsedLocalPrice / rate).coerceAtLeast(0.0)
        }

        val isPaidTask = actionType == ActionType.PAID_TASK
        if (includeBanner && !isPaidTask && !isValidHttpsUrl(affiliateUrl)) {
            return Result.failure(IllegalArgumentException("Link must start with https://"))
        }
        val hasValidBannerInputs = if (isPaidTask) {
            productName.isNotBlank() && rewardText.isNotBlank() && advertiserContact.isNotBlank()
        } else {
            productName.isNotBlank() && affiliateUrl.isNotBlank() && isValidHttpsUrl(affiliateUrl)
        }

        val banner = if (includeBanner && hasValidBannerInputs) {
            val formattedUrl = if (isPaidTask) {
                buildAdvertiserContactActionUrl(advertiserContact) ?: ""
            } else {
                affiliateUrl.trim()
            }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = productName.trim(),
                productNameEn = productName.trim(),
                descriptionAr = title.trim(),
                descriptionEn = title.trim(),
                priceUsd = usdPrice,
                url = formattedUrl,
                realClicks = 0,
                productImageRes = null,
                productImageUri = uploadedImageUrl,
                freeClicksLimit = 25,
                rewardText = if (isPaidTask) rewardText.trim() else "",
                rewardType = if (isPaidTask) rewardType else null,
                advertiserContact = if (isPaidTask) advertiserContact.trim() else "",
                promoCode = promoCode.trim().take(40)
            )
        } else {
            null
        }

        val initials = creator?.avatarInitials?.ifBlank {
            handle.removePrefix("@").take(2).uppercase()
        } ?: handle.removePrefix("@").take(2).uppercase().ifBlank { "SR" }

        val cleanTag = tag.trim()
        val publishResult = repository.publishReel(
            creatorUid = currentUid,
            creatorHandle = handle,
            creatorDisplayName = session.displayName.ifBlank { handle },
            creatorInitials = initials,
            creatorAvatarUrl = session.avatarUrl,
            creatorVerified = creator?.isVerified == true,
            title = title,
            onVideoText = onVideoText,
            tag = cleanTag,
            category = inferCategoryFromTag(cleanTag),
            durationSeconds = durationSeconds,
            targetCountry = targetCountry,
            videoUrl = uploadedVideoUrl,
            banner = banner,
            existingUploadTimestamps = uiState.value.uploadTimestampEntries
        )

        return publishResult.map {
            onStageAndProgress(2, 1f)
            _showCreatePostModal.value = false
            _selectedCategory.value = ReelCategory.ALL
            val currentFilter = uiState.value.selectedCountry
            if (currentFilter != TargetCountry.ALL &&
                targetCountry != TargetCountry.ALL &&
                targetCountry != currentFilter
            ) {
                prefs.setCountry(targetCountry)
            }
            _scrollToTopTrigger.update { it + 1 }
        }
    }

    private fun unwrapFirestoreException(err: Throwable): FirebaseFirestoreException? {
        if (err is CancellationException) return null
        return generateSequence(err) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }

    private data class ActiveModalIds(
        val sheetId: String?,
        val commentsId: String?,
        val browserId: String?,
        val adminVideoId: String?,
        val reportVideoId: String?
    )

    private data class FilterSelection(
        val language: AppLanguage,
        val country: TargetCountry,
        val category: ReelCategory,
        val feedTab: ReelsFeedTab
    )

    private data class FilterAndStatus(
        val language: AppLanguage,
        val country: TargetCountry,
        val category: ReelCategory,
        val feedTab: ReelsFeedTab,
        val isLoading: Boolean,
        val errorMessage: String?
    )

    private data class AdminQueuesSnapshot(
        val reports: List<VideoReport>,
        val supportRequests: List<SupportRequest>,
        val managedUsers: List<ManagedUserAccount>,
        val withdrawalRequests: List<WithdrawalRequest>,
        val ratePer1000ViewsUsd: Double,
        val trustedDomains: TrustedDomainsConfig
    )

    private data class ContentSnapshot(
        val videos: List<ReelVideo>,
        val accountsByHandle: Map<String, CreatorAccount>,
        val accountsByUid: Map<String, CreatorAccount>,
        val notifications: List<CreatorNotification>,
        val reports: List<VideoReport>,
        val supportRequests: List<SupportRequest>,
        val managedUsers: List<ManagedUserAccount>,
        val withdrawalRequests: List<WithdrawalRequest>,
        val ratePer1000ViewsUsd: Double,
        val trustedDomains: TrustedDomainsConfig
    )

    private data class ScreenFlags(
        val showCreate: Boolean,
        val showProfile: Boolean,
        val viewedCreatorHandle: String?,
        val isMuted: Boolean,
        val isAdminAccount: Boolean,
        val isAdminMode: Boolean
    )

    private data class FeatureModalFlags(
        val showSearch: Boolean,
        val showPackages: Boolean,
        val showAdminPanel: Boolean,
        val showNotifications: Boolean,
        val showTerms: Boolean,
        val showAuth: Boolean,
        val showEditProfile: Boolean,
        val showWithdraw: Boolean
    )

    private data class ModalSnapshot(
        val sheetVideoId: String?,
        val commentsVideoId: String?,
        val activeComments: List<ReelComment>,
        val browserVideoId: String?,
        val adminVideoId: String?,
        val reportVideoId: String?,
        val showCreate: Boolean,
        val showProfile: Boolean,
        val viewedCreatorHandle: String?,
        val isMuted: Boolean,
        val isAdminAccount: Boolean,
        val isAdminMode: Boolean,
        val showSearch: Boolean,
        val showPackages: Boolean,
        val showAdminPanel: Boolean,
        val showNotifications: Boolean,
        val showTerms: Boolean,
        val showAuth: Boolean,
        val showEditProfile: Boolean,
        val showWithdraw: Boolean,
        val targetScrollVideoId: String?
    )

    private data class GuideModalsPart(
        val activeMainTab: MainFeedTab,
        val activeGuideId: String?,
        val activeGuideBannerSheetId: String?,
        val activeGuideBrowserId: String?,
        val clickedGuideIds: Set<String>
    )

    private data class GuidesSnapshot(
        val guides: List<GuideArticle>,
        val activeMainTab: MainFeedTab,
        val activeGuideId: String?,
        val activeGuideBannerSheetId: String?,
        val activeGuideBrowserId: String?,
        val clickedGuideIds: Set<String>,
        val showPostTypeChooser: Boolean,
        val showCreateGuideModal: Boolean,
        val activeLegalSection: LegalSection
    )

    private data class BaseUiBundle(
        val filterConfig: FilterAndStatus,
        val content: ContentSnapshot,
        val profile: UserPrivateProfile?,
        val modals: ModalSnapshot,
        val scrollTrigger: Int
    )

    private data class DirectChatsSnapshot(
        val myThread: AdminChatThread?,
        val allThreads: List<AdminChatThread>,
        val activeChatUserId: String?,
        val asAdmin: Boolean,
        val messages: List<AdminChatMessage>
    )
}
