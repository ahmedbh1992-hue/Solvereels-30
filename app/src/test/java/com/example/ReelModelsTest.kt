package com.example

import com.example.localization.actionLabelFor
import com.example.localization.badgeFor
import com.example.localization.ctaFor
import com.example.localization.stringsFor
import com.example.model.ActionType
import com.example.model.ADMIN_EMAIL
import com.example.model.AffiliateBanner
import com.example.model.AppLanguage
import com.example.model.CommentValidationResult
import com.example.model.CreatorAccount
import com.example.model.DEFAULT_CREDIT_PACKAGES
import com.example.model.DEFAULT_TRANSFER_METHODS
import com.example.model.GuideArticle
import com.example.model.LEGAL_CONTACT_EMAIL
import com.example.model.ManagedUserAccount
import com.example.model.buildChatPreviewText
import com.example.model.buildCreatorProfileShareUrl
import com.example.model.buildGuideCanonicalUrl
import com.example.model.extractProfileUsernameFromUriString
import com.example.model.formatChatTimestamp
import com.example.model.generateSeoMetaDescription
import com.example.model.generateSeoSlug
import com.example.model.isGuideBannerAvailableToViewers
import com.example.model.splitGuideParagraphs
import com.example.model.toBannerPreviewReelVideo
import com.example.model.OFFICIAL_SUPPORT_EMAIL
import com.example.model.ReelCategory
import com.example.model.ReelVideo
import com.example.model.ReelsFeedTab
import com.example.model.ReportReason
import com.example.model.rankReelsForFeed
import com.example.model.ReportSubmissionResult
import com.example.model.RewardType
import com.example.model.SOLVEREELS_MEDIAFIRE_URL
import com.example.model.TWENTY_FOUR_HOURS_MILLIS
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VerificationStatus
import com.example.model.VideoReport
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.model.buildAdvertiserContactActionUrl
import com.example.model.buildGmailPaymentMailtoUri
import com.example.model.buildUploadTimestampEntry
import com.example.model.buildUserReportKey
import com.example.model.calculateDailyUploadQuota
import com.example.model.calculateEarningsPerView
import com.example.model.calculateSmartRating
import com.example.model.createAdminReplyNotification
import com.example.model.createCreditActivationNotification
import com.example.model.createWithdrawalPaidNotification
import com.example.model.deriveAvatarInitials
import com.example.model.evaluateVideoReportSubmission
import com.example.model.extractCleanHost
import com.example.model.formatBannerStoreName
import com.example.model.formatLocalPrice
import com.example.model.formatUsdEarnings
import com.example.model.inferCategoryFromTag
import com.example.model.isAdminEmail
import com.example.model.isAmazonUrl
import com.example.model.isAutoVerifiedCpaOffer
import com.example.model.isBannerAvailableToViewers
import com.example.model.isCpaOfferUrl
import com.example.model.isFreeQuotaExhausted
import com.example.model.isRewardsTaskTag
import com.example.model.isSuperAdminEmail
import com.example.model.isValidHttpsUrl
import com.example.model.normalizeCreatorHandle
import com.example.model.normalizeTrustedDomainInput
import com.example.model.optimizeCloudinaryVideoUrl
import com.example.model.resolveSmartAmazonUrl
import com.example.model.roundUsdEarnings
import com.example.model.validateCommentText
import com.example.model.verifyAffiliateUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReelModelsTest {

    @Test
    fun `verifyAffiliateUrl detects trusted stores and external links`() {
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            verifyAffiliateUrl("https://www.amazon.sa/dp/B08MAGMOUNT")
        )
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            verifyAffiliateUrl("https://www.amazon.co.uk/dp/B09CABLEFIX")
        )
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            verifyAffiliateUrl("https://www.amazon.com.tr/dp/B09CABLEFIX")
        )
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            verifyAffiliateUrl("https://www.jumia.ma/stain-pen")
        )
        assertEquals(
            VerificationStatus.EXTERNAL_LINK,
            verifyAffiliateUrl("https://smartscan-app.io/register-free")
        )
    }

    @Test
    fun `formatLocalPrice converts across expanded Arab and global currencies`() {
        assertEquals("150 MAD", formatLocalPrice(15.0, TargetCountry.MA, TargetCountry.ALL))
        assertEquals("119 SAR", formatLocalPrice(31.73, TargetCountry.SA, TargetCountry.SA))
        assertEquals("495 EGP", formatLocalPrice(10.0, TargetCountry.EG, TargetCountry.ALL))
        assertEquals("3.10 KWD", formatLocalPrice(10.0, TargetCountry.KW, TargetCountry.ALL))
        assertEquals("7.90 GBP", formatLocalPrice(10.0, TargetCountry.GB, TargetCountry.ALL))
        assertEquals("345 TRY", formatLocalPrice(10.0, TargetCountry.TR, TargetCountry.ALL))
        assertEquals("14.99 USD", formatLocalPrice(14.99, TargetCountry.ALL, TargetCountry.ALL))
        assertEquals("9.20 EUR", formatLocalPrice(10.0, TargetCountry.FR, TargetCountry.ALL))
    }

    @Test
    fun `resolveSmartAmazonUrl redirects all official Amazon stores and preserves tag`() {
        val amazonUrl = "https://www.amazon.com/dp/B09CABLEFIX?tag=tariqtech-20"
        val expectedByCountry = mapOf(
            TargetCountry.SA to "https://amazon.sa/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.AE to "https://amazon.ae/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.EG to "https://amazon.eg/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.US to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.CA to "https://amazon.ca/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.GB to "https://amazon.co.uk/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.FR to "https://amazon.fr/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.DE to "https://amazon.de/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.ES to "https://amazon.es/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.IT to "https://amazon.it/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.TR to "https://amazon.com.tr/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.MA to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.DZ to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.TN to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.QA to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.KW to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.BH to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.OM to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.JO to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.IQ to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20",
            TargetCountry.ALL to "https://amazon.com/dp/B09CABLEFIX?tag=tariqtech-20"
        )

        expectedByCountry.forEach { (country, expected) ->
            assertEquals("Failed for $country", expected, resolveSmartAmazonUrl(amazonUrl, country))
        }

        val shortUrl = "https://amzn.to/3xYzAbc?tag=creator-20"
        assertEquals(
            "https://amazon.co.uk/3xYzAbc?tag=creator-20",
            resolveSmartAmazonUrl(shortUrl, TargetCountry.GB)
        )
        assertEquals(
            "https://amazon.com.tr/3xYzAbc?tag=creator-20",
            resolveSmartAmazonUrl(shortUrl, TargetCountry.TR)
        )
        assertEquals("amazon.co.uk", extractCleanHost("https://amazon.co.uk/dp/B09CABLEFIX?tag=tariqtech-20"))
    }

    @Test
    fun `resolveSmartAmazonUrl preserves non-amazon and creator-specified European links`() {
        val jumia = "https://www.jumia.ma/stain-pen-pro"
        assertEquals(jumia, resolveSmartAmazonUrl(jumia, TargetCountry.SA))

        val amazonDe = "https://www.amazon.de/dp/B08MAGMOUNT?tag=omar-21"
        assertEquals(amazonDe, resolveSmartAmazonUrl(amazonDe, TargetCountry.MA))

        assertTrue(isAmazonUrl("https://amazon.com/dp/B09CABLEFIX"))
        assertTrue(isAmazonUrl("https://amzn.to/3abc"))
        assertFalse(isAmazonUrl("https://jumia.ma/product"))
    }

    @Test
    fun `expanded country list contains all 25 unique countries`() {
        assertEquals(25, TargetCountry.entries.size)
        val codes = TargetCountry.entries.map { it.code }
        assertEquals(codes.size, codes.distinct().size)
        val requiredCodes = listOf("GB", "CA", "AU", "DE", "ES", "IT", "NL", "CH", "SE")
        assertTrue(requiredCodes.all { it in codes })
    }

    @Test
    fun `optimizeCloudinaryVideoUrl injects q_auto f_auto transformation idempotently`() {
        val raw = "https://res.cloudinary.com/cp6ha2oq/video/upload/v1730000000/solvereels/demo.mp4"
        val optimized = "https://res.cloudinary.com/cp6ha2oq/video/upload/q_auto,f_auto/v1730000000/solvereels/demo.mp4"
        assertEquals(optimized, optimizeCloudinaryVideoUrl(raw))
        assertEquals(optimized, optimizeCloudinaryVideoUrl(optimized))
        assertEquals("https://example.com/other.mp4", optimizeCloudinaryVideoUrl("https://example.com/other.mp4"))
    }

    @Test
    fun `validateCommentText blocks links, domains, and profanity while allowing clean comments`() {
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Check https://example.com"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Visit http://test.org"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Go to www.shop.ma"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Buy here amzn.to/3abc"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Offer at bit.ly/deal"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Check mysite.net for deals"))
        assertEquals(CommentValidationResult.BlockedLink, validateCommentText("Try this http link"))

        assertEquals(CommentValidationResult.BlockedProfanity, validateCommentText("أنت غبي جدا"))
        assertEquals(CommentValidationResult.BlockedProfanity, validateCommentText("This is stupid trash"))

        assertEquals(
            CommentValidationResult.Valid("شكراً على الفكرة المفيدة!"),
            validateCommentText("  شكراً على الفكرة المفيدة!  ")
        )
        assertEquals(
            CommentValidationResult.Valid("Great cable hack, worked in 10 seconds!"),
            validateCommentText("Great cable hack, worked in 10 seconds!")
        )
    }

    @Test
    fun `formatBannerStoreName extracts capitalized store domain or external fallback`() {
        assertEquals(
            "Amazon.com",
            formatBannerStoreName("https://www.amazon.com/dp/B09CABLEFIX", TargetCountry.ALL, "رابط خارجي")
        )
        assertEquals(
            "Amazon.sa",
            formatBannerStoreName("https://www.amazon.com/dp/B09CABLEFIX", TargetCountry.SA, "رابط خارجي")
        )
        assertEquals(
            "Jumia.ma",
            formatBannerStoreName("https://www.jumia.ma/stain-pen", TargetCountry.MA, "رابط خارجي")
        )
        assertEquals(
            "رابط خارجي",
            formatBannerStoreName("https://smartscan-app.io/register-free", TargetCountry.AE, "رابط خارجي")
        )
    }

    @Test
    fun `calculateSmartRating maps real clicks to expected stars and score`() {
        val tier1 = calculateSmartRating(0)
        assertEquals(3, tier1.filledStars)
        assertEquals("3.8", tier1.formattedScore)
        assertEquals("3.8", calculateSmartRating(49).formattedScore)

        val tier2 = calculateSmartRating(50)
        assertEquals(4, tier2.filledStars)
        assertEquals("4.4", tier2.formattedScore)
        assertEquals("4.4", calculateSmartRating(199).formattedScore)

        val tier3 = calculateSmartRating(200)
        assertEquals(5, tier3.filledStars)
        assertEquals("4.8", tier3.formattedScore)
        assertEquals("4.8", calculateSmartRating(499).formattedScore)

        val tier4 = calculateSmartRating(500)
        assertEquals(5, tier4.filledStars)
        assertEquals("4.9", tier4.formattedScore)
        assertEquals("4.9", calculateSmartRating(1200).formattedScore)
    }

    @Test
    fun `tag inference maps Arabic and English tags to quick categories`() {
        assertEquals(ReelCategory.HOME, inferCategoryFromTag("تنظيف المنزل"))
        assertEquals(ReelCategory.TECH, inferCategoryFromTag("Tech & Desk"))
        assertEquals(ReelCategory.CARS, inferCategoryFromTag("إكسسوارات سيارات"))
        assertEquals(ReelCategory.HACKS, inferCategoryFromTag("أفكار يومية"))
    }

    @Test
    fun `25 free click limit hides banner until creator receives paid clicks or VIP, and admin controls override`() {
        val baseBanner = AffiliateBanner(
            actionType = ActionType.BUY,
            productNameAr = "منتج",
            productNameEn = "Product",
            descriptionAr = "وصف",
            descriptionEn = "Desc",
            priceUsd = 10.0,
            url = "https://custom-shop.example/item",
            realClicks = 24
        )
        val baseVideo = ReelVideo(
            id = "test_1",
            creatorHandle = "@creator",
            creatorAvatarInitials = "CR",
            isCreatorVerified = true,
            titleAr = "حل",
            titleEn = "Fix",
            problemTagAr = "حيل",
            problemTagEn = "Hacks",
            durationSeconds = 15,
            targetCountry = TargetCountry.ALL,
            likesCount = 1,
            sharesCount = 0,
            accentHex = 0xFF00E5C3,
            affiliateBanner = baseBanner
        )
        val zeroCredits = CreatorAccount(handle = "@creator", paidClicksBalance = 0, isVip = false)

        // 24 clicks -> under 25 free clicks -> active
        assertFalse(isFreeQuotaExhausted(baseVideo, zeroCredits))
        assertTrue(isBannerAvailableToViewers(baseVideo, zeroCredits))

        // 25 clicks without paid credits -> exhausted & hidden
        val exhaustedVideo = baseVideo.copy(affiliateBanner = baseBanner.copy(realClicks = 25))
        assertTrue(isFreeQuotaExhausted(exhaustedVideo, zeroCredits))
        assertFalse(isBannerAvailableToViewers(exhaustedVideo, zeroCredits))

        // Adding 200 credits immediately reactivates banner
        val toppedUp = zeroCredits.copy(paidClicksBalance = 200)
        assertFalse(isFreeQuotaExhausted(exhaustedVideo, toppedUp))
        assertTrue(isBannerAvailableToViewers(exhaustedVideo, toppedUp))

        // Activating VIP immediately reactivates banner
        val vipAccount = zeroCredits.copy(isVip = true)
        assertFalse(isFreeQuotaExhausted(exhaustedVideo, vipAccount))
        assertTrue(isBannerAvailableToViewers(exhaustedVideo, vipAccount))

        // Admin pausing banner hides it even for VIP
        val pausedByAdmin = exhaustedVideo.copy(affiliateBanner = baseBanner.copy(isEnabledByAdmin = false))
        assertFalse(isBannerAvailableToViewers(pausedByAdmin, vipAccount))

        // Admin manual verification grants VERIFIED_STORE even for external link
        assertEquals(VerificationStatus.EXTERNAL_LINK, baseBanner.verificationStatus)
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            baseBanner.copy(isManuallyVerifiedStore = true).verificationStatus
        )
    }

    @Test
    fun `buildGmailPaymentMailtoUri encodes official email, creator handle, and package details`() {
        val uri = buildGmailPaymentMailtoUri("@ahmed_hacks", DEFAULT_CREDIT_PACKAGES.first(), AppLanguage.EN)
        assertTrue(uri.startsWith("mailto:$OFFICIAL_SUPPORT_EMAIL?"))
        assertTrue(uri.contains("subject="))
        assertTrue(uri.contains("body="))
        assertTrue(uri.contains("%40ahmed_hacks"))
        assertTrue(uri.contains("200"))
        assertFalse(uri.contains("+"))

        assertEquals(4, DEFAULT_TRANSFER_METHODS.size)
        assertTrue(DEFAULT_TRANSFER_METHODS.any { it.providerName.contains("CIH Bank") })
        assertTrue(DEFAULT_TRANSFER_METHODS.any { it.providerName.contains("Cash Plus") })
        assertTrue(DEFAULT_TRANSFER_METHODS.any { it.providerName.contains("PayPal") })
        assertTrue(DEFAULT_TRANSFER_METHODS.any { it.providerName.contains("USDT") })
    }

    @Test
    fun `createCreditActivationNotification produces localized AR and EN confirmation messages`() {
        val clicksNotif = createCreditActivationNotification(
            handle = "@tariq_solves",
            amountAdded = 200,
            isVipActivated = false
        )
        assertEquals("@tariq_solves", clicksNotif.recipientHandle)
        assertFalse(clicksNotif.isRead)
        assertTrue(clicksNotif.localizedMessage(AppLanguage.AR).contains("200"))
        assertTrue(clicksNotif.localizedMessage(AppLanguage.AR).contains("تم تفعيل باقتك بنجاح"))
        assertTrue(clicksNotif.localizedMessage(AppLanguage.EN).contains("200"))
        assertTrue(clicksNotif.localizedMessage(AppLanguage.EN).contains("Package Activated"))

        val vipNotif = createCreditActivationNotification(
            handle = "@tariq_solves",
            amountAdded = 0,
            isVipActivated = true
        )
        assertTrue(vipNotif.localizedMessage(AppLanguage.AR).contains("VIP"))
        assertTrue(vipNotif.localizedMessage(AppLanguage.EN).contains("VIP"))
    }

    @Test
    fun `evaluateVideoReportSubmission prevents duplicate user reports and auto-hides at 5 distinct reporters`() {
        val reports = mutableListOf<VideoReport>()
        val persistedKeys = mutableSetOf<String>()
        val videoId = "reel_1"

        // User 1 reports once -> accepted, not auto-hidden
        val first = evaluateVideoReportSubmission(
            existingReports = reports,
            persistedUserReportKeys = persistedKeys,
            videoId = videoId,
            reporterKey = "@user1",
            reason = ReportReason.BROKEN_OR_SCAM_LINK
        )
        assertTrue(first is ReportSubmissionResult.Accepted)
        val firstAccepted = first as ReportSubmissionResult.Accepted
        assertFalse(firstAccepted.shouldAutoHide)
        reports.add(firstAccepted.report)
        persistedKeys.add(buildUserReportKey(videoId, "@user1"))

        // Same User 1 tries to report same video again -> blocked
        val duplicate = evaluateVideoReportSubmission(
            existingReports = reports,
            persistedUserReportKeys = persistedKeys,
            videoId = videoId,
            reporterKey = "@USER1",
            reason = ReportReason.INAPPROPRIATE_CONTENT
        )
        assertEquals(ReportSubmissionResult.AlreadyReported, duplicate)

        // Users 2, 3, 4 report -> still under threshold
        listOf("@user2", "@user3", "@user4").forEach { handle ->
            val res = evaluateVideoReportSubmission(
                existingReports = reports,
                persistedUserReportKeys = persistedKeys,
                videoId = videoId,
                reporterKey = handle,
                reason = ReportReason.IRRELEVANT_NOT_LIFE_HACK
            ) as ReportSubmissionResult.Accepted
            assertFalse(res.shouldAutoHide)
            reports.add(res.report)
            persistedKeys.add(buildUserReportKey(videoId, handle))
        }

        // 5th distinct user triggers auto-hide protection
        val fifth = evaluateVideoReportSubmission(
            existingReports = reports,
            persistedUserReportKeys = persistedKeys,
            videoId = videoId,
            reporterKey = "@user5",
            reason = ReportReason.INAPPROPRIATE_CONTENT
        ) as ReportSubmissionResult.Accepted
        assertEquals(5, fifth.distinctReportCount)
        assertTrue(fifth.shouldAutoHide)
    }

    @Test
    fun `calculateDailyUploadQuota enforces 3 posts for standard, 10 for VIP, unlimited for Admin, and 24h reset`() {
        val now = 1_700_000_000_000L
        val handle = "@tariq_solves"
        val entries = setOf(
            buildUploadTimestampEntry(handle, now - 1_000L, "a"),
            buildUploadTimestampEntry(handle, now - 60_000L, "b"),
            buildUploadTimestampEntry(handle, now - 120_000L, "c"),
            // Older than 24h -> should NOT count toward today's quota
            buildUploadTimestampEntry(handle, now - TWENTY_FOUR_HOURS_MILLIS - 1_000L, "old"),
            // Different creator -> should NOT count toward @tariq_solves
            buildUploadTimestampEntry("@other_user", now - 5_000L, "other")
        )

        val standardQuota = calculateDailyUploadQuota(
            handle = handle,
            isVip = false,
            isAdminMode = false,
            recordedEntries = entries,
            nowMillis = now
        )
        assertFalse(standardQuota.isUnlimited)
        assertEquals(3, standardQuota.maxDailyPosts)
        assertEquals(3, standardQuota.usedToday)
        assertEquals(0, standardQuota.remainingToday)
        assertTrue(standardQuota.isExhausted)

        val vipQuota = calculateDailyUploadQuota(
            handle = handle,
            isVip = true,
            isAdminMode = false,
            recordedEntries = entries,
            nowMillis = now
        )
        assertFalse(vipQuota.isUnlimited)
        assertEquals(10, vipQuota.maxDailyPosts)
        assertEquals(3, vipQuota.usedToday)
        assertEquals(7, vipQuota.remainingToday)
        assertFalse(vipQuota.isExhausted)

        val adminQuota = calculateDailyUploadQuota(
            handle = handle,
            isVip = false,
            isAdminMode = true,
            recordedEntries = entries,
            nowMillis = now
        )
        assertTrue(adminQuota.isUnlimited)
        assertFalse(adminQuota.isExhausted)
    }

    @Test
    fun `isAdminEmail requires verified official admin account email`() {
        assertTrue(isAdminEmail(ADMIN_EMAIL, isEmailVerified = true))
        assertTrue(isAdminEmail("  HAM.LOUMANI@GMAIL.COM ", isEmailVerified = true))
        assertFalse(isAdminEmail(ADMIN_EMAIL, isEmailVerified = false))
        assertFalse(isAdminEmail("other@gmail.com", isEmailVerified = true))
        assertFalse(isAdminEmail(null, isEmailVerified = true))
    }

    @Test
    fun `buildAdvertiserContactActionUrl resolves telegram, whatsapp, instagram, email, and links`() {
        assertEquals("https://t.me/promo_master", buildAdvertiserContactActionUrl("@promo_master"))
        assertEquals("https://t.me/promo_master", buildAdvertiserContactActionUrl("t.me/promo_master"))
        assertEquals("https://instagram.com/brand_ma", buildAdvertiserContactActionUrl("ig: @brand_ma"))
        assertEquals("https://wa.me/212612345678", buildAdvertiserContactActionUrl("+212 612 345 678"))
        assertEquals("mailto:ads@example.com", buildAdvertiserContactActionUrl("ads@example.com"))
        assertEquals("https://example.com/claim", buildAdvertiserContactActionUrl("https://example.com/claim"))
        assertEquals(null, buildAdvertiserContactActionUrl("   "))

        assertEquals(4, ActionType.entries.size)
        assertEquals("💰", ActionType.PAID_TASK.emoji)
        assertEquals(4, RewardType.entries.size)
        assertTrue(RewardType.GAME_RECHARGE.localizedLabel(AppLanguage.AR).contains("Free Fire/PUBG"))
        assertTrue(RewardType.BANK_TRANSFER.localizedLabel(AppLanguage.EN).contains("CIH"))
    }

    @Test
    fun `normalizeCreatorHandle and deriveAvatarInitials normalize handles and compute initials`() {
        assertEquals("@tariq_solves", normalizeCreatorHandle("  @Tariq Solves  "))
        assertEquals("@ahmed_hacks", normalizeCreatorHandle("Ahmed Hacks"))
        assertEquals("@custom", normalizeCreatorHandle("x", fallback = "@custom"))

        assertEquals("AM", deriveAvatarInitials("Amina Mansour", "@amina"))
        assertEquals("TA", deriveAvatarInitials("   ", "@tariq"))
        assertEquals("SR", deriveAvatarInitials("   ", "@"))
    }

    @Test
    fun `createAdminReplyNotification formats localized AR and EN admin messages`() {
        val notif = createAdminReplyNotification(
            handle = "@ahmed_hacks",
            replyText = "CIH RIB: 230 780 123456",
            recipientUid = "uid_123"
        )
        assertEquals("uid_123", notif.recipientUid)
        assertEquals("@ahmed_hacks", notif.recipientHandle)
        assertFalse(notif.isRead)
        assertTrue(notif.localizedMessage(AppLanguage.AR).contains("رد الإدارة"))
        assertTrue(notif.localizedMessage(AppLanguage.AR).contains("CIH RIB: 230 780 123456"))
        assertTrue(notif.localizedMessage(AppLanguage.EN).contains("Admin Reply"))
        assertTrue(notif.localizedMessage(AppLanguage.EN).contains("CIH RIB: 230 780 123456"))
    }

    @Test
    fun `stringsFor resolves Arabic and English implementations and helper extensions`() {
        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)

        assertEquals("SolveReels", ar.appTitle)
        assertEquals("SolveReels", en.appTitle)
        assertEquals("EN", ar.switchLangLabel)
        assertEquals("AR", en.switchLangLabel)
        assertTrue(ar.supportRequestSectionTitle.contains("الإدارة"))
        assertTrue(en.supportRequestSectionTitle.contains("Admin"))
        assertEquals(ar.paidTaskCta, ar.ctaFor(ActionType.PAID_TASK))
        assertEquals(en.actionPaidTask, en.actionLabelFor(ActionType.PAID_TASK))
        assertEquals(ar.verifiedStoreBadge, ar.badgeFor(VerificationStatus.VERIFIED_STORE))
    }

    @Test
    fun `sub-admin model, super admin check, and bilingual admin management strings are configured`() {
        assertTrue(isSuperAdminEmail(ADMIN_EMAIL, isEmailVerified = true))
        assertFalse(isSuperAdminEmail("subadmin@gmail.com", isEmailVerified = true))

        val superAdmin = ManagedUserAccount(
            uid = "uid_super",
            email = ADMIN_EMAIL,
            handle = "@ham_loumani",
            displayName = "Super Admin",
            isAdmin = true,
            isSuperAdmin = true
        )
        assertTrue(superAdmin.isSuperAdmin)
        assertTrue(superAdmin.isAdmin)

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.adminTabAdminsFormat.contains("المشرفين"))
        assertTrue(en.adminTabAdminsFormat.contains("Admins"))
        assertTrue(ar.adminMakeAdminButton.contains("ترقية"))
        assertTrue(en.adminMakeAdminButton.contains("Make Admin"))
        assertTrue(ar.adminRevokeAdminButton.contains("إيقاف"))
        assertTrue(en.adminRevokeAdminButton.contains("Revoke Admin"))
    }

    @Test
    fun `views monetization calculates per-view USD, formats 3 decimals, and builds payout notification`() {
        assertEquals(0.001, calculateEarningsPerView(1.0), 0.00001)
        assertEquals(0.0025, calculateEarningsPerView(2.5), 0.00001)
        assertEquals(0.0, calculateEarningsPerView(-1.0), 0.00001)

        assertEquals("$0.750", formatUsdEarnings(0.75))
        assertEquals("$0.001", formatUsdEarnings(0.001))
        assertEquals("$12.345", formatUsdEarnings(12.345))
        assertEquals(0.751, roundUsdEarnings(0.75 + 0.001), 0.00001)

        val withdrawal = WithdrawalRequest(
            id = "wd_1",
            creatorUid = "uid_1",
            creatorHandle = "@tariq_solves",
            amountUsd = 1.50,
            paymentMethod = WithdrawalMethod.MOROCCO_CIH_CASHPLUS,
            fullName = "Tariq Solves",
            accountOrWallet = "230 780 999888",
            status = WithdrawalStatus.PENDING
        )
        assertEquals(WithdrawalStatus.PENDING, withdrawal.status)
        assertTrue(withdrawal.paymentMethod.localizedLabel(AppLanguage.AR).contains("CIH"))
        assertTrue(WithdrawalMethod.GLOBAL_USDT_BINANCE.localizedLabel(AppLanguage.EN).contains("USDT"))

        val notif = createWithdrawalPaidNotification(
            handle = "@tariq_solves",
            amountUsd = 1.50,
            recipientUid = "uid_1"
        )
        assertTrue(notif.localizedMessage(AppLanguage.AR).contains("$1.500"))
        assertTrue(notif.localizedMessage(AppLanguage.EN).contains("$1.500"))
        assertFalse(notif.isRead)

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.viewsEarningsCardTitle.contains("أرباح المشاهدات"))
        assertTrue(en.viewsEarningsCardTitle.contains("Views Earnings"))
        assertTrue(ar.adminTabWithdrawalsFormat.contains("طلبات السحب"))
        assertTrue(en.adminTabWithdrawalsFormat.contains("Withdrawals"))
    }

    @Test
    fun `share app MediaFire URL and bilingual invitation strings are configured`() {
        assertEquals(
            "https://www.mediafire.com/folder/iwh5a978k2trt/SolveReels",
            SOLVEREELS_MEDIAFIRE_URL
        )
        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertEquals("📲 شارك التطبيق مع أصدقائك", ar.shareAppButtonLabel)
        assertEquals("📲 Share App with Friends", en.shareAppButtonLabel)
        assertEquals("✅ تم نسخ رابط التطبيق!", ar.appLinkCopiedToast)
        assertTrue(
            String.format(java.util.Locale.US, ar.shareAppMessageTemplate, SOLVEREELS_MEDIAFIRE_URL)
                .contains(SOLVEREELS_MEDIAFIRE_URL)
        )
        assertTrue(
            String.format(java.util.Locale.US, en.shareAppMessageTemplate, SOLVEREELS_MEDIAFIRE_URL)
                .contains(SOLVEREELS_MEDIAFIRE_URL)
        )
    }

    @Test
    fun `smart CPA link detector recognizes all CPAGrip domains, rewards tags, and trust badge strings`() {
        val cpaUrls = listOf(
            "https://www.cpagrip.com/offer/12345",
            "https://gripfile.net/show.php?l=0&u=999",
            "https://filestrue.com/download/abc",
            "https://sub.dwnlds.co/claim?id=42",
            "https://verifysuper.com/reward",
            "https://unlockedfiles.com/file/12",
            "https://ogads.com/locker/1",
            "https://adbluemedia.com/offer/2",
            "https://cpabuild.com/view/3",
            "https://www.filelodge.net/go/x"
        )
        cpaUrls.forEach { url ->
            assertTrue("Expected CPA detection for $url", isCpaOfferUrl(url))
            assertEquals(
                "Expected VERIFIED_CPA_OFFER for $url",
                VerificationStatus.VERIFIED_CPA_OFFER,
                verifyAffiliateUrl(url)
            )
        }

        // Strict HTTPS rejection
        assertFalse(isValidHttpsUrl("http://sub.dwnlds.co/claim?id=42"))
        assertEquals(
            VerificationStatus.INVALID_PROTOCOL,
            verifyAffiliateUrl("http://www.amazon.com/dp/B09CABLEFIX")
        )
        assertEquals(
            VerificationStatus.INVALID_PROTOCOL,
            verifyAffiliateUrl("amazon.com/dp/B09CABLEFIX")
        )
        assertEquals(
            VerificationStatus.INVALID_PROTOCOL,
            verifyAffiliateUrl("javascript:alert(1)")
        )

        // All 4 verified categories + false-positive protection
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.amazon.sa/dp/123"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://amzn.to/abc"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://s.click.aliexpress.com/e/123"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.jumia.ma/item"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.temu.com/deal"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.shein.com/dress"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.ebay.co.uk/itm/1"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://www.noon.com/uae-en/p"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://mystore.youcan.shop/p/1"))
        assertEquals(VerificationStatus.VERIFIED_STORE, verifyAffiliateUrl("https://brand.myshopify.com/products/x"))

        assertEquals(VerificationStatus.VERIFIED_APP, verifyAffiliateUrl("https://play.google.com/store/apps/details?id=x"))
        assertEquals(VerificationStatus.VERIFIED_APP, verifyAffiliateUrl("https://apps.apple.com/app/id123"))

        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://www.youtube.com/watch?v=123"))
        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://youtu.be/abc"))
        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://wa.me/212600000000"))
        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://t.me/solvereels"))
        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://www.fiverr.com/gig"))
        assertEquals(VerificationStatus.VERIFIED_SITE, verifyAffiliateUrl("https://www.binance.com/en/register"))

        assertEquals(VerificationStatus.EXTERNAL_LINK, verifyAffiliateUrl("https://example.com/offer"))
        assertEquals(VerificationStatus.EXTERNAL_LINK, verifyAffiliateUrl("https://notamazon.com/offer"))
        assertEquals(VerificationStatus.EXTERNAL_LINK, verifyAffiliateUrl("https://notcpagrip.com/offer"))
        assertFalse(isCpaOfferUrl("https://notcpagrip.com/offer"))

        // Dynamic Admin-added trusted domains
        assertEquals("mybrand.shop", normalizeTrustedDomainInput("https://www.MyBrand.SHOP/deal?x=1"))
        assertEquals("", normalizeTrustedDomainInput("bad domain!"))
        val customConfig = TrustedDomainsConfig()
            .withDomainAdded("https://www.mybrand.shop/sale", VerificationStatus.VERIFIED_STORE)
            .withDomainAdded("bonusoffers.net", VerificationStatus.VERIFIED_CPA_OFFER)
        assertEquals(2, customConfig.totalCustomCount)
        assertEquals(
            VerificationStatus.VERIFIED_STORE,
            verifyAffiliateUrl("https://sub.mybrand.shop/product", customConfig)
        )
        assertEquals(
            VerificationStatus.VERIFIED_CPA_OFFER,
            verifyAffiliateUrl("https://bonusoffers.net/claim", customConfig)
        )
        assertEquals(
            1,
            customConfig.withDomainRemoved("mybrand.shop", VerificationStatus.VERIFIED_STORE).totalCustomCount
        )

        assertTrue(isRewardsTaskTag("المهام والمكافآت"))
        assertTrue(isRewardsTaskTag("مكافأة يومية"))
        assertTrue(isRewardsTaskTag("CPA Offer"))
        assertTrue(isRewardsTaskTag("Rewards Task"))
        assertFalse(isRewardsTaskTag("تنظيف المطبخ"))

        assertTrue(isAutoVerifiedCpaOffer("https://gripfile.net/abc", ActionType.DOWNLOAD))
        assertTrue(isAutoVerifiedCpaOffer("https://custom.io", ActionType.PAID_TASK))
        assertTrue(isAutoVerifiedCpaOffer("https://custom.io", ActionType.REGISTER, "المهام والمكافآت"))
        assertFalse(isAutoVerifiedCpaOffer("https://custom.io", ActionType.BUY, "المنزل"))

        val cpaBanner = AffiliateBanner(
            actionType = ActionType.DOWNLOAD,
            productNameAr = "بطاقة هدية",
            productNameEn = "Gift Card",
            descriptionAr = "وصف",
            descriptionEn = "Desc",
            priceUsd = 0.0,
            url = "https://www.cpagrip.com/show.php?l=0&u=123",
            realClicks = 10
        )
        assertTrue(cpaBanner.isVerifiedCpaOffer)
        assertEquals(VerificationStatus.VERIFIED_CPA_OFFER, cpaBanner.verificationStatus)

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertEquals("🛍️ متجر موثق", ar.badgeFor(VerificationStatus.VERIFIED_STORE))
        assertEquals("🎁 عرض مكافأة موثق", ar.badgeFor(VerificationStatus.VERIFIED_CPA_OFFER))
        assertEquals("📱 تطبيق رسمي موثق", ar.badgeFor(VerificationStatus.VERIFIED_APP))
        assertEquals("✓ موقع موثق", ar.badgeFor(VerificationStatus.VERIFIED_SITE))
        assertEquals("🛍️ Verified Store", en.badgeFor(VerificationStatus.VERIFIED_STORE))
        assertEquals("🎁 Verified Offer", en.badgeFor(VerificationStatus.VERIFIED_CPA_OFFER))
        assertEquals("📱 Verified App", en.badgeFor(VerificationStatus.VERIFIED_APP))
        assertEquals("✓ Verified Site", en.badgeFor(VerificationStatus.VERIFIED_SITE))
        assertTrue(ar.unverifiedExternalLinkNotice.contains("رابط خارجي غير موثق"))
        assertTrue(ar.invalidHttpsProtocolError.contains("https://"))
    }

    @Test
    fun `seo guides helpers, banner availability, and official legal strings work correctly`() {
        assertEquals("how-to-use-cashapp-bonus", generateSeoSlug("How to Use CashApp! (Bonus)"))
        assertEquals("شرح-cashapp-مكافأة", generateSeoSlug("شرح CashApp مكافأة"))
        assertEquals("guide-42", generateSeoSlug("!!!", fallbackId = "guide_42"))

        val longText = "Paragraph one explains the setup. ".repeat(10)
        val meta = generateSeoMetaDescription(longText)
        assertTrue(meta.length <= 156)
        assertTrue(meta.endsWith("…"))

        assertEquals(
            "https://solvereels.app/guides/cashapp-guide",
            buildGuideCanonicalUrl("cashapp-guide")
        )

        val paragraphs = splitGuideParagraphs("First step.\n\nSecond step.\n\nThird step.")
        assertEquals(3, paragraphs.size)
        assertEquals("Second step.", paragraphs[1])

        val guide = GuideArticle(
            id = "guide_test",
            creatorUid = "uid_1",
            creatorHandle = "@creator",
            creatorAvatarInitials = "CR",
            title = "CashApp Guide",
            coverImageUrl = "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/cover.jpg",
            content = "Step 1\n\nStep 2",
            seoSlug = "cashapp-guide",
            seoMetaDescription = "Step 1 Step 2",
            affiliateBanner = AffiliateBanner(
                actionType = ActionType.REGISTER,
                productNameAr = "CashApp",
                productNameEn = "CashApp",
                descriptionAr = "Desc",
                descriptionEn = "Desc",
                priceUsd = 0.0,
                url = "https://cpagrip.com/offer",
                realClicks = 25
            )
        )
        assertFalse(isGuideBannerAvailableToViewers(guide, CreatorAccount("@creator", "CR", paidClicksBalance = 0, isVip = false)))
        assertTrue(isGuideBannerAvailableToViewers(guide, CreatorAccount("@creator", "CR", paidClicksBalance = 5, isVip = false)))
        assertTrue(isGuideBannerAvailableToViewers(guide, CreatorAccount("@creator", "CR", paidClicksBalance = 0, isVip = true)))

        val preview = guide.toBannerPreviewReelVideo()
        assertEquals(guide.id, preview.id)
        assertEquals(guide.title, preview.titleEn)
        assertEquals(guide.affiliateBanner, preview.affiliateBanner)

        assertEquals("ham.loumani@gmail.com", LEGAL_CONTACT_EMAIL)
        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.legalPrivacyCookiesBody.contains("Monetag"))
        assertTrue(en.legalPrivacyCookiesBody.contains("Monetag"))
        assertTrue(ar.legalPrivacyRightsBody.contains("ham.loumani@gmail.com"))
        assertTrue(en.legalDisclaimerAdsBody.contains("ham.loumani@gmail.com"))
        assertTrue(ar.legalTermsProhibitedBody.contains("وهمي"))
        assertTrue(en.legalTermsProhibitedBody.contains("fake"))
    }

    @Test
    fun `optional promo code defaults blank, preserves value, and has AR and EN copy strings`() {
        val bannerWithoutCode = AffiliateBanner(
            actionType = ActionType.BUY,
            productNameAr = "عرض",
            productNameEn = "Offer",
            descriptionAr = "وصف",
            descriptionEn = "Desc",
            priceUsd = 10.0,
            url = "https://amazon.com/dp/B09CABLEFIX",
            realClicks = 0
        )
        assertEquals("", bannerWithoutCode.promoCode)

        val bannerWithCode = bannerWithoutCode.copy(promoCode = "SAVE30")
        assertEquals("SAVE30", bannerWithCode.promoCode)

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.promoCodeLabel.contains("كود الخصم"))
        assertTrue(ar.promoCodeCopyButton.contains("نسخ"))
        assertTrue(ar.promoCodeCopiedToast.contains("تم النسخ"))
        assertTrue(en.promoCodeLabel.contains("Promo Code"))
        assertTrue(en.promoCodeCopyButton.contains("Copy"))
        assertTrue(en.promoCodeCopiedToast.contains("Copied"))
    }

    @Test
    fun `admin direct chat preview helper and AR EN strings work correctly`() {
        assertEquals("📷 صورة", buildChatPreviewText("", hasImage = true, isArabic = true))
        assertEquals("📷 Photo", buildChatPreviewText("   ", hasImage = true, isArabic = false))
        assertEquals("Hello Admin", buildChatPreviewText("  Hello Admin  ", hasImage = true, isArabic = false))
        assertEquals("", formatChatTimestamp(0L))
        assertTrue(formatChatTimestamp(System.currentTimeMillis()).contains(":"))

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.chatWithAdminButton.contains("محادثة الإدارة"))
        assertTrue(en.chatWithAdminButton.contains("Chat with Admin"))
        assertTrue(ar.adminTabChatsFormat.contains("رسائل الأعضاء"))
        assertTrue(ar.adminChatAttachPhotoButton.contains("إرفاق صورة"))
        assertTrue(en.adminChatAttachPhotoButton.contains("Attach Photo"))
    }

    @Test
    fun `creator profile share link builder and deep link parser work properly`() {
        val url = buildCreatorProfileShareUrl("@omar_tech")
        assertEquals("https://solvereels.app/?profile=omar_tech", url)
        assertEquals(
            "https://custom.domain/app?lang=ar&profile=sara.tips",
            buildCreatorProfileShareUrl("sara.tips", baseUrl = "https://custom.domain/app?lang=ar")
        )

        assertEquals("@omar_tech", extractProfileUsernameFromUriString(url))
        assertEquals("@sara.tips", extractProfileUsernameFromUriString("solvereels://open?profile=@sara.tips"))
        assertEquals("@ahmed_99", extractProfileUsernameFromUriString("https://solvereels.app/?ref=1&profile=ahmed_99&v=2"))
        assertNull(extractProfileUsernameFromUriString("https://solvereels.app/"))
        assertNull(extractProfileUsernameFromUriString("https://solvereels.app/?profile="))

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.shareProfileButtonLabel.contains("مشاركة الملف الشخصي"))
        assertTrue(en.shareProfileButtonLabel.contains("Share Profile"))
        assertEquals("✅ تم نسخ رابط الملف الشخصي!", ar.shareProfileCopiedToast)
    }

    @Test
    fun `rankReelsForFeed prioritizes pinned then likes and views and filters following tab`() {
        val base = ReelVideo(
            id = "base",
            creatorUid = "u1",
            creatorHandle = "@alice",
            creatorAvatarInitials = "AL",
            isCreatorVerified = false,
            titleAr = "حل",
            titleEn = "Fix",
            problemTagAr = "تقنية",
            problemTagEn = "Tech",
            category = ReelCategory.TECH,
            durationSeconds = 15,
            targetCountry = TargetCountry.ALL,
            likesCount = 10,
            sharesCount = 0,
            viewsCount = 100,
            accentHex = 0xFF4D67L,
            isPinned = false,
            isUnderReview = false,
            createdAtMillis = 1000L
        )
        val pinnedLowLikes = base.copy(id = "pinned_low", likesCount = 1, viewsCount = 10, isPinned = true, creatorUid = "u2")
        val viralHighLikes = base.copy(id = "viral_likes", likesCount = 250, viewsCount = 500, creatorUid = "u3", createdAtMillis = 2000L)
        val tiedLikesMoreViews = base.copy(id = "tied_more_views", likesCount = 50, viewsCount = 900, creatorUid = "u2", createdAtMillis = 3000L)
        val tiedLikesLessViews = base.copy(id = "tied_less_views", likesCount = 50, viewsCount = 120, creatorUid = "u1", createdAtMillis = 5000L)
        val underReviewTop = base.copy(id = "hidden", likesCount = 9999, isUnderReview = true)

        val all = listOf(tiedLikesLessViews, viralHighLikes, underReviewTop, pinnedLowLikes, tiedLikesMoreViews)

        val forYouIds = rankReelsForFeed(
            videos = all,
            feedTab = ReelsFeedTab.FOR_YOU,
            selectedCountry = TargetCountry.ALL,
            selectedCategory = ReelCategory.ALL
        ).map { it.id }
        assertEquals(
            listOf("pinned_low", "viral_likes", "tied_more_views", "tied_less_views"),
            forYouIds
        )

        val followingIds = rankReelsForFeed(
            videos = all,
            feedTab = ReelsFeedTab.FOLLOWING,
            selectedCountry = TargetCountry.ALL,
            selectedCategory = ReelCategory.ALL,
            followedCreatorUids = setOf("u1", "u2")
        ).map { it.id }
        assertEquals(
            listOf("pinned_low", "tied_less_views", "tied_more_views"),
            followingIds
        )

        val ar = stringsFor(AppLanguage.AR)
        val en = stringsFor(AppLanguage.EN)
        assertTrue(ar.followButtonLabel.contains("متابعة"))
        assertTrue(ar.followingButtonLabel.contains("متابَع"))
        assertTrue(ar.feedTabForYou.contains("الرائج"))
        assertTrue(ar.feedTabFollowing.contains("أتابعهم"))
        assertTrue(en.followButtonLabel.contains("Follow"))
        assertTrue(en.followingButtonLabel.contains("Following"))
        assertTrue(en.feedTabForYou.contains("For You"))
        assertTrue(en.feedTabFollowing.contains("Following"))
    }
}
