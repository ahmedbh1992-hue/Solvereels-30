const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "ham.loumani@gmail.com";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserDoc(uid, email, handle, displayName) {
  const ts = pastDate(10000);
  return {
    uid,
    email,
    handle,
    displayName,
    likedVideoIds: [],
    savedVideoIds: [],
    clickedVideoIds: [],
    reportedVideoIds: [],
    uploadTimestamps: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeCreatorDoc(uid, handle, displayName, overrides = {}) {
  const ts = pastDate(10000);
  return {
    uid,
    handle,
    displayName,
    avatarInitials: "AL",
    paidClicksBalance: 0,
    vip: false,
    banned: false,
    verified: false,
    publicVisible: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeBanner(overrides = {}) {
  return {
    actionType: "BUY",
    productNameAr: "منظم أسلاك",
    productNameEn: "Cable Organizer",
    descriptionAr: "تنظيم أسلاك المكتب",
    descriptionEn: "Organize desk cables",
    priceUsd: 9.99,
    url: "https://amazon.com/dp/B001",
    realClicks: 0,
    freeClicksLimit: 25,
    manuallyVerifiedStore: false,
    enabledByAdmin: true,
    rewardText: "",
    advertiserContact: "",
    ...overrides,
  };
}

function makeReelDoc(creatorUid, handle, overrides = {}) {
  const ts = pastDate(10000);
  return {
    creatorUid,
    creatorHandle: handle,
    creatorAvatarInitials: "AL",
    creatorVerified: false,
    titleAr: "حل سريع للأسلاك",
    titleEn: "Quick cable fix",
    problemTagAr: "تقنية",
    problemTagEn: "Tech",
    category: "TECH",
    durationSeconds: 18,
    targetCountry: "ALL",
    likesCount: 1,
    sharesCount: 0,
    commentsCount: 0,
    accentHex: 0xff4d67,
    videoUrl: "https://res.cloudinary.com/cp6ha2oq/video/upload/q_auto,f_auto/v1/sample.mp4",
    pinned: false,
    underReview: false,
    reportCount: 0,
    banner: makeBanner(),
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated guests: allowed public reads on reels/creators/comments, denied private reads and all writes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { publicVisible: true })
    );
    await db.collection("reels").doc("reel_public").set(
      makeReelDoc(ALICE_UID, "@alice", { underReview: false })
    );
    await db.collection("reels").doc("reel_hidden").set(
      makeReelDoc(ALICE_UID, "@alice", { underReview: true })
    );
    const ts = pastDate(500);
    await db.collection("reels").doc("reel_public").collection("comments").doc("c_pub").set({
      reelId: "reel_public",
      authorUid: ALICE_UID,
      authorHandle: "@alice",
      authorInitials: "AL",
      textAr: "مفيد جداً",
      textEn: "Very helpful",
      likesCount: 0,
      likedByUids: [],
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const unauth = testEnv.unauthenticatedContext().firestore();
  // Allowed filtered public reads
  await assertSucceeds(unauth.collection("creators").where("publicVisible", "==", true).get());
  await assertSucceeds(unauth.collection("reels").where("underReview", "==", false).get());
  await assertSucceeds(unauth.collection("reels").doc("reel_public").get());
  await assertSucceeds(
    unauth.collection("reels").doc("reel_public").collection("comments").where("reelId", "==", "reel_public").get()
  );

  // Denied hidden/unfiltered public & all private PII collections
  await assertFails(unauth.collection("reels").doc("reel_hidden").get());
  await assertFails(unauth.collection("reels").get());
  await assertFails(unauth.collection("creators").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("reports").where("reporterUid", "==", ALICE_UID).get());
  await assertFails(unauth.collection("notifications").where("recipientUid", "==", ALICE_UID).get());
  await assertFails(unauth.collection("reels").doc("reel_public").collection("clicks").doc(ALICE_UID).get());

  // Denied all unauthenticated writes
  await assertFails(
    unauth.collection("reels").doc("reel_1").set(makeReelDoc(ALICE_UID, "@alice"))
  );
  await assertFails(
    unauth.collection("reels").doc("reel_public").update({ sharesCount: 99, updatedAt: pastDate(100) })
  );
});

test("Users collection: owner PII isolation, verified admin list, unverified admin email spoof blocked", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, "alice@example.com", "@alice", "Alice")
    )
  );

  // Alice can update allowed arrays, cannot tamper email or uid
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      savedVideoIds: ["reel_1"],
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      email: "hijacked@example.com",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user get and non-admin list must fail
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(spoofAdminDb.collection("users").doc(ALICE_UID).get());
  await assertFails(spoofAdminDb.collection("users").get());

  // Verified Admin email succeeds
  await assertSucceeds(realAdminDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(realAdminDb.collection("users").get());
});

test("Creators collection: query filters, privilege escalation prevention, and Admin recharge/VIP", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Owner cannot create creator with vip=true or paidClicksBalance > 0
  await assertFails(
    aliceDb.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { vip: true })
    )
  );
  await assertFails(
    aliceDb.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { paidClicksBalance: 500 })
    )
  );

  // Valid zero-privilege creator create succeeds
  await assertSucceeds(
    aliceDb.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice")
    )
  );

  // Owner cannot self-grant VIP or balance
  await assertFails(
    aliceDb.collection("creators").doc(ALICE_UID).update({
      vip: true,
      updatedAt: pastDate(500),
    })
  );

  // Filtered publicVisible query succeeds; unfiltered fails for non-admin
  await assertSucceeds(
    aliceDb.collection("creators").where("publicVisible", "==", true).get()
  );
  await assertFails(aliceDb.collection("creators").get());

  // Verified Admin can add credits, toggle VIP, unban, and list unfiltered
  await assertSucceeds(
    realAdminDb.collection("creators").doc(ALICE_UID).update({
      paidClicksBalance: 200,
      vip: true,
      updatedAt: pastDate(400),
    })
  );
  await assertSucceeds(realAdminDb.collection("creators").get());
});

test("Reels, unique clicks, and atomic post-free balance debit batch", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Setup Alice creator with 10 paid clicks & 1 reel whose banner already reached 25 free clicks
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { paidClicksBalance: 10, vip: false })
    );
    await db.collection("reels").doc("reel_1").set(
      makeReelDoc(ALICE_UID, "@alice", {
        banner: makeBanner({ realClicks: 25 }),
      })
    );
  });

  // Non-admin filtered reels query succeeds; unfiltered fails
  await assertSucceeds(
    bobDb.collection("reels").where("underReview", "==", false).get()
  );
  await assertFails(bobDb.collection("reels").get());

  // Admin unfiltered reels list succeeds
  await assertSucceeds(realAdminDb.collection("reels").get());

  // Bob cannot drain Alice's paidClicksBalance directly without an atomic click
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      paidClicksBalance: 9,
      lastDebitedReelId: "reel_1",
      lastDebitedByUid: BOB_UID,
      updatedAt: pastDate(500),
    })
  );

  // Bob performs atomic 3-write batch: create clicks/{bob}, increment reel.banner.realClicks, debit creator.paidClicksBalance
  const batch = bobDb.batch();
  const nowTs = pastDate(300);
  batch.set(
    bobDb.collection("reels").doc("reel_1").collection("clicks").doc(BOB_UID),
    { uid: BOB_UID, reelId: "reel_1", createdAt: nowTs }
  );
  batch.update(bobDb.collection("reels").doc("reel_1"), {
    "banner.realClicks": 26,
    updatedAt: nowTs,
  });
  batch.update(bobDb.collection("creators").doc(ALICE_UID), {
    paidClicksBalance: 9,
    lastDebitedReelId: "reel_1",
    lastDebitedByUid: BOB_UID,
    updatedAt: nowTs,
  });
  await assertSucceeds(batch.commit());

  // Duplicate click by Bob on the same reel must fail
  await assertFails(
    bobDb.collection("reels").doc("reel_1").collection("clicks").doc(BOB_UID).set({
      uid: BOB_UID,
      reelId: "reel_1",
      createdAt: pastDate(100),
    })
  );

  // Like / share mutations work
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_1").update({
      likesCount: 2,
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_1").update({
      sharesCount: 1,
      updatedAt: pastDate(50),
    })
  );

  // Banned creator cannot publish a new reel
  await assertSucceeds(
    realAdminDb.collection("creators").doc(ALICE_UID).update({
      banned: true,
      updatedAt: pastDate(40),
    })
  );
  await assertFails(
    aliceDb.collection("reels").doc("reel_banned").set(makeReelDoc(ALICE_UID, "@alice"))
  );
});

test("Comments, deterministic duplicate-proof reports, auto-hide at 5, and notifications", async () => {
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("reels").doc("reel_rep").set(
      makeReelDoc(ALICE_UID, "@alice", { reportCount: 4, underReview: false })
    );
  });

  // Comment create + filtered query + comment like
  const ts = pastDate(500);
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_rep").collection("comments").doc("c_1").set({
      reelId: "reel_rep",
      authorUid: BOB_UID,
      authorHandle: "@bob",
      authorInitials: "BO",
      textAr: "حل ممتاز",
      textEn: "Great fix",
      likesCount: 0,
      likedByUids: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_rep").collection("comments").where("reelId", "==", "reel_rep").get()
  );

  // 5th distinct report sets underReview=true atomically
  const reportBatch = bobDb.batch();
  reportBatch.set(bobDb.collection("reports").doc(`reel_rep_${BOB_UID}`), {
    videoId: "reel_rep",
    reporterUid: BOB_UID,
    reporterKey: "@bob",
    reason: "BROKEN_OR_SCAM_LINK",
    createdAt: ts,
  });
  reportBatch.update(bobDb.collection("reels").doc("reel_rep"), {
    reportCount: 5,
    underReview: true,
    updatedAt: ts,
  });
  await assertSucceeds(reportBatch.commit());

  // Duplicate report by same user fails
  await assertFails(
    bobDb.collection("reports").doc(`reel_rep_${BOB_UID}`).set({
      videoId: "reel_rep",
      reporterUid: BOB_UID,
      reporterKey: "@bob",
      reason: "BROKEN_OR_SCAM_LINK",
      createdAt: pastDate(100),
    })
  );

  // Non-admin cannot forge notifications; Admin creates notification; Recipient can mark read
  await assertFails(
    bobDb.collection("notifications").doc("n_forged").set({
      recipientUid: BOB_UID,
      recipientHandle: "@bob",
      messageAr: "تم الشحن",
      messageEn: "Credited",
      read: false,
      createdAt: pastDate(200),
    })
  );
  await assertSucceeds(
    realAdminDb.collection("notifications").doc("n_1").set({
      recipientUid: BOB_UID,
      recipientHandle: "@bob",
      messageAr: "تم إضافة 200 نقرة",
      messageEn: "Added 200 clicks",
      read: false,
      createdAt: pastDate(200),
    })
  );
  await assertSucceeds(
    bobDb.collection("notifications").where("recipientUid", "==", BOB_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("notifications").doc("n_1").update({ read: true })
  );
});

test("Edit Profile propagation across users, creators, reels, and comments + onVideoText reels", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();

  const ts = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, "alice@example.com", "@alice", "Alice")
    );
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice")
    );
    await db.collection("reels").doc("reel_alice").set(
      makeReelDoc(ALICE_UID, "@alice", {
        creatorDisplayName: "Alice",
        onVideoText: "وداعاً لفوضى الأسلاك!",
      })
    );
    await db.collection("reels").doc("reel_alice").collection("comments").doc("c_alice").set({
      reelId: "reel_alice",
      authorUid: ALICE_UID,
      authorHandle: "@alice",
      authorInitials: "AL",
      textAr: "جربوا الطريقة دي",
      textEn: "Try this trick",
      likesCount: 0,
      likedByUids: [],
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const newAvatarUrl = "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/avatar_alice.jpg";
  const nowTs = pastDate(500);

  // Alice can update her user doc, creator doc, own reel creator metadata, and own comment author metadata
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    displayName: "Alice Pro",
    handle: "@alice_pro",
    avatarUrl: newAvatarUrl,
    updatedAt: nowTs,
  });
  batch.update(aliceDb.collection("creators").doc(ALICE_UID), {
    displayName: "Alice Pro",
    handle: "@alice_pro",
    avatarInitials: "AP",
    avatarUrl: newAvatarUrl,
    updatedAt: nowTs,
  });
  batch.update(aliceDb.collection("reels").doc("reel_alice"), {
    creatorHandle: "@alice_pro",
    creatorDisplayName: "Alice Pro",
    creatorAvatarInitials: "AP",
    creatorAvatarUrl: newAvatarUrl,
    updatedAt: nowTs,
  });
  batch.update(
    aliceDb.collection("reels").doc("reel_alice").collection("comments").doc("c_alice"),
    {
      authorHandle: "@alice_pro",
      authorInitials: "AP",
      authorAvatarUrl: newAvatarUrl,
      updatedAt: nowTs,
    }
  );
  await assertSucceeds(batch.commit());

  // Bob cannot spoof or alter Alice's creator profile, reel creator fields, or comment author fields
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      handle: "@hacked",
      displayName: "Hacker",
      avatarUrl: newAvatarUrl,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    bobDb.collection("reels").doc("reel_alice").update({
      creatorHandle: "@hacked",
      creatorAvatarUrl: newAvatarUrl,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    bobDb.collection("reels").doc("reel_alice").collection("comments").doc("c_alice").update({
      authorHandle: "@hacked",
      authorAvatarUrl: newAvatarUrl,
      updatedAt: pastDate(100),
    })
  );
});

test("Support requests: creator submits with Cloudinary receipt, isolated from other users, Admin lists and replies", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const ts = pastDate(2000);
  const receiptUrl = "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/receipt_alice.jpg";
  const reqPayload = {
    creatorUid: ALICE_UID,
    creatorHandle: "@alice",
    packageId: "pack_1000",
    packageTitleAr: "باقة 1000 نقرة",
    packageTitleEn: "1,000 Clicks Pack",
    packagePriceLabel: "80 MAD / $8",
    message: "أحتاج رقم حساب CIH لإرسال التحويل",
    receiptImageUrl: receiptUrl,
    status: "PENDING",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated guest cannot read or write support_requests
  await assertFails(unauthDb.collection("support_requests").doc("req_1").set(reqPayload));
  await assertFails(unauthDb.collection("support_requests").get());

  // Alice cannot forge a request already marked FULFILLED or impersonate Bob
  await assertFails(
    aliceDb.collection("support_requests").doc("req_forged").set({
      ...reqPayload,
      status: "FULFILLED",
    })
  );
  await assertFails(
    aliceDb.collection("support_requests").doc("req_impersonate").set({
      ...reqPayload,
      creatorUid: BOB_UID,
    })
  );

  // Alice can submit valid PENDING support request
  await assertSucceeds(
    aliceDb.collection("support_requests").doc("req_1").set(reqPayload)
  );

  // Alice can query her own requests; Bob cannot read Alice's request or list all
  await assertSucceeds(
    aliceDb.collection("support_requests").where("creatorUid", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("support_requests").doc("req_1").get());
  await assertFails(bobDb.collection("support_requests").get());

  // Alice cannot self-fulfill her request
  await assertFails(
    aliceDb.collection("support_requests").doc("req_1").update({
      status: "FULFILLED",
      updatedAt: pastDate(500),
    })
  );

  // Verified Admin can list all requests, send text reply + notification, and mark FULFILLED
  await assertSucceeds(realAdminDb.collection("support_requests").get());
  await assertSucceeds(
    realAdminDb.collection("support_requests").doc("req_1").update({
      status: "REPLIED",
      adminReply: "CIH RIB: 230 780 4412908211002300 45",
      updatedAt: pastDate(400),
    })
  );
  await assertSucceeds(
    realAdminDb.collection("notifications").doc("notif_reply_1").set({
      recipientUid: ALICE_UID,
      recipientHandle: "@alice",
      messageAr: "📩 رد الإدارة: CIH RIB: 230 780 4412908211002300 45",
      messageEn: "📩 Admin Reply: CIH RIB: 230 780 4412908211002300 45",
      read: false,
      createdAt: pastDate(300),
    })
  );
});

test("Sub-Admins hierarchy: only Super Admin manages isAdmin, Sub-Admins gain admin writes/reads, Super Admin immutable, revoke removes access", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const superAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const ts = pastDate(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ADMIN_UID).set(
      makeUserDoc(ADMIN_UID, ADMIN_EMAIL, "@super_admin", "Super Admin")
    );
    await db.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, "alice@example.com", "@alice", "Alice")
    );
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice")
    );
    await db.collection("reels").doc("reel_sub_test").set(
      makeReelDoc(ALICE_UID, "@alice", { underReview: true, reportCount: 5 })
    );
    await db.collection("support_requests").doc("req_sub_test").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      packageId: "pack_200",
      packageTitleAr: "باقة 200 نقرة",
      packageTitleEn: "200 Clicks Pack",
      packagePriceLabel: "20 MAD / $2",
      message: "أرجو التفعيل",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  // 1. Bob cannot create his user doc with isAdmin: true
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeUserDoc(BOB_UID, "bob@example.com", "@bob", "Bob"),
      isAdmin: true,
    })
  );

  // Bob creates normal user doc with isAdmin: false
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeUserDoc(BOB_UID, "bob@example.com", "@bob", "Bob"),
      isAdmin: false,
    })
  );

  // 2. Bob cannot self-promote via update, and cannot update creators/reels/support_requests as admin yet
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      paidClicksBalance: 200,
      updatedAt: pastDate(1000),
    })
  );

  // 3. Super Admin lists /users and promotes Bob to Sub-Admin (isAdmin: true)
  await assertSucceeds(superAdminDb.collection("users").get());
  await assertSucceeds(
    superAdminDb.collection("users").doc(BOB_UID).update({
      isAdmin: true,
      updatedAt: pastDate(900),
    })
  );

  // 4. Bob (now Sub-Admin) CAN perform admin reads & writes across creators, reels, support_requests, notifications
  await assertSucceeds(bobDb.collection("reels").get());
  await assertSucceeds(bobDb.collection("support_requests").get());
  await assertSucceeds(
    bobDb.collection("creators").doc(ALICE_UID).update({
      paidClicksBalance: 200,
      updatedAt: pastDate(800),
    })
  );
  await assertSucceeds(
    bobDb.collection("support_requests").doc("req_sub_test").update({
      status: "FULFILLED",
      adminReply: "تم التفعيل بواسطة المشرف",
      updatedAt: pastDate(750),
    })
  );
  await assertSucceeds(
    bobDb.collection("notifications").doc("notif_by_sub").set({
      recipientUid: ALICE_UID,
      recipientHandle: "@alice",
      messageAr: "تم إضافة 200 نقرة",
      messageEn: "Added 200 clicks",
      read: false,
      createdAt: pastDate(700),
    })
  );
  await assertSucceeds(
    bobDb.collection("reels").doc("reel_sub_test").delete()
  );

  // 5. Sub-Admin Bob STILL CANNOT list /users, promote Alice, or disable/delete Super Admin
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(600),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ADMIN_UID).update({
      isAdmin: false,
      updatedAt: pastDate(600),
    })
  );
  await assertFails(bobDb.collection("users").doc(ADMIN_UID).delete());

  // Super Admin itself cannot be demoted or deleted even by Super Admin doc mutation
  await assertFails(
    superAdminDb.collection("users").doc(ADMIN_UID).update({
      isAdmin: false,
      updatedAt: pastDate(550),
    })
  );
  await assertFails(superAdminDb.collection("users").doc(ADMIN_UID).delete());

  // 6. Super Admin revokes Bob's Sub-Admin privilege -> Bob immediately loses admin access
  await assertSucceeds(
    superAdminDb.collection("users").doc(BOB_UID).update({
      isAdmin: false,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(bobDb.collection("reels").get());
  await assertFails(bobDb.collection("support_requests").get());
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      paidClicksBalance: 500,
      updatedAt: pastDate(400),
    })
  );
  // Alice still cannot do anything admin
  await assertFails(aliceDb.collection("support_requests").get());
});

test("Views monetization: unique 5s views credit viewsEarnings safely, dynamic RPM rate by Admin only, anti-spoofing", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { viewsEarnings: 0.0, totalViews: 0 })
    );
    await db.collection("reels").doc("reel_v1").set(
      makeReelDoc(ALICE_UID, "@alice", { viewsCount: 0 })
    );
  });

  // 1. Default rate works before app_config/monetization exists; only Admin can write app_config/monetization
  await assertFails(
    bobDb.collection("app_config").doc("monetization").set({
      ratePer1000ViewsUsd: 50.0,
      updatedByUid: BOB_UID,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(adminDb.collection("app_config").doc("monetization").get());

  // 2. Spoofing huge viewsEarnings (+5.0) in creator doc is denied
  const spoofBatch = bobDb.batch();
  spoofBatch.set(bobDb.collection("reels").doc("reel_v1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    reelId: "reel_v1",
    deviceId: "device_bob_1",
    earnedUsd: 5.0,
    createdAt: pastDate(900),
  });
  spoofBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 5.0,
    totalViews: 1,
    lastViewedReelId: "reel_v1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(900),
  });
  await assertFails(spoofBatch.commit());

  // 3. Valid atomic unique view batch by Bob (+0.001$ at default $1.00/1000 rate) succeeds
  const viewBatch = bobDb.batch();
  viewBatch.set(bobDb.collection("reels").doc("reel_v1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    reelId: "reel_v1",
    deviceId: "device_bob_1",
    earnedUsd: 0.001,
    createdAt: pastDate(800),
  });
  viewBatch.update(bobDb.collection("reels").doc("reel_v1"), {
    viewsCount: 1,
    updatedAt: pastDate(800),
  });
  viewBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 0.001,
    totalViews: 1,
    lastViewedReelId: "reel_v1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(800),
  });
  await assertSucceeds(viewBatch.commit());

  // 4. Duplicate view by Bob on the same reel fails
  const dupBatch = bobDb.batch();
  dupBatch.set(bobDb.collection("reels").doc("reel_v1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    reelId: "reel_v1",
    deviceId: "device_bob_1",
    earnedUsd: 0.001,
    createdAt: pastDate(700),
  });
  dupBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 0.002,
    totalViews: 2,
    lastViewedReelId: "reel_v1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(700),
  });
  await assertFails(dupBatch.commit());

  // 5. Admin updates rate to $2.00 / 1,000 views (+$0.002 per view) -> public read works, Alice's next viewer credits $0.002
  await assertSucceeds(
    adminDb.collection("app_config").doc("monetization").set({
      ratePer1000ViewsUsd: 2.0,
      updatedByUid: ADMIN_UID,
      updatedAt: pastDate(600),
    })
  );
  await assertSucceeds(unauthDb.collection("app_config").doc("monetization").get());

  const thirdBatch = aliceDb.batch();
  thirdBatch.set(aliceDb.collection("reels").doc("reel_v1").collection("views").doc(ALICE_UID), {
    uid: ALICE_UID,
    reelId: "reel_v1",
    deviceId: "device_alice_1",
    earnedUsd: 0.002,
    createdAt: pastDate(500),
  });
  thirdBatch.update(aliceDb.collection("reels").doc("reel_v1"), {
    viewsCount: 2,
    updatedAt: pastDate(500),
  });
  thirdBatch.update(aliceDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 0.003,
    totalViews: 2,
    lastViewedReelId: "reel_v1",
    lastViewedByUid: ALICE_UID,
    updatedAt: pastDate(500),
  });
  await assertSucceeds(thirdBatch.commit());
});

test("Withdrawal requests: atomic balance deduction (>= $1.00), isolation from others, Admin payout + notification", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { viewsEarnings: 2.5, totalViews: 2500 })
    );
  });

  // 1. Alice cannot create a withdrawal request without deducting viewsEarnings atomically
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_no_deduct").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      amountUsd: 1.5,
      paymentMethod: "MOROCCO_CIH_CASHPLUS",
      fullName: "Alice Mansour",
      accountOrWallet: "2307801234567890",
      status: "PENDING",
      createdAt: pastDate(900),
      updatedAt: pastDate(900),
    })
  );

  // 2. Alice cannot withdraw below $1.00
  const underMinBatch = aliceDb.batch();
  underMinBatch.set(aliceDb.collection("withdrawal_requests").doc("wd_under_min"), {
    creatorUid: ALICE_UID,
    creatorHandle: "@alice",
    amountUsd: 0.75,
    paymentMethod: "GLOBAL_USDT_BINANCE",
    fullName: "",
    accountOrWallet: "T1234567890TRC20Wallet",
    status: "PENDING",
    createdAt: pastDate(800),
    updatedAt: pastDate(800),
  });
  underMinBatch.update(aliceDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 1.75,
    lastWithdrawalRequestId: "wd_under_min",
    updatedAt: pastDate(800),
  });
  await assertFails(underMinBatch.commit());

  // 3. Valid atomic withdrawal of $1.50 (leaving $1.00) with Morocco CIH & Cloudinary QR succeeds
  const validBatch = aliceDb.batch();
  validBatch.set(aliceDb.collection("withdrawal_requests").doc("wd_alice_1"), {
    creatorUid: ALICE_UID,
    creatorHandle: "@alice",
    amountUsd: 1.5,
    paymentMethod: "MOROCCO_CIH_CASHPLUS",
    fullName: "Alice Mansour",
    accountOrWallet: "2307801234567890",
    attachmentImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/qr.jpg",
    status: "PENDING",
    createdAt: pastDate(700),
    updatedAt: pastDate(700),
  });
  validBatch.update(aliceDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 1.0,
    lastWithdrawalRequestId: "wd_alice_1",
    updatedAt: pastDate(700),
  });
  await assertSucceeds(validBatch.commit());

  // 4. Isolation & no self-confirm: Bob cannot read Alice's request; Alice cannot mark PAID
  await assertSucceeds(aliceDb.collection("withdrawal_requests").where("creatorUid", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("withdrawal_requests").doc("wd_alice_1").get());
  await assertFails(bobDb.collection("withdrawal_requests").get());
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_alice_1").update({
      status: "PAID",
      updatedAt: pastDate(600),
    })
  );

  // 5. Admin lists requests, attaches transfer receipt proof, marks PAID & notifies creator
  await assertSucceeds(adminDb.collection("withdrawal_requests").get());
  const confirmBatch = adminDb.batch();
  confirmBatch.update(adminDb.collection("withdrawal_requests").doc("wd_alice_1"), {
    status: "PAID",
    paymentProofImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/transfer_proof.jpg",
    updatedAt: pastDate(500),
  });
  confirmBatch.set(adminDb.collection("notifications").doc("notif_payout_1"), {
    recipientUid: ALICE_UID,
    recipientHandle: "@alice",
    messageAr: "✅ تم إرسال أرباحك بمبلغ $1.500 بنجاح!",
    messageEn: "✅ Your payout of $1.500 has been sent!",
    read: false,
    createdAt: pastDate(500),
  });
  await assertSucceeds(confirmBatch.commit());
});

test("Trusted domains config (/app_config/trusted_domains): public read, Admin-only validated writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const validPayload = {
    storeDomains: ["mybrand.shop"],
    cpaOfferDomains: ["bonusoffers.net"],
    officialAppDomains: [],
    verifiedSiteDomains: ["solvereels.app"],
    updatedByUid: ADMIN_UID,
    updatedAt: pastDate(500),
  };

  // Non-admin / unauth cannot write trusted_domains
  await assertFails(
    unauthDb.collection("app_config").doc("trusted_domains").set(validPayload)
  );
  await assertFails(
    aliceDb.collection("app_config").doc("trusted_domains").set({
      ...validPayload,
      updatedByUid: ALICE_UID,
    })
  );

  // Admin write with unexpected field fails schema check
  await assertFails(
    adminDb.collection("app_config").doc("trusted_domains").set({
      ...validPayload,
      extraField: "bad",
    })
  );

  // Admin valid create succeeds
  await assertSucceeds(
    adminDb.collection("app_config").doc("trusted_domains").set(validPayload)
  );

  // Public get succeeds; list is blocked
  await assertSucceeds(unauthDb.collection("app_config").doc("trusted_domains").get());
  await assertSucceeds(aliceDb.collection("app_config").doc("trusted_domains").get());
  await assertFails(adminDb.collection("app_config").get());

  // Admin update succeeds
  await assertSucceeds(
    adminDb.collection("app_config").doc("trusted_domains").set({
      ...validPayload,
      storeDomains: ["mybrand.shop", "newstore.com"],
      updatedAt: pastDate(100),
    })
  );
});

test("SEO Guides (/guides/{guideId}): guest read, validated create, unique click tracking, and Admin delete", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const validBanner = {
    actionType: "REGISTER",
    productNameAr: "عرض CashApp",
    productNameEn: "CashApp Offer",
    descriptionAr: "شرح CashApp",
    descriptionEn: "CashApp Guide",
    priceUsd: 0.0,
    url: "https://cpagrip.com/offer123",
    realClicks: 0,
    freeClicksLimit: 25,
    manuallyVerifiedStore: false,
    enabledByAdmin: true,
    rewardText: "",
    advertiserContact: "",
  };

  const validGuide = {
    creatorUid: ALICE_UID,
    creatorHandle: "@alice",
    creatorDisplayName: "Alice",
    creatorAvatarInitials: "AL",
    creatorVerified: false,
    title: "شرح استخدام CashApp والحصول على مكافأة",
    coverImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/cashapp_cover.jpg",
    content: "الخطوة الأولى: تحميل التطبيق الرسمي.\n\nالخطوة الثانية: إنشاء الحساب وتفعيل المكافأة.",
    seoSlug: "cashapp-bonus-guide",
    seoMetaDescription: "الخطوة الأولى: تحميل التطبيق الرسمي. الخطوة الثانية: إنشاء الحساب وتفعيل المكافأة.",
    targetCountry: "ALL",
    sharesCount: 0,
    pinned: false,
    underReview: false,
    banner: validBanner,
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  };

  // 1. Unauth cannot create guide
  await assertFails(unauthDb.collection("guides").doc("guide_unauth").set(validGuide));

  // 2. Forging manuallyVerifiedStore=true on create fails
  await assertFails(
    aliceDb.collection("guides").doc("guide_forged").set({
      ...validGuide,
      banner: { ...validBanner, manuallyVerifiedStore: true },
    })
  );

  // 3. Valid guide creation by Alice succeeds
  await assertSucceeds(aliceDb.collection("guides").doc("guide_1").set(validGuide));

  // 3b. Optional promoCode <= 40 chars succeeds; > 40 chars fails
  await assertSucceeds(
    aliceDb.collection("guides").doc("guide_promo_ok").set({
      ...validGuide,
      banner: { ...validBanner, promoCode: "SAVE30" },
    })
  );
  await assertFails(
    aliceDb.collection("guides").doc("guide_promo_too_long").set({
      ...validGuide,
      banner: { ...validBanner, promoCode: "X".repeat(41) },
    })
  );

  // 4. Guest can read public guide (get + matching list)
  await assertSucceeds(unauthDb.collection("guides").doc("guide_1").get());
  await assertSucceeds(unauthDb.collection("guides").where("underReview", "==", false).get());

  // 5. Bob unique click batch succeeds
  const clickBatch = bobDb.batch();
  clickBatch.set(bobDb.collection("guides").doc("guide_1").collection("clicks").doc(BOB_UID), {
    uid: BOB_UID,
    guideId: "guide_1",
    createdAt: pastDate(500),
  });
  clickBatch.update(bobDb.collection("guides").doc("guide_1"), {
    "banner.realClicks": 1,
    updatedAt: pastDate(500),
  });
  await assertSucceeds(clickBatch.commit());

  // 6. Duplicate click by Bob fails
  const dupBatch = bobDb.batch();
  dupBatch.set(bobDb.collection("guides").doc("guide_1").collection("clicks").doc(BOB_UID), {
    uid: BOB_UID,
    guideId: "guide_1",
    createdAt: pastDate(400),
  });
  dupBatch.update(bobDb.collection("guides").doc("guide_1"), {
    "banner.realClicks": 2,
    updatedAt: pastDate(400),
  });
  await assertFails(dupBatch.commit());

  // 7. Bob cannot delete Alice's guide; Admin can delete it
  await assertFails(bobDb.collection("guides").doc("guide_1").delete());
  await assertSucceeds(adminDb.collection("guides").doc("guide_1").delete());
});

test("Admin-User Direct Chats (/admin_chats/{userId}): blocks user-to-user chat, enforces roles & HTTPS images, allows Super Admin and Sub-Admin replies", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const subAdminUid = "sub_admin_uid";
  const subAdminDb = testEnv
    .authenticatedContext(subAdminUid, { email: "mod@example.com", email_verified: true })
    .firestore();
  const superAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Promote sub-admin user document using security rules disabled context
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(subAdminUid).set({
      ...makeUserDoc(subAdminUid, "mod@example.com", "@mod", "Moderator"),
      isAdmin: true,
    });
  });

  const makeThread = (overrides = {}) => ({
    userId: ALICE_UID,
    userHandle: "@alice",
    userDisplayName: "Alice",
    userAvatarInitials: "AL",
    lastMessageText: "Hello Admin, need payment method",
    lastMessageHasImage: false,
    lastSenderUid: ALICE_UID,
    lastSenderRole: "USER",
    lastMessageAt: pastDate(1000),
    unreadByAdmin: 1,
    unreadByUser: 0,
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
    ...overrides,
  });

  const makeMsg = (overrides = {}) => ({
    chatUserId: ALICE_UID,
    senderUid: ALICE_UID,
    senderRole: "USER",
    senderHandle: "@alice",
    text: "Hello Admin, need payment method",
    createdAt: pastDate(1000),
    ...overrides,
  });

  // 1. Unauthenticated access denied
  await assertFails(unauthDb.collection("admin_chats").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("admin_chats").doc(ALICE_UID).set(makeThread()));

  // 2. Alice cannot forge ADMIN senderRole
  await assertFails(
    aliceDb.collection("admin_chats").doc(ALICE_UID).set(
      makeThread({ lastSenderRole: "ADMIN", unreadByAdmin: 0, unreadByUser: 1 })
    )
  );
  await assertFails(
    aliceDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_spoof").set(
      makeMsg({ senderRole: "ADMIN" })
    )
  );

  // 3. Alice starts her private chat with Admin + valid message
  const createBatch = aliceDb.batch();
  createBatch.set(aliceDb.collection("admin_chats").doc(ALICE_UID), makeThread());
  createBatch.set(
    aliceDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_1"),
    makeMsg()
  );
  await assertSucceeds(createBatch.commit());

  // 4. Non-HTTPS image attachment rejected
  await assertFails(
    aliceDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_http").set(
      makeMsg({ text: "", imageUrl: "http://insecure.example.com/receipt.jpg" })
    )
  );

  // 5. Valid Cloudinary HTTPS image-only message succeeds
  await assertSucceeds(
    aliceDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_img").set(
      makeMsg({ text: "", imageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/receipt.jpg" })
    )
  );

  // 6. Strictly NO user-to-user access: Bob cannot read or message Alice's thread or list all threads
  await assertFails(bobDb.collection("admin_chats").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("admin_chats").get());
  await assertFails(bobDb.collection("admin_chats").doc(ALICE_UID).collection("messages").get());
  await assertFails(
    bobDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_bob").set(
      makeMsg({ senderUid: BOB_UID, senderHandle: "@bob", text: "Hi Alice!" })
    )
  );

  // 7. Super Admin can list all chats and mark read
  await assertSucceeds(superAdminDb.collection("admin_chats").get());
  await assertSucceeds(
    superAdminDb.collection("admin_chats").doc(ALICE_UID).update({
      unreadByAdmin: 0,
      updatedAt: pastDate(500),
    })
  );

  // 8. Sub-Admin can reply with ADMIN role + USDT transfer proof image
  const adminReplyBatch = subAdminDb.batch();
  adminReplyBatch.update(subAdminDb.collection("admin_chats").doc(ALICE_UID), {
    lastMessageText: "Payment sent!",
    lastMessageHasImage: true,
    lastSenderUid: subAdminUid,
    lastSenderRole: "ADMIN",
    lastMessageAt: pastDate(400),
    unreadByAdmin: 0,
    unreadByUser: 1,
    updatedAt: pastDate(400),
  });
  adminReplyBatch.set(
    subAdminDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_admin_1"),
    {
      chatUserId: ALICE_UID,
      senderUid: subAdminUid,
      senderRole: "ADMIN",
      senderHandle: "@mod",
      text: "Payment sent!",
      imageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/usdt_proof.jpg",
      createdAt: pastDate(400),
    }
  );
  await assertSucceeds(adminReplyBatch.commit());

  // 9. Alice can read her messages and clear her unread counter, but messages are immutable
  await assertSucceeds(aliceDb.collection("admin_chats").doc(ALICE_UID).collection("messages").get());
  await assertSucceeds(
    aliceDb.collection("admin_chats").doc(ALICE_UID).update({
      unreadByUser: 0,
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    superAdminDb.collection("admin_chats").doc(ALICE_UID).collection("messages").doc("msg_1").update({
      text: "Tampered!",
    })
  );
});

test("14. Follow system enforces atomic followersCount +/-1, no self-follow, and owner-only followingUids", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(makeUserDoc(ALICE_UID, "alice@example.com", "@alice", "Alice"));
    await db.collection("users").doc(BOB_UID).set(makeUserDoc(BOB_UID, "bob@example.com", "@bob", "Bob"));
    await db.collection("creators").doc(ALICE_UID).set(makeCreatorDoc(ALICE_UID, "@alice", "Alice", { followersCount: 0 }));
    await db.collection("creators").doc(BOB_UID).set(makeCreatorDoc(BOB_UID, "@bob", "Bob"));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();

  // 1. Guest cannot follow
  await assertFails(
    guestDb.collection("creators").doc(ALICE_UID).collection("followers").doc("guest").set({
      followerUid: "guest",
      targetCreatorUid: ALICE_UID,
      createdAt: pastDate(1000),
    })
  );

  // 2. Self-follow is strictly blocked
  const selfFollowBatch = aliceDb.batch();
  selfFollowBatch.set(aliceDb.collection("creators").doc(ALICE_UID).collection("followers").doc(ALICE_UID), {
    followerUid: ALICE_UID,
    targetCreatorUid: ALICE_UID,
    createdAt: pastDate(1000),
  });
  selfFollowBatch.update(aliceDb.collection("creators").doc(ALICE_UID), {
    followersCount: 1,
    lastFollowerByUid: ALICE_UID,
    updatedAt: pastDate(1000),
  });
  await assertFails(selfFollowBatch.commit());

  // 3. Cannot inflate followersCount without follow edge doc
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      followersCount: 100,
      lastFollowerByUid: BOB_UID,
      updatedAt: pastDate(1000),
    })
  );

  // 4. Bob atomically follows Alice (edge doc + followersCount +1 + own followingUids)
  const followBatch = bobDb.batch();
  followBatch.set(bobDb.collection("creators").doc(ALICE_UID).collection("followers").doc(BOB_UID), {
    followerUid: BOB_UID,
    targetCreatorUid: ALICE_UID,
    createdAt: pastDate(1000),
  });
  followBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    followersCount: 1,
    lastFollowerByUid: BOB_UID,
    updatedAt: pastDate(1000),
  });
  followBatch.update(bobDb.collection("users").doc(BOB_UID), {
    followingUids: [ALICE_UID],
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(followBatch.commit());

  // 5. Bob cannot overwrite Alice's private followingUids
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      followingUids: [BOB_UID],
      updatedAt: pastDate(500),
    })
  );

  // 6. Follow edge doc cannot be updated (immutable)
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).collection("followers").doc(BOB_UID).update({
      targetCreatorUid: BOB_UID,
    })
  );

  // 7. Bob cannot double-increment followersCount while already following
  await assertFails(
    bobDb.collection("creators").doc(ALICE_UID).update({
      followersCount: 2,
      lastFollowerByUid: BOB_UID,
      updatedAt: pastDate(500),
    })
  );

  // 8. Bob atomically unfollows Alice (deletes edge doc + followersCount -1 + clears followingUids)
  const unfollowBatch = bobDb.batch();
  unfollowBatch.delete(bobDb.collection("creators").doc(ALICE_UID).collection("followers").doc(BOB_UID));
  unfollowBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    followersCount: 0,
    lastFollowerByUid: BOB_UID,
    updatedAt: pastDate(300),
  });
  unfollowBatch.update(bobDb.collection("users").doc(BOB_UID), {
    followingUids: [],
    updatedAt: pastDate(300),
  });
  await assertSucceeds(unfollowBatch.commit());

  // 9. Creator (Alice) can read her follower list, Bob cannot list Alice's followers
  await assertSucceeds(aliceDb.collection("creators").doc(ALICE_UID).collection("followers").get());
  await assertFails(bobDb.collection("creators").doc(ALICE_UID).collection("followers").get());
});

test("15. Owner edit & delete posts/banners: preserves realClicks & flags, blocks tampering/cross-user edits, allows owner & admin delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const initialBanner = {
    actionType: "BUY",
    productNameAr: "عرض قديم",
    productNameEn: "Old Offer",
    descriptionAr: "وصف قديم",
    descriptionEn: "Old Desc",
    priceUsd: 10.0,
    url: "https://example.com/old",
    realClicks: 12,
    freeClicksLimit: 25,
    manuallyVerifiedStore: false,
    enabledByAdmin: true,
    rewardText: "",
    advertiserContact: "",
    promoCode: "OLD10",
  };

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("reels").doc("reel_edit_1").set(
      makeReelDoc(ALICE_UID, "@alice", {
        titleAr: "عنوان قديم",
        titleEn: "Old Title",
        onVideoText: "نص قديم",
        targetCountry: "ALL",
        category: "TECH",
        banner: initialBanner,
      })
    );
    await db.collection("reels").doc("reel_edit_admin_del").set(
      makeReelDoc(ALICE_UID, "@alice", { banner: initialBanner })
    );
    await db.collection("guides").doc("guide_edit_1").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      creatorDisplayName: "Alice",
      creatorAvatarInitials: "AL",
      creatorVerified: false,
      title: "شرح قديم",
      coverImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/cover.jpg",
      content: "المحتوى القديم للشرح.",
      seoSlug: "old-guide",
      seoMetaDescription: "المحتوى القديم للشرح.",
      targetCountry: "ALL",
      sharesCount: 0,
      pinned: false,
      underReview: false,
      banner: initialBanner,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
    await db.collection("guides").doc("guide_edit_admin_del").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      creatorDisplayName: "Alice",
      creatorAvatarInitials: "AL",
      creatorVerified: false,
      title: "شرح للحذف من المدير",
      coverImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/cover2.jpg",
      content: "محتوى للحذف.",
      seoSlug: "admin-del-guide",
      seoMetaDescription: "محتوى للحذف.",
      targetCountry: "MA",
      sharesCount: 0,
      pinned: false,
      underReview: false,
      banner: initialBanner,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
  });

  const updatedBanner = {
    ...initialBanner,
    productNameAr: "عرض محدث",
    productNameEn: "Updated Offer",
    priceUsd: 25.0,
    url: "https://cpagrip.com/new-offer",
    promoCode: "SAVE30",
  };

  // 1. Owner (Alice) can edit her Reel content & banner while preserving realClicks (12 -> 12)
  await assertSucceeds(
    aliceDb.collection("reels").doc("reel_edit_1").update({
      titleAr: "عنوان محدث",
      titleEn: "Updated Title",
      onVideoText: "نص محدث",
      problemTagAr: "عنوان محدث",
      problemTagEn: "Updated Title",
      category: "HACKS",
      targetCountry: "MA",
      banner: updatedBanner,
      updatedAt: pastDate(500),
    })
  );

  // 2. Owner (Alice) can edit her Guide content & banner while preserving realClicks (12 -> 12)
  await assertSucceeds(
    aliceDb.collection("guides").doc("guide_edit_1").update({
      title: "شرح محدث",
      content: "الخطوة الجديدة للشرح.",
      seoSlug: "updated-guide",
      seoMetaDescription: "الخطوة الجديدة للشرح.",
      targetCountry: "US",
      banner: updatedBanner,
      updatedAt: pastDate(500),
    })
  );

  // 3. Owner CANNOT reset realClicks to 0, change enabledByAdmin/manuallyVerifiedStore, or pin own reel/guide
  await assertFails(
    aliceDb.collection("reels").doc("reel_edit_1").update({
      banner: { ...updatedBanner, realClicks: 0 },
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("reels").doc("reel_edit_1").update({
      banner: { ...updatedBanner, manuallyVerifiedStore: true },
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("reels").doc("reel_edit_1").update({
      pinned: true,
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("guides").doc("guide_edit_1").update({
      banner: { ...updatedBanner, realClicks: 0 },
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("guides").doc("guide_edit_1").update({
      banner: { ...updatedBanner, enabledByAdmin: false },
      updatedAt: pastDate(400),
    })
  );

  // 4. Owner CANNOT remove an existing banner to bypass click limits
  const reelWithoutBanner = { ...makeReelDoc(ALICE_UID, "@alice"), updatedAt: pastDate(350) };
  delete reelWithoutBanner.banner;
  const reelSnap = await aliceDb.collection("reels").doc("reel_edit_1").get();
  const reelDataNoBanner = { ...reelSnap.data(), updatedAt: pastDate(350) };
  delete reelDataNoBanner.banner;
  await assertFails(
    aliceDb.collection("reels").doc("reel_edit_1").set(reelDataNoBanner)
  );
  const guideSnap = await aliceDb.collection("guides").doc("guide_edit_1").get();
  const guideDataNoBanner = { ...guideSnap.data(), updatedAt: pastDate(350) };
  delete guideDataNoBanner.banner;
  await assertFails(
    aliceDb.collection("guides").doc("guide_edit_1").set(guideDataNoBanner)
  );

  // 5. Non-owner (Bob) CANNOT edit or delete Alice's Reel or Guide
  await assertFails(
    bobDb.collection("reels").doc("reel_edit_1").update({
      titleAr: "اختراق",
      updatedAt: pastDate(300),
    })
  );
  await assertFails(
    bobDb.collection("guides").doc("guide_edit_1").update({
      title: "اختراق",
      updatedAt: pastDate(300),
    })
  );
  await assertFails(bobDb.collection("reels").doc("reel_edit_1").delete());
  await assertFails(bobDb.collection("guides").doc("guide_edit_1").delete());

  // 6. Owner (Alice) can delete her own Reel & Guide; Admin can delete any Reel & Guide
  await assertSucceeds(aliceDb.collection("reels").doc("reel_edit_1").delete());
  await assertSucceeds(aliceDb.collection("guides").doc("guide_edit_1").delete());
  await assertSucceeds(adminDb.collection("reels").doc("reel_edit_admin_del").delete());
  await assertSucceeds(adminDb.collection("guides").doc("guide_edit_admin_del").delete());
});

test("16. Guide unique views counter & atomic creator viewsEarnings crediting", async () => {
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("creators").doc(ALICE_UID).set(
      makeCreatorDoc(ALICE_UID, "@alice", "Alice", { viewsEarnings: 0.0, totalViews: 0 })
    );
    await db.collection("guides").doc("guide_view_1").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      creatorDisplayName: "Alice",
      creatorAvatarInitials: "AL",
      creatorVerified: false,
      title: "دليل زيادة المشاهدات",
      coverImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/guide_cover.jpg",
      content: "الخطوة الأولى: كتابة شرح واضح ومفيد للقارئ.",
      seoSlug: "guide-views-test",
      seoMetaDescription: "الخطوة الأولى: كتابة شرح واضح ومفيد للقارئ.",
      targetCountry: "ALL",
      sharesCount: 0,
      views: 0,
      pinned: false,
      underReview: false,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
  });

  // 1. Alice cannot forge initial views > 0 on create
  await assertFails(
    aliceDb.collection("guides").doc("guide_forged_views").set({
      creatorUid: ALICE_UID,
      creatorHandle: "@alice",
      creatorDisplayName: "Alice",
      creatorAvatarInitials: "AL",
      creatorVerified: false,
      title: "مقال مزيف",
      coverImageUrl: "https://res.cloudinary.com/cp6ha2oq/image/upload/v1/guide_cover.jpg",
      content: "محتوى كافٍ للاختبار الأمني.",
      seoSlug: "forged-views",
      seoMetaDescription: "محتوى كافٍ للاختبار الأمني.",
      targetCountry: "ALL",
      sharesCount: 0,
      views: 500,
      pinned: false,
      underReview: false,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // 2. Spoofing huge earnings (+5.0) on guide view is denied
  const spoofBatch = bobDb.batch();
  spoofBatch.set(bobDb.collection("guides").doc("guide_view_1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    guideId: "guide_view_1",
    deviceId: "device_bob_guide",
    earnedUsd: 5.0,
    createdAt: pastDate(900),
  });
  spoofBatch.update(bobDb.collection("guides").doc("guide_view_1"), {
    views: 1,
    updatedAt: pastDate(900),
  });
  spoofBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 5.0,
    totalViews: 1,
    lastViewedGuideId: "guide_view_1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(900),
  });
  await assertFails(spoofBatch.commit());

  // 3. Valid atomic unique guide view by Bob (+1 view, +0.001$ default RPM) succeeds
  const validBatch = bobDb.batch();
  validBatch.set(bobDb.collection("guides").doc("guide_view_1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    guideId: "guide_view_1",
    deviceId: "device_bob_guide",
    earnedUsd: 0.001,
    createdAt: pastDate(800),
  });
  validBatch.update(bobDb.collection("guides").doc("guide_view_1"), {
    views: 1,
    updatedAt: pastDate(800),
  });
  validBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 0.001,
    totalViews: 1,
    lastViewedGuideId: "guide_view_1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(800),
  });
  await assertSucceeds(validBatch.commit());

  // 4. Duplicate guide view by Bob fails
  const dupBatch = bobDb.batch();
  dupBatch.set(bobDb.collection("guides").doc("guide_view_1").collection("views").doc(BOB_UID), {
    uid: BOB_UID,
    guideId: "guide_view_1",
    deviceId: "device_bob_guide",
    earnedUsd: 0.001,
    createdAt: pastDate(700),
  });
  dupBatch.update(bobDb.collection("guides").doc("guide_view_1"), {
    views: 2,
    updatedAt: pastDate(700),
  });
  dupBatch.update(bobDb.collection("creators").doc(ALICE_UID), {
    viewsEarnings: 0.002,
    totalViews: 2,
    lastViewedGuideId: "guide_view_1",
    lastViewedByUid: BOB_UID,
    updatedAt: pastDate(700),
  });
  await assertFails(dupBatch.commit());
});






