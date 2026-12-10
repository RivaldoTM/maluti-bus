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

function validCardPayload(uid, now) {
  return {
    userId: uid,
    holderName: "Thabo Makale",
    email: "thabo@example.com",
    cardNumber: "MLT 4829 7104 3392",
    expiryDate: "12/28",
    tripsLeft: 8,
    balanceAmount: 160.0,
    points: 120,
    homeStop: "Ha Thetsane",
    workStop: "Maseru Central",
    alertsEnabled: true,
    activeTripId: "",
    activeBusCode: "",
    activeRouteLabel: "",
    createdAt: now,
    updatedAt: now,
  };
}

function validTravelLogPayload(uid, now, status = "BOARDED") {
  return {
    userId: uid,
    busCode: "M-01",
    routeName: "Maseru Central - Ha Thetsane",
    departureStop: "Maseru Central",
    destinationStop: "Ha Thetsane",
    scheduledArrival: "11:15 AM",
    entryMethod: "NFC",
    status,
    tripsDelta: -1,
    amountDelta: -20.0,
    pointsEarned: 10,
    arrivedAtLabel: "",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write smart cards or travel logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validCardPayload(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("travel_logs").get());
});

test("Authenticated owner can create smart card and update trips or routes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const cardRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(cardRef.set(validCardPayload(ALICE_UID, created)));

  // Action: Top up / card transaction
  await assertSucceeds(
    cardRef.update({
      tripsLeft: 18,
      balanceAmount: 360.0,
      points: 170,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Route preferences
  await assertSucceeds(
    cardRef.update({
      homeStop: "Mazenod",
      workStop: "Pioneer Mall",
      alertsEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    cardRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject immutable cardNumber modification
  await assertFails(
    cardRef.update({
      cardNumber: "MLT 0000 0000 0000",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    cardRef.update({
      tripsLeft: 20,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner can create BOARDED travel log, mark ARRIVED once, and query list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const logRef = aliceDb.collection("users").doc(ALICE_UID).collection("travel_logs").doc("log_1");

  await assertSucceeds(logRef.set(validTravelLogPayload(ALICE_UID, created, "BOARDED")));

  // List query matching repository
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("travel_logs").get());

  // Mark arrived
  await assertSucceeds(
    logRef.update({
      status: "ARRIVED",
      pointsEarned: 20,
      arrivedAtLabel: "11:12 AM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot update once ARRIVED
  await assertFails(
    logRef.update({
      status: "BOARDED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot include @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("travel_logs").doc("log_2").set({
      id: "log_2",
      ...validTravelLogPayload(ALICE_UID, created, "BOARDED"),
    })
  );
});

test("Cross-user access is denied on both smart card and travel logs", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validCardPayload(BOB_UID, created));
    await db.collection("users").doc(BOB_UID).collection("travel_logs").doc("bob_log").set(validTravelLogPayload(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ tripsLeft: 99, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("travel_logs").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("travel_logs").doc("bob_log").get());
});
