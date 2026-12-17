const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_rohit_001";
const ADMIN_EMAIL = "deepakkamble.digital@gmail.com";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

function futureDate(msOffset = 60000) {
  return new Date(Date.now() + msOffset);
}

function validPropertyPayload(ownerUid) {
  const now = pastDate(5000);
  return {
    title: "3 BHK Royal Crest Residences",
    priceInLakhs: 95.0,
    priceDisplay: "₹95 Lakhs",
    location: "Wakad",
    bhk: 3,
    carpetAreaSqFt: 1180,
    type: "Flat",
    category: "Buy",
    floor: "7th of 14 Floors",
    facing: "East",
    furnished: "Semi-Furnished",
    parking: "2 Covered",
    reraNumber: "P52100048192",
    description: "Spacious corner flat near Wakad Bridge.",
    images: ["https://example.com/flat1.jpg"],
    verified: true,
    featured: true,
    status: "approved",
    ownerUid,
    createdAt: now,
    updatedAt: now,
  };
}

function validUserListingPayload(userId) {
  const now = pastDate(5000);
  return {
    userId,
    ownerName: "Alice Kulkarni",
    mobile: "9876543210",
    type: "Flat",
    category: "Buy",
    priceInLakhs: 72.5,
    location: "Baner",
    bhk: 2,
    areaSqFt: 940,
    description: "Well-ventilated 2BHK near Baner High Street.",
    images: [],
    status: "pending",
    createdAt: now,
    updatedAt: now,
  };
}

function validLeadPayload(userId) {
  return {
    userId,
    name: "Alice Kulkarni",
    mobile: "9876543210",
    type: "redevelopment",
    propertyId: "",
    propertyTitle: "",
    societyName: "Shivaji Nagar Co-op Society",
    area: "Kothrud",
    totalFlats: 36,
    plotSizeSqFt: 18500,
    roadWidth: "18m",
    notes: "Seeking redevelopment proposal.",
    contacted: false,
    createdAt: pastDate(3000),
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("properties").where("status", "==", "approved").get());
  await assertFails(unauthDb.collection("leads").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("user_listings").where("userId", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("properties").doc("prop_1").set(validPropertyPayload(ADMIN_UID))
  );
});

test("Properties: Admin can create, update, and delete; non-admin can only list approved properties", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  // Admin creates approved property
  await assertSucceeds(
    adminDb.collection("properties").doc("prop_1").set(validPropertyPayload(ADMIN_UID))
  );

  // Admin partial update preserves createdAt and ownerUid
  await assertSucceeds(
    adminDb.collection("properties").doc("prop_1").update({
      priceInLakhs: 98.0,
      priceDisplay: "₹98 Lakhs",
      updatedAt: pastDate(500),
    })
  );

  // Non-admin cannot create, update, or delete properties
  await assertFails(
    aliceDb.collection("properties").doc("prop_2").set(validPropertyPayload(ALICE_UID))
  );
  await assertFails(
    aliceDb.collection("properties").doc("prop_1").update({
      priceInLakhs: 10.0,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(aliceDb.collection("properties").doc("prop_1").delete());

  // Non-admin filtered query (status == approved) succeeds; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("properties").where("status", "==", "approved").get()
  );
  await assertFails(aliceDb.collection("properties").get());
});

test("Email spoofing attack: unverified admin email is rejected", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();

  await assertFails(
    spoofDb.collection("properties").doc("prop_spoof").set(validPropertyPayload("spoof_uid"))
  );
});

test("Properties: rejects @DocumentId 'id' injection and future timestamps", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const withId = { ...validPropertyPayload(ADMIN_UID), id: "prop_bad" };
  await assertFails(adminDb.collection("properties").doc("prop_bad").set(withId));

  const futurePayload = {
    ...validPropertyPayload(ADMIN_UID),
    createdAt: futureDate(),
  };
  await assertFails(adminDb.collection("properties").doc("prop_future").set(futurePayload));
});

test("User Listings: owner can create pending listing and read own; admin can approve; others blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Alice submits pending listing
  await assertSucceeds(
    aliceDb.collection("user_listings").doc("list_1").set(validUserListingPayload(ALICE_UID))
  );

  // Alice cannot pre-approve her own listing on create or update
  await assertFails(
    aliceDb
      .collection("user_listings")
      .doc("list_2")
      .set({ ...validUserListingPayload(ALICE_UID), status: "approved" })
  );
  await assertFails(
    aliceDb.collection("user_listings").doc("list_1").update({
      status: "approved",
      updatedAt: pastDate(500),
    })
  );

  // Alice can query her own listings; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("user_listings").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("user_listings").get());

  // Bob cannot read Alice's listing
  await assertFails(bobDb.collection("user_listings").doc("list_1").get());
  await assertFails(
    bobDb.collection("user_listings").where("userId", "==", ALICE_UID).get()
  );

  // Admin can list all and update status to approved
  await assertSucceeds(adminDb.collection("user_listings").get());
  await assertSucceeds(
    adminDb.collection("user_listings").doc("list_1").update({
      status: "approved",
      updatedAt: pastDate(400),
    })
  );
});

test("Leads: owner can create and read own leads; admin can read all and mark contacted; others blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("leads").doc("lead_1").set(validLeadPayload(ALICE_UID))
  );

  // Cannot create lead with another user's ID or contacted=true
  await assertFails(
    aliceDb.collection("leads").doc("lead_2").set(validLeadPayload(BOB_UID))
  );
  await assertFails(
    aliceDb.collection("leads").doc("lead_3").set({ ...validLeadPayload(ALICE_UID), contacted: true })
  );

  // Alice reads own; Bob cannot read Alice's lead (PII protection)
  await assertSucceeds(
    aliceDb.collection("leads").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(bobDb.collection("leads").doc("lead_1").get());

  // Admin reads all leads and marks contacted
  await assertSucceeds(adminDb.collection("leads").get());
  await assertSucceeds(
    adminDb.collection("leads").doc("lead_1").update({ contacted: true })
  );
});

test("Favorites subcollection: strictly scoped to owner UID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("prop_1").set({
      propertyId: "prop_1",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );

  // Bob cannot read or write Alice's favorites
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").doc("prop_1").set({
      propertyId: "prop_1",
      createdAt: pastDate(1000),
    })
  );

  // Alice can delete her favorite
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("prop_1").delete()
  );
});
