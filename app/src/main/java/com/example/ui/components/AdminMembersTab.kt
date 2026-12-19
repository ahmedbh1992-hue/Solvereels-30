package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.localization.AppStrings
import com.example.model.ManagedUserAccount
import com.example.model.deriveAvatarInitials
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen

@Composable
fun AdminMembersTabContent(
    managedUsers: List<ManagedUserAccount>,
    searchQuery: String,
    strings: AppStrings,
    onMakeAdmin: (ManagedUserAccount) -> Unit,
    onRevokeAdmin: (ManagedUserAccount) -> Unit,
    modifier: Modifier = Modifier
) {
    val normalizedQuery = searchQuery.trim().lowercase()

    val filteredUsers = remember(managedUsers, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            managedUsers
        } else {
            managedUsers.filter { user ->
                user.email.lowercase().contains(normalizedQuery) ||
                    user.handle.lowercase().contains(normalizedQuery) ||
                    user.displayName.lowercase().contains(normalizedQuery)
            }
        }
    }

    val activeAdmins = remember(filteredUsers) {
        filteredUsers
            .filter { it.isSuperAdmin || it.isAdmin }
            .sortedWith(compareByDescending<ManagedUserAccount> { it.isSuperAdmin }.thenBy { it.handle })
    }

    val regularMembers = remember(filteredUsers) {
        filteredUsers
            .filter { !it.isSuperAdmin && !it.isAdmin }
            .sortedBy { it.handle.ifBlank { it.email } }
    }

    if (activeAdmins.isEmpty() && regularMembers.isEmpty()) {
        Box(
            modifier = modifier
                .padding(24.dp)
                .testTag("admin_members_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.adminNoMembersMatch,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.testTag("admin_members_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "admins_banner_header") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AmberHighlight.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = AmberHighlight,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.adminAdminsSectionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberHighlight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (activeAdmins.isNotEmpty()) {
            item(key = "active_admins_section_header") {
                SectionHeaderLabel(
                    title = "${strings.adminActiveAdminsHeader} (${activeAdmins.size})",
                    accent = VerifiedGreen
                )
            }

            items(
                items = activeAdmins,
                key = { "active_admin_${it.uid}" }
            ) { user ->
                ManagedUserCard(
                    user = user,
                    strings = strings,
                    onMakeAdmin = { onMakeAdmin(user) },
                    onRevokeAdmin = { onRevokeAdmin(user) }
                )
            }
        }

        if (regularMembers.isNotEmpty()) {
            item(key = "all_members_section_header") {
                SectionHeaderLabel(
                    title = "${strings.adminAllMembersHeader} (${regularMembers.size})",
                    accent = TextSecondary
                )
            }

            items(
                items = regularMembers,
                key = { "member_${it.uid}" }
            ) { user ->
                ManagedUserCard(
                    user = user,
                    strings = strings,
                    onMakeAdmin = { onMakeAdmin(user) },
                    onRevokeAdmin = { onRevokeAdmin(user) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderLabel(
    title: String,
    accent: Color
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = accent,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun ManagedUserCard(
    user: ManagedUserAccount,
    strings: AppStrings,
    onMakeAdmin: () -> Unit,
    onRevokeAdmin: () -> Unit
) {
    val borderColor = when {
        user.isSuperAdmin -> AmberHighlight.copy(alpha = 0.6f)
        user.isAdmin -> VerifiedGreen.copy(alpha = 0.55f)
        else -> BorderSubtle
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_member_card_${user.uid}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (user.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = user.displayName.ifBlank { user.handle },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = deriveAvatarInitials(user.displayName, user.handle),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = user.displayName.ifBlank { user.handle.ifBlank { user.email } },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (user.handle.isNotBlank()) {
                        Text(
                            text = user.handle,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberHighlight,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (user.email.isNotBlank()) {
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (user.isSuperAdmin || user.isAdmin) {
                    val badgeColor = if (user.isSuperAdmin) AmberHighlight else VerifiedGreen
                    val badgeText = if (user.isSuperAdmin) {
                        strings.adminSuperAdminBadge
                    } else {
                        strings.adminSubAdminBadge
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (user.isSuperAdmin) {
                                    Icons.Rounded.Shield
                                } else {
                                    Icons.Rounded.VerifiedUser
                                },
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (!user.isSuperAdmin) {
                if (user.isAdmin) {
                    Button(
                        onClick = onRevokeAdmin,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_revoke_admin_${user.uid}")
                    ) {
                        Text(
                            text = strings.adminRevokeAdminButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = onMakeAdmin,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerifiedGreen,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_make_admin_${user.uid}")
                    ) {
                        Text(
                            text = strings.adminMakeAdminButton,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
