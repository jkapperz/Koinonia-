const test = require("node:test");
const assert = require("node:assert/strict");
const http = require("node:http");
const { createApp } = require("./index");

function startTestServer(app) {
  return new Promise((resolve) => {
    const server = http.createServer(app);
    server.listen(0, "127.0.0.1", () => {
      const addr = server.address();
      resolve({ server, baseUrl: `http://127.0.0.1:${addr.port}` });
    });
  });
}

test("rejects unauthenticated requests before touching YouVersion API", async () => {
  let upstreamCalled = false;
  const app = createApp({
    getAppKey: () => "secret-yvp-key",
    verifyIdToken: async () => ({ uid: "u1" }),
    fetchImpl: async () => {
      upstreamCalled = true;
      return new Response("{}");
    }
  });
  const { server, baseUrl } = await startTestServer(app);
  try {
    const res = await fetch(`${baseUrl}/bibles`);
    assert.equal(res.status, 401);
    const body = await res.json();
    assert.equal(body.error, "UNAUTHENTICATED");
    assert.equal(upstreamCalled, false);
  } finally {
    server.close();
  }
});

test("returns 503 MISSING_APP_KEY when Firebase secret is not set", async () => {
  const app = createApp({
    getAppKey: () => "",
    verifyIdToken: async () => ({ uid: "u1" })
  });
  const { server, baseUrl } = await startTestServer(app);
  try {
    const res = await fetch(`${baseUrl}/bibles`, {
      headers: { Authorization: "Bearer valid-firebase-token" }
    });
    assert.equal(res.status, 503);
    const body = await res.json();
    assert.equal(body.error, "MISSING_APP_KEY");
  } finally {
    server.close();
  }
});

test("proxies English Bibles, metadata, books, chapters, passages, and search while injecting server secret only upstream", async () => {
  const upstreamRequests = [];
  const app = createApp({
    getAppKey: () => "server-only-secret-key",
    verifyIdToken: async (token) => {
      assert.equal(token, "firebase-token-123");
      return { uid: "user_1" };
    },
    fetchImpl: async (url, init) => {
      upstreamRequests.push({ url, headers: init.headers });
      assert.equal(init.headers["X-YVP-App-Key"], "server-only-secret-key");

      if (url.includes("/v1/bibles?")) {
        return new Response(JSON.stringify({
          data: [
            { id: 111, abbreviation: "NIV", title: "New International Version", copyright: "Copyright Biblica" },
            { id: 3034, abbreviation: "BSB", title: "Berean Standard Bible", copyright: "Public Domain (CC0)" }
          ]
        }), { status: 200 });
      }
      if (url.endsWith("/v1/bibles/3034/passages/JHN.3.16?format=text")) {
        return new Response(JSON.stringify({
          id: "JHN.3.16",
          reference: "John 3:16",
          content: "For God so loved the world that He gave His one and only Son."
        }), { status: 200 });
      }
      if (url.includes("/v1/search-verses?")) {
        return new Response(JSON.stringify({
          data: [{ passage_id: "JHN.3.16" }]
        }), { status: 200 });
      }
      if (url.endsWith("/v1/bibles/111/index")) {
        return new Response(JSON.stringify({
          books: [{ id: "JHN", title: "John", canon: "new_testament", chapters: [{ id: "1" }, { id: "3" }] }]
        }), { status: 200 });
      }
      return new Response(JSON.stringify({ message: "Not licensed" }), { status: 403 });
    }
  });

  const { server, baseUrl } = await startTestServer(app);
  try {
    const authHeaders = { Authorization: "Bearer firebase-token-123" };

    const biblesRes = await fetch(`${baseUrl}/bibles`, { headers: authHeaders });
    assert.equal(biblesRes.status, 200);
    const biblesJson = await biblesRes.json();
    assert.equal(biblesJson.data.length, 2);
    assert.equal(biblesJson.data[0].offline_permitted, false);
    assert.equal(biblesJson.data[1].offline_permitted, true);
    assert.equal(JSON.stringify(biblesJson).includes("server-only-secret-key"), false);

    const passageRes = await fetch(`${baseUrl}/bibles/3034/passages/JHN.3.16?format=text`, { headers: authHeaders });
    assert.equal(passageRes.status, 200);
    const passageJson = await passageRes.json();
    assert.equal(passageJson.reference, "John 3:16");
    assert.ok(passageJson.content.includes("For God so loved the world"));

    const indexRes = await fetch(`${baseUrl}/bibles/111/index`, { headers: authHeaders });
    assert.equal(indexRes.status, 200);
    const indexJson = await indexRes.json();
    assert.equal(indexJson.books[0].id, "JHN");

    const searchRes = await fetch(`${baseUrl}/search?bible_id=3034&query=loved`, { headers: authHeaders });
    assert.equal(searchRes.status, 200);

    const deniedRes = await fetch(`${baseUrl}/bibles/999/passages/GEN.1`, { headers: authHeaders });
    assert.equal(deniedRes.status, 403);
    const deniedJson = await deniedRes.json();
    assert.equal(deniedJson.error, "MISSING_LICENSE");

    assert.equal(upstreamRequests.length, 5);
  } finally {
    server.close();
  }
});
