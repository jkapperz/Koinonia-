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

test("Unauthenticated user cannot read or write any Koinonia collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("prayers").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("communities").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("prayers").doc("p1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Peace",
      body: "Pray for peace",
      category: "Guidance",
      visibility: "public",
      answered: false,
      prayedCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Bible notes & highlights: owner creates, updates, lists; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      verseKey: "John_3_16",
      book: "John",
      chapter: 3,
      verse: 16,
      title: "God's Love",
      body: "For God so loved the world.",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Updated Love",
      body: "Deep reflection",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_2").set({
      id: "note_2",
      userId: ALICE_UID,
      verseKey: "John_3_16",
      book: "John",
      chapter: 3,
      verse: 16,
      title: "Bad ID",
      body: "Body",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
});

test("Prayer requests: public query succeeds, unfiltered query fails, pray increment works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("prayers").doc("prayer_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      title: "Healing for Mom",
      body: "Please pray for recovery.",
      category: "Healing",
      visibility: "public",
      answered: false,
      prayedCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered query succeeds
  await assertSucceeds(bobDb.collection("prayers").where("visibility", "==", "public").get());
  // Unfiltered query fails
  await assertFails(bobDb.collection("prayers").get());

  // Bob can increment prayedCount by 1
  await assertSucceeds(
    bobDb.collection("prayers").doc("prayer_1").update({
      prayedCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot edit Alice's prayer title or mark answered
  await assertFails(
    bobDb.collection("prayers").doc("prayer_1").update({
      answered: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Christian Chat: only members can list/read/send messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").set({
      title: "Morning Prayer Group",
      chatType: "Prayer",
      creatorId: ALICE_UID,
      memberUids: [ALICE_UID],
      lastMessage: "Welcome!",
      lastSenderName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").where("memberUids", "array-contains", ALICE_UID).get()
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").set({
      chatId: "chat_1",
      senderId: ALICE_UID,
      senderName: "Alice",
      memberUids: [ALICE_UID],
      messageType: "verse",
      text: "Shared Psalm 23:1",
      verseRef: "Psalm 23:1",
      verseText: "The Lord is my shepherd; I shall not want.",
      reactions: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob is not a member: cannot read chat, read message, write message, or list unfiltered messages
  await assertFails(bobDb.collection("chats").doc("chat_1").get());
  await assertFails(bobDb.collection("chats").doc("chat_1").collection("messages").doc("msg_1").get());
  await assertFails(bobDb.collection("chats").doc("chat_1").collection("messages").get());
  await assertFails(
    bobDb.collection("chats").doc("chat_1").collection("messages").doc("msg_2").set({
      chatId: "chat_1",
      senderId: BOB_UID,
      senderName: "Bob",
      memberUids: [BOB_UID],
      messageType: "text",
      text: "Intrusion",
      reactions: [],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Meetings: active query works, terminal ended lock prevents edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("meetings").doc("meet_1").set({
      hostId: ALICE_UID,
      hostName: "Alice",
      title: "Wednesday Bible Study",
      meetingType: "Bible Study",
      meetingCode: "KOIN-2026",
      status: "active",
      recording: false,
      screenSharing: false,
      participantUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("meetings").where("meetingCode", "==", "KOIN-2026").where("status", "==", "active").get()
  );

  // End meeting
  await assertSucceeds(
    aliceDb.collection("meetings").doc("meet_1").update({
      status: "ended",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal lock rejects subsequent update
  await assertFails(
    aliceDb.collection("meetings").doc("meet_1").update({
      title: "Reopen attempt",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
