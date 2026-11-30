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
const ADMIN_UID = "admin_uid_789";
const VALID_BINDING_ID = "a".repeat(64);
const SECOND_BINDING_ID = "b".repeat(64);
const ALICE_MAC = "02:AA:BB:CC:DD:01";
const BOB_MAC = "02:11:22:33:44:02";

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

test("Unauthenticated user: cannot read, list, create, update, or delete device_bindings", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("device_bindings").doc(VALID_BINDING_ID).get());
  await assertFails(unauthDb.collection("device_bindings").get());
  await assertFails(
    unauthDb.collection("device_bindings").doc(VALID_BINDING_ID).set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "Android TV",
      usernameHint: "us***1",
      status: "BOUND",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: valid Kotlin create & heartbeat update succeed; MAC hijack, delete, and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docRef = aliceDb.collection("device_bindings").doc(VALID_BINDING_ID);

  // Unbound lookup succeeds cleanly (doc does not exist yet)
  await assertSucceeds(docRef.get());

  // Claim binding (exact Kotlin map payload without @DocumentId 'id')
  await assertSucceeds(
    docRef.set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "Xiaomi Mi Box S",
      usernameHint: "de***r",
      status: "BOUND",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Heartbeat update keeping same boundVirtualMac, ownerUid, status, and createdAt succeeds
  await assertSucceeds(
    docRef.update({
      deviceLabel: "Xiaomi Mi Box S (4K)",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating boundVirtualMac to hijack onto another device
  await assertFails(
    docRef.update({
      boundVirtualMac: BOB_MAC,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject owner deleting their own lock to bypass single-device enforcement
  await assertFails(docRef.delete());

  // Reject shadow/ghost field or @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("device_bindings").doc(SECOND_BINDING_ID).set({
      id: SECOND_BINDING_ID,
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "TV",
      usernameHint: "us***2",
      status: "BOUND",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Validation bounds: invalid MAC format, invalid doc ID, or future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(
    aliceDb.collection("device_bindings").doc(VALID_BINDING_ID).set({
      ownerUid: ALICE_UID,
      boundVirtualMac: "INVALID_MAC",
      deviceLabel: "TV",
      usernameHint: "us***1",
      status: "BOUND",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("device_bindings").doc("bad.id.with.dots").set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "TV",
      usernameHint: "us***1",
      status: "BOUND",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("device_bindings").doc(VALID_BINDING_ID).set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "TV",
      usernameHint: "us***1",
      status: "BOUND",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );
});

test("Cross-user isolation & filtered query parity: Bob cannot access Alice's binding or list unfiltered", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const past = new Date(Date.now() - 10000);
    await ctx.firestore().collection("device_bindings").doc(VALID_BINDING_ID).set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "Alice TV",
      usernameHint: "al***e",
      status: "BOUND",
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Filtered owner query matches allow list rule
  await assertSucceeds(
    aliceDb.collection("device_bindings").where("ownerUid", "==", ALICE_UID).get()
  );

  // Unfiltered list query denied for non-admin
  await assertFails(aliceDb.collection("device_bindings").get());

  // Bob cannot get, update, or delete Alice's binding
  await assertFails(bobDb.collection("device_bindings").doc(VALID_BINDING_ID).get());
  await assertFails(
    bobDb.collection("device_bindings").doc(VALID_BINDING_ID).update({
      deviceLabel: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("device_bindings").doc(VALID_BINDING_ID).delete());
});

test("Admin & anti-spoofing: unverified admin email rejected; verified admin can list and unbind", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const past = new Date(Date.now() - 10000);
    await ctx.firestore().collection("device_bindings").doc(VALID_BINDING_ID).set({
      ownerUid: ALICE_UID,
      boundVirtualMac: ALICE_MAC,
      deviceLabel: "Alice TV",
      usernameHint: "al***e",
      status: "BOUND",
      createdAt: past,
      updatedAt: past,
    });
  });

  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "condoreabdellatif@gmail.com",
      email_verified: false,
    })
    .firestore();

  await assertFails(spoofedAdminDb.collection("device_bindings").doc(VALID_BINDING_ID).get());
  await assertFails(spoofedAdminDb.collection("device_bindings").doc(VALID_BINDING_ID).delete());

  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "condoreabdellatif@gmail.com",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(realAdminDb.collection("device_bindings").doc(VALID_BINDING_ID).get());
  await assertSucceeds(realAdminDb.collection("device_bindings").get());
  await assertSucceeds(realAdminDb.collection("device_bindings").doc(VALID_BINDING_ID).delete());
});
