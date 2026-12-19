package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.ReelCategory
import com.example.model.ReelsFeedTab
import com.example.model.TargetCountry
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TopControlBar(
    language: AppLanguage,
    selectedCountry: TargetCountry,
    selectedCategory: ReelCategory,
    strings: AppStrings,
    onToggleLanguage: () -> Unit,
    onSelectCountry: (TargetCountry) -> Unit,
    onSelectCategory: (ReelCategory) -> Unit,
    onOpenSearch: () -> Unit,
    onShareApp: () -> Unit = {},
    showCategoriesBar: Boolean = true,
    activeReelsFeedTab: ReelsFeedTab = ReelsFeedTab.FOR_YOU,
    followingCount: Int = 0,
    onSelectReelsFeedTab: (ReelsFeedTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var countryMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xE0090B10),
                        Color(0x88090B10),
                        Color.Transparent
                    )
                )
            )
            .statusBarsPadding()
            .padding(top = 10.dp, bottom = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                val isCompactWidth = maxWidth < 400.dp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Brand emblem
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("brand_logo")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompactWidth) 30.dp else 34.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(CoralPrimary, MintAccent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = strings.appTitle,
                                tint = Color.White,
                                modifier = Modifier.size(if (isCompactWidth) 18.dp else 20.dp)
                            )
                        }
                        Text(
                            text = strings.appTitle,
                            style = if (isCompactWidth) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.titleLarge
                            },
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Search + Share App + Country Targeting + Language Switcher
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactWidth) 2.dp else 6.dp)
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("top_search_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SurfaceGlass,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = strings.searchButtonLabel,
                                        tint = TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onShareApp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("top_share_app_button")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = SurfaceGlass,
                                border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = strings.shareAppIconDesc,
                                        tint = CoralPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Surface(
                                onClick = { countryMenuExpanded = true },
                                shape = RoundedCornerShape(24.dp),
                                color = SurfaceGlass,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.testTag("country_selector_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(
                                            horizontal = if (isCompactWidth) 8.dp else 10.dp,
                                            vertical = 10.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = selectedCountry.flag,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (!isCompactWidth) {
                                        Text(
                                            text = selectedCountry.localizedName(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 86.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = strings.selectCountryTitle,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Box {
                                CountryDropdownPopup(
                                    expanded = countryMenuExpanded,
                                    selectedCountry = selectedCountry,
                                    language = language,
                                    strings = strings,
                                    onDismiss = { countryMenuExpanded = false },
                                    onSelectCountry = onSelectCountry,
                                    alignment = Alignment.TopEnd
                                )
                            }
                        }

                        // Quick AR / EN toggle button
                        Surface(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(24.dp),
                            color = SurfaceGlass,
                            border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("language_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (isCompactWidth) 8.dp else 10.dp,
                                    vertical = 10.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.switchLangLabel,
                                    tint = MintAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.switchLangLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Feed Switcher Tabs (For You / Trending vs Following) — Reels feed only
            if (showCategoriesBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("reels_feed_tabs_row"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xA60E121B),
                        border = BorderStroke(1.dp, Color(0x30FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ReelsFeedTabPill(
                                label = strings.feedTabForYou,
                                selected = activeReelsFeedTab == ReelsFeedTab.FOR_YOU,
                                activeColor = CoralPrimary,
                                testTag = "reels_tab_for_you",
                                onClick = { onSelectReelsFeedTab(ReelsFeedTab.FOR_YOU) }
                            )
                            val followingLabel = if (followingCount > 0) {
                                "${strings.feedTabFollowing} ($followingCount)"
                            } else {
                                strings.feedTabFollowing
                            }
                            ReelsFeedTabPill(
                                label = followingLabel,
                                selected = activeReelsFeedTab == ReelsFeedTab.FOLLOWING,
                                activeColor = MintAccent,
                                testTag = "reels_tab_following",
                                onClick = { onSelectReelsFeedTab(ReelsFeedTab.FOLLOWING) }
                            )
                        }
                    }
                }
            }

            // Quick Categories Horizontal Scrollable Bar (Reels feed only)
            if (showCategoriesBar) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_categories_bar"),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(
                    items = ReelCategory.entries,
                    key = { it.name }
                ) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        onClick = { onSelectCategory(category) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) {
                            MintAccent.copy(alpha = 0.24f)
                        } else {
                            Color(0x6B111520)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) MintAccent else Color(0x38FFFFFF)
                        ),
                        modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                    ) {
                        Text(
                            text = category.localizedLabel(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) TextPrimary else TextPrimary.copy(alpha = 0.88f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun ReelsFeedTabPill(
    label: String,
    selected: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) activeColor.copy(alpha = 0.24f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, activeColor.copy(alpha = 0.85f)) else null,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) TextPrimary else TextPrimary.copy(alpha = 0.72f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}
