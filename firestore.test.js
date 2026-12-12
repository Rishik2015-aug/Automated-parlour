const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_parlour_1";
const BOB_UID = "bob_parlour_2";
const ADMIN_UID = "admin_owner_99";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validParlourPayload(uid) {
  const ts = pastDate(10000);
  return {
    ownerUid: uid,
    parlourName: "Glow Beauty Parlour",
    ownerName: "Meera Sharma",
    ownerEmail: "meera@glowparlour.in",
    phone: "+91 98201 44512",
    address: "14, Linking Road, Bandra West",
    city: "Mumbai",
    latitude: 19.0607,
    longitude: 72.8362,
    operatingHours: "10:00 AM - 8:30 PM",
    logoUri: "",
    googleReviewLink: "https://g.page/r/glow-beauty-parlour/review",
    whatsappBusinessNumber: "+91 98201 44512",
    whatsappWebhookUrl: "https://api.glowdesk.in/webhooks/whatsapp",
    whatsappMode: "SANDBOX",
    telephonyProvider: "Exotel India",
    telephonyMode: "SANDBOX",
    reminder24hEnabled: true,
    reminder2hEnabled: true,
    subscriptionPlan: "PRO",
    paymentStatus: "TRIAL",
    accountStatus: "ACTIVE",
    onboardingComplete: true,
    automationRunsCount: 42,
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated user: denied all reads and writes on parlours and subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("parlours").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("parlours").doc(ALICE_UID).set(validParlourPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("parlours").doc(ALICE_UID).collection("appointments").get());
  await assertFails(unauthDb.collection("parlours").doc(ALICE_UID).collection("customers").get());
});

test("Parlour owner: create, read, update own parlour; cross-tenant isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "meera@glowparlour.in", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@other.in", email_verified: true }).firestore();

  // Owner create succeeds
  await assertSucceeds(aliceDb.collection("parlours").doc(ALICE_UID).set(validParlourPayload(ALICE_UID)));

  // Owner read succeeds
  await assertSucceeds(aliceDb.collection("parlours").doc(ALICE_UID).get());

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("parlours").doc(ALICE_UID).update({
      parlourName: "Glow Luxury Parlour",
      reminder2hEnabled: false,
      updatedAt: pastDate(1000),
    })
  );

  // Owner cannot escalate subscriptionPlan or inject ghost field
  await assertFails(
    aliceDb.collection("parlours").doc(ALICE_UID).update({
      subscriptionPlan: "FREE",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("parlours").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );

  // Owner cannot mutate createdAt
  await assertFails(
    aliceDb.collection("parlours").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Bob cannot read, update, or list Alice's parlour
  await assertFails(bobDb.collection("parlours").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("parlours").get());
  await assertFails(
    bobDb.collection("parlours").doc(ALICE_UID).update({
      parlourName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );
});

test("Admin security: verified admin email can list parlours & update subscription; unverified spoof denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("parlours").doc(ALICE_UID).set(validParlourPayload(ALICE_UID));
  });

  // Spoofed unverified admin email MUST fail
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "animpritam@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofDb.collection("parlours").get());
  await assertFails(
    spoofDb.collection("parlours").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(500),
    })
  );

  // Verified admin succeeds
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "animpritam@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("parlours").get());
  await assertSucceeds(
    adminDb.collection("parlours").doc(ALICE_UID).update({
      subscriptionPlan: "GROWTH",
      paymentStatus: "ACTIVE",
      accountStatus: "SUSPENDED",
      updatedAt: pastDate(500),
    })
  );
});

test("Subcollections: services, staff, customers, appointments, missedCalls, automations, campaigns, reviews, messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);
  const root = aliceDb.collection("parlours").doc(ALICE_UID);

  // 1. Services
  await assertSucceeds(
    root.collection("services").doc("srv_1").set({
      name: "Gold Radiance Facial",
      category: "Facial & Skincare",
      priceInr: 1499,
      durationMins: 60,
      description: "24K gold radiance facial with lymphatic massage",
      available: true,
      bookingCount: 18,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(root.collection("services").get());
  await assertFails(bobDb.collection("parlours").doc(ALICE_UID).collection("services").get());

  // Reject extra @DocumentId 'id' field
  await assertFails(
    root.collection("services").doc("srv_bad").set({
      id: "srv_bad",
      name: "Bad",
      category: "Hair",
      priceInr: 500,
      durationMins: 30,
      description: "",
      available: true,
      bookingCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 2. Staff
  await assertSucceeds(
    root.collection("staff").doc("stf_1").set({
      name: "Ananya Verma",
      role: "Senior Aesthetician",
      specialization: "Bridal & Gold Facials",
      phone: "+91 98201 11122",
      workingHours: "10:00 AM - 7:30 PM",
      avatarColorHex: "#D97C8E",
      active: true,
      appointmentsCompleted: 142,
      rating: 4.9,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 3. Customers
  await assertSucceeds(
    root.collection("customers").doc("cust_1").set({
      name: "Pooja Malhotra",
      phone: "+91 98192 55410",
      birthdayMmDd: "12-18",
      notes: "Prefers herbal products and evening slots",
      preferredStaffName: "Ananya Verma",
      loyaltyTier: "VIP",
      totalVisits: 9,
      totalSpentInr: 16400,
      lastVisitDaysAgo: 42,
      lastVisitLabel: "42 days ago",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 4. Appointments + partial status update
  await assertSucceeds(
    root.collection("appointments").doc("apt_1").set({
      customerId: "cust_1",
      customerName: "Pooja Malhotra",
      customerPhone: "+91 98192 55410",
      serviceId: "srv_1",
      serviceName: "Gold Radiance Facial",
      servicePriceInr: 1499,
      staffId: "stf_1",
      staffName: "Ananya Verma",
      dateIso: "2026-12-12",
      timeSlot: "4:00 PM",
      status: "CONFIRMED",
      source: "AI_CHAT",
      reminder24hSent: true,
      reminder2hSent: false,
      reviewRequested: false,
      notes: "Booked via GlowDesk AI Receptionist",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root.collection("appointments").doc("apt_1").update({
      status: "COMPLETED",
      reviewRequested: true,
      updatedAt: pastDate(1000),
    })
  );

  // 5. Missed Calls
  await assertSucceeds(
    root.collection("missedCalls").doc("mc_1").set({
      callerPhone: "+91 98330 88211",
      callerName: "Riya Deshmukh",
      knownCustomer: true,
      callTimeLabel: "Today, 11:20 AM",
      whatsappFollowUpSent: true,
      followUpMessage: "Hello! Sorry we missed your call. Welcome to Glow Beauty Parlour.",
      customerReplied: false,
      conversionStatus: "FOLLOWUP_SENT",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 6. Automations
  await assertSucceeds(
    root.collection("automations").doc("auto_missed_call").set({
      ruleKey: "MISSED_CALL_BOOKING",
      title: "Missed Call to Booking",
      subtitle: "Auto WhatsApp greeting with booking link on missed calls",
      category: "Acquisition",
      enabled: true,
      triggerCondition: "Within 30 seconds of a missed call",
      messageTemplate: "Hello! Sorry we missed your call. Welcome to Glow Beauty Parlour!",
      totalSent: 28,
      successCount: 27,
      failureCount: 1,
      lastRunLabel: "12 mins ago",
      mode: "SANDBOX",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root.collection("automations").doc("auto_missed_call").update({
      enabled: false,
      updatedAt: pastDate(1000),
    })
  );

  // 7. Campaigns
  await assertSucceeds(
    root.collection("campaigns").doc("camp_1").set({
      title: "Diwali Glow Bridal & Facial Offer",
      campaignType: "FESTIVAL",
      festivalTag: "Diwali",
      targetSegment: "All Active & VIP Customers",
      discountOffer: "Flat 20% OFF + Free Threading",
      messageBody: "Wishing you a radiant Diwali! Enjoy 20% off Gold Facials this week.",
      scheduledDateLabel: "Scheduled: Tomorrow 10:00 AM",
      status: "SCHEDULED",
      recipientsCount: 84,
      responsesCount: 19,
      conversionsCount: 11,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 8. Reviews
  await assertSucceeds(
    root.collection("reviews").doc("rev_1").set({
      customerName: "Sneha Kulkarni",
      customerPhone: "+91 98204 77612",
      serviceName: "Keratin Hair Spa",
      rating: 5,
      comment: "Loved the calm vibe and Ananya's gentle hands!",
      followUpStatus: "NONE",
      aiReplyDraft: "",
      googleReviewSent: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 9. WhatsApp Messages
  await assertSucceeds(
    root.collection("messages").doc("msg_1").set({
      customerName: "Pooja Malhotra",
      customerPhone: "+91 98192 55410",
      direction: "OUTBOUND_AI",
      body: "Your Gold Radiance Facial is confirmed for 4:00 PM today!",
      deliveryStatus: "SANDBOX_QUEUED",
      humanHandover: false,
      timestampLabel: "Today, 2:15 PM",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Future timestamp tampered write MUST fail
  await assertFails(
    root.collection("reviews").doc("rev_future").set({
      customerName: "Tamper",
      customerPhone: "",
      serviceName: "Facial",
      rating: 5,
      comment: "Future",
      followUpStatus: "NONE",
      aiReplyDraft: "",
      googleReviewSent: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
