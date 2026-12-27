const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection(`users/${ALICE_UID}/experiments`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/telemetry_logs`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/ai_notes`).get());
  await assertFails(
    db.collection(`users/${ALICE_UID}/experiments`).doc("exp_1").set({
      userId: ALICE_UID,
      title: "Unauth run",
      vectorLengthM: 1000,
      cantorDepthN: 4,
      thresholdH: 0.9998,
      thresholdEps: 0.994,
      hammingDistanceD: 2,
      collatzSeed: 27,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can create, list, partially update, and delete valid CantorExperiment", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const expRef = db.collection(`users/${ALICE_UID}/experiments`).doc("exp_1");

  await assertSucceeds(
    expRef.set({
      userId: ALICE_UID,
      title: "Cantor m=1000 n=4",
      vectorLengthM: 1000,
      cantorDepthN: 4,
      thresholdH: 0.9998,
      thresholdEps: 0.994,
      hammingDistanceD: 3,
      collatzSeed: 27,
      notes: "Baseline synthetic vector run",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches repository query (empty or populated)
  await assertSucceeds(
    db.collection(`users/${ALICE_UID}/experiments`).orderBy("updatedAt", "desc").get()
  );

  // Partial update preserving immutable fields
  await assertSucceeds(
    expRef.update({
      title: "Cantor m=5000 n=4",
      vectorLengthM: 5000,
      hammingDistanceD: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    expRef.update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' written into document
  await assertFails(
    db.collection(`users/${ALICE_UID}/experiments`).doc("exp_bad_id").set({
      id: "exp_bad_id",
      userId: ALICE_UID,
      title: "Bad ID field",
      vectorLengthM: 1000,
      cantorDepthN: 4,
      thresholdH: 0.9998,
      thresholdEps: 0.994,
      hammingDistanceD: 0,
      collatzSeed: 27,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    db.collection(`users/${ALICE_UID}/experiments`).doc("exp_future").set({
      userId: ALICE_UID,
      title: "Future run",
      vectorLengthM: 1000,
      cantorDepthN: 4,
      thresholdH: 0.9998,
      thresholdEps: 0.994,
      hammingDistanceD: 0,
      collatzSeed: 27,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    expRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-range vector length
  await assertFails(
    expRef.update({
      vectorLengthM: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(expRef.delete());
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection(`users/${BOB_UID}/experiments`).doc("bob_exp").set({
      userId: BOB_UID,
      title: "Bob experiment",
      vectorLengthM: 167,
      cantorDepthN: 3,
      thresholdH: 0.9998,
      thresholdEps: 0.994,
      hammingDistanceD: 1,
      collatzSeed: 15,
      createdAt: now,
      updatedAt: now,
    });
    await adminDb.collection(`users/${BOB_UID}/telemetry_logs`).doc("bob_log").set({
      userId: BOB_UID,
      nodeId: "MX-SQ-3000",
      category: "TELEMETRY",
      summary: "Seed event",
      entropyValue: 42.5,
      createdAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection(`users/${BOB_UID}/experiments`).doc("bob_exp").get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/experiments`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/telemetry_logs`).doc("bob_log").delete());
});

test("Telemetry logs & AI notes enforce enum validation and immutability", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const logRef = db.collection(`users/${ALICE_UID}/telemetry_logs`).doc("log_1");
  await assertSucceeds(
    logRef.set({
      userId: ALICE_UID,
      nodeId: "MX-SQ-3000",
      category: "CANTOR",
      summary: "Evaluated m=1000 n=4 thresholds",
      entropyValue: 111.0,
      createdAt: now,
    })
  );
  // Logs are immutable on update
  await assertFails(logRef.update({ summary: "Tampered" }));
  // Invalid category rejected
  await assertFails(
    db.collection(`users/${ALICE_UID}/telemetry_logs`).doc("log_bad").set({
      userId: ALICE_UID,
      nodeId: "MX-SQ-3000",
      category: "INVALID",
      summary: "Bad category",
      entropyValue: 1.0,
      createdAt: now,
    })
  );

  const noteRef = db.collection(`users/${ALICE_UID}/ai_notes`).doc("note_1");
  await assertSucceeds(
    noteRef.set({
      userId: ALICE_UID,
      prompt: "Analyze Cantor threshold separation at m=167",
      response: "At m=167, floor(3m/500)=1 while floor(m/5000)=0.",
      mode: "CHAT",
      createdAt: now,
    })
  );
  await assertFails(noteRef.update({ response: "Tampered" }));
  await assertSucceeds(db.collection(`users/${ALICE_UID}/ai_notes`).get());
});
