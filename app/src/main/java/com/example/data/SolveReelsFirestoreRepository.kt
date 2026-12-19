package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ADMIN_EMAIL
import com.example.model.ActionType
import com.example.model.AdminChatMessage
import com.example.model.AdminChatSenderRole
import com.example.model.AdminChatThread
import com.example.model.AffiliateBanner
import com.example.model.CreatorAccount
import com.example.model.CreatorNotification
import com.example.model.CreditPackage
import com.example.model.DEFAULT_RATE_PER_1000_VIEWS_USD
import com.example.model.GuideArticle
import com.example.model.MIN_WITHDRAWAL_USD
import com.example.model.ManagedUserAccount
import com.example.model.ReelCategory
import com.example.model.ReelComment
import com.example.model.ReelVideo
import com.example.model.ReportReason
import com.example.model.ReportSubmissionResult
import com.example.model.RewardType
import com.example.model.SupportRequest
import com.example.model.SupportRequestStatus
import com.example.model.TargetCountry
import com.example.model.TrustedDomainsConfig
import com.example.model.VideoReport
import com.example.model.WithdrawalMethod
import com.example.model.WithdrawalRequest
import com.example.model.WithdrawalStatus
import com.example.model.buildUploadTimestampEntry
import com.example.model.calculateEarningsPerView
import com.example.model.createAdminReplyNotification
import com.example.model.createCreditActivationNotification
import com.example.model.createWithdrawalPaidNotification
import com.example.model.deriveAvatarInitials
import com.example.model.generateSeoMetaDescription
import com.example.model.generateSeoSlug
import com.example.model.normalizeCreatorHandle
import com.example.model.roundUsdEarnings
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class UserPrivateProfile(
    val uid: String = "",
    val email: String = "",
    val handle: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val isAdmin: Boolean = false,
    val likedVideoIds: Set<String> = emptySet(),
    val savedVideoIds: Set<String> = emptySet(),
    val clickedVideoIds: Set<String> = emptySet(),
    val reportedVideoIds: Set<String> = emptySet(),
    val followingUids: Set<String> = emptySet(),
    val uploadTimestamps: Set<String> = emptySet()
)

class SolveReelsFirestoreRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun usersCollection() = db.collection("users")
    private fun creatorsCollection() = db.collection("creators")
    private fun reelsCollection() = db.collection("reels")
    private fun guidesCollection() = db.collection("guides")
    private fun reportsCollection() = db.collection("reports")
    private fun notificationsCollection() = db.collection("notifications")
    private fun supportRequestsCollection() = db.collection("support_requests")
    private fun withdrawalRequestsCollection() = db.collection("withdrawal_requests")
    private fun adminChatsCollection() = db.collection("admin_chats")
    private fun monetizationConfigDoc() = db.collection("app_config").document("monetization")
    private fun trustedDomainsConfigDoc() = db.collection("app_config").document("trusted_domains")

    suspend fun ensureUserAndCreatorBootstrap(
        uid: String,
        email: String,
        displayName: String?
    ): Result<UserPrivateProfile> {
        if (uid.isBlank()) {
            return Result.failure(IllegalArgumentException("Authenticated UID required"))
        }
        val path = "users/$uid"
        return try {
            val cleanName = displayName?.trim().orEmpty().take(100)
                .ifBlank { email.substringBefore("@").ifBlank { "Creator" } }
            val derivedHandle = buildHandleFromIdentity(email, displayName, uid)
            val initials = cleanName
                .filter { it.isLetterOrDigit() }
                .take(2)
                .uppercase()
                .ifBlank { derivedHandle.removePrefix("@").take(2).uppercase().ifBlank { "SR" } }

            val userRef = usersCollection().document(uid)
            val creatorRef = creatorsCollection().document(uid)

            val existingUserSnap = userRef.get().await()
            if (!existingUserSnap.exists()) {
                val userPayload = mapOf(
                    "uid" to uid,
                    "email" to email.take(200),
                    "handle" to derivedHandle,
                    "displayName" to cleanName,
                    "isAdmin" to false,
                    "likedVideoIds" to emptyList<String>(),
                    "savedVideoIds" to emptyList<String>(),
                    "clickedVideoIds" to emptyList<String>(),
                    "reportedVideoIds" to emptyList<String>(),
                    "followingUids" to emptyList<String>(),
                    "uploadTimestamps" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(userPayload).await()
            }

            val existingCreatorSnap = creatorRef.get().await()
            if (!existingCreatorSnap.exists()) {
                val creatorPayload = mapOf(
                    "uid" to uid,
                    "handle" to derivedHandle,
                    "displayName" to cleanName,
                    "avatarInitials" to initials,
                    "paidClicksBalance" to 0,
                    "viewsEarnings" to 0.0,
                    "totalViews" to 0L,
                    "followersCount" to 0,
                    "vip" to false,
                    "banned" to false,
                    "verified" to false,
                    "publicVisible" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                creatorRef.set(creatorPayload).await()
            }

            val finalUser = userRef.get().await().toUserPrivateProfile()
                ?: UserPrivateProfile(
                    uid = uid,
                    email = email,
                    handle = derivedHandle,
                    displayName = cleanName
                )
            Result.success(finalUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserPrivateProfile(uid: String): Flow<UserPrivateProfile?> {
        if (uid.isBlank()) return flowOf(null)
        return usersCollection().document(uid).snapshots().map { snap ->
            snap.toUserPrivateProfile()
        }
    }

    fun observeManagedUsers(isSuperAdmin: Boolean): Flow<List<ManagedUserAccount>> {
        if (!isSuperAdmin) return flowOf(emptyList())
        return usersCollection().snapshots().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toManagedUserAccount() }
                .sortedWith(
                    compareByDescending<ManagedUserAccount> { it.isSuperAdmin }
                        .thenByDescending { it.isAdmin }
                        .thenBy { it.handle.lowercase() }
                )
        }
    }

    suspend fun superAdminSetUserAdminStatus(
        targetUid: String,
        targetEmail: String,
        makeAdmin: Boolean
    ): Result<Unit> {
        if (targetUid.isBlank()) {
            return Result.failure(IllegalArgumentException("Target user ID required"))
        }
        if (targetEmail.trim().equals(ADMIN_EMAIL, ignoreCase = true)) {
            return Result.failure(IllegalStateException("Super Admin cannot be modified or removed"))
        }
        val path = "users/$targetUid"
        return try {
            usersCollection().document(targetUid).update(
                mapOf(
                    "isAdmin" to makeAdmin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeCreators(): Flow<List<CreatorAccount>> {
        return creatorsCollection()
            .whereEqualTo("publicVisible", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { it.toCreatorAccount() }
            }
    }

    fun observeReels(uid: String, isAdmin: Boolean): Flow<List<ReelVideo>> {
        return if (isAdmin) {
            reelsCollection().snapshots().map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toReelVideo() }
                    .sortedWith(
                        compareByDescending<ReelVideo> { it.isPinned }
                            .thenByDescending { it.createdAtMillis }
                    )
            }
        } else if (uid.isBlank()) {
            reelsCollection()
                .whereEqualTo("underReview", false)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { it.toReelVideo() }
                        .sortedWith(
                            compareByDescending<ReelVideo> { it.isPinned }
                                .thenByDescending { it.createdAtMillis }
                        )
                }
        } else {
            val publicFlow = reelsCollection()
                .whereEqualTo("underReview", false)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toReelVideo() } }

            val ownFlow = reelsCollection()
                .whereEqualTo("creatorUid", uid)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toReelVideo() } }

            combine(publicFlow, ownFlow) { publicList, ownList ->
                (publicList + ownList)
                    .associateBy { it.id }
                    .values
                    .sortedWith(
                        compareByDescending<ReelVideo> { it.isPinned }
                            .thenByDescending { it.createdAtMillis }
                    )
            }
        }
    }

    fun observeCommentsForReel(reelId: String, currentUid: String): Flow<List<ReelComment>> {
        return reelsCollection()
            .document(reelId)
            .collection("comments")
            .whereEqualTo("reelId", reelId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toReelComment(currentUid) }
                    .sortedByDescending { it.createdAtMillis }
            }
    }

    fun observeReports(uid: String, isAdmin: Boolean): Flow<List<VideoReport>> {
        if (!isAdmin && uid.isBlank()) return flowOf(emptyList())
        val query = if (isAdmin) {
            reportsCollection()
        } else {
            reportsCollection().whereEqualTo("reporterUid", uid)
        }
        return query.snapshots().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toVideoReport() }
                .sortedByDescending { it.createdAtMillis }
        }
    }

    fun observeNotifications(uid: String): Flow<List<CreatorNotification>> {
        if (uid.isBlank()) return flowOf(emptyList())
        return notificationsCollection()
            .whereEqualTo("recipientUid", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toCreatorNotification() }
                    .sortedByDescending { it.createdAtMillis }
            }
    }

    fun observeSupportRequests(uid: String, isAdmin: Boolean): Flow<List<SupportRequest>> {
        if (!isAdmin && uid.isBlank()) return flowOf(emptyList())
        val query = if (isAdmin) {
            supportRequestsCollection()
        } else {
            supportRequestsCollection().whereEqualTo("creatorUid", uid)
        }
        return query.snapshots().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toSupportRequest() }
                .sortedWith(
                    compareBy<SupportRequest> {
                        when (it.status) {
                            SupportRequestStatus.PENDING -> 0
                            SupportRequestStatus.REPLIED -> 1
                            SupportRequestStatus.FULFILLED -> 2
                        }
                    }.thenByDescending { it.createdAtMillis }
                )
        }
    }

    fun observeRatePer1000ViewsUsd(): Flow<Double> {
        return monetizationConfigDoc().snapshots().map { snap ->
            val raw = (snap.get("ratePer1000ViewsUsd") as? Number)?.toDouble()
            raw?.coerceIn(0.0, 100.0) ?: DEFAULT_RATE_PER_1000_VIEWS_USD
        }
    }

    fun observeTrustedDomainsConfig(): Flow<TrustedDomainsConfig> {
        return trustedDomainsConfigDoc().snapshots().map { snap ->
            if (!snap.exists()) {
                TrustedDomainsConfig()
            } else {
                TrustedDomainsConfig(
                    storeDomains = (snap.get("storeDomains") as? List<*>)?.filterIsInstance<String>().orEmpty(),
                    cpaOfferDomains = (snap.get("cpaOfferDomains") as? List<*>)?.filterIsInstance<String>().orEmpty(),
                    officialAppDomains = (snap.get("officialAppDomains") as? List<*>)?.filterIsInstance<String>().orEmpty(),
                    verifiedSiteDomains = (snap.get("verifiedSiteDomains") as? List<*>)?.filterIsInstance<String>().orEmpty()
                )
            }
        }
    }

    suspend fun adminUpdateTrustedDomainsConfig(
        adminUid: String,
        config: TrustedDomainsConfig
    ): Result<Unit> {
        if (adminUid.isBlank()) {
            return Result.failure(IllegalArgumentException("Admin UID required"))
        }
        val path = "app_config/trusted_domains"
        return try {
            trustedDomainsConfigDoc().set(
                mapOf(
                    "storeDomains" to config.storeDomains.take(200),
                    "cpaOfferDomains" to config.cpaOfferDomains.take(200),
                    "officialAppDomains" to config.officialAppDomains.take(200),
                    "verifiedSiteDomains" to config.verifiedSiteDomains.take(200),
                    "updatedByUid" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeWithdrawalRequests(uid: String, isAdmin: Boolean): Flow<List<WithdrawalRequest>> {
        if (!isAdmin && uid.isBlank()) return flowOf(emptyList())
        val query = if (isAdmin) {
            withdrawalRequestsCollection()
        } else {
            withdrawalRequestsCollection().whereEqualTo("creatorUid", uid)
        }
        return query.snapshots().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toWithdrawalRequest() }
                .sortedWith(
                    compareBy<WithdrawalRequest> {
                        when (it.status) {
                            WithdrawalStatus.PENDING -> 0
                            WithdrawalStatus.PAID -> 1
                        }
                    }.thenByDescending { it.createdAtMillis }
                )
        }
    }

    suspend fun adminUpdateRatePer1000Views(
        adminUid: String,
        rateUsd: Double
    ): Result<Unit> {
        if (adminUid.isBlank() || rateUsd.isNaN() || rateUsd < 0.0 || rateUsd > 100.0) {
            return Result.failure(IllegalArgumentException("Invalid rate per 1,000 views"))
        }
        val cleanRate = kotlin.math.round(rateUsd * 100.0) / 100.0
        val path = "app_config/monetization"
        return try {
            monetizationConfigDoc().set(
                mapOf(
                    "ratePer1000ViewsUsd" to cleanRate,
                    "updatedByUid" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQualifiedUniqueView(
        viewerUid: String,
        deviceId: String,
        reelId: String
    ): Result<Boolean> {
        if (viewerUid.isBlank() || deviceId.isBlank() || reelId.isBlank()) {
            return Result.success(false)
        }
        val path = "reels/$reelId/views/$viewerUid"
        return try {
            val counted = db.runTransaction { tx ->
                val reelRef = reelsCollection().document(reelId)
                val viewRef = reelRef.collection("views").document(viewerUid)
                if (tx.get(viewRef).exists()) return@runTransaction false

                val reelSnap = tx.get(reelRef)
                if (!reelSnap.exists()) return@runTransaction false

                val configSnap = tx.get(monetizationConfigDoc())
                val ratePer1000 = (configSnap.get("ratePer1000ViewsUsd") as? Number)?.toDouble()
                    ?.coerceIn(0.0, 100.0)
                    ?: DEFAULT_RATE_PER_1000_VIEWS_USD
                val perViewUsd = calculateEarningsPerView(ratePer1000)

                val creatorUid = reelSnap.getString("creatorUid").orEmpty()
                val creatorRef = if (creatorUid.isNotBlank()) creatorsCollection().document(creatorUid) else null
                val creatorSnap = creatorRef?.let { tx.get(it) }

                val currentViewsCount = (reelSnap.getLong("viewsCount") ?: 0L).toInt()

                tx.set(
                    viewRef,
                    mapOf(
                        "uid" to viewerUid,
                        "reelId" to reelId,
                        "deviceId" to deviceId.take(128),
                        "earnedUsd" to perViewUsd,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    reelRef,
                    mapOf(
                        "viewsCount" to currentViewsCount + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (creatorRef != null && creatorSnap != null && creatorSnap.exists()) {
                    val currentTotalViews = creatorSnap.getLong("totalViews") ?: 0L
                    val currentEarnings = (creatorSnap.get("viewsEarnings") as? Number)?.toDouble() ?: 0.0
                    val nextEarnings = roundUsdEarnings(currentEarnings + perViewUsd)
                    tx.update(
                        creatorRef,
                        mapOf(
                            "viewsEarnings" to nextEarnings,
                            "totalViews" to currentTotalViews + 1L,
                            "lastViewedReelId" to reelId,
                            "lastViewedByUid" to viewerUid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                true
            }.await()
            Result.success(counted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentMethod: WithdrawalMethod,
        fullName: String,
        accountOrWallet: String,
        attachmentImageUrl: String
    ): Result<String> {
        val cleanAmount = roundUsdEarnings(amountUsd)
        val cleanFullName = fullName.trim().take(120)
        val cleanAccount = accountOrWallet.trim().take(200)
        val cleanAttachment = attachmentImageUrl.trim().take(1000)
        if (creatorUid.isBlank()) {
            return Result.failure(IllegalStateException("Authenticated sign-in required"))
        }
        if (cleanAmount < MIN_WITHDRAWAL_USD) {
            return Result.failure(IllegalArgumentException("Minimum withdrawal is $1.00"))
        }
        if (paymentMethod == WithdrawalMethod.MOROCCO_CIH_CASHPLUS && cleanFullName.length < 2) {
            return Result.failure(IllegalArgumentException("Full name required"))
        }
        if (cleanAccount.length < 4) {
            return Result.failure(IllegalArgumentException("Valid account or wallet required"))
        }

        val requestId = "wd_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "withdrawal_requests/$requestId"
        return try {
            db.runTransaction { tx ->
                val creatorRef = creatorsCollection().document(creatorUid)
                val creatorSnap = tx.get(creatorRef)
                if (!creatorSnap.exists()) {
                    throw IllegalStateException("Creator wallet not found")
                }
                val currentEarnings = (creatorSnap.get("viewsEarnings") as? Number)?.toDouble() ?: 0.0
                if (currentEarnings + 0.0001 < cleanAmount) {
                    throw IllegalStateException("Insufficient views earnings balance")
                }
                val nextEarnings = roundUsdEarnings((currentEarnings - cleanAmount).coerceAtLeast(0.0))

                val reqPayload = mutableMapOf<String, Any>(
                    "creatorUid" to creatorUid,
                    "creatorHandle" to creatorHandle.trim().take(50).ifBlank { "@creator" },
                    "amountUsd" to cleanAmount,
                    "paymentMethod" to paymentMethod.name,
                    "fullName" to cleanFullName,
                    "accountOrWallet" to cleanAccount,
                    "status" to WithdrawalStatus.PENDING.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanAttachment.isNotEmpty()) {
                    reqPayload["attachmentImageUrl"] = cleanAttachment
                }

                tx.set(withdrawalRequestsCollection().document(requestId), reqPayload)
                tx.update(
                    creatorRef,
                    mapOf(
                        "viewsEarnings" to nextEarnings,
                        "lastWithdrawalRequestId" to requestId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(requestId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminConfirmWithdrawalPayout(
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        amountUsd: Double,
        paymentProofImageUrl: String
    ): Result<Unit> {
        if (requestId.isBlank() || creatorUid.isBlank()) {
            return Result.failure(IllegalArgumentException("Request ID and creator UID required"))
        }
        val path = "withdrawal_requests/$requestId"
        return try {
            val cleanProof = paymentProofImageUrl.trim().take(1000)
            val reqUpdate = mutableMapOf<String, Any>(
                "status" to WithdrawalStatus.PAID.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanProof.isNotEmpty()) {
                reqUpdate["paymentProofImageUrl"] = cleanProof
            }

            val notifId = "notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val notifTemplate = createWithdrawalPaidNotification(
                handle = creatorHandle,
                amountUsd = amountUsd,
                recipientUid = creatorUid,
                id = notifId
            )

            val batch = db.batch()
            batch.update(withdrawalRequestsCollection().document(requestId), reqUpdate)
            batch.set(
                notificationsCollection().document(notifId),
                mapOf(
                    "recipientUid" to creatorUid,
                    "recipientHandle" to creatorHandle.ifBlank { "@creator" },
                    "messageAr" to notifTemplate.messageAr,
                    "messageEn" to notifTemplate.messageEn,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitSupportRequest(
        creatorUid: String,
        creatorHandle: String,
        selectedPackage: CreditPackage,
        message: String,
        receiptImageUrl: String
    ): Result<String> {
        val cleanMessage = message.trim().take(1000)
        val cleanReceipt = receiptImageUrl.trim().take(1000)
        if (creatorUid.isBlank()) {
            return Result.failure(IllegalStateException("Authenticated sign-in required"))
        }
        if (cleanMessage.isEmpty() && cleanReceipt.length < 8) {
            return Result.failure(IllegalArgumentException("Message or receipt image is required"))
        }
        val requestId = "sup_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "support_requests/$requestId"
        return try {
            val cleanHandle = creatorHandle.trim().take(50).ifBlank { "@creator" }
            val payload = mutableMapOf<String, Any>(
                "creatorUid" to creatorUid,
                "creatorHandle" to cleanHandle,
                "packageId" to selectedPackage.id.take(40),
                "packageTitleAr" to selectedPackage.titleAr.take(100),
                "packageTitleEn" to selectedPackage.titleEn.take(100),
                "packagePriceLabel" to "${selectedPackage.priceMad} MAD / $${selectedPackage.priceUsd}".take(40),
                "message" to cleanMessage,
                "status" to SupportRequestStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanReceipt.isNotEmpty()) {
                payload["receiptImageUrl"] = cleanReceipt
            }
            supportRequestsCollection().document(requestId).set(payload).await()
            Result.success(requestId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfileAndPropagate(
        uid: String,
        displayName: String,
        handle: String,
        avatarUrl: String,
        existingUploadTimestamps: Set<String>,
        knownReelIds: List<String>
    ): Result<Unit> {
        val cleanName = displayName.trim().take(100)
        val cleanHandle = normalizeCreatorHandle(handle, fallback = "")
        if (uid.isBlank() || cleanName.isEmpty() || cleanHandle.length < 3) {
            return Result.failure(IllegalArgumentException("Valid display name and @username are required"))
        }
        val cleanAvatar = avatarUrl.trim().take(1000)
        val initials = deriveAvatarInitials(cleanName, cleanHandle)
        val path = "users/$uid"
        return try {
            val userRef = usersCollection().document(uid)
            val creatorRef = creatorsCollection().document(uid)
            val userExists = userRef.get().await().exists()
            val creatorExists = creatorRef.get().await().exists()

            val updatedUploads = existingUploadTimestamps.map { entry ->
                val rest = entry.substringAfter("|", "")
                if (rest.isNotEmpty()) "${cleanHandle.lowercase()}|$rest" else entry
            }.takeLast(50)

            val pendingWrites = mutableListOf<Pair<DocumentReference, Map<String, Any>>>()

            if (userExists) {
                pendingWrites.add(
                    userRef to mapOf(
                        "displayName" to cleanName,
                        "handle" to cleanHandle,
                        "avatarUrl" to cleanAvatar,
                        "uploadTimestamps" to updatedUploads,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (creatorExists) {
                pendingWrites.add(
                    creatorRef to mapOf(
                        "displayName" to cleanName,
                        "handle" to cleanHandle,
                        "avatarInitials" to initials,
                        "avatarUrl" to cleanAvatar,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val ownReelsSnap = reelsCollection()
                .whereEqualTo("creatorUid", uid)
                .get()
                .await()

            ownReelsSnap.documents.forEach { reelDoc ->
                pendingWrites.add(
                    reelDoc.reference to mapOf(
                        "creatorHandle" to cleanHandle,
                        "creatorDisplayName" to cleanName,
                        "creatorAvatarInitials" to initials,
                        "creatorAvatarUrl" to cleanAvatar,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val ownGuidesSnap = guidesCollection()
                .whereEqualTo("creatorUid", uid)
                .get()
                .await()

            ownGuidesSnap.documents.forEach { guideDoc ->
                pendingWrites.add(
                    guideDoc.reference to mapOf(
                        "creatorHandle" to cleanHandle,
                        "creatorDisplayName" to cleanName,
                        "creatorAvatarInitials" to initials,
                        "creatorAvatarUrl" to cleanAvatar,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val candidateReelIds = (knownReelIds + ownReelsSnap.documents.map { it.id }).distinct()
            for (reelId in candidateReelIds) {
                val commentsSnap = reelsCollection()
                    .document(reelId)
                    .collection("comments")
                    .whereEqualTo("reelId", reelId)
                    .get()
                    .await()
                commentsSnap.documents
                    .filter { it.getString("authorUid") == uid }
                    .forEach { commentDoc ->
                        pendingWrites.add(
                            commentDoc.reference to mapOf(
                                "authorHandle" to cleanHandle,
                                "authorInitials" to initials,
                                "authorAvatarUrl" to cleanAvatar,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
            }

            pendingWrites.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, payload) -> batch.update(ref, payload) }
                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishReel(
        creatorUid: String,
        creatorHandle: String,
        creatorDisplayName: String,
        creatorInitials: String,
        creatorAvatarUrl: String,
        creatorVerified: Boolean,
        title: String,
        onVideoText: String,
        tag: String,
        category: ReelCategory,
        durationSeconds: Int,
        targetCountry: TargetCountry,
        videoUrl: String,
        banner: AffiliateBanner?,
        existingUploadTimestamps: Set<String>
    ): Result<String> {
        val cleanTitle = title.trim().take(200)
        if (creatorUid.isBlank() || cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title and authenticated creator required"))
        }
        val reelId = "reel_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "reels/$reelId"
        return try {
            val cleanHandle = creatorHandle.trim().take(50).ifBlank { "@creator" }
            val cleanDisplayName = creatorDisplayName.trim().take(100).ifBlank { cleanHandle }
            val cleanInitials = creatorInitials.trim().take(4).ifBlank { "SR" }
            val cleanAvatarUrl = creatorAvatarUrl.trim().take(1000)
            val cleanOnVideoText = onVideoText.trim().take(120)
            val cleanTag = tag.trim().take(60)
            val safeTagAr = cleanTag.ifEmpty { "حل يومي" }
            val safeTagEn = cleanTag.ifEmpty { "Daily Fix" }
            val clampedDuration = durationSeconds.coerceIn(1, 30)

            val bannerMap: Map<String, Any?>? = banner?.let { b ->
                val map = mutableMapOf<String, Any?>(
                    "actionType" to b.actionType.name,
                    "productNameAr" to b.productNameAr.trim().take(150),
                    "productNameEn" to b.productNameEn.trim().take(150),
                    "descriptionAr" to b.descriptionAr.trim().take(300),
                    "descriptionEn" to b.descriptionEn.trim().take(300),
                    "priceUsd" to b.priceUsd.coerceAtLeast(0.0),
                    "url" to b.url.trim().take(1000),
                    "realClicks" to 0,
                    "freeClicksLimit" to 25,
                    "manuallyVerifiedStore" to false,
                    "enabledByAdmin" to true,
                    "rewardText" to b.rewardText.trim().take(300),
                    "advertiserContact" to b.advertiserContact.trim().take(200)
                )
                b.productImageUri?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    map["productImageUrl"] = it.take(1000)
                }
                b.rewardType?.let { map["rewardType"] = it.name }
                b.promoCode.trim().takeIf { it.isNotEmpty() }?.let {
                    map["promoCode"] = it.take(40)
                }
                map.filterValues { it != null }
            }

            val reelPayload = mutableMapOf<String, Any?>(
                "creatorUid" to creatorUid,
                "creatorHandle" to cleanHandle,
                "creatorDisplayName" to cleanDisplayName,
                "creatorAvatarInitials" to cleanInitials,
                "creatorVerified" to creatorVerified,
                "titleAr" to cleanTitle,
                "titleEn" to cleanTitle,
                "problemTagAr" to safeTagAr,
                "problemTagEn" to safeTagEn,
                "category" to category.name,
                "durationSeconds" to clampedDuration,
                "targetCountry" to targetCountry.code,
                "likesCount" to 1,
                "sharesCount" to 0,
                "commentsCount" to 0,
                "viewsCount" to 0,
                "accentHex" to 0xFFFF4D67L,
                "videoUrl" to videoUrl.trim().take(1000),
                "pinned" to false,
                "underReview" to false,
                "reportCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanAvatarUrl.isNotEmpty()) {
                reelPayload["creatorAvatarUrl"] = cleanAvatarUrl
            }
            if (cleanOnVideoText.isNotEmpty()) {
                reelPayload["onVideoText"] = cleanOnVideoText
            }
            if (bannerMap != null) {
                reelPayload["banner"] = bannerMap
            }

            val cutoff48h = System.currentTimeMillis() - (48L * 60L * 60L * 1000L)
            val prunedEntries = existingUploadTimestamps.filter { item ->
                val ts = item.substringAfter("|").substringBefore("|").toLongOrNull() ?: 0L
                ts > cutoff48h
            }
            val nextEntry = buildUploadTimestampEntry(
                handle = cleanHandle,
                timestampMillis = System.currentTimeMillis()
            )
            val updatedUploads = (prunedEntries + nextEntry).takeLast(45)

            val batch = db.batch()
            batch.set(reelsCollection().document(reelId), reelPayload.filterValues { it != null })
            batch.update(
                usersCollection().document(creatorUid),
                mapOf(
                    "uploadTimestamps" to updatedUploads,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reelId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(uid: String, reelId: String): Result<Boolean> {
        if (uid.isBlank() || reelId.isBlank()) return Result.success(false)
        val path = "reels/$reelId"
        return try {
            val nowLiked = db.runTransaction { tx ->
                val userRef = usersCollection().document(uid)
                val reelRef = reelsCollection().document(reelId)
                val userSnap = tx.get(userRef)
                val reelSnap = tx.get(reelRef)
                if (!userSnap.exists() || !reelSnap.exists()) return@runTransaction false

                val currentLiked = (userSnap.get("likedVideoIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()
                val alreadyLiked = currentLiked.contains(reelId)
                val currentLikesCount = (reelSnap.getLong("likesCount") ?: 0L).toInt()
                val nextLikesCount = if (alreadyLiked) {
                    currentLiked.remove(reelId)
                    (currentLikesCount - 1).coerceAtLeast(0)
                } else {
                    currentLiked.add(reelId)
                    currentLikesCount + 1
                }
                if (nextLikesCount != currentLikesCount) {
                    tx.update(
                        reelRef,
                        mapOf(
                            "likesCount" to nextLikesCount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    userRef,
                    mapOf(
                        "likedVideoIds" to currentLiked.takeLast(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                !alreadyLiked
            }.await()
            Result.success(nowLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollowCreator(
        followerUid: String,
        targetCreatorUid: String
    ): Result<Boolean> {
        if (followerUid.isBlank() || targetCreatorUid.isBlank() || followerUid == targetCreatorUid) {
            return Result.success(false)
        }
        val path = "creators/$targetCreatorUid/followers/$followerUid"
        return try {
            val nowFollowing = db.runTransaction { tx ->
                val userRef = usersCollection().document(followerUid)
                val creatorRef = creatorsCollection().document(targetCreatorUid)
                val followRef = creatorRef.collection("followers").document(followerUid)

                val userSnap = tx.get(userRef)
                val creatorSnap = tx.get(creatorRef)
                val followSnap = tx.get(followRef)

                if (!userSnap.exists() || !creatorSnap.exists()) return@runTransaction false

                val alreadyFollowing = followSnap.exists()
                val currentFollowersCount = (creatorSnap.getLong("followersCount") ?: 0L)
                    .toInt()
                    .coerceAtLeast(0)
                val currentFollowing = (userSnap.get("followingUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()

                if (alreadyFollowing) {
                    tx.delete(followRef)
                    if (currentFollowersCount > 0) {
                        tx.update(
                            creatorRef,
                            mapOf(
                                "followersCount" to (currentFollowersCount - 1).coerceAtLeast(0),
                                "lastFollowerByUid" to followerUid,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    currentFollowing.removeAll { it == targetCreatorUid }
                    tx.update(
                        userRef,
                        mapOf(
                            "followingUids" to currentFollowing.distinct().takeLast(500),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    false
                } else {
                    tx.set(
                        followRef,
                        mapOf(
                            "followerUid" to followerUid,
                            "targetCreatorUid" to targetCreatorUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        creatorRef,
                        mapOf(
                            "followersCount" to currentFollowersCount + 1,
                            "lastFollowerByUid" to followerUid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (!currentFollowing.contains(targetCreatorUid)) {
                        currentFollowing.add(targetCreatorUid)
                    }
                    tx.update(
                        userRef,
                        mapOf(
                            "followingUids" to currentFollowing.distinct().takeLast(500),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    true
                }
            }.await()
            Result.success(nowFollowing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSave(uid: String, reelId: String): Result<Boolean> {
        if (uid.isBlank() || reelId.isBlank()) return Result.success(false)
        val path = "users/$uid"
        return try {
            val nowSaved = db.runTransaction { tx ->
                val userRef = usersCollection().document(uid)
                val userSnap = tx.get(userRef)
                if (!userSnap.exists()) return@runTransaction false
                val currentSaved = (userSnap.get("savedVideoIds") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()
                val alreadySaved = currentSaved.contains(reelId)
                if (alreadySaved) {
                    currentSaved.remove(reelId)
                } else {
                    currentSaved.add(reelId)
                }
                tx.update(
                    userRef,
                    mapOf(
                        "savedVideoIds" to currentSaved.takeLast(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                !alreadySaved
            }.await()
            Result.success(nowSaved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementShareCount(reelId: String): Result<Unit> {
        if (reelId.isBlank()) return Result.success(Unit)
        val path = "reels/$reelId"
        return try {
            db.runTransaction { tx ->
                val reelRef = reelsCollection().document(reelId)
                val snap = tx.get(reelRef)
                if (!snap.exists()) return@runTransaction
                val currentShares = (snap.getLong("sharesCount") ?: 0L).toInt()
                tx.update(
                    reelRef,
                    mapOf(
                        "sharesCount" to currentShares + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordUniqueClick(uid: String, reelId: String): Result<Boolean> {
        if (uid.isBlank() || reelId.isBlank()) return Result.success(false)
        val path = "reels/$reelId/clicks/$uid"
        return try {
            val counted = db.runTransaction { tx ->
                val reelRef = reelsCollection().document(reelId)
                val clickRef = reelRef.collection("clicks").document(uid)
                val userRef = usersCollection().document(uid)

                val clickSnap = tx.get(clickRef)
                if (clickSnap.exists()) return@runTransaction false

                val reelSnap = tx.get(reelRef)
                if (!reelSnap.exists()) return@runTransaction false

                @Suppress("UNCHECKED_CAST")
                val bannerMap = reelSnap.get("banner") as? Map<String, Any?> ?: return@runTransaction false
                val creatorUid = reelSnap.getString("creatorUid").orEmpty()
                val currentRealClicks = (bannerMap["realClicks"] as? Number)?.toInt() ?: 0
                val freeLimit = (bannerMap["freeClicksLimit"] as? Number)?.toInt() ?: 25

                val userSnap = tx.get(userRef)
                val creatorRef = if (creatorUid.isNotBlank()) creatorsCollection().document(creatorUid) else null
                val creatorSnap = creatorRef?.let { tx.get(it) }

                tx.set(
                    clickRef,
                    mapOf(
                        "uid" to uid,
                        "reelId" to reelId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    reelRef,
                    mapOf(
                        "banner.realClicks" to currentRealClicks + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (userSnap.exists()) {
                    val clickedIds = (userSnap.get("clickedVideoIds") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.toMutableList()
                        ?: mutableListOf()
                    if (!clickedIds.contains(reelId)) {
                        clickedIds.add(reelId)
                        tx.update(
                            userRef,
                            mapOf(
                                "clickedVideoIds" to clickedIds.takeLast(1000),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                if (currentRealClicks >= freeLimit && creatorRef != null && creatorSnap != null && creatorSnap.exists()) {
                    val isVip = creatorSnap.getBoolean("vip") ?: false
                    val balance = (creatorSnap.getLong("paidClicksBalance") ?: 0L).toInt()
                    if (!isVip && balance > 0) {
                        tx.update(
                            creatorRef,
                            mapOf(
                                "paidClicksBalance" to balance - 1,
                                "lastDebitedReelId" to reelId,
                                "lastDebitedByUid" to uid,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                true
            }.await()
            Result.success(counted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitComment(
        uid: String,
        authorHandle: String,
        authorInitials: String,
        authorAvatarUrl: String,
        reelId: String,
        cleanText: String
    ): Result<Unit> {
        val text = cleanText.trim().take(500)
        if (uid.isBlank() || reelId.isBlank() || text.isEmpty()) {
            return Result.failure(IllegalArgumentException("Comment text cannot be empty"))
        }
        val commentId = "c_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "reels/$reelId/comments/$commentId"
        return try {
            db.runTransaction { tx ->
                val reelRef = reelsCollection().document(reelId)
                val reelSnap = tx.get(reelRef)
                if (!reelSnap.exists()) return@runTransaction
                val currentCount = (reelSnap.getLong("commentsCount") ?: 0L).toInt()

                val commentRef = reelRef.collection("comments").document(commentId)
                val payload = mutableMapOf<String, Any>(
                    "reelId" to reelId,
                    "authorUid" to uid,
                    "authorHandle" to authorHandle.trim().take(50).ifBlank { "@creator" },
                    "authorInitials" to authorInitials.trim().take(4).ifBlank { "SR" },
                    "textAr" to text,
                    "textEn" to text,
                    "likesCount" to 0,
                    "likedByUids" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val cleanAvatar = authorAvatarUrl.trim().take(1000)
                if (cleanAvatar.isNotEmpty()) {
                    payload["authorAvatarUrl"] = cleanAvatar
                }
                tx.set(commentRef, payload)
                tx.update(
                    reelRef,
                    mapOf(
                        "commentsCount" to currentCount + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCommentLike(uid: String, reelId: String, commentId: String): Result<Unit> {
        if (uid.isBlank() || reelId.isBlank() || commentId.isBlank()) return Result.success(Unit)
        val path = "reels/$reelId/comments/$commentId"
        return try {
            db.runTransaction { tx ->
                val commentRef = reelsCollection().document(reelId).collection("comments").document(commentId)
                val snap = tx.get(commentRef)
                if (!snap.exists()) return@runTransaction
                val likedBy = (snap.get("likedByUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()
                val currentCount = (snap.getLong("likesCount") ?: 0L).toInt()
                val nextCount = if (likedBy.contains(uid)) {
                    likedBy.remove(uid)
                    (currentCount - 1).coerceAtLeast(0)
                } else {
                    likedBy.add(uid)
                    currentCount + 1
                }
                tx.update(
                    commentRef,
                    mapOf(
                        "likedByUids" to likedBy.takeLast(500),
                        "likesCount" to nextCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitVideoReport(
        uid: String,
        reporterHandle: String,
        videoId: String,
        reason: ReportReason
    ): Result<ReportSubmissionResult> {
        if (uid.isBlank() || videoId.isBlank()) {
            return Result.failure(IllegalArgumentException("Authenticated report required"))
        }
        val reportId = "${videoId}_$uid"
        val path = "reports/$reportId"
        return try {
            val result = db.runTransaction { tx ->
                val reportRef = reportsCollection().document(reportId)
                val reelRef = reelsCollection().document(videoId)
                val userRef = usersCollection().document(uid)

                if (tx.get(reportRef).exists()) {
                    return@runTransaction ReportSubmissionResult.AlreadyReported
                }
                val reelSnap = tx.get(reelRef)
                if (!reelSnap.exists()) {
                    return@runTransaction ReportSubmissionResult.AlreadyReported
                }
                val userSnap = tx.get(userRef)

                val currentReportCount = (reelSnap.getLong("reportCount") ?: 0L).toInt()
                val nextCount = currentReportCount + 1
                val existingUnderReview = reelSnap.getBoolean("underReview") ?: false
                val nextUnderReview = if (nextCount >= 5) true else existingUnderReview
                val normalizedHandle = reporterHandle.trim().take(60).ifBlank { "@viewer" }

                tx.set(
                    reportRef,
                    mapOf(
                        "videoId" to videoId,
                        "reporterUid" to uid,
                        "reporterKey" to normalizedHandle,
                        "reason" to reason.name,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    reelRef,
                    mapOf(
                        "reportCount" to nextCount,
                        "underReview" to nextUnderReview,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (userSnap.exists()) {
                    val reportedIds = (userSnap.get("reportedVideoIds") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.toMutableList()
                        ?: mutableListOf()
                    if (!reportedIds.contains(videoId)) {
                        reportedIds.add(videoId)
                        tx.update(
                            userRef,
                            mapOf(
                                "reportedVideoIds" to reportedIds.takeLast(500),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                ReportSubmissionResult.Accepted(
                    report = VideoReport(
                        id = reportId,
                        videoId = videoId,
                        reporterUid = uid,
                        reporterKey = normalizedHandle,
                        reason = reason
                    ),
                    distinctReportCount = nextCount,
                    shouldAutoHide = nextUnderReview
                )
            }.await()
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleBanner(videoId: String): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            db.runTransaction { tx ->
                val ref = reelsCollection().document(videoId)
                val snap = tx.get(ref)
                @Suppress("UNCHECKED_CAST")
                val banner = snap.get("banner") as? Map<String, Any?> ?: return@runTransaction
                val current = banner["enabledByAdmin"] as? Boolean ?: true
                tx.update(
                    ref,
                    mapOf(
                        "banner.enabledByAdmin" to !current,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleManualVerify(videoId: String): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            db.runTransaction { tx ->
                val ref = reelsCollection().document(videoId)
                val snap = tx.get(ref)
                @Suppress("UNCHECKED_CAST")
                val banner = snap.get("banner") as? Map<String, Any?> ?: return@runTransaction
                val current = banner["manuallyVerifiedStore"] as? Boolean ?: false
                tx.update(
                    ref,
                    mapOf(
                        "banner.manuallyVerifiedStore" to !current,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminTogglePin(videoId: String): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            db.runTransaction { tx ->
                val ref = reelsCollection().document(videoId)
                val snap = tx.get(ref)
                if (!snap.exists()) return@runTransaction
                val current = snap.getBoolean("pinned") ?: false
                tx.update(
                    ref,
                    mapOf(
                        "pinned" to !current,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReelContentAndBanner(
        reelId: String,
        title: String,
        onVideoText: String,
        category: ReelCategory,
        targetCountry: TargetCountry,
        banner: AffiliateBanner?
    ): Result<Unit> {
        val cleanTitle = title.trim().take(200)
        if (reelId.isBlank() || cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Reel ID and title required"))
        }
        val path = "reels/$reelId"
        return try {
            db.runTransaction { tx ->
                val ref = reelsCollection().document(reelId)
                val snap = tx.get(ref)
                if (!snap.exists()) throw IllegalStateException("Reel not found")

                @Suppress("UNCHECKED_CAST")
                val existingBanner = snap.get("banner") as? Map<String, Any?>
                val updates = mutableMapOf<String, Any>(
                    "titleAr" to cleanTitle,
                    "titleEn" to cleanTitle,
                    "onVideoText" to onVideoText.trim().take(120),
                    "category" to category.name,
                    "targetCountry" to targetCountry.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (banner != null) {
                    updates["banner"] = buildPreservedBannerMap(
                        incomingBanner = banner,
                        existingBanner = existingBanner
                    )
                }
                tx.update(ref, updates)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOwnVideo(videoId: String): Result<Unit> {
        if (videoId.isBlank()) return Result.failure(IllegalArgumentException("Video ID required"))
        val path = "reels/$videoId"
        return try {
            reelsCollection().document(videoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteVideo(videoId: String): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            val matchingReports = reportsCollection()
                .whereEqualTo("videoId", videoId)
                .get()
                .await()
            val batch = db.batch()
            batch.delete(reelsCollection().document(videoId))
            matchingReports.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetCreatorBanned(creatorUid: String, banned: Boolean): Result<Unit> {
        if (creatorUid.isBlank()) return Result.success(Unit)
        val path = "creators/$creatorUid"
        return try {
            creatorsCollection().document(creatorUid).update(
                mapOf(
                    "banned" to banned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddCreditsAndNotify(
        creatorUid: String,
        creatorHandle: String,
        amount: Int,
        supportRequestId: String? = null
    ): Result<Unit> {
        if (creatorUid.isBlank() || amount <= 0) return Result.success(Unit)
        val path = "creators/$creatorUid"
        return try {
            val creatorRef = creatorsCollection().document(creatorUid)
            val snap = creatorRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val currentBalance = (snap.getLong("paidClicksBalance") ?: 0L).toInt()
            val creatorReels = reelsCollection().whereEqualTo("creatorUid", creatorUid).get().await()
            val notifId = "notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val template = createCreditActivationNotification(
                handle = creatorHandle,
                amountAdded = amount,
                isVipActivated = false,
                recipientUid = creatorUid,
                id = notifId
            )

            val batch = db.batch()
            batch.update(
                creatorRef,
                mapOf(
                    "paidClicksBalance" to (currentBalance + amount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            creatorReels.documents.forEach { reelDoc ->
                @Suppress("UNCHECKED_CAST")
                val banner = reelDoc.get("banner") as? Map<String, Any?>
                if (banner != null && (banner["enabledByAdmin"] as? Boolean) == false) {
                    batch.update(
                        reelDoc.reference,
                        mapOf(
                            "banner.enabledByAdmin" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.set(
                notificationsCollection().document(notifId),
                mapOf(
                    "recipientUid" to creatorUid,
                    "recipientHandle" to creatorHandle.ifBlank { "@creator" },
                    "messageAr" to template.messageAr,
                    "messageEn" to template.messageEn,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            if (!supportRequestId.isNullOrBlank()) {
                batch.update(
                    supportRequestsCollection().document(supportRequestId),
                    mapOf(
                        "status" to SupportRequestStatus.FULFILLED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleVipAndNotify(
        creatorUid: String,
        creatorHandle: String,
        forceActivate: Boolean = false,
        supportRequestId: String? = null
    ): Result<Unit> {
        if (creatorUid.isBlank()) return Result.success(Unit)
        val path = "creators/$creatorUid"
        return try {
            val creatorRef = creatorsCollection().document(creatorUid)
            val snap = creatorRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val currentVip = snap.getBoolean("vip") ?: false
            val nextVip = if (forceActivate) true else !currentVip

            val batch = db.batch()
            batch.update(
                creatorRef,
                mapOf(
                    "vip" to nextVip,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (nextVip) {
                val creatorReels = reelsCollection().whereEqualTo("creatorUid", creatorUid).get().await()
                creatorReels.documents.forEach { reelDoc ->
                    @Suppress("UNCHECKED_CAST")
                    val banner = reelDoc.get("banner") as? Map<String, Any?>
                    if (banner != null && (banner["enabledByAdmin"] as? Boolean) == false) {
                        batch.update(
                            reelDoc.reference,
                            mapOf(
                                "banner.enabledByAdmin" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                val notifId = "notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val template = createCreditActivationNotification(
                    handle = creatorHandle,
                    amountAdded = 0,
                    isVipActivated = true,
                    recipientUid = creatorUid,
                    id = notifId
                )
                batch.set(
                    notificationsCollection().document(notifId),
                    mapOf(
                        "recipientUid" to creatorUid,
                        "recipientHandle" to creatorHandle.ifBlank { "@creator" },
                        "messageAr" to template.messageAr,
                        "messageEn" to template.messageEn,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (!supportRequestId.isNullOrBlank()) {
                batch.update(
                    supportRequestsCollection().document(supportRequestId),
                    mapOf(
                        "status" to SupportRequestStatus.FULFILLED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReplyToSupportRequest(
        requestId: String,
        creatorUid: String,
        creatorHandle: String,
        replyText: String
    ): Result<Unit> {
        val cleanReply = replyText.trim().take(900)
        if (requestId.isBlank() || creatorUid.isBlank() || cleanReply.isEmpty()) {
            return Result.failure(IllegalArgumentException("Reply text is required"))
        }
        val path = "support_requests/$requestId"
        return try {
            val reqRef = supportRequestsCollection().document(requestId)
            val reqSnap = reqRef.get().await()
            if (!reqSnap.exists()) {
                return Result.failure(IllegalStateException("Support request not found"))
            }
            val currentStatus = reqSnap.getString("status").orEmpty()
            val nextStatus = if (currentStatus == SupportRequestStatus.FULFILLED.name) {
                SupportRequestStatus.FULFILLED.name
            } else {
                SupportRequestStatus.REPLIED.name
            }

            val notifId = "notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val template = createAdminReplyNotification(
                handle = creatorHandle,
                replyText = cleanReply,
                recipientUid = creatorUid,
                id = notifId
            )

            val batch = db.batch()
            batch.update(
                reqRef,
                mapOf(
                    "adminReply" to cleanReply,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notificationsCollection().document(notifId),
                mapOf(
                    "recipientUid" to creatorUid,
                    "recipientHandle" to creatorHandle.ifBlank { "@creator" },
                    "messageAr" to template.messageAr,
                    "messageEn" to template.messageEn,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRechargeAndReactivateVideo(
        videoId: String,
        creatorUid: String,
        creatorHandle: String,
        amount: Int = 200
    ): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            val batch = db.batch()
            if (creatorUid.isNotBlank()) {
                val creatorRef = creatorsCollection().document(creatorUid)
                val creatorSnap = creatorRef.get().await()
                if (creatorSnap.exists()) {
                    val currentBalance = (creatorSnap.getLong("paidClicksBalance") ?: 0L).toInt()
                    batch.update(
                        creatorRef,
                        mapOf(
                            "paidClicksBalance" to (currentBalance + amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                val notifId = "notif_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
                val template = createCreditActivationNotification(
                    handle = creatorHandle,
                    amountAdded = amount,
                    isVipActivated = false,
                    recipientUid = creatorUid,
                    id = notifId
                )
                batch.set(
                    notificationsCollection().document(notifId),
                    mapOf(
                        "recipientUid" to creatorUid,
                        "recipientHandle" to creatorHandle.ifBlank { "@creator" },
                        "messageAr" to template.messageAr,
                        "messageEn" to template.messageEn,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val reelRef = reelsCollection().document(videoId)
            val reelSnap = reelRef.get().await()
            @Suppress("UNCHECKED_CAST")
            val banner = reelSnap.get("banner") as? Map<String, Any?>
            if (reelSnap.exists() && banner != null) {
                batch.update(
                    reelRef,
                    mapOf(
                        "banner.enabledByAdmin" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDismissReportsAndRestoreVideo(videoId: String): Result<Unit> {
        val path = "reels/$videoId"
        return try {
            val matchingReports = reportsCollection()
                .whereEqualTo("videoId", videoId)
                .get()
                .await()
            val batch = db.batch()
            batch.update(
                reelsCollection().document(videoId),
                mapOf(
                    "underReview" to false,
                    "reportCount" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            matchingReports.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(uid: String): Result<Unit> {
        if (uid.isBlank()) return Result.success(Unit)
        val path = "notifications"
        return try {
            val unreadSnap = notificationsCollection()
                .whereEqualTo("recipientUid", uid)
                .get()
                .await()
            val unreadDocs = unreadSnap.documents.filter { !(it.getBoolean("read") ?: false) }
            if (unreadDocs.isEmpty()) return Result.success(Unit)

            val batch = db.batch()
            unreadDocs.forEach { doc ->
                batch.update(doc.reference, mapOf("read" to true))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeGuides(uid: String, isAdmin: Boolean): Flow<List<GuideArticle>> {
        return if (isAdmin) {
            guidesCollection().snapshots().map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toGuideArticle() }
                    .sortedWith(
                        compareByDescending<GuideArticle> { it.isPinned }
                            .thenByDescending { it.createdAtMillis }
                    )
            }
        } else if (uid.isBlank()) {
            guidesCollection()
                .whereEqualTo("underReview", false)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { it.toGuideArticle() }
                        .sortedWith(
                            compareByDescending<GuideArticle> { it.isPinned }
                                .thenByDescending { it.createdAtMillis }
                        )
                }
        } else {
            val publicFlow = guidesCollection()
                .whereEqualTo("underReview", false)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toGuideArticle() } }

            val ownFlow = guidesCollection()
                .whereEqualTo("creatorUid", uid)
                .snapshots()
                .map { snapshot -> snapshot.documents.mapNotNull { it.toGuideArticle() } }

            combine(publicFlow, ownFlow) { publicList, ownList ->
                (publicList + ownList)
                    .associateBy { it.id }
                    .values
                    .sortedWith(
                        compareByDescending<GuideArticle> { it.isPinned }
                            .thenByDescending { it.createdAtMillis }
                    )
            }
        }
    }

    suspend fun publishGuide(
        creatorUid: String,
        creatorHandle: String,
        creatorDisplayName: String,
        creatorInitials: String,
        creatorAvatarUrl: String,
        creatorVerified: Boolean,
        title: String,
        coverImageUrl: String,
        content: String,
        targetCountry: TargetCountry,
        banner: AffiliateBanner?
    ): Result<String> {
        val cleanTitle = title.trim().take(180)
        val cleanContent = content.trim().take(12000)
        val cleanCover = coverImageUrl.trim().take(1000)
        if (creatorUid.isBlank() || cleanTitle.length < 3 || cleanContent.length < 10 || cleanCover.isEmpty()) {
            return Result.failure(IllegalArgumentException("Guide title, cover image, and detailed content are required"))
        }
        val guideId = "guide_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "guides/$guideId"
        return try {
            val cleanHandle = creatorHandle.trim().take(50).ifBlank { "@creator" }
            val cleanDisplayName = creatorDisplayName.trim().take(100).ifBlank { cleanHandle }
            val cleanInitials = creatorInitials.trim().take(4).ifBlank { "SR" }
            val cleanAvatarUrl = creatorAvatarUrl.trim().take(1000)
            val seoSlug = generateSeoSlug(cleanTitle, fallbackId = guideId)
            val seoMeta = generateSeoMetaDescription(cleanContent)

            val bannerMap: Map<String, Any?>? = banner?.let { b ->
                val map = mutableMapOf<String, Any?>(
                    "actionType" to b.actionType.name,
                    "productNameAr" to b.productNameAr.trim().take(150),
                    "productNameEn" to b.productNameEn.trim().take(150),
                    "descriptionAr" to b.descriptionAr.trim().take(300),
                    "descriptionEn" to b.descriptionEn.trim().take(300),
                    "priceUsd" to b.priceUsd.coerceAtLeast(0.0),
                    "url" to b.url.trim().take(1000),
                    "realClicks" to 0,
                    "freeClicksLimit" to 25,
                    "manuallyVerifiedStore" to false,
                    "enabledByAdmin" to true,
                    "rewardText" to b.rewardText.trim().take(300),
                    "advertiserContact" to b.advertiserContact.trim().take(200)
                )
                b.productImageUri?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    map["productImageUrl"] = it.take(1000)
                }
                b.rewardType?.let { map["rewardType"] = it.name }
                b.promoCode.trim().takeIf { it.isNotEmpty() }?.let {
                    map["promoCode"] = it.take(40)
                }
                map.filterValues { it != null }
            }

            val payload = mutableMapOf<String, Any?>(
                "creatorUid" to creatorUid,
                "creatorHandle" to cleanHandle,
                "creatorDisplayName" to cleanDisplayName,
                "creatorAvatarInitials" to cleanInitials,
                "creatorVerified" to creatorVerified,
                "title" to cleanTitle,
                "coverImageUrl" to cleanCover,
                "content" to cleanContent,
                "seoSlug" to seoSlug,
                "seoMetaDescription" to seoMeta,
                "targetCountry" to targetCountry.code,
                "sharesCount" to 0,
                "views" to 0,
                "pinned" to false,
                "underReview" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanAvatarUrl.isNotEmpty()) {
                payload["creatorAvatarUrl"] = cleanAvatarUrl
            }
            if (bannerMap != null) {
                payload["banner"] = bannerMap
            }

            guidesCollection().document(guideId).set(payload.filterValues { it != null }).await()
            Result.success(guideId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGuideUniqueClick(uid: String, guideId: String): Result<Boolean> {
        if (uid.isBlank() || guideId.isBlank()) return Result.success(false)
        val path = "guides/$guideId/clicks/$uid"
        return try {
            val counted = db.runTransaction { tx ->
                val guideRef = guidesCollection().document(guideId)
                val clickRef = guideRef.collection("clicks").document(uid)

                val clickSnap = tx.get(clickRef)
                if (clickSnap.exists()) return@runTransaction false

                val guideSnap = tx.get(guideRef)
                if (!guideSnap.exists()) return@runTransaction false

                @Suppress("UNCHECKED_CAST")
                val bannerMap = guideSnap.get("banner") as? Map<String, Any?> ?: return@runTransaction false
                val currentRealClicks = (bannerMap["realClicks"] as? Number)?.toInt() ?: 0

                tx.set(
                    clickRef,
                    mapOf(
                        "uid" to uid,
                        "guideId" to guideId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                tx.update(
                    guideRef,
                    mapOf(
                        "banner.realClicks" to currentRealClicks + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                true
            }.await()
            Result.success(counted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGuideUniqueView(
        viewerUid: String,
        deviceId: String,
        guideId: String
    ): Result<Boolean> {
        if (viewerUid.isBlank() || guideId.isBlank()) return Result.success(false)
        val path = "guides/$guideId/views/$viewerUid"
        return try {
            val counted = db.runTransaction { tx ->
                val guideRef = guidesCollection().document(guideId)
                val viewRef = guideRef.collection("views").document(viewerUid)
                if (tx.get(viewRef).exists()) return@runTransaction false

                val guideSnap = tx.get(guideRef)
                if (!guideSnap.exists()) return@runTransaction false

                val configSnap = tx.get(monetizationConfigDoc())
                val ratePer1000 = (configSnap.get("ratePer1000ViewsUsd") as? Number)?.toDouble()
                    ?.coerceIn(0.0, 100.0)
                    ?: DEFAULT_RATE_PER_1000_VIEWS_USD
                val perViewUsd = calculateEarningsPerView(ratePer1000)

                val creatorUid = guideSnap.getString("creatorUid").orEmpty()
                val creatorRef = if (creatorUid.isNotBlank()) creatorsCollection().document(creatorUid) else null
                val creatorSnap = creatorRef?.let { tx.get(it) }

                val currentViews = (guideSnap.getLong("views") ?: 0L).toInt()

                tx.set(
                    viewRef,
                    mapOf(
                        "uid" to viewerUid,
                        "guideId" to guideId,
                        "deviceId" to deviceId.take(128),
                        "earnedUsd" to perViewUsd,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    guideRef,
                    mapOf(
                        "views" to currentViews + 1,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (creatorRef != null && creatorSnap != null && creatorSnap.exists()) {
                    val currentTotalViews = creatorSnap.getLong("totalViews") ?: 0L
                    val currentEarnings = (creatorSnap.get("viewsEarnings") as? Number)?.toDouble() ?: 0.0
                    val nextEarnings = roundUsdEarnings(currentEarnings + perViewUsd)
                    tx.update(
                        creatorRef,
                        mapOf(
                            "viewsEarnings" to nextEarnings,
                            "totalViews" to currentTotalViews + 1L,
                            "lastViewedGuideId" to guideId,
                            "lastViewedByUid" to viewerUid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                true
            }.await()
            Result.success(counted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementGuideShareCount(guideId: String): Result<Unit> {
        if (guideId.isBlank()) return Result.success(Unit)
        val path = "guides/$guideId"
        return try {
            guidesCollection().document(guideId).update(
                mapOf(
                    "sharesCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGuideContentAndBanner(
        guideId: String,
        title: String,
        content: String,
        targetCountry: TargetCountry,
        banner: AffiliateBanner?
    ): Result<Unit> {
        val cleanTitle = title.trim().take(180)
        val cleanContent = content.trim().take(12000)
        if (guideId.isBlank() || cleanTitle.length < 3 || cleanContent.length < 10) {
            return Result.failure(IllegalArgumentException("Guide ID, title (>=3), and content (>=10) required"))
        }
        val path = "guides/$guideId"
        return try {
            db.runTransaction { tx ->
                val ref = guidesCollection().document(guideId)
                val snap = tx.get(ref)
                if (!snap.exists()) throw IllegalStateException("Guide not found")

                @Suppress("UNCHECKED_CAST")
                val existingBanner = snap.get("banner") as? Map<String, Any?>
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "seoSlug" to generateSeoSlug(cleanTitle, guideId).take(100),
                    "seoMetaDescription" to generateSeoMetaDescription(cleanContent).take(200),
                    "targetCountry" to targetCountry.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (banner != null) {
                    updates["banner"] = buildPreservedBannerMap(
                        incomingBanner = banner,
                        existingBanner = existingBanner
                    )
                }
                tx.update(ref, updates)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun buildPreservedBannerMap(
        incomingBanner: AffiliateBanner,
        existingBanner: Map<String, Any?>?
    ): Map<String, Any> {
        val preservedRealClicks = (existingBanner?.get("realClicks") as? Number)?.toInt() ?: 0
        val preservedFreeLimit = (existingBanner?.get("freeClicksLimit") as? Number)?.toInt() ?: 25
        val preservedManuallyVerified = existingBanner?.get("manuallyVerifiedStore") as? Boolean ?: false
        val preservedEnabledByAdmin = existingBanner?.get("enabledByAdmin") as? Boolean ?: true
        val existingImageUrl = existingBanner?.get("productImageUrl") as? String

        val map = mutableMapOf<String, Any>(
            "actionType" to incomingBanner.actionType.name,
            "productNameAr" to incomingBanner.productNameAr.trim().take(150).ifBlank { "Offer" },
            "productNameEn" to incomingBanner.productNameEn.trim().take(150).ifBlank { "Offer" },
            "descriptionAr" to incomingBanner.descriptionAr.trim().take(300),
            "descriptionEn" to incomingBanner.descriptionEn.trim().take(300),
            "priceUsd" to incomingBanner.priceUsd.coerceAtLeast(0.0),
            "url" to incomingBanner.url.trim().take(1000),
            "realClicks" to preservedRealClicks,
            "freeClicksLimit" to preservedFreeLimit,
            "manuallyVerifiedStore" to preservedManuallyVerified,
            "enabledByAdmin" to preservedEnabledByAdmin,
            "rewardText" to incomingBanner.rewardText.trim().take(300),
            "advertiserContact" to incomingBanner.advertiserContact.trim().take(200)
        )
        val finalImage = incomingBanner.productImageUri?.trim()?.takeIf { it.isNotEmpty() }
            ?: existingImageUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (!finalImage.isNullOrBlank()) {
            map["productImageUrl"] = finalImage.take(1000)
        }
        incomingBanner.rewardType?.let { map["rewardType"] = it.name }
        incomingBanner.promoCode.trim().takeIf { it.isNotEmpty() }?.let {
            map["promoCode"] = it.take(40)
        }
        return map
    }

    suspend fun adminDeleteGuide(guideId: String): Result<Unit> {
        if (guideId.isBlank()) return Result.failure(IllegalArgumentException("Guide ID required"))
        val path = "guides/$guideId"
        return try {
            guidesCollection().document(guideId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun DocumentSnapshot.toGuideArticle(): GuideArticle? {
        if (!exists()) return null
        val countryRaw = getString("targetCountry").orEmpty()
        val targetCountry = TargetCountry.entries.firstOrNull { it.code == countryRaw } ?: TargetCountry.ALL

        @Suppress("UNCHECKED_CAST")
        val bannerMap = get("banner") as? Map<String, Any?>
        val affiliateBanner = bannerMap?.let { map ->
            val actionRaw = map["actionType"] as? String ?: ""
            val actionType = ActionType.entries.firstOrNull { it.name == actionRaw } ?: ActionType.BUY
            val rewardRaw = map["rewardType"] as? String
            val rewardType = rewardRaw?.let { raw -> RewardType.entries.firstOrNull { it.name == raw } }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = map["productNameAr"] as? String ?: "",
                productNameEn = map["productNameEn"] as? String ?: "",
                descriptionAr = map["descriptionAr"] as? String ?: "",
                descriptionEn = map["descriptionEn"] as? String ?: "",
                priceUsd = (map["priceUsd"] as? Number)?.toDouble() ?: 0.0,
                url = map["url"] as? String ?: "",
                realClicks = (map["realClicks"] as? Number)?.toInt() ?: 0,
                productImageRes = null,
                productImageUri = map["productImageUrl"] as? String,
                freeClicksLimit = (map["freeClicksLimit"] as? Number)?.toInt() ?: 25,
                isManuallyVerifiedStore = map["manuallyVerifiedStore"] as? Boolean ?: false,
                isEnabledByAdmin = map["enabledByAdmin"] as? Boolean ?: true,
                rewardText = map["rewardText"] as? String ?: "",
                rewardType = rewardType,
                advertiserContact = map["advertiserContact"] as? String ?: "",
                promoCode = map["promoCode"] as? String ?: ""
            )
        }

        val createdAtMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: 0L

        val titleVal = getString("title").orEmpty()
        val contentVal = getString("content").orEmpty()
        return GuideArticle(
            id = id,
            creatorUid = getString("creatorUid").orEmpty(),
            creatorHandle = getString("creatorHandle").orEmpty(),
            creatorDisplayName = getString("creatorDisplayName").orEmpty(),
            creatorAvatarInitials = getString("creatorAvatarInitials").orEmpty().ifBlank { "SR" },
            creatorAvatarUrl = getString("creatorAvatarUrl").orEmpty(),
            isCreatorVerified = getBoolean("creatorVerified") ?: false,
            title = titleVal,
            coverImageUrl = getString("coverImageUrl").orEmpty(),
            content = contentVal,
            seoSlug = getString("seoSlug").orEmpty().ifBlank { generateSeoSlug(titleVal, id) },
            seoMetaDescription = getString("seoMetaDescription").orEmpty().ifBlank { generateSeoMetaDescription(contentVal) },
            targetCountry = targetCountry,
            affiliateBanner = affiliateBanner,
            sharesCount = (getLong("sharesCount") ?: 0L).toInt(),
            views = (getLong("views") ?: 0L).toInt(),
            isPinned = getBoolean("pinned") ?: false,
            isUnderReview = getBoolean("underReview") ?: false,
            createdAtMillis = createdAtMillis
        )
    }

    private fun DocumentSnapshot.toUserPrivateProfile(): UserPrivateProfile? {
        if (!exists()) return null
        val uidVal = getString("uid").orEmpty().ifBlank { id }
        return UserPrivateProfile(
            uid = uidVal,
            email = getString("email").orEmpty(),
            handle = getString("handle").orEmpty(),
            displayName = getString("displayName").orEmpty(),
            avatarUrl = getString("avatarUrl").orEmpty(),
            isAdmin = getBoolean("isAdmin") ?: false,
            likedVideoIds = stringSetField("likedVideoIds"),
            savedVideoIds = stringSetField("savedVideoIds"),
            clickedVideoIds = stringSetField("clickedVideoIds"),
            reportedVideoIds = stringSetField("reportedVideoIds"),
            followingUids = stringSetField("followingUids"),
            uploadTimestamps = stringSetField("uploadTimestamps")
        )
    }

    private fun DocumentSnapshot.toManagedUserAccount(): ManagedUserAccount? {
        if (!exists()) return null
        val uidVal = getString("uid").orEmpty().ifBlank { id }
        val emailVal = getString("email").orEmpty()
        val handleVal = getString("handle").orEmpty().ifBlank { "@creator" }
        val displayVal = getString("displayName").orEmpty().ifBlank { handleVal }
        val superAdmin = emailVal.trim().equals(ADMIN_EMAIL, ignoreCase = true)
        return ManagedUserAccount(
            uid = uidVal,
            email = emailVal,
            handle = handleVal,
            displayName = displayVal,
            avatarUrl = getString("avatarUrl").orEmpty(),
            isAdmin = superAdmin || (getBoolean("isAdmin") ?: false),
            isSuperAdmin = superAdmin
        )
    }

    private fun DocumentSnapshot.toCreatorAccount(): CreatorAccount? {
        if (!exists()) return null
        val handleVal = getString("handle").orEmpty()
        if (handleVal.isBlank()) return null
        return CreatorAccount(
            uid = getString("uid").orEmpty().ifBlank { id },
            handle = handleVal,
            displayName = getString("displayName").orEmpty(),
            avatarInitials = getString("avatarInitials").orEmpty(),
            avatarUrl = getString("avatarUrl").orEmpty(),
            paidClicksBalance = (getLong("paidClicksBalance") ?: 0L).toInt(),
            viewsEarnings = (get("viewsEarnings") as? Number)?.toDouble() ?: 0.0,
            totalViews = getLong("totalViews") ?: 0L,
            followersCount = (getLong("followersCount") ?: 0L).toInt().coerceAtLeast(0),
            isVip = getBoolean("vip") ?: false,
            isBanned = getBoolean("banned") ?: false,
            isVerified = getBoolean("verified") ?: false
        )
    }

    private fun DocumentSnapshot.toReelVideo(): ReelVideo? {
        if (!exists()) return null
        val categoryRaw = getString("category").orEmpty()
        val category = ReelCategory.entries.firstOrNull { it.name == categoryRaw } ?: ReelCategory.HACKS
        val countryRaw = getString("targetCountry").orEmpty()
        val targetCountry = TargetCountry.entries.firstOrNull { it.code == countryRaw } ?: TargetCountry.ALL

        @Suppress("UNCHECKED_CAST")
        val bannerMap = get("banner") as? Map<String, Any?>
        val affiliateBanner = bannerMap?.let { map ->
            val actionRaw = map["actionType"] as? String ?: ""
            val actionType = ActionType.entries.firstOrNull { it.name == actionRaw } ?: ActionType.BUY
            val rewardRaw = map["rewardType"] as? String
            val rewardType = rewardRaw?.let { raw -> RewardType.entries.firstOrNull { it.name == raw } }
            AffiliateBanner(
                actionType = actionType,
                productNameAr = map["productNameAr"] as? String ?: "",
                productNameEn = map["productNameEn"] as? String ?: "",
                descriptionAr = map["descriptionAr"] as? String ?: "",
                descriptionEn = map["descriptionEn"] as? String ?: "",
                priceUsd = (map["priceUsd"] as? Number)?.toDouble() ?: 0.0,
                url = map["url"] as? String ?: "",
                realClicks = (map["realClicks"] as? Number)?.toInt() ?: 0,
                productImageRes = null,
                productImageUri = map["productImageUrl"] as? String,
                freeClicksLimit = (map["freeClicksLimit"] as? Number)?.toInt() ?: 25,
                isManuallyVerifiedStore = map["manuallyVerifiedStore"] as? Boolean ?: false,
                isEnabledByAdmin = map["enabledByAdmin"] as? Boolean ?: true,
                rewardText = map["rewardText"] as? String ?: "",
                rewardType = rewardType,
                advertiserContact = map["advertiserContact"] as? String ?: "",
                promoCode = map["promoCode"] as? String ?: ""
            )
        }

        val createdAtMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: 0L

        return ReelVideo(
            id = id,
            creatorUid = getString("creatorUid").orEmpty(),
            creatorHandle = getString("creatorHandle").orEmpty(),
            creatorDisplayName = getString("creatorDisplayName").orEmpty(),
            creatorAvatarInitials = getString("creatorAvatarInitials").orEmpty(),
            creatorAvatarUrl = getString("creatorAvatarUrl").orEmpty(),
            isCreatorVerified = getBoolean("creatorVerified") ?: false,
            titleAr = getString("titleAr").orEmpty(),
            titleEn = getString("titleEn").orEmpty(),
            onVideoText = getString("onVideoText").orEmpty(),
            problemTagAr = getString("problemTagAr").orEmpty(),
            problemTagEn = getString("problemTagEn").orEmpty(),
            category = category,
            durationSeconds = (getLong("durationSeconds") ?: 15L).toInt().coerceIn(1, 30),
            targetCountry = targetCountry,
            likesCount = (getLong("likesCount") ?: 0L).toInt(),
            sharesCount = (getLong("sharesCount") ?: 0L).toInt(),
            commentsCount = (getLong("commentsCount") ?: 0L).toInt(),
            viewsCount = (getLong("viewsCount") ?: 0L).toInt(),
            accentHex = getLong("accentHex") ?: 0xFFFF4D67L,
            visualRes = null,
            localVideoUri = getString("videoUrl"),
            affiliateBanner = affiliateBanner,
            comments = emptyList(),
            isPinned = getBoolean("pinned") ?: false,
            isUnderReview = getBoolean("underReview") ?: false,
            reportCount = (getLong("reportCount") ?: 0L).toInt(),
            createdAtMillis = createdAtMillis
        )
    }

    private fun DocumentSnapshot.toReelComment(currentUid: String): ReelComment? {
        if (!exists()) return null
        val likedBy = (get("likedByUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        val (tsAr, tsEn) = formatRelativeTimestamp(createdMillis)
        return ReelComment(
            id = id,
            authorUid = getString("authorUid").orEmpty(),
            authorName = getString("authorHandle").orEmpty(),
            authorInitials = getString("authorInitials").orEmpty(),
            authorAvatarUrl = getString("authorAvatarUrl").orEmpty(),
            textAr = getString("textAr").orEmpty(),
            textEn = getString("textEn").orEmpty(),
            timestampAr = tsAr,
            timestampEn = tsEn,
            createdAtMillis = createdMillis,
            likesCount = (getLong("likesCount") ?: 0L).toInt(),
            isLiked = likedBy.contains(currentUid)
        )
    }

    private fun DocumentSnapshot.toVideoReport(): VideoReport? {
        if (!exists()) return null
        val reasonRaw = getString("reason").orEmpty()
        val reason = ReportReason.entries.firstOrNull { it.name == reasonRaw }
            ?: ReportReason.INAPPROPRIATE_CONTENT
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        return VideoReport(
            id = id,
            videoId = getString("videoId").orEmpty(),
            reporterUid = getString("reporterUid").orEmpty(),
            reporterKey = getString("reporterKey").orEmpty(),
            reason = reason,
            createdAtMillis = createdMillis
        )
    }

    private fun DocumentSnapshot.toCreatorNotification(): CreatorNotification? {
        if (!exists()) return null
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        val (tsAr, tsEn) = formatRelativeTimestamp(createdMillis)
        return CreatorNotification(
            id = id,
            recipientUid = getString("recipientUid").orEmpty(),
            recipientHandle = getString("recipientHandle").orEmpty(),
            messageAr = getString("messageAr").orEmpty(),
            messageEn = getString("messageEn").orEmpty(),
            timestampAr = tsAr,
            timestampEn = tsEn,
            isRead = getBoolean("read") ?: false,
            createdAtMillis = createdMillis
        )
    }

    private fun DocumentSnapshot.toSupportRequest(): SupportRequest? {
        if (!exists()) return null
        val statusRaw = getString("status").orEmpty()
        val status = SupportRequestStatus.entries.firstOrNull { it.name == statusRaw }
            ?: SupportRequestStatus.PENDING
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        val (tsAr, tsEn) = formatRelativeTimestamp(createdMillis)
        return SupportRequest(
            id = id,
            creatorUid = getString("creatorUid").orEmpty(),
            creatorHandle = getString("creatorHandle").orEmpty(),
            packageId = getString("packageId").orEmpty(),
            packageTitleAr = getString("packageTitleAr").orEmpty(),
            packageTitleEn = getString("packageTitleEn").orEmpty(),
            packagePriceLabel = getString("packagePriceLabel").orEmpty(),
            message = getString("message").orEmpty(),
            receiptImageUrl = getString("receiptImageUrl").orEmpty(),
            status = status,
            adminReply = getString("adminReply").orEmpty(),
            timestampAr = tsAr,
            timestampEn = tsEn,
            createdAtMillis = createdMillis
        )
    }

    private fun DocumentSnapshot.toWithdrawalRequest(): WithdrawalRequest? {
        if (!exists()) return null
        val methodRaw = getString("paymentMethod").orEmpty()
        val method = WithdrawalMethod.entries.firstOrNull { it.name == methodRaw }
            ?: WithdrawalMethod.MOROCCO_CIH_CASHPLUS
        val statusRaw = getString("status").orEmpty()
        val status = WithdrawalStatus.entries.firstOrNull { it.name == statusRaw }
            ?: WithdrawalStatus.PENDING
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        val (tsAr, tsEn) = formatRelativeTimestamp(createdMillis)
        return WithdrawalRequest(
            id = id,
            creatorUid = getString("creatorUid").orEmpty(),
            creatorHandle = getString("creatorHandle").orEmpty(),
            amountUsd = (get("amountUsd") as? Number)?.toDouble() ?: 0.0,
            paymentMethod = method,
            fullName = getString("fullName").orEmpty(),
            accountOrWallet = getString("accountOrWallet").orEmpty(),
            attachmentImageUrl = getString("attachmentImageUrl").orEmpty(),
            paymentProofImageUrl = getString("paymentProofImageUrl").orEmpty(),
            status = status,
            timestampAr = tsAr,
            timestampEn = tsEn,
            createdAtMillis = createdMillis
        )
    }

    private fun DocumentSnapshot.stringSetField(field: String): Set<String> {
        return (get(field) as? List<*>)?.filterIsInstance<String>()?.toSet() ?: emptySet()
    }

    private fun buildHandleFromIdentity(email: String, displayName: String?, uid: String): String {
        val rawBase = email.substringBefore("@").ifBlank { displayName.orEmpty() }
        val sanitized = rawBase
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .trim('_')
            .take(18)
        val finalBase = if (sanitized.length >= 3) {
            sanitized
        } else {
            "user_${uid.take(6).lowercase()}"
        }
        return "@$finalBase"
    }

    private fun formatRelativeTimestamp(createdAtMillis: Long): Pair<String, String> {
        val diffMin = ((System.currentTimeMillis() - createdAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "الآن" to "Just now"
            diffMin < 60L -> "منذ $diffMin د" to "${diffMin}m ago"
            diffMin < 1440L -> {
                val hours = diffMin / 60L
                "منذ $hours س" to "${hours}h ago"
            }
            else -> {
                val days = diffMin / 1440L
                "منذ $days ي" to "${days}d ago"
            }
        }
    }

    fun observeUserAdminChatThread(userId: String): Flow<AdminChatThread?> {
        if (userId.isBlank()) return flowOf(null)
        return adminChatsCollection().document(userId).snapshots().map { snap ->
            snap.toAdminChatThread()
        }
    }

    fun observeAllAdminChatThreads(isAdmin: Boolean): Flow<List<AdminChatThread>> {
        if (!isAdmin) return flowOf(emptyList())
        return adminChatsCollection().snapshots().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toAdminChatThread() }
                .sortedByDescending { it.lastMessageAtMillis }
        }
    }

    fun observeAdminChatMessages(chatUserId: String): Flow<List<AdminChatMessage>> {
        if (chatUserId.isBlank()) return flowOf(emptyList())
        return adminChatsCollection()
            .document(chatUserId)
            .collection("messages")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { it.toAdminChatMessage() }
                    .sortedBy { it.createdAtMillis }
            }
    }

    suspend fun sendAdminChatMessage(
        chatUserId: String,
        memberHandle: String,
        memberDisplayName: String,
        memberAvatarInitials: String,
        memberAvatarUrl: String,
        senderUid: String,
        senderHandle: String,
        senderRole: AdminChatSenderRole,
        text: String,
        imageUrl: String
    ): Result<Unit> {
        if (chatUserId.isBlank() || senderUid.isBlank()) {
            return Result.failure(IllegalArgumentException("Authenticated user required"))
        }
        val cleanText = text.trim().take(1500)
        val cleanImageUrl = imageUrl.trim().take(1000)
        if (cleanText.isEmpty() && cleanImageUrl.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message text or image required"))
        }
        if (cleanImageUrl.isNotEmpty() && !cleanImageUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Image URL must use https://"))
        }

        val safeHandle = memberHandle.trim().ifBlank { "@member" }.take(50).let {
            if (it.length >= 2) it else "@member"
        }
        val safeDisplayName = memberDisplayName.trim().ifBlank { safeHandle.removePrefix("@") }.take(100)
            .ifBlank { "Member" }
        val safeInitials = memberAvatarInitials.trim().ifBlank { deriveAvatarInitials(safeDisplayName, safeHandle) }.take(4)
            .ifBlank { "SR" }
        val safeSenderHandle = senderHandle.trim().ifBlank { if (senderRole == AdminChatSenderRole.ADMIN) "@admin" else safeHandle }
            .take(50)
            .let { if (it.length >= 2) it else "@sr" }
        val hasImage = cleanImageUrl.isNotEmpty()
        val previewText = cleanText.take(500)

        val messageId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val threadRef = adminChatsCollection().document(chatUserId)
        val msgRef = threadRef.collection("messages").document(messageId)
        val path = "admin_chats/$chatUserId/messages/$messageId"

        return try {
            db.runTransaction { tx ->
                val existingSnap = tx.get(threadRef)
                val isAdminSender = senderRole == AdminChatSenderRole.ADMIN

                val messagePayload = buildMap<String, Any> {
                    put("chatUserId", chatUserId)
                    put("senderUid", senderUid)
                    put("senderRole", senderRole.name)
                    put("senderHandle", safeSenderHandle)
                    put("text", cleanText)
                    if (hasImage) {
                        put("imageUrl", cleanImageUrl)
                    }
                    put("createdAt", FieldValue.serverTimestamp())
                }

                if (!existingSnap.exists()) {
                    val threadPayload = buildMap<String, Any> {
                        put("userId", chatUserId)
                        put("userHandle", safeHandle)
                        put("userDisplayName", safeDisplayName)
                        put("userAvatarInitials", safeInitials)
                        if (memberAvatarUrl.isNotBlank()) {
                            put("userAvatarUrl", memberAvatarUrl.take(1000))
                        }
                        put("lastMessageText", previewText)
                        put("lastMessageHasImage", hasImage)
                        put("lastSenderUid", senderUid)
                        put("lastSenderRole", senderRole.name)
                        put("lastMessageAt", FieldValue.serverTimestamp())
                        put("unreadByAdmin", if (isAdminSender) 0 else 1)
                        put("unreadByUser", if (isAdminSender) 1 else 0)
                        put("createdAt", FieldValue.serverTimestamp())
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.set(threadRef, threadPayload)
                } else {
                    val prevUnreadAdmin = (existingSnap.get("unreadByAdmin") as? Number)?.toInt() ?: 0
                    val prevUnreadUser = (existingSnap.get("unreadByUser") as? Number)?.toInt() ?: 0
                    val nextUnreadAdmin = if (isAdminSender) 0 else (prevUnreadAdmin + 1).coerceAtMost(10000)
                    val nextUnreadUser = if (isAdminSender) (prevUnreadUser + 1).coerceAtMost(10000) else 0

                    val updatePayload = buildMap<String, Any> {
                        if (!isAdminSender) {
                            put("userHandle", safeHandle)
                            put("userDisplayName", safeDisplayName)
                            put("userAvatarInitials", safeInitials)
                            if (memberAvatarUrl.isNotBlank()) {
                                put("userAvatarUrl", memberAvatarUrl.take(1000))
                            }
                        }
                        put("lastMessageText", previewText)
                        put("lastMessageHasImage", hasImage)
                        put("lastSenderUid", senderUid)
                        put("lastSenderRole", senderRole.name)
                        put("lastMessageAt", FieldValue.serverTimestamp())
                        put("unreadByAdmin", nextUnreadAdmin)
                        put("unreadByUser", nextUnreadUser)
                        put("updatedAt", FieldValue.serverTimestamp())
                    }
                    tx.update(threadRef, updatePayload)
                }

                tx.set(msgRef, messagePayload)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markAdminChatRead(
        chatUserId: String,
        asAdmin: Boolean
    ): Result<Unit> {
        if (chatUserId.isBlank()) return Result.success(Unit)
        val threadRef = adminChatsCollection().document(chatUserId)
        val path = "admin_chats/$chatUserId"
        return try {
            val snap = threadRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val field = if (asAdmin) "unreadByAdmin" else "unreadByUser"
            val currentUnread = (snap.get(field) as? Number)?.toInt() ?: 0
            if (currentUnread <= 0) return Result.success(Unit)
            threadRef.update(
                mapOf(
                    field to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun DocumentSnapshot.toAdminChatThread(): AdminChatThread? {
        if (!exists()) return null
        val roleRaw = getString("lastSenderRole").orEmpty()
        val role = AdminChatSenderRole.entries.firstOrNull { it.name == roleRaw }
            ?: AdminChatSenderRole.USER
        val lastMillis = getTimestamp("lastMessageAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: 0L
        return AdminChatThread(
            userId = getString("userId").orEmpty().ifBlank { id },
            userHandle = getString("userHandle").orEmpty(),
            userDisplayName = getString("userDisplayName").orEmpty(),
            userAvatarInitials = getString("userAvatarInitials").orEmpty().ifBlank { "SR" },
            userAvatarUrl = getString("userAvatarUrl").orEmpty(),
            lastMessageText = getString("lastMessageText").orEmpty(),
            lastMessageHasImage = getBoolean("lastMessageHasImage") ?: false,
            lastSenderUid = getString("lastSenderUid").orEmpty(),
            lastSenderRole = role,
            lastMessageAtMillis = lastMillis,
            unreadByAdmin = (get("unreadByAdmin") as? Number)?.toInt() ?: 0,
            unreadByUser = (get("unreadByUser") as? Number)?.toInt() ?: 0
        )
    }

    private fun DocumentSnapshot.toAdminChatMessage(): AdminChatMessage? {
        if (!exists()) return null
        val roleRaw = getString("senderRole").orEmpty()
        val role = AdminChatSenderRole.entries.firstOrNull { it.name == roleRaw }
            ?: AdminChatSenderRole.USER
        val createdMillis = getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
            ?: System.currentTimeMillis()
        return AdminChatMessage(
            id = id,
            chatUserId = getString("chatUserId").orEmpty(),
            senderUid = getString("senderUid").orEmpty(),
            senderRole = role,
            senderHandle = getString("senderHandle").orEmpty(),
            text = getString("text").orEmpty(),
            imageUrl = getString("imageUrl").orEmpty(),
            createdAtMillis = createdMillis
        )
    }
}
