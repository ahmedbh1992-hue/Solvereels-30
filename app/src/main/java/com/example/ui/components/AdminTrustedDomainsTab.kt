package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.localization.badgeFor
import com.example.model.BUILT_IN_APP_DOMAINS
import com.example.model.BUILT_IN_CPA_OFFER_DOMAINS
import com.example.model.BUILT_IN_SITE_DOMAINS
import com.example.model.BUILT_IN_STORE_DOMAINS
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.normalizeTrustedDomainInput
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.ui.theme.VerifiedGreenBg

private val TRUSTED_CATEGORIES = listOf(
    VerificationStatus.VERIFIED_STORE,
    VerificationStatus.VERIFIED_CPA_OFFER,
    VerificationStatus.VERIFIED_APP,
    VerificationStatus.VERIFIED_SITE
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminTrustedDomainsTabContent(
    trustedDomains: TrustedDomainsConfig,
    searchQuery: String,
    strings: AppStrings,
    onAddDomain: (domain: String, category: VerificationStatus) -> Unit,
    onRemoveDomain: (domain: String, category: VerificationStatus) -> Unit,
    onInvalidDomainError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var domainInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VerificationStatus.VERIFIED_STORE) }
    val normalizedQuery = searchQuery.trim().lowercase()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_trusted_domains_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Add New Trusted Domain Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceDark,
                border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_add_domain_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = VerifiedGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.adminDomainsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.adminDomainsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        placeholder = {
                            Text(strings.adminDomainInputPlaceholder, color = TextSecondary)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = MintAccent
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VerifiedGreen,
                            unfocusedBorderColor = BorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = SurfaceElevated,
                            unfocusedContainerColor = SurfaceElevated
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_domain_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TRUSTED_CATEGORIES.forEach { category ->
                            val accent = categoryAccentColor(category)
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = {
                                    Text(
                                        text = strings.badgeFor(category),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = accent
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_domain_cat_${category.name}")
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val clean = normalizeTrustedDomainInput(domainInput)
                            if (clean.isEmpty()) {
                                onInvalidDomainError(strings.adminDomainInvalidError)
                            } else {
                                onAddDomain(clean, selectedCategory)
                                domainInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerifiedGreen,
                            contentColor = Color(0xFF062111)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_add_domain_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = " ${strings.adminDomainAddButton}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Custom Admin-Added Domains Section
        item {
            Text(
                text = "${strings.adminDomainCustomListTitle} (${trustedDomains.totalCustomCount})",
                style = MaterialTheme.typography.titleSmall,
                color = MintAccent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (trustedDomains.totalCustomCount == 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.adminDomainEmptyCustomMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            TRUSTED_CATEGORIES.forEach { category ->
                val list = trustedDomains.domainsFor(category).filter {
                    normalizedQuery.isEmpty() || it.contains(normalizedQuery)
                }
                if (list.isNotEmpty()) {
                    item(key = "custom_${category.name}") {
                        DomainCategoryCard(
                            title = strings.badgeFor(category),
                            accent = categoryAccentColor(category),
                            domains = list,
                            removable = true,
                            onRemove = { domain -> onRemoveDomain(domain, category) }
                        )
                    }
                }
            }
        }

        // Built-In Trusted Domains Read-Only Summary
        item {
            HorizontalDivider(
                color = BorderSubtle,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(
                text = strings.adminDomainBuiltInListTitle,
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
        }

        val builtIns = listOf(
            VerificationStatus.VERIFIED_STORE to BUILT_IN_STORE_DOMAINS,
            VerificationStatus.VERIFIED_CPA_OFFER to BUILT_IN_CPA_OFFER_DOMAINS,
            VerificationStatus.VERIFIED_APP to BUILT_IN_APP_DOMAINS,
            VerificationStatus.VERIFIED_SITE to BUILT_IN_SITE_DOMAINS
        )
        builtIns.forEach { (category, domains) ->
            val filtered = domains.filter { normalizedQuery.isEmpty() || it.contains(normalizedQuery) }
            if (filtered.isNotEmpty()) {
                item(key = "builtin_${category.name}") {
                    DomainCategoryCard(
                        title = strings.badgeFor(category),
                        accent = categoryAccentColor(category),
                        domains = filtered,
                        removable = false,
                        onRemove = {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DomainCategoryCard(
    title: String,
    accent: Color,
    domains: List<String>,
    removable: Boolean,
    onRemove: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$title (${domains.size})",
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                domains.forEach { domain ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (removable) VerifiedGreenBg else SurfaceElevated,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(
                                start = 10.dp,
                                end = if (removable) 0.dp else 10.dp,
                                top = if (removable) 0.dp else 6.dp,
                                bottom = if (removable) 0.dp else 6.dp
                            )
                        ) {
                            Text(
                                text = domain,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            if (removable) {
                                IconButton(
                                    onClick = { onRemove(domain) },
                                    modifier = Modifier.testTag("admin_remove_domain_$domain")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = domain,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun categoryAccentColor(status: VerificationStatus): Color = when (status) {
    VerificationStatus.VERIFIED_STORE -> VerifiedGreen
    VerificationStatus.VERIFIED_CPA_OFFER -> AmberHighlight
    VerificationStatus.VERIFIED_APP -> MintAccent
    VerificationStatus.VERIFIED_SITE -> CoralPrimary
    VerificationStatus.EXTERNAL_LINK -> TextSecondary
    VerificationStatus.INVALID_PROTOCOL -> ErrorRed
}
