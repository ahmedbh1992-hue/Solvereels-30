package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.localization.AppStrings
import com.example.model.LEGAL_CONTACT_EMAIL
import com.example.model.LegalSection
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalLinksFooter(
    strings: AppStrings,
    onOpenSection: (LegalSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HorizontalDivider(color = BorderSubtle)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            TextButton(
                onClick = { onOpenSection(LegalSection.PRIVACY_POLICY) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("legal_link_privacy")
            ) {
                Text(
                    text = strings.legalPrivacyLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = { onOpenSection(LegalSection.TERMS_OF_SERVICE) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("legal_link_terms")
            ) {
                Text(
                    text = strings.legalTermsLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(
                onClick = { onOpenSection(LegalSection.AFFILIATE_DISCLAIMER) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("legal_link_disclaimer")
            ) {
                Text(
                    text = strings.legalDisclaimerLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = "${strings.appTitle} • $LEGAL_CONTACT_EMAIL",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TermsAndPrivacyModal(
    strings: AppStrings,
    initialSection: LegalSection = LegalSection.PRIVACY_POLICY,
    onDismiss: () -> Unit,
    onCopiedNotice: (String) -> Unit = {}
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val context = LocalContext.current

    LaunchedEffect(initialSection) {
        activeSection = initialSection
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("terms_privacy_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MintAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.legalPlatformSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("terms_close_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.closeLabel,
                            tint = TextSecondary
                        )
                    }
                }

                // 3 Legal Policy Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LegalSectionTabChip(
                        label = strings.legalPrivacyLink,
                        selected = activeSection == LegalSection.PRIVACY_POLICY,
                        accent = MintAccent,
                        tag = "legal_tab_privacy",
                        onClick = { activeSection = LegalSection.PRIVACY_POLICY },
                        modifier = Modifier.weight(1f)
                    )
                    LegalSectionTabChip(
                        label = strings.legalTermsLink,
                        selected = activeSection == LegalSection.TERMS_OF_SERVICE,
                        accent = CoralPrimary,
                        tag = "legal_tab_terms",
                        onClick = { activeSection = LegalSection.TERMS_OF_SERVICE },
                        modifier = Modifier.weight(1f)
                    )
                    LegalSectionTabChip(
                        label = strings.legalDisclaimerLink,
                        selected = activeSection == LegalSection.AFFILIATE_DISCLAIMER,
                        accent = AmberHighlight,
                        tag = "legal_tab_disclaimer",
                        onClick = { activeSection = LegalSection.AFFILIATE_DISCLAIMER },
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeSection) {
                        LegalSection.PRIVACY_POLICY -> {
                            Text(
                                text = strings.legalPrivacyIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.PrivacyTip,
                                accent = MintAccent,
                                title = strings.legalPrivacyCookiesTitle,
                                body = strings.legalPrivacyCookiesBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.VerifiedUser,
                                accent = CoralPrimary,
                                title = strings.legalPrivacyDataTitle,
                                body = strings.legalPrivacyDataBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Policy,
                                accent = AmberHighlight,
                                title = strings.legalPrivacyRightsTitle,
                                body = strings.legalPrivacyRightsBody
                            )
                        }

                        LegalSection.TERMS_OF_SERVICE -> {
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Gavel,
                                accent = CoralPrimary,
                                title = strings.legalTermsProhibitedTitle,
                                body = strings.legalTermsProhibitedBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Shield,
                                accent = MintAccent,
                                title = strings.legalTermsModerationTitle,
                                body = strings.legalTermsModerationBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.VerifiedUser,
                                accent = AmberHighlight,
                                title = strings.legalTermsCreatorsTitle,
                                body = strings.legalTermsCreatorsBody
                            )
                        }

                        LegalSection.AFFILIATE_DISCLAIMER -> {
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Campaign,
                                accent = AmberHighlight,
                                title = strings.legalDisclaimerAffiliateTitle,
                                body = strings.legalDisclaimerAffiliateBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Public,
                                accent = CoralPrimary,
                                title = strings.legalDisclaimerThirdPartyTitle,
                                body = strings.legalDisclaimerThirdPartyBody
                            )
                            TermsPolicySectionCard(
                                icon = Icons.Rounded.Email,
                                accent = MintAccent,
                                title = strings.legalDisclaimerAdsTitle,
                                body = strings.legalDisclaimerAdsBody
                            )
                        }
                    }

                    // Official Contact Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = MintAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.legalOfficialEmailLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = LEGAL_CONTACT_EMAIL,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cb?.setPrimaryClip(ClipData.newPlainText("email", LEGAL_CONTACT_EMAIL))
                                    onCopiedNotice(
                                        String.format(
                                            java.util.Locale.US,
                                            strings.copiedToastFormat,
                                            LEGAL_CONTACT_EMAIL
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("legal_copy_email_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.copyLabel,
                                    tint = MintAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:$LEGAL_CONTACT_EMAIL")
                                            putExtra(Intent.EXTRA_SUBJECT, "SolveReels Legal / Support")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier.testTag("legal_email_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = strings.legalOfficialEmailLabel,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoralPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("terms_close_button")
                ) {
                    Text(
                        text = strings.closeLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalSectionTabChip(
    label: String,
    selected: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.2f) else SurfaceElevated,
        border = BorderStroke(1.dp, if (selected) accent else BorderSubtle),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TermsPolicySectionCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}
