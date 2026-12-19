package com.example.ui.components

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ToggleOff
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.AdminChatThread
import com.example.model.AppLanguage
import com.example.model.CreatorAccount
import com.example.model.DEFAULT_RATE_PER_1000_VIEWS_USD
import com.example.model.ManagedUserAccount
import com.example.model.ReelVideo
import com.example.model.ReportReason
import com.example.model.SupportRequest
import com.example.model.SupportRequestStatus
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.VideoReport
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.model.isFreeQuotaExhausted
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminQuickControlSheet(
    video: ReelVideo,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onToggleBanner: () -> Unit,
    onToggleManualVerify: () -> Unit,
    onTogglePin: () -> Unit,
    onDeleteVideo: () -> Unit,
    onBanCreator: () -> Unit,
    onOpenCreditsPanel: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val banner = video.affiliateBanner

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceDark,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("admin_quick_control_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = AmberHighlight,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.adminQuickControlsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("admin_sheet_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = TextSecondary
                    )
                }
            }

            Text(
                text = "${video.creatorHandle} • ${video.localizedTitle(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = BorderSubtle)

            if (banner != null) {
                AdminActionRow(
                    icon = if (banner.isEnabledByAdmin) Icons.Rounded.ToggleOff else Icons.Rounded.ToggleOn,
                    label = if (banner.isEnabledByAdmin) {
                        strings.adminBannerDisableAction
                    } else {
                        strings.adminBannerEnableAction
                    },
                    tint = if (banner.isEnabledByAdmin) AmberHighlight else VerifiedGreen,
                    testTag = "admin_toggle_banner_action",
                    onClick = onToggleBanner
                )

                AdminActionRow(
                    icon = Icons.Rounded.Verified,
                    label = if (banner.isManuallyVerifiedStore) {
                        strings.adminRevokeVerifiedAction
                    } else {
                        strings.adminGrantVerifiedAction
                    },
                    tint = VerifiedGreen,
                    testTag = "admin_toggle_verify_action",
                    onClick = onToggleManualVerify
                )
            }

            AdminActionRow(
                icon = Icons.Rounded.PushPin,
                label = if (video.isPinned) strings.adminUnpinVideoAction else strings.adminPinVideoAction,
                tint = MintAccent,
                testTag = "admin_toggle_pin_action",
                onClick = onTogglePin
            )

            AdminActionRow(
                icon = Icons.Rounded.DeleteForever,
                label = strings.adminDeleteVideoAction,
                tint = ErrorRed,
                testTag = "admin_delete_video_action",
                onClick = onDeleteVideo
            )

            AdminActionRow(
                icon = Icons.Rounded.Block,
                label = strings.adminBanCreatorAction,
                tint = ErrorRed,
                testTag = "admin_ban_creator_action",
                onClick = onBanCreator
            )

            HorizontalDivider(color = BorderSubtle)

            AdminActionRow(
                icon = Icons.Rounded.Bolt,
                label = strings.adminOpenCreditsPanelAction,
                tint = AmberHighlight,
                testTag = "admin_open_credits_panel_action",
                onClick = onOpenCreditsPanel
            )
        }
    }
}

@Composable
private fun AdminActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private enum class AdminPanelTab {
    CHATS,
    TOPUP_REQUESTS,
    WITHDRAWALS,
    LIMIT_REACHED,
    REPORTS,
    CREATORS,
    DOMAINS,
    ADMINS
}

private data class ReportedVideoGroup(
    val video: ReelVideo,
    val reports: List<VideoReport>,
    val reasonCounts: Map<ReportReason, Int>
)

@Composable
fun AdminCreditsPanelModal(
    allVideos: List<ReelVideo>,
    reports: List<VideoReport>,
    supportRequests: List<SupportRequest>,
    withdrawalRequests: List<WithdrawalRequest> = emptyList(),
    ratePer1000ViewsUsd: Double = DEFAULT_RATE_PER_1000_VIEWS_USD,
    trustedDomains: TrustedDomainsConfig = TrustedDomainsConfig(),
    creatorAccounts: Map<String, CreatorAccount>,
    creatorAccountsByUid: Map<String, CreatorAccount>,
    isSuperAdmin: Boolean,
    managedUsers: List<ManagedUserAccount>,
    adminChatThreads: List<AdminChatThread> = emptyList(),
    unreadAdminChatsCount: Int = 0,
    language: AppLanguage,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onOpenAdminChat: (targetUserId: String) -> Unit = {},
    onAddCredits: (String, Int) -> Unit,
    onToggleVip: (String) -> Unit,
    onUnbanCreator: (String) -> Unit,
    onRechargeAndReactivate: (String, String) -> Unit,
    onDeleteReportedVideo: (String) -> Unit,
    onBanReportedCreator: (String, String) -> Unit,
    onDismissReportsAndRestore: (String) -> Unit,
    onFulfillRequestCredits: (requestId: String, creatorUid: String, creatorHandle: String, amount: Int) -> Unit,
    onFulfillRequestVip: (requestId: String, creatorUid: String, creatorHandle: String) -> Unit,
    onReplyToSupportRequest: (requestId: String, creatorUid: String, creatorHandle: String, replyText: String) -> Unit,
    onToggleUserAdmin: (targetUid: String, targetEmail: String, label: String, makeAdmin: Boolean) -> Unit,
    onSaveViewsRate: (Double) -> Unit = {},
    onAddTrustedDomain: (String, VerificationStatus) -> Unit = { _, _ -> },
    onRemoveTrustedDomain: (String, VerificationStatus) -> Unit = { _, _ -> },
    onUploadTransferProofSuspend: suspend (Context, String, (Float) -> Unit) -> Result<String> = { _, _, _ ->
        Result.failure(UnsupportedOperationException())
    },
    onConfirmWithdrawalPayoutSuspend: suspend (
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentProofImageUrl: String
    ) -> Result<Unit> = { _, _, _, _, _ -> Result.failure(UnsupportedOperationException()) },
    onAdminReplySentNotice: () -> Unit,
    onAdminPayoutConfirmedNotice: () -> Unit = {},
    onAdminRateErrorNotice: (String) -> Unit = {},
    onCopiedNotice: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var previewReceiptUrl by remember { mutableStateOf<String?>(null) }

    val activeAdminsCount = remember(managedUsers) {
        managedUsers.count { it.isSuperAdmin || it.isAdmin }
    }

    val exhaustedVideos = remember(allVideos, creatorAccounts) {
        allVideos.filter { video ->
            isFreeQuotaExhausted(video, creatorAccounts[video.creatorHandle])
        }
    }

    val reportedGroups = remember(allVideos, reports) {
        allVideos.mapNotNull { video ->
            val videoReports = reports.filter { it.videoId == video.id }
            if (videoReports.isEmpty() && !video.isUnderReview) {
                null
            } else {
                ReportedVideoGroup(
                    video = video,
                    reports = videoReports,
                    reasonCounts = videoReports.groupingBy { it.reason }.eachCount()
                )
            }
        }.sortedByDescending { it.reports.size }
    }

    val pendingRequestsCount = remember(supportRequests) {
        supportRequests.count { it.status == SupportRequestStatus.PENDING }
    }

    val pendingWithdrawalsCount = remember(withdrawalRequests) {
        withdrawalRequests.count { it.status == WithdrawalStatus.PENDING }
    }

    var activeTab by remember {
        mutableStateOf(
            when {
                unreadAdminChatsCount > 0 -> AdminPanelTab.CHATS
                pendingWithdrawalsCount > 0 -> AdminPanelTab.WITHDRAWALS
                pendingRequestsCount > 0 -> AdminPanelTab.TOPUP_REQUESTS
                reportedGroups.isNotEmpty() -> AdminPanelTab.REPORTS
                exhaustedVideos.isNotEmpty() -> AdminPanelTab.LIMIT_REACHED
                else -> AdminPanelTab.CHATS
            }
        )
    }

    BackHandler(onBack = onDismiss)

    val creatorHandles = remember(allVideos, creatorAccounts) {
        (allVideos.map { it.creatorHandle } + creatorAccounts.keys)
            .filter { it.isNotBlank() }
            .distinct()
    }

    val normalizedQuery = searchQuery.trim().lowercase()

    val filteredHandles = remember(creatorHandles, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            creatorHandles
        } else {
            creatorHandles.filter { it.lowercase().contains(normalizedQuery) }
        }
    }

    val filteredExhaustedVideos = remember(exhaustedVideos, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            exhaustedVideos
        } else {
            exhaustedVideos.filter { video ->
                video.creatorHandle.lowercase().contains(normalizedQuery) ||
                    video.titleAr.lowercase().contains(normalizedQuery) ||
                    video.titleEn.lowercase().contains(normalizedQuery) ||
                    (video.affiliateBanner?.productNameAr?.lowercase()?.contains(normalizedQuery) == true) ||
                    (video.affiliateBanner?.productNameEn?.lowercase()?.contains(normalizedQuery) == true)
            }
        }
    }

    val filteredReportedGroups = remember(reportedGroups, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            reportedGroups
        } else {
            reportedGroups.filter { group ->
                group.video.creatorHandle.lowercase().contains(normalizedQuery) ||
                    group.video.titleAr.lowercase().contains(normalizedQuery) ||
                    group.video.titleEn.lowercase().contains(normalizedQuery)
            }
        }
    }

    val filteredSupportRequests = remember(supportRequests, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            supportRequests
        } else {
            supportRequests.filter { req ->
                req.creatorHandle.lowercase().contains(normalizedQuery) ||
                    req.message.lowercase().contains(normalizedQuery) ||
                    req.packageTitleAr.lowercase().contains(normalizedQuery) ||
                    req.packageTitleEn.lowercase().contains(normalizedQuery)
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_credits_panel_modal"),
        color = ObsidianBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("admin_panel_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeLabel,
                        tint = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = AmberHighlight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.adminCreditsPanelTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(48.dp))
            }

            // Admin Panel Tabs: Top-up Requests | Reports | Limit Reached (25 Clicks) | Creator Credits
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.CHATS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.CHATS) {
                            CoralPrimary.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.CHATS) CoralPrimary else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_chats")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    strings.adminTabChatsFormat,
                                    adminChatThreads.size
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeTab == AdminPanelTab.CHATS) CoralPrimary else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            if (unreadAdminChatsCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = CoralPrimary,
                                    modifier = Modifier.testTag("admin_tab_chats_unread_badge")
                                ) {
                                    Text(
                                        text = unreadAdminChatsCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.TOPUP_REQUESTS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.TOPUP_REQUESTS) {
                            MintAccent.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.TOPUP_REQUESTS) MintAccent else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_topup_requests")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabTopupRequestsFormat,
                                supportRequests.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.TOPUP_REQUESTS) MintAccent else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.WITHDRAWALS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.WITHDRAWALS) {
                            AmberHighlight.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.WITHDRAWALS) AmberHighlight else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_withdrawals")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabWithdrawalsFormat,
                                withdrawalRequests.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.WITHDRAWALS) AmberHighlight else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.REPORTS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.REPORTS) {
                            CoralPrimary.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.REPORTS) CoralPrimary else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_reports")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabReportsFormat,
                                reportedGroups.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.REPORTS) CoralPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.LIMIT_REACHED },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.LIMIT_REACHED) {
                            ErrorRed.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.LIMIT_REACHED) ErrorRed else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_limit_reached")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabLimitReachedFormat,
                                exhaustedVideos.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.LIMIT_REACHED) ErrorRed else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.CREATORS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.CREATORS) {
                            AmberHighlight.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.CREATORS) AmberHighlight else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_creators")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabCreatorsFormat,
                                creatorHandles.size
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.CREATORS) AmberHighlight else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                item {
                    Surface(
                        onClick = { activeTab = AdminPanelTab.DOMAINS },
                        shape = RoundedCornerShape(14.dp),
                        color = if (activeTab == AdminPanelTab.DOMAINS) {
                            MintAccent.copy(alpha = 0.2f)
                        } else {
                            SurfaceDark
                        },
                        border = BorderStroke(
                            1.dp,
                            if (activeTab == AdminPanelTab.DOMAINS) MintAccent else BorderSubtle
                        ),
                        modifier = Modifier.testTag("admin_tab_domains")
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.adminTabDomainsFormat,
                                trustedDomains.totalCustomCount
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == AdminPanelTab.DOMAINS) MintAccent else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }

                if (isSuperAdmin) {
                    item {
                        Surface(
                            onClick = { activeTab = AdminPanelTab.ADMINS },
                            shape = RoundedCornerShape(14.dp),
                            color = if (activeTab == AdminPanelTab.ADMINS) {
                                VerifiedGreen.copy(alpha = 0.2f)
                            } else {
                                SurfaceDark
                            },
                            border = BorderStroke(
                                1.dp,
                                if (activeTab == AdminPanelTab.ADMINS) VerifiedGreen else BorderSubtle
                            ),
                            modifier = Modifier.testTag("admin_tab_admins")
                        ) {
                            Text(
                                text = String.format(
                                    java.util.Locale.US,
                                    strings.adminTabAdminsFormat,
                                    activeAdminsCount
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeTab == AdminPanelTab.ADMINS) VerifiedGreen else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = when (activeTab) {
                            AdminPanelTab.CHATS -> strings.adminSearchChatMemberPlaceholder
                            AdminPanelTab.ADMINS -> strings.adminSearchUsersPlaceholder
                            AdminPanelTab.WITHDRAWALS -> strings.adminSearchWithdrawalPlaceholder
                            else -> strings.adminSearchCreatorPlaceholder
                        },
                        color = TextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = AmberHighlight
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberHighlight,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp)
                    .testTag("admin_search_creator_input")
            )

            when (activeTab) {
                AdminPanelTab.CHATS -> {
                    AdminChatsInboxTabContent(
                        chatThreads = adminChatThreads,
                        creatorAccountsByUid = creatorAccountsByUid,
                        managedUsers = managedUsers,
                        searchQuery = searchQuery,
                        language = language,
                        strings = strings,
                        onOpenChat = onOpenAdminChat,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                AdminPanelTab.TOPUP_REQUESTS -> {
                    if (filteredSupportRequests.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.adminNoSupportRequests,
                                style = MaterialTheme.typography.bodyLarge,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("admin_support_requests_list"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredSupportRequests,
                                key = { it.id }
                            ) { req ->
                                val creatorAccount = creatorAccountsByUid[req.creatorUid]
                                    ?: creatorAccounts[req.creatorHandle]
                                SupportRequestAdminCard(
                                    request = req,
                                    creatorAccount = creatorAccount,
                                    language = language,
                                    strings = strings,
                                    onPreviewReceipt = { url -> previewReceiptUrl = url },
                                    onAdd200 = {
                                        onFulfillRequestCredits(req.id, req.creatorUid, req.creatorHandle, 200)
                                    },
                                    onAdd1000 = {
                                        onFulfillRequestCredits(req.id, req.creatorUid, req.creatorHandle, 1000)
                                    },
                                    onActivateVip = {
                                        onFulfillRequestVip(req.id, req.creatorUid, req.creatorHandle)
                                    },
                                    onApplyCustomCredits = { customAmount ->
                                        onFulfillRequestCredits(req.id, req.creatorUid, req.creatorHandle, customAmount)
                                    },
                                    onSendReply = { replyText ->
                                        onReplyToSupportRequest(req.id, req.creatorUid, req.creatorHandle, replyText)
                                        onAdminReplySentNotice()
                                    }
                                )
                            }
                        }
                    }
                }

                AdminPanelTab.WITHDRAWALS -> {
                    AdminWithdrawalsTabContent(
                        withdrawalRequests = withdrawalRequests,
                        ratePer1000ViewsUsd = ratePer1000ViewsUsd,
                        searchQuery = searchQuery,
                        language = language,
                        strings = strings,
                        onSaveViewsRate = onSaveViewsRate,
                        onUploadTransferProofSuspend = onUploadTransferProofSuspend,
                        onConfirmWithdrawalPayoutSuspend = onConfirmWithdrawalPayoutSuspend,
                        onPreviewImage = { url -> previewReceiptUrl = url },
                        onPayoutConfirmedNotice = onAdminPayoutConfirmedNotice,
                        onRateInvalidError = onAdminRateErrorNotice,
                        onCopiedNotice = onCopiedNotice,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                AdminPanelTab.REPORTS -> {
                    if (filteredReportedGroups.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.adminNoReportsMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("admin_reports_list"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredReportedGroups,
                                key = { it.video.id }
                            ) { group ->
                                ReportedVideoAdminCard(
                                    group = group,
                                    language = language,
                                    strings = strings,
                                    onDeleteVideo = { onDeleteReportedVideo(group.video.id) },
                                    onBanCreator = {
                                        onBanReportedCreator(group.video.id, group.video.creatorHandle)
                                    },
                                    onDismissAndRestore = {
                                        onDismissReportsAndRestore(group.video.id)
                                    }
                                )
                            }
                        }
                    }
                }

                AdminPanelTab.LIMIT_REACHED -> {
                    if (filteredExhaustedVideos.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.adminNoExhaustedVideos,
                                style = MaterialTheme.typography.bodyLarge,
                                color = VerifiedGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("admin_exhausted_videos_list"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = filteredExhaustedVideos,
                                key = { it.id }
                            ) { video ->
                                ExhaustedVideoAdminCard(
                                    video = video,
                                    language = language,
                                    strings = strings,
                                    onRechargeAndReactivate = {
                                        onRechargeAndReactivate(video.id, video.creatorHandle)
                                    }
                                )
                            }
                        }
                    }
                }

                AdminPanelTab.CREATORS -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("admin_creators_list"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = filteredHandles,
                            key = { it }
                        ) { handle ->
                            val account = creatorAccounts[handle] ?: CreatorAccount(handle = handle)
                            val userVideos = allVideos.filter { it.creatorHandle == handle }
                            val hasExhaustedBanner = userVideos.any { isFreeQuotaExhausted(it, account) }

                            AdminCreatorCreditCard(
                                handle = handle,
                                account = account,
                                videosCount = userVideos.size,
                                hasExhaustedBanner = hasExhaustedBanner,
                                strings = strings,
                                onAdd200 = { onAddCredits(handle, 200) },
                                onAdd1000 = { onAddCredits(handle, 1000) },
                                onToggleVip = { onToggleVip(handle) },
                                onUnban = { onUnbanCreator(handle) }
                            )
                        }
                    }
                }

                AdminPanelTab.DOMAINS -> {
                    AdminTrustedDomainsTabContent(
                        trustedDomains = trustedDomains,
                        searchQuery = searchQuery,
                        strings = strings,
                        onAddDomain = onAddTrustedDomain,
                        onRemoveDomain = onRemoveTrustedDomain,
                        onInvalidDomainError = onAdminRateErrorNotice,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                AdminPanelTab.ADMINS -> {
                    if (isSuperAdmin) {
                        AdminMembersTabContent(
                            managedUsers = managedUsers,
                            searchQuery = searchQuery,
                            strings = strings,
                            onMakeAdmin = { user ->
                                val label = user.handle.ifBlank { user.email }
                                onToggleUserAdmin(user.uid, user.email, label, true)
                            },
                            onRevokeAdmin = { user ->
                                val label = user.handle.ifBlank { user.email }
                                onToggleUserAdmin(user.uid, user.email, label, false)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    val receiptZoomUrl = previewReceiptUrl
    if (!receiptZoomUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = { previewReceiptUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE000000))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = receiptZoomUrl,
                    contentDescription = strings.receiptImagePreviewTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                )
                IconButton(
                    onClick = { previewReceiptUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .testTag("admin_receipt_preview_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.closeLabel,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportRequestAdminCard(
    request: SupportRequest,
    creatorAccount: CreatorAccount?,
    language: AppLanguage,
    strings: AppStrings,
    onPreviewReceipt: (String) -> Unit,
    onAdd200: () -> Unit,
    onAdd1000: () -> Unit,
    onActivateVip: () -> Unit,
    onApplyCustomCredits: (Int) -> Unit,
    onSendReply: (String) -> Unit
) {
    var customCreditsInput by remember(request.id) { mutableStateOf("") }
    var isReplyExpanded by remember(request.id) { mutableStateOf(false) }
    var replyText by remember(request.id) { mutableStateOf("") }

    val (statusLabel, statusColor) = when (request.status) {
        SupportRequestStatus.PENDING -> strings.supportStatusPending to AmberHighlight
        SupportRequestStatus.REPLIED -> strings.supportStatusReplied to MintAccent
        SupportRequestStatus.FULFILLED -> strings.supportStatusFulfilled to VerifiedGreen
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(
            1.dp,
            if (request.status == SupportRequestStatus.PENDING) AmberHighlight.copy(alpha = 0.6f)
            else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_support_request_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Creator Handle + Timestamp + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = request.creatorHandle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = request.localizedTimestamp(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Package + Current Balance Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CoralPrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${request.localizedPackageTitle(language)} • ${request.packagePriceLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                val balanceText = if (creatorAccount?.isVip == true) {
                    "VIP"
                } else {
                    "${creatorAccount?.paidClicksBalance ?: 0}"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceElevated
                ) {
                    Text(
                        text = "⚡ $balanceText",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (creatorAccount?.isVip == true) AmberHighlight else TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Creator Message
            if (request.message.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = request.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Uploaded Receipt Photo Thumbnail (clickable to zoom)
            if (request.receiptImageUrl.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPreviewReceipt(request.receiptImageUrl) }
                        .testTag("admin_request_receipt_image_${request.id}")
                ) {
                    Box {
                        AsyncImage(
                            model = request.receiptImageUrl,
                            contentDescription = strings.receiptImagePreviewTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xCC0D0F16),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = MintAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.receiptImagePreviewTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Latest Admin reply preview if already replied
            if (request.adminReply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MintAccent.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = strings.adminLatestReplyLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = request.adminReply,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Quick Activation Buttons (+200, +1000, VIP)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onAdd200,
                    shape = RoundedCornerShape(12.dp),
                    color = MintAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_request_add_200_${request.id}")
                ) {
                    Text(
                        text = strings.adminAdd200Button,
                        style = MaterialTheme.typography.labelMedium,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = onAdd1000,
                    shape = RoundedCornerShape(12.dp),
                    color = CoralPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_request_add_1000_${request.id}")
                ) {
                    Text(
                        text = strings.adminAdd1000Button,
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = onActivateVip,
                    shape = RoundedCornerShape(12.dp),
                    color = AmberHighlight.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_request_vip_${request.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.adminActivateVipButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Custom Credits Amount Input + Apply Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customCreditsInput,
                    onValueChange = { raw ->
                        customCreditsInput = raw.filter { it.isDigit() }.take(6)
                    },
                    placeholder = {
                        Text(strings.adminCustomCreditsPlaceholder, color = TextSecondary)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_request_custom_input_${request.id}")
                )

                val parsedCustom = customCreditsInput.toIntOrNull() ?: 0
                Button(
                    onClick = {
                        if (parsedCustom > 0) {
                            onApplyCustomCredits(parsedCustom)
                            customCreditsInput = ""
                        }
                    },
                    enabled = parsedCustom > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerifiedGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("admin_request_custom_apply_${request.id}")
                ) {
                    Text(
                        text = strings.adminApplyCustomCreditsButton,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Send Text Reply to Creator Notifications
            OutlinedButton(
                onClick = { isReplyExpanded = !isReplyExpanded },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_toggle_reply_${request.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.adminSendTextReplyButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isReplyExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it.take(800) },
                        placeholder = {
                            Text(strings.adminReplyPlaceholder, color = TextSecondary)
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintAccent,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reply_input_${request.id}")
                    )

                    Button(
                        onClick = {
                            val clean = replyText.trim()
                            if (clean.isNotEmpty()) {
                                onSendReply(clean)
                                replyText = ""
                                isReplyExpanded = false
                            }
                        },
                        enabled = replyText.trim().isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintAccent,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_send_reply_button_${request.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.adminSendReplyConfirmButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportedVideoAdminCard(
    group: ReportedVideoGroup,
    language: AppLanguage,
    strings: AppStrings,
    onDeleteVideo: () -> Unit,
    onBanCreator: () -> Unit,
    onDismissAndRestore: () -> Unit
) {
    val video = group.video
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(
            1.dp,
            if (video.isUnderReview) ErrorRed.copy(alpha = 0.7f) else CoralPrimary.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_reported_video_card_${video.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = video.creatorHandle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MintAccent,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ErrorRed.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = String.format(
                            java.util.Locale.US,
                            strings.adminReportsCountFormat,
                            group.reports.size
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (video.isUnderReview) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberHighlight.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = strings.adminAutoHiddenReviewBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberHighlight,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = video.localizedTitle(language),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Breakdown of reasons
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                group.reasonCounts.forEach { (reason, count) ->
                    Text(
                        text = "${reason.localizedLabel(language)} ($count)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // 3 Quick Moderation Actions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDismissAndRestore,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerifiedGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_report_restore_${video.id}")
                ) {
                    Text(
                        text = strings.adminReportDismissRestoreButton,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDeleteVideo,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CoralPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_report_delete_${video.id}")
                    ) {
                        Text(
                            text = strings.adminReportDeleteVideoButton,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onBanCreator,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("admin_report_ban_${video.id}")
                    ) {
                        Text(
                            text = strings.adminReportBanUserButton,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExhaustedVideoAdminCard(
    video: ReelVideo,
    language: AppLanguage,
    strings: AppStrings,
    onRechargeAndReactivate: () -> Unit
) {
    val banner = video.affiliateBanner ?: return
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_exhausted_video_card_${video.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = video.creatorHandle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MintAccent,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ErrorRed.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${banner.realClicks}/${banner.freeClicksLimit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = video.localizedTitle(language),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${banner.actionType.emoji} ${banner.localizedProductName(language)}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberHighlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onRechargeAndReactivate,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerifiedGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_recharge_reactivate_${video.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.adminRechargeReactivateButton,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AdminCreatorCreditCard(
    handle: String,
    account: CreatorAccount,
    videosCount: Int,
    hasExhaustedBanner: Boolean,
    strings: AppStrings,
    onAdd200: () -> Unit,
    onAdd1000: () -> Unit,
    onToggleVip: () -> Unit,
    onUnban: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(
            1.dp,
            if (hasExhaustedBanner) ErrorRed.copy(alpha = 0.5f)
            else if (account.isVip) AmberHighlight.copy(alpha = 0.5f)
            else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_creator_card_$handle")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CoralPrimary, AmberHighlight))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = handle.removePrefix("@").take(2).uppercase().ifEmpty { "CR" },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = handle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                strings.creatorReelsCountFormat,
                                videosCount
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = if (account.isVip) {
                            strings.creatorBalanceVipLabel
                        } else {
                            String.format(
                                java.util.Locale.US,
                                strings.creatorBalanceClicksFormat,
                                account.paidClicksBalance
                            )
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (account.isVip) AmberHighlight else MintAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (account.isBanned) {
                    OutlinedButton(
                        onClick = onUnban,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VerifiedGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = VerifiedGreen),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = strings.adminUnbanCreatorButton,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (hasExhaustedBanner) {
                Text(
                    text = strings.freeQuotaExhaustedAlert,
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed
                )
            }

            // Quick Top-Up Buttons (+200, +1000, VIP)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onAdd200,
                    shape = RoundedCornerShape(12.dp),
                    color = MintAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_add_200_$handle")
                ) {
                    Text(
                        text = strings.adminAdd200Button,
                        style = MaterialTheme.typography.labelMedium,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = onAdd1000,
                    shape = RoundedCornerShape(12.dp),
                    color = CoralPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_add_1000_$handle")
                ) {
                    Text(
                        text = strings.adminAdd1000Button,
                        style = MaterialTheme.typography.labelMedium,
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                    )
                }

                Surface(
                    onClick = onToggleVip,
                    shape = RoundedCornerShape(12.dp),
                    color = if (account.isVip) AmberHighlight.copy(alpha = 0.28f) else SurfaceElevated,
                    border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_vip_$handle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = AmberHighlight,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.adminActivateVipButton,
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
