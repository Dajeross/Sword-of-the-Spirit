const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_warrior_1";
const BOB_UID = "bob_knight_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write profiles or stage records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("stages").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rogue",
      highestUnlockedStage: 1,
      totalScore: 0,
      totalEnemiesSlain: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create and partially update profile and stage records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Create player profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Cloaked Blade",
      highestUnlockedStage: 1,
      totalScore: 0,
      totalEnemiesSlain: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial profile update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      highestUnlockedStage: 2,
      totalScore: 1450,
      totalEnemiesSlain: 12,
      updatedAt: updated,
    })
  );

  // Create stage_1 record (no @DocumentId 'id' field)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .set({
        stageNumber: 1,
        completed: true,
        bestScore: 1450,
        bestTimeSeconds: 94,
        shardsCollected: 12,
        bossDefeated: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  // List own stages subcollection (including when empty or populated)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stages").get()
  );

  // Partial update on stage_1
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_1")
      .update({
        bestScore: 2100,
        bestTimeSeconds: 78,
        updatedAt: updated,
      })
  );
});

test("Rejects cross-user access, ghost fields, immutable tampering, and invalid bounds", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      highestUnlockedStage: 3,
      totalScore: 5000,
      totalEnemiesSlain: 30,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("stages").doc("stage_1").set({
      stageNumber: 1,
      completed: true,
      bestScore: 1000,
      bestTimeSeconds: 80,
      shardsCollected: 10,
      bossDefeated: true,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user isolation
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("stages").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      totalScore: 999999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & extra @DocumentId 'id' rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_2")
      .set({
        id: "stage_2",
        stageNumber: 2,
        completed: true,
        bestScore: 500,
        bestTimeSeconds: 60,
        shardsCollected: 5,
        bossDefeated: true,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Invalid stageId outside stage_1..stage_5 rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("stages")
      .doc("stage_99")
      .set({
        stageNumber: 5,
        completed: true,
        bestScore: 500,
        bestTimeSeconds: 60,
        shardsCollected: 5,
        bossDefeated: true,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      highestUnlockedStage: 1,
      totalScore: 0,
      totalEnemiesSlain: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );

  // Out-of-bounds stage unlocked rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      highestUnlockedStage: 6,
      totalScore: 0,
      totalEnemiesSlain: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});
