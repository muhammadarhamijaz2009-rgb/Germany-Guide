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
const ADMIN_UID = "admin_owner";
const ADMIN_EMAIL = "muhammadarhamijaz2009@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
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

test("Unauthenticated users cannot read or write any Germany Guide collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Alice",
    preferredLanguage: "en",
    selectedVisaId: "student",
    createdAt: past,
    updatedAt: past,
  }));
  await assertFails(unauthDb.collection("app_config").doc("contact").get());
  await assertFails(unauthDb.collection("inquiries").get());
});

test("Owner can create, read, and partially update user profile including email and phoneNumber", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set({
    userId: ALICE_UID,
    displayName: "Ayesha Khan",
    email: "ayesha@gmail.com",
    preferredLanguage: "ur",
    selectedVisaId: "student",
    targetDate: "Winter 2026",
    createdAt: created,
    updatedAt: created,
  }));

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).update({
    selectedVisaId: "opportunity_card",
    phoneNumber: "+923001234567",
    preferredLanguage: "en",
    updatedAt: updated,
  }));

  // Reject ghost field / role escalation
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    isAdmin: true,
    updatedAt: updated,
  }));

  // Reject future timestamp
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    displayName: "Future",
    updatedAt: new Date(Date.now() + 60000),
  }));

  // Reject immutable createdAt mutation
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({
    createdAt: updated,
    updatedAt: updated,
  }));
});

test("Cross-user access is denied while verified admin can view all users and progress (read-only)", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@gmail.com",
      preferredLanguage: "en",
      selectedVisaId: "eu_blue_card",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("checklist_progress").doc("student_passport").set({
      visaId: "student",
      itemKey: "passport",
      completed: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("stage_progress").doc("student_aps").set({
      visaId: "student",
      stageKey: "aps",
      status: "IN_PROGRESS",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(BOB_UID).collection("tasks").doc("bob_task_1").set({
      userId: BOB_UID,
      visaId: "eu_blue_card",
      title: "Book appointment",
      category: "APPOINTMENT",
      completed: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  // Regular user cannot read Bob or list all users
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("checklist_progress").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("stage_progress").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("tasks").get());

  // Unverified spoofed admin email must be rejected
  const fakeAdminDb = testEnv.authenticatedContext("fake_admin", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(fakeAdminDb.collection("users").get());

  // Verified admin can list users and read subcollections
  const adminDb = adminContext().firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).collection("checklist_progress").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).collection("stage_progress").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).collection("tasks").get());

  // Admin cannot tamper with Bob's personal tasks/checklist
  await assertFails(adminDb.collection("users").doc(BOB_UID).collection("tasks").doc("bob_task_1").update({
    completed: true,
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Owner can manage checklist_progress, stage_progress, and tasks matching Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("checklist_progress").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("stage_progress").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checklist_progress").doc("student_passport").set({
      visaId: "student",
      itemKey: "passport",
      completed: true,
      note: "Renewed valid until 2031",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("stage_progress").doc("student_aps").set({
      visaId: "student",
      stageKey: "aps",
      status: "IN_PROGRESS",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      visaId: "student",
      title: "Open blocked account with Expatrio",
      category: "FINANCE",
      dueDate: "2026-08-15",
      note: "Transfer 11,904 EUR",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: updated,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").delete()
  );
});

test("Advisor contact config is readable by signed-in users and writable only by verified admin", async () => {
  const past = new Date(Date.now() - 1000);
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();

  // Regular user cannot create or modify advisor config
  await assertFails(aliceDb.collection("app_config").doc("contact").set({
    advisorName: "Hacker",
    email: "hacker@gmail.com",
    updatedAt: past,
  }));

  // Verified admin creates and updates advisor config
  await assertSucceeds(adminDb.collection("app_config").doc("contact").set({
    advisorName: "Muhammad Arham",
    email: ADMIN_EMAIL,
    phoneNumber: "+923001112233",
    whatsappNumber: "+923001112233",
    note: "Available 10 AM - 8 PM PKT",
    updatedAt: past,
  }));

  // Regular user can read advisor config
  await assertSucceeds(aliceDb.collection("app_config").doc("contact").get());

  // Regular user still cannot update or list app_config
  await assertFails(aliceDb.collection("app_config").doc("contact").update({
    phoneNumber: "+920000000000",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertFails(aliceDb.collection("app_config").get());
});

test("Inquiries: users create/list only their own; admin reads all and replies", async () => {
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@gmail.com",
    email_verified: true,
  }).firestore();
  const adminDb = adminContext().firestore();

  // Alice creates valid inquiry
  await assertSucceeds(aliceDb.collection("inquiries").doc("inq_1").set({
    userId: ALICE_UID,
    userName: "Ayesha",
    userEmail: "alice@gmail.com",
    userPhone: "+923001234567",
    visaId: "student",
    subject: "Blocked account help",
    message: "Which provider is fastest for Pakistan?",
    status: "OPEN",
    createdAt: created,
    updatedAt: created,
  }));

  // Alice cannot spoof adminReply or pre-set REPLIED status on create
  await assertFails(aliceDb.collection("inquiries").doc("inq_bad").set({
    userId: ALICE_UID,
    userName: "Ayesha",
    userEmail: "alice@gmail.com",
    visaId: "student",
    subject: "Spoof",
    message: "Test",
    status: "REPLIED",
    createdAt: created,
    updatedAt: created,
  }));

  // Alice can query her own inquiries; unfiltered list fails
  await assertSucceeds(aliceDb.collection("inquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("inquiries").get());

  // Bob cannot read Alice's inquiry or list Alice's inquiries
  await assertFails(bobDb.collection("inquiries").doc("inq_1").get());
  await assertFails(bobDb.collection("inquiries").where("userId", "==", ALICE_UID).get());

  // Admin can list all inquiries and reply
  await assertSucceeds(adminDb.collection("inquiries").get());
  await assertSucceeds(adminDb.collection("inquiries").doc("inq_1").update({
    status: "REPLIED",
    adminReply: "Expatrio and Fintiba both work smoothly. Let's talk on WhatsApp!",
    updatedAt: updated,
  }));

  // Admin cannot alter sender userId or createdAt
  await assertFails(adminDb.collection("inquiries").doc("inq_1").update({
    userId: ADMIN_UID,
    updatedAt: updated,
  }));
});

test("Contact events: users log their own WhatsApp/Call/Email taps; only verified admin reads or deletes", async () => {
  const past = new Date(Date.now() - 1000);
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const adminDb = adminContext().firestore();

  // Unauthenticated cannot log or read
  await assertFails(unauthDb.collection("contact_events").doc("ev_unauth").set({
    userId: ALICE_UID,
    userName: "Ayesha",
    userEmail: "alice@gmail.com",
    visaId: "student",
    channel: "WHATSAPP",
    createdAt: past,
  }));
  await assertFails(unauthDb.collection("contact_events").get());

  // Alice logs valid WhatsApp tap
  await assertSucceeds(aliceDb.collection("contact_events").doc("ev_1").set({
    userId: ALICE_UID,
    userName: "Ayesha",
    userEmail: "alice@gmail.com",
    userPhone: "+923001234567",
    visaId: "student",
    channel: "WHATSAPP",
    note: "Quick dock WhatsApp tap",
    createdAt: past,
  }));

  // Alice cannot spoof another userId or invalid channel
  await assertFails(aliceDb.collection("contact_events").doc("ev_spoof").set({
    userId: BOB_UID,
    userName: "Bob",
    userEmail: "bob@gmail.com",
    visaId: "student",
    channel: "CALL",
    createdAt: past,
  }));
  await assertFails(aliceDb.collection("contact_events").doc("ev_bad_ch").set({
    userId: ALICE_UID,
    userName: "Ayesha",
    userEmail: "alice@gmail.com",
    visaId: "student",
    channel: "SMS",
    createdAt: past,
  }));

  // Regular user cannot read/list/delete contact events
  await assertFails(aliceDb.collection("contact_events").get());
  await assertFails(aliceDb.collection("contact_events").doc("ev_1").get());
  await assertFails(aliceDb.collection("contact_events").doc("ev_1").delete());

  // Verified admin can list and delete contact events, never tamper/update
  await assertSucceeds(adminDb.collection("contact_events").get());
  await assertFails(adminDb.collection("contact_events").doc("ev_1").update({ channel: "CALL" }));
  await assertSucceeds(adminDb.collection("contact_events").doc("ev_1").delete());
});
