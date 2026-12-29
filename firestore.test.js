const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_1";
const ADMIN_EMAIL = "belandrialfredo@gmail.com";
const ALICE_UID = "alice_uid_2";
const BOB_UID = "bob_uid_3";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validBoleta(userId, overrides = {}) {
  return {
    userId,
    tipo: "PERMISO",
    grado: "CAP",
    nombresApellidos: "CARLOS EDUARDO MENDOZA RUIZ",
    cedula: "18456789",
    cargo: "JEFE DE LOGISTICA",
    fechaSalida: "2027-01-10",
    cantidadDias: 5,
    fechaLlegada: "2027-01-15",
    direccion: "AV BOLIVAR EDIF 4 APTO 12B",
    telefonoPersonal: "04141234567",
    telefonoEmergencia: "04247654321",
    registradoPorEmail: "usuario@ejemplo.com",
    createdAt: new Date(Date.now() - 2000),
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

test("Unauthenticated user cannot read or write boletas", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("boletas").get());
  await assertFails(
    unauthDb.collection("boletas").doc("b1").set(validBoleta(ALICE_UID))
  );
});

test("Authenticated user creates valid boleta (MILITAR & CIVIL) and rejects invalid payloads", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@ejemplo.com",
      email_verified: true,
    })
    .firestore();

  // Valid military boleta
  await assertSucceeds(
    aliceDb.collection("boletas").doc("b_valid_1").set(validBoleta(ALICE_UID))
  );

  // Valid civilian vacation boleta with Spanish accents/Ñ
  await assertSucceeds(
    aliceDb
      .collection("boletas")
      .doc("b_valid_2")
      .set(
        validBoleta(ALICE_UID, {
          tipo: "VACACIONES",
          grado: "CIVIL",
          nombresApellidos: "MARÍA JOSÉ PEÑA",
          cantidadDias: 15,
          fechaLlegada: "2027-01-25",
        })
      )
  );

  // Reject extra `id` field (@DocumentId mismatch)
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_id")
      .set(validBoleta(ALICE_UID, { id: "b_bad_id" }))
  );

  // Reject ghost field (shadow write)
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_ghost")
      .set(validBoleta(ALICE_UID, { isApproved: true }))
  );

  // Reject spoofing another user's userId
  await assertFails(
    aliceDb.collection("boletas").doc("b_spoof").set(validBoleta(BOB_UID))
  );

  // Reject invalid cédula (dots or letters)
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_ced")
      .set(validBoleta(ALICE_UID, { cedula: "18.456.789" }))
  );

  // Reject invalid name (only 2 words or contains digits/punctuation)
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_name1")
      .set(validBoleta(ALICE_UID, { nombresApellidos: "CARLOS MENDOZA" }))
  );
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_name2")
      .set(validBoleta(ALICE_UID, { nombresApellidos: "CARLOS 2 MENDOZA RUIZ" }))
  );

  // Reject invalid rank
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_rank")
      .set(validBoleta(ALICE_UID, { grado: "GRAL" }))
  );

  // Reject invalid cantidadDias
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_days")
      .set(validBoleta(ALICE_UID, { cantidadDias: 0 }))
  );

  // Reject invalid phone numbers (too short or too long — must be exactly 11 digits)
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_phone_short")
      .set(validBoleta(ALICE_UID, { telefonoPersonal: "0414123456" }))
  );
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_bad_phone_long")
      .set(validBoleta(ALICE_UID, { telefonoEmergencia: "042476543210" }))
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("boletas")
      .doc("b_future")
      .set(validBoleta(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );
});

test("Boletas content is immutable; only verified admin may mark procesada (Listo)", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("boletas")
      .doc("b1")
      .set(validBoleta(ALICE_UID));
  });

  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@ejemplo.com",
      email_verified: true,
    })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  // Content edits rejected for both owner and admin
  await assertFails(
    aliceDb.collection("boletas").doc("b1").update({ cargo: "OTRO CARGO" })
  );
  await assertFails(
    adminDb.collection("boletas").doc("b1").update({ cargo: "OTRO CARGO" })
  );

  // Regular user cannot mark procesada
  await assertFails(
    aliceDb.collection("boletas").doc("b1").update({ procesada: true })
  );

  // Verified admin CAN mark procesada (Listo)
  await assertSucceeds(
    adminDb.collection("boletas").doc("b1").update({
      procesada: true,
      procesadaAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin CAN revert procesada to false
  await assertSucceeds(
    adminDb.collection("boletas").doc("b1").update({ procesada: false })
  );
});

test("Cross-user isolation and query alignment (owner filtered vs unfiltered)", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("boletas")
      .doc("alice_b1")
      .set(validBoleta(ALICE_UID));
    await ctx
      .firestore()
      .collection("boletas")
      .doc("bob_b1")
      .set(validBoleta(BOB_UID));
  });

  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@ejemplo.com",
      email_verified: true,
    })
    .firestore();

  // Filtered query matching userId succeeds
  await assertSucceeds(
    aliceDb.collection("boletas").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered query for regular user fails
  await assertFails(aliceDb.collection("boletas").get());

  // Cross-user get/delete fails
  await assertFails(aliceDb.collection("boletas").doc("bob_b1").get());
  await assertFails(aliceDb.collection("boletas").doc("bob_b1").delete());

  // Own delete succeeds
  await assertSucceeds(aliceDb.collection("boletas").doc("alice_b1").delete());
});

test("Email spoofing fails when email_verified is false; verified admin can list and delete all", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("boletas")
      .doc("bob_b1")
      .set(validBoleta(BOB_UID));
  });

  // Unverified spoofed admin MUST fail
  const spoofDb = testEnv
    .authenticatedContext("attacker_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofDb.collection("boletas").get());
  await assertFails(spoofDb.collection("boletas").doc("bob_b1").delete());

  // Verified admin succeeds on full collection list, get, and delete
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(adminDb.collection("boletas").get());
  await assertSucceeds(adminDb.collection("boletas").doc("bob_b1").get());
  await assertSucceeds(adminDb.collection("boletas").doc("bob_b1").delete());
});
