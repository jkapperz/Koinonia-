const { onRequest } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const admin = require("firebase-admin");
const express = require("express");

if (!admin.apps.length) {
  admin.initializeApp();
}

const yvpAppKeySecret = defineSecret("YVP_APP_KEY");
const YV_BASE_URL = "https://api.youversion.com/v1";

function mapUpstreamErrorCode(status) {
  switch (status) {
    case 401:
      return "INVALID_APP_KEY";
    case 403:
      return "MISSING_LICENSE";
    case 404:
    case 422:
      return "UNAVAILABLE_TRANSLATION_OR_PASSAGE";
    case 429:
      return "RATE_LIMITED";
    default:
      return "YOUVERSION_API_ERROR";
  }
}

function enrichLicenseMetadata(version) {
  if (!version || typeof version !== "object") return version;
  const abbr = String(version.localized_abbreviation || version.abbreviation || "").toUpperCase();
  const copyright = String(version.copyright || "");
  const promo = String(version.promotional_content || "");
  const title = String(version.localized_title || version.title || "");
  const combined = `${copyright} ${promo} ${title}`.toLowerCase();

  const explicitApiFlag = version.offline_permitted === true;
  const isOpenPublicDomain =
    combined.includes("public domain") ||
    combined.includes("cc0") ||
    ["WEB", "BSB", "ASV", "YLT", "BBE", "DBY", "DRA"].includes(abbr);

  const offlinePermitted = explicitApiFlag || isOpenPublicDomain;
  const offlineLicenseNote = offlinePermitted
    ? "Offline storage permitted under open/public-domain license terms."
    : "Streaming only — publisher license restricts offline caching.";

  return {
    ...version,
    offline_permitted: offlinePermitted,
    offline_license_note: offlineLicenseNote
  };
}

function createApp({
  getAppKey = () => {
    const fromSecret = typeof yvpAppKeySecret.value === "function" ? yvpAppKeySecret.value() : "";
    if (fromSecret) return fromSecret;
    return process.env.FUNCTIONS_EMULATOR === "true" || process.env.NODE_ENV === "test"
      ? (process.env.YVP_APP_KEY || "")
      : "";
  },
  verifyIdToken = (token) => admin.auth().verifyIdToken(token),
  fetchImpl = fetch
} = {}) {
  const app = express();
  app.disable("x-powered-by");
  app.use(express.json());

  async function requireAuthenticatedUser(req, res, next) {
    const authHeader = req.headers.authorization || "";
    if (!authHeader.startsWith("Bearer ")) {
      return res.status(401).json({
        error: "UNAUTHENTICATED",
        message: "Sign in to Koinonia before accessing Scripture endpoints."
      });
    }
    const idToken = authHeader.slice("Bearer ".length).trim();
    if (!idToken) {
      return res.status(401).json({
        error: "UNAUTHENTICATED",
        message: "Missing authentication token."
      });
    }
    try {
      req.user = await verifyIdToken(idToken);
      return next();
    } catch {
      return res.status(401).json({
        error: "INVALID_AUTH_TOKEN",
        message: "Your session expired. Please sign in again."
      });
    }
  }

  async function proxyYouVersion(res, path, query = {}, transform = (data) => data) {
    const appKey = String(getAppKey() || "").trim();
    if (!appKey || appKey === "MY_YVP_APP_KEY") {
      return res.status(503).json({
        error: "MISSING_APP_KEY",
        message: "YouVersion secret YVP_APP_KEY is not configured in Firebase Functions."
      });
    }

    const url = new URL(`${YV_BASE_URL}${path}`);
    for (const [key, value] of Object.entries(query)) {
      if (Array.isArray(value)) {
        value.forEach((v) => url.searchParams.append(key, String(v)));
      } else if (value !== undefined && value !== null && String(value).length > 0) {
        url.searchParams.set(key, String(value));
      }
    }

    try {
      const upstream = await fetchImpl(url.toString(), {
        method: "GET",
        headers: {
          "X-YVP-App-Key": appKey,
          "Accept": "application/json"
        }
      });

      const text = await upstream.text();
      let parsed;
      try {
        parsed = text ? JSON.parse(text) : {};
      } catch {
        parsed = { raw: text };
      }

      if (!upstream.ok) {
        const retryAfter = upstream.headers?.get ? upstream.headers.get("retry-after") : null;
        return res.status(upstream.status).json({
          error: mapUpstreamErrorCode(upstream.status),
          status: upstream.status,
          retryAfter: retryAfter ? Number(retryAfter) : null,
          message: parsed.message || parsed.detail || upstream.statusText || "YouVersion request failed"
        });
      }

      return res.status(200).json(transform(parsed));
    } catch {
      return res.status(502).json({
        error: "UPSTREAM_NETWORK_ERROR",
        message: "Unable to reach YouVersion API from backend."
      });
    }
  }

  app.get("/health", (_req, res) => {
    const configured = Boolean(String(getAppKey() || "").trim());
    return res.status(200).json({ ok: true, youversionSecretConfigured: configured });
  });

  app.use(requireAuthenticatedUser);

  // 1. Retrieve available English Bible translations authorized for YVP_APP_KEY
  app.get("/bibles", async (req, res) => {
    const languageRanges = req.query.language_ranges || ["en"];
    return proxyYouVersion(
      res,
      "/bibles",
      { "language_ranges[]": Array.isArray(languageRanges) ? languageRanges : [languageRanges] },
      (payload) => ({
        ...payload,
        data: Array.isArray(payload?.data) ? payload.data.map(enrichLicenseMetadata) : []
      })
    );
  });

  // 2. Retrieve specific Bible metadata (copyright, publisher, license details)
  app.get("/bibles/:bibleId", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    if (!Number.isInteger(bibleId) || bibleId <= 0) {
      return res.status(400).json({ error: "INVALID_BIBLE_ID", message: "bibleId must be a positive integer." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}`, {}, enrichLicenseMetadata);
  });

  // 3a. Retrieve full Bible index (books & chapters)
  app.get("/bibles/:bibleId/index", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    if (!Number.isInteger(bibleId) || bibleId <= 0) {
      return res.status(400).json({ error: "INVALID_BIBLE_ID", message: "bibleId must be a positive integer." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}/index`);
  });

  // 3b. Retrieve books metadata
  app.get("/bibles/:bibleId/books", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    if (!Number.isInteger(bibleId) || bibleId <= 0) {
      return res.status(400).json({ error: "INVALID_BIBLE_ID", message: "bibleId must be a positive integer." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}/books`);
  });

  // 3c. Retrieve chapters for a book
  app.get("/bibles/:bibleId/books/:bookId/chapters", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    const bookId = String(req.params.bookId || "").replace(/[^A-Za-z0-9]/g, "").toUpperCase();
    if (!Number.isInteger(bibleId) || bibleId <= 0 || !bookId) {
      return res.status(400).json({ error: "INVALID_PARAMETERS", message: "Invalid bibleId or bookId." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}/books/${bookId}/chapters`);
  });

  // 3d. Retrieve verses list for a chapter
  app.get("/bibles/:bibleId/books/:bookId/chapters/:chapterId/verses", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    const bookId = String(req.params.bookId || "").replace(/[^A-Za-z0-9]/g, "").toUpperCase();
    const chapterId = String(req.params.chapterId || "").replace(/[^A-Za-z0-9]/g, "");
    if (!Number.isInteger(bibleId) || bibleId <= 0 || !bookId || !chapterId) {
      return res.status(400).json({ error: "INVALID_PARAMETERS", message: "Invalid chapter parameters." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}/books/${bookId}/chapters/${chapterId}/verses`);
  });

  // 4. Retrieve individual verses or complete chapters by USFM passageId (e.g., JHN.3 or JHN.3.16)
  app.get("/bibles/:bibleId/passages/:passageId", async (req, res) => {
    const bibleId = Number(req.params.bibleId);
    const passageId = String(req.params.passageId || "").replace(/[^A-Za-z0-9.\-]/g, "").toUpperCase();
    const format = req.query.format === "html" ? "html" : "text";
    if (!Number.isInteger(bibleId) || bibleId <= 0 || !passageId) {
      return res.status(400).json({ error: "INVALID_PARAMETERS", message: "Invalid bibleId or passageId." });
    }
    return proxyYouVersion(res, `/bibles/${bibleId}/passages/${passageId}`, {
      format,
      include_headings: req.query.include_headings,
      include_notes: req.query.include_notes
    });
  });

  // 5. Search Scripture via licensed YouVersion search-verses endpoint
  app.get("/search", async (req, res) => {
    const bibleId = Number(req.query.bible_id);
    const query = String(req.query.query || "").trim().slice(0, 100);
    const pageSize = Math.min(Math.max(Number(req.query.page_size || 20), 1), 50);
    if (!Number.isInteger(bibleId) || bibleId <= 0 || !query) {
      return res.status(400).json({ error: "INVALID_SEARCH_PARAMS", message: "bible_id and query are required." });
    }
    return proxyYouVersion(res, "/search-verses", {
      bible_id: bibleId,
      query,
      page_size: pageSize,
      page_token: req.query.page_token
    });
  });

  return app;
}

exports.createApp = createApp;
exports.enrichLicenseMetadata = enrichLicenseMetadata;
exports.youversionApi = onRequest(
  {
    region: "europe-west2",
    secrets: [yvpAppKeySecret],
    cors: false
  },
  createApp()
);
