const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBackupPayload(uid, createdDate, updatedDate) {
  return {
    userId: uid,
    appVersion: "0.1 beta",
    schemaVersion: 1,
    themeMode: "BINANCE",
    githubRepoUrl: "https://github.com/raoofco/FACToR",
    rateSettings: {
      activeRateToman: 82000,
      source: "TGJU",
      autoFetchOnStart: true,
    },
    template: {
      businessName: "FACToR Studio",
      defaultPaperSize: "A4",
      roundingMode: "THOUSAND",
    },
    services: [
      {
        name: "طراحی نئون",
        usdPrice: 30.0,
        unit: "متر",
        category: "نئون و نورپردازی",
        description: "اجرای حرفه‌ای",
        sortOrder: 0,
      },
    ],
    serviceCount: 1,
    createdAt: createdDate,
    updatedAt: updatedDate,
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

test("Unauthenticated users cannot read or write profiles, backups, or license codes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      plan: "free",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("backups").get());
  await assertFails(unauthDb.collection("license_codes").doc("CODE123").get());
});

test("User can create own free profile, cannot self-escalate to supporter, cannot touch others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Valid create with free plan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      plan: "free",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Cannot read Bob's profile or overwrite it
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot self-escalate plan without a valid license code batch
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      plan: "supporter",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial metadata update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      lastBackupAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cannot create profile directly as supporter or with future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Cheater",
      plan: "supporter",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Future",
      plan: "free",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );
});

test("Cloud backup CRUD is strictly scoped to owner with native maps/lists", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Empty list query succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );

  // Create valid backup
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("latest")
      .set(validBackupPayload(ALICE_UID, created, updated))
  );

  // Update mutable backup fields while keeping createdAt unchanged
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("latest")
      .update({
        appVersion: "0.1 beta",
        themeMode: "FLUTTER",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject cross-user access
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backups").doc("latest").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("backups").get()
  );

  // Reject mismatched serviceCount
  const badPayload = validBackupPayload(ALICE_UID, created, updated);
  badPayload.serviceCount = 99;
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("backups")
      .doc("bad_backup")
      .set(badPayload)
  );
});

test("Single-use supporter license code redemption works atomically and rejects reuse/scraping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      plan: "free",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      plan: "free",
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("license_codes").doc("FAC-SUPPORTER-1").set({
      active: true,
      tier: "supporter",
      note: "Donation receipt #1",
    });
  });

  // Cannot list/scrape codes
  await assertFails(aliceDb.collection("license_codes").get());

  // Cannot redeem code alone without atomically updating user profile
  await assertFails(
    aliceDb.collection("license_codes").doc("FAC-SUPPORTER-1").update({
      active: false,
      redeemedBy: ALICE_UID,
      redeemedAt: now,
    })
  );

  // Valid atomic batch succeeds
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("license_codes").doc("FAC-SUPPORTER-1"), {
    active: false,
    redeemedBy: ALICE_UID,
    redeemedAt: now,
  });
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    plan: "supporter",
    licenseCodeId: "FAC-SUPPORTER-1",
    supporterSince: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Bob cannot reuse the already-redeemed code
  const bobBatch = bobDb.batch();
  bobBatch.update(bobDb.collection("license_codes").doc("FAC-SUPPORTER-1"), {
    active: false,
    redeemedBy: BOB_UID,
    redeemedAt: now,
  });
  bobBatch.update(bobDb.collection("users").doc(BOB_UID), {
    plan: "supporter",
    licenseCodeId: "FAC-SUPPORTER-1",
    supporterSince: now,
    updatedAt: now,
  });
  await assertFails(bobBatch.commit());
});
