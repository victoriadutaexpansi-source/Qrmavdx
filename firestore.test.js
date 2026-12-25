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

function validOrganScores() {
  return {
    brain: 88,
    heart: 82,
    lungs: 91,
    liver: 76,
    kidneys: 85,
    stomach: 79,
    intestines: 80,
    pancreas: 74,
    thyroid: 86,
    spleen: 84,
    bladder: 87,
    blood_vessels: 68,
  };
}

function validPatientPayload(uid = ALICE_UID, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    fullName: "Budi Santoso",
    age: 34,
    gender: "Laki-laki",
    bloodType: "O",
    heightCm: 172.0,
    weightKg: 70.5,
    systolicBp: 120,
    diastolicBp: 80,
    heartRateBpm: 72,
    bloodSugarMgDl: 98,
    cholesterolMgDl: 185,
    spo2Percent: 98,
    notes: "Pemeriksaan rutin tahunan",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validScreeningPayload(uid = ALICE_UID, ts = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    patientId: "patient_1",
    patientName: "Budi Santoso",
    overallScore: 82,
    overallStatus: "OPTIMAL",
    optimalCount: 8,
    sedangCount: 3,
    perhatianCount: 1,
    systolicBp: 120,
    diastolicBp: 80,
    heartRateBpm: 72,
    bloodSugarMgDl: 98,
    cholesterolMgDl: 185,
    spo2Percent: 98,
    bmi: 23.8,
    organScores: validOrganScores(),
    summaryNote: "Kondisi tubuh secara umum baik",
    createdAt: ts,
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

test("Unauthenticated users cannot read or write patients or screenings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("patients").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("patients").doc("patient_1").set(validPatientPayload())
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("screenings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("screenings").doc("scan_1").set(validScreeningPayload())
  );
});

test("Owner can create, update, list, and delete patient with Kotlin-aligned payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("patient_1");

  await assertSucceeds(ref.set(validPatientPayload()));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("patients").get());

  await assertSucceeds(
    ref.update({
      weightKg: 69.0,
      systolicBp: 118,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field or extra @DocumentId field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("patient_2").set({
      ...validPatientPayload(),
      id: "patient_2",
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("patients").doc("patient_3").set(
      validPatientPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access to patients and screenings is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).collection("patients").doc("bob_p1").set(validPatientPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("screenings").doc("bob_s1").set(validScreeningPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("patients").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("patients").doc("bob_p1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("patients").doc("bob_p1").update({ age: 50 }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("screenings").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("screenings").doc("bob_s1").delete());
});

test("Owner can create, list, and delete valid immutable screening records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("screenings").doc("scan_1");

  await assertSucceeds(ref.set(validScreeningPayload()));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("screenings").get());

  // Screening records are immutable
  await assertFails(ref.update({ overallScore: 99 }));

  // Reject wrong organ count sum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("screenings").doc("scan_bad_sum").set({
      ...validScreeningPayload(),
      optimalCount: 5,
      sedangCount: 2,
      perhatianCount: 1,
    })
  );

  // Reject missing organ in organScores map
  const badOrgans = validOrganScores();
  delete badOrgans.brain;
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("screenings").doc("scan_bad_organs").set({
      ...validScreeningPayload(),
      organScores: badOrgans,
    })
  );

  await assertSucceeds(ref.delete());
});
