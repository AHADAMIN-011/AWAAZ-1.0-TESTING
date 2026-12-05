const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_mod_1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("posts").where("visibility", "==", "CAMPUS").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      gender: "female",
      department: "CS",
      semester: "Semester 5",
      onlineStatus: true,
      showOnline: true,
      showDepartment: true,
      showProfile: true,
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile & PII split collection isolation works and rejects cross-user PII reads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Create Alice public profile (matches Kotlin UserRepository create payload)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice Khan",
      username: "alice_k",
      gender: "female",
      department: "Computer Science",
      semester: "Semester 6",
      bio: "Peer mentor",
      avatarColorHex: 0xFFAC4B28,
      onlineStatus: true,
      showOnline: true,
      showDepartment: true,
      showProfile: true,
      onboardingDone: true,
      preferredLanguage: "English",
      interests: ["AI", "Study Notes"],
      blockedUids: [],
      lastMood: "Calm",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create Alice private PII document under users/{uid}/private/info
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").set({
      userId: ALICE_UID,
      email: "alice@university.edu",
      rollNumber: "CS-2023-01",
      phone: "0300-0000000",
      emergencyContactName: "Parent",
      emergencyContactPhone: "0300-1111111",
      voiceEnabled: true,
      notifyAnnouncements: true,
      notifyReplies: true,
      updatedAt: now,
    })
  );

  // Alice can read her own private PII, Bob CANNOT read Alice's private PII (PII Blanket Test)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("info").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("info").get()
  );

  // Presence query: Bob can list online users with .where("onlineStatus", "==", true)
  await assertSucceeds(
    bobDb.collection("users").where("onlineStatus", "==", true).get()
  );

  // Alice can log mood under users/{uid}/moods
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("moods").doc("mood_1").set({
      userId: ALICE_UID,
      mood: "Calm",
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("moods").get()
  );
});

test("Community posts, comments, likes, and filtered queries enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice Khan",
      authorColorHex: 0xFFAC4B28,
      category: "Academic Help",
      title: "Linear Algebra Notes",
      content: "Sharing my eigenvalues summary before the quiz.",
      likesCount: 0,
      likedByUids: [],
      commentsCount: 0,
      visibility: "CAMPUS",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching Kotlin PostRepository succeeds; unfiltered query fails
  await assertSucceeds(
    bobDb.collection("posts").where("visibility", "==", "CAMPUS").get()
  );
  await assertFails(bobDb.collection("posts").get());

  // Bob can toggle like count & likedByUids, but cannot hijack title/content
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      likedByUids: [BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      title: "Hijacked title",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob can add a comment under posts/post_1/comments
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Bob",
      content: "Thank you for sharing!",
      visibility: "CAMPUS",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").collection("comments").where("visibility", "==", "CAMPUS").get()
  );
});

test("Admin moderation, reports, food orders, and emergency contacts config rules", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("admins").doc(ADMIN_UID).set({ active: true });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Alice can submit a content report
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetType: "POST",
      targetId: "post_1",
      targetAuthorId: BOB_UID,
      reason: "Inappropriate language",
      status: "Pending",
      createdAt: now,
    })
  );

  // Non-admin cannot mark report Reviewed; Admin can
  await assertFails(
    aliceDb.collection("reports").doc("rep_1").update({ status: "Reviewed" })
  );
  await assertSucceeds(
    adminDb.collection("reports").doc("rep_1").update({ status: "Reviewed" })
  );

  // Admin can update appConfig/emergencyContacts; regular student can read but not write
  const emergencyPayload = {
    facultyName: "University Student Counseling Office",
    facultyRole: "Campus Counselor & Faculty Advisor",
    facultyPhone: "PLACEHOLDER_FACULTY_PHONE",
    ownerName: "AWAAZ Platform Administrator",
    ownerRole: "Student Support Coordinator",
    ownerPhone: "PLACEHOLDER_OWNER_PHONE",
    rescueName: "Rescue 1122 (Pakistan Default - Verify)",
    rescuePhone: "1122",
    policeName: "Emergency Police (Pakistan Default - Verify)",
    policePhone: "15",
    disclaimer: "AWAAZ provides peer support and is not a replacement for professional medical, psychological, or emergency services.",
    updatedAt: now,
  };
  await assertFails(
    aliceDb.collection("appConfig").doc("emergencyContacts").set(emergencyPayload)
  );
  await assertSucceeds(
    adminDb.collection("appConfig").doc("emergencyContacts").set(emergencyPayload)
  );
  await assertSucceeds(
    aliceDb.collection("appConfig").doc("emergencyContacts").get()
  );

  // Alice can place a food order and query her own orders
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      userName: "Alice Khan",
      shopId: "shop_1",
      shopName: "Bismillah Chai & Roll Corner",
      itemsSummary: "2x Karak Chai, 1x Paratha Roll",
      totalPricePkr: 580,
      deliveryNote: "Central Library Gate",
      status: "Placed",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("orders").where("userId", "==", ALICE_UID).get()
  );
});
