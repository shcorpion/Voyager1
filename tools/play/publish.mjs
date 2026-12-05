#!/usr/bin/env node
/**
 * РџСѓР±Р»РёРєР°С†РёСЏ AAB РІ Google Play С‡РµСЂРµР· Play Developer API.
 *
 * Р—Р°РІРёСЃРёРјРѕСЃС‚РµР№ РЅРµС‚: JWT РїРѕРґРїРёСЃС‹РІР°РµС‚СЃСЏ РІСЃС‚СЂРѕРµРЅРЅС‹Рј crypto, Р·Р°РїСЂРѕСЃС‹ РёРґСѓС‚ С‡РµСЂРµР· fetch.
 * РўСЂРµР±СѓРµС‚СЃСЏ JSON-РєР»СЋС‡ service account СЃ РїСЂР°РІР°РјРё РЅР° РїСЂРёР»РѕР¶РµРЅРёРµ РІ Play Console.
 *
 * РџСЂРёРјРµСЂС‹:
 *   node tools/play/publish.mjs --list
 *   node tools/play/publish.mjs --aab app/build/outputs/bundle/release/app-release.aab \
 *       --track internal --notes store/release-notes-en.txt
 *   node tools/play/publish.mjs --aab ... --track production --status inProgress --fraction 0.1
 */

import { createSign } from "node:crypto";
import { existsSync, readFileSync } from "node:fs";
import { resolve } from "node:path";

const TOKEN_URL = "https://oauth2.googleapis.com/token";
const API_ROOT = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications";
const UPLOAD_ROOT = "https://androidpublisher.googleapis.com/upload/androidpublisher/v3/applications";
const SCOPE = "https://www.googleapis.com/auth/androidpublisher";
const TRACKS = new Set(["internal", "alpha", "beta", "production"]);
const STATUSES = new Set(["draft", "inProgress", "halted", "completed"]);

const USAGE = `РџСѓР±Р»РёРєР°С†РёСЏ AAB РІ Google Play

  node tools/play/publish.mjs --list
  node tools/play/publish.mjs --aab <path> --track <track> [РѕРїС†РёРё]

РћРїС†РёРё:
  --aab <path>            РїСѓС‚СЊ Рє .aab (РѕР±СЏР·Р°С‚РµР»РµРЅ, РµСЃР»Рё РЅРµ --list)
  --track <name>          internal | alpha | beta | production (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ internal)
  --status <status>       completed | draft | inProgress | halted (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ completed)
  --fraction <0..1>       РґРѕР»СЏ СЂР°СЃРєР°С‚РєРё РґР»СЏ status=inProgress
  --notes <file>          С„Р°Р№Р» СЃ release notes (РґРѕ 500 СЃРёРјРІРѕР»РѕРІ)
  --language <tag>        СЏР·С‹Рє release notes (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ ru-RU)
  --name <text>           РёРјСЏ СЂРµР»РёР·Р° (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ "release <versionCode>")
  --package <id>          applicationId (РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ com.voyager.littlewanderer)
  --credentials <path>    JSON service account (РёР»Рё PLAY_SERVICE_ACCOUNT, РїРѕ СѓРјРѕР»С‡Р°РЅРёСЋ
                          keystore/play-service-account.json)
  --list                  С‚РѕР»СЊРєРѕ РїРѕРєР°Р·Р°С‚СЊ С‚СЂРµРєРё РїСЂРёР»РѕР¶РµРЅРёСЏ
`;

function parseArgs(argv) {
  const options = {
    package: "com.voyager.littlewanderer",
    track: "internal",
    status: "completed",
    language: "ru-RU",
    list: false,
  };
  const aliases = {
    "--aab": "aab",
    "--track": "track",
    "--status": "status",
    "--fraction": "fraction",
    "--notes": "notes",
    "--language": "language",
    "--name": "name",
    "--package": "package",
    "--credentials": "credentials",
  };

  for (let i = 0; i < argv.length; i += 1) {
    const arg = argv[i];
    if (arg === "--help" || arg === "-h") {
      console.log(USAGE);
      process.exit(0);
    }
    if (arg === "--list") {
      options.list = true;
      continue;
    }
    const key = aliases[arg];
    if (!key) {
      fail(`РќРµРёР·РІРµСЃС‚РЅС‹Р№ Р°СЂРіСѓРјРµРЅС‚: ${arg}\n\n${USAGE}`);
    }
    const value = argv[i + 1];
    if (value === undefined || value.startsWith("--")) {
      fail(`Р”Р»СЏ ${arg} РЅСѓР¶РЅРѕ Р·РЅР°С‡РµРЅРёРµ\n\n${USAGE}`);
    }
    options[key] = value;
    i += 1;
  }
  return options;
}

function fail(message) {
  console.error(`вњ— ${message}`);
  process.exit(1);
}

function base64url(value) {
  return Buffer.from(value).toString("base64url");
}

function signJwt(credentials) {
  const now = Math.floor(Date.now() / 1000);
  const header = { alg: "RS256", typ: "JWT" };
  const claims = {
    iss: credentials.client_email,
    scope: SCOPE,
    aud: TOKEN_URL,
    iat: now,
    exp: now + 3600,
  };
  const unsigned = `${base64url(JSON.stringify(header))}.${base64url(JSON.stringify(claims))}`;
  const signature = createSign("RSA-SHA256").update(unsigned).sign(credentials.private_key);
  return `${unsigned}.${signature.toString("base64url")}`;
}

async function fetchAccessToken(credentials) {
  const response = await fetch(TOKEN_URL, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: signJwt(credentials),
    }),
  });
  const text = await response.text();
  if (!response.ok) {
    throw new Error(`РќРµ СѓРґР°Р»РѕСЃСЊ РїРѕР»СѓС‡РёС‚СЊ access token (${response.status}): ${text}`);
  }
  return JSON.parse(text).access_token;
}

async function callApi(token, method, url, { body, contentType } = {}) {
  const headers = { Authorization: `Bearer ${token}` };
  if (body !== undefined) {
    headers["Content-Type"] = contentType ?? "application/json";
  }
  const response = await fetch(url, { method, headers, body });
  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }
  if (!response.ok) {
    const error = new Error(`${method} ${url} в†’ ${response.status}\n${text}`);
    error.status = response.status;
    throw error;
  }
  return data;
}

function loadCredentials(path) {
  if (!existsSync(path)) {
    fail(
      `РќРµ РЅР°Р№РґРµРЅ РєР»СЋС‡ service account: ${path}\n` +
        "РџРѕР»РѕР¶РёС‚Рµ JSON-РєР»СЋС‡ РІ keystore/play-service-account.json (РїР°РїРєР° РІ .gitignore) " +
        "РёР»Рё СѓРєР°Р¶РёС‚Рµ РїСѓС‚СЊ С‡РµСЂРµР· --credentials / PLAY_SERVICE_ACCOUNT.",
    );
  }
  const credentials = JSON.parse(readFileSync(path, "utf8"));
  if (!credentials.client_email || !credentials.private_key) {
    fail(`Р’ ${path} РЅРµС‚ client_email/private_key вЂ” СЌС‚Рѕ С‚РѕС‡РЅРѕ JSON service account?`);
  }
  return credentials;
}

function validate(options) {
  if (!TRACKS.has(options.track)) {
    fail(`РќРµРёР·РІРµСЃС‚РЅС‹Р№ С‚СЂРµРє "${options.track}". Р”РѕРїСѓСЃС‚РёРјРѕ: ${[...TRACKS].join(", ")}`);
  }
  if (!STATUSES.has(options.status)) {
    fail(`РќРµРёР·РІРµСЃС‚РЅС‹Р№ СЃС‚Р°С‚СѓСЃ "${options.status}". Р”РѕРїСѓСЃС‚РёРјРѕ: ${[...STATUSES].join(", ")}`);
  }
  if (options.status === "inProgress") {
    const fraction = Number(options.fraction ?? 0.1);
    if (!(fraction > 0 && fraction <= 1)) {
      fail("Р”Р»СЏ status=inProgress РЅСѓР¶РµРЅ --fraction РѕС‚ 0 РґРѕ 1 (РЅР°РїСЂРёРјРµСЂ, 0.1)");
    }
    options.fraction = fraction;
  }
  if (!options.list && !options.aab) {
    fail("РќРµ СѓРєР°Р·Р°РЅ --aab (РёР»Рё РёСЃРїРѕР»СЊР·СѓР№С‚Рµ --list, С‡С‚РѕР±С‹ РїСЂРѕСЃС‚Рѕ РїРѕСЃРјРѕС‚СЂРµС‚СЊ С‚СЂРµРєРё)");
  }
  if (!options.list && !existsSync(options.aab)) {
    fail(`Р¤Р°Р№Р» AAB РЅРµ РЅР°Р№РґРµРЅ: ${options.aab}`);
  }
}

async function main() {
  const options = parseArgs(process.argv.slice(2));
  validate(options);

  const credentialsPath = resolve(
    options.credentials ?? process.env.PLAY_SERVICE_ACCOUNT ?? "keystore/play-service-account.json",
  );
  const credentials = loadCredentials(credentialsPath);
  console.log(`в†’ service account: ${credentials.client_email}`);

  const token = await fetchAccessToken(credentials);
  const packageName = encodeURIComponent(options.package);
  const edit = await callApi(token, "POST", `${API_ROOT}/${packageName}/edits`, { body: "{}" });
  console.log(`в†’ edit ${edit.id}`);

  try {
    if (options.list) {
      const result = await callApi(token, "GET", `${API_ROOT}/${packageName}/edits/${edit.id}/tracks`);
      for (const track of result.tracks ?? []) {
        const releases = (track.releases ?? [])
          .map((release) => `${release.status}:${(release.versionCodes ?? []).join(",")}`)
          .join(" | ");
        console.log(`  ${track.track}${releases ? ` вЂ” ${releases}` : ""}`);
      }
      await callApi(token, "DELETE", `${API_ROOT}/${packageName}/edits/${edit.id}`);
      return;
    }

    console.log(`в†’ Р·Р°РіСЂСѓР¶Р°СЋ ${options.aab}`);
    const bundle = await callApi(
      token,
      "POST",
      `${UPLOAD_ROOT}/${packageName}/edits/${edit.id}/bundles?uploadType=media`,
      { body: readFileSync(options.aab), contentType: "application/octet-stream" },
    );
    const versionCode = String(bundle.versionCode);
    console.log(`в†’ РІРµСЂСЃРёСЏ ${versionCode} РїСЂРёРЅСЏС‚Р°`);

    const release = {
      name: options.name ?? `release ${versionCode}`,
      versionCodes: [versionCode],
      status: options.status,
    };
    if (options.status === "inProgress") {
      release.userFraction = options.fraction;
    }
    if (options.notes) {
      if (!existsSync(options.notes)) {
        fail(`Р¤Р°Р№Р» release notes РЅРµ РЅР°Р№РґРµРЅ: ${options.notes}`);
      }
      const notes = readFileSync(options.notes, "utf8").trim();
      if (!notes) {
        fail(`Р¤Р°Р№Р» release notes РїСѓСЃС‚РѕР№: ${options.notes}`);
      }
      release.releaseNotes = [{ language: options.language, text: notes.slice(0, 500) }];
    }

    await callApi(
      token,
      "PUT",
      `${API_ROOT}/${packageName}/edits/${edit.id}/tracks/${options.track}`,
      { body: JSON.stringify({ track: options.track, releases: [release] }) },
    );
    console.log(`в†’ С‚СЂРµРє ${options.track}: ${options.status}${options.fraction ? ` (${options.fraction})` : ""}`);

    await callApi(token, "POST", `${API_ROOT}/${packageName}/edits/${edit.id}:commit`);
    console.log(`вњ“ СЂРµР»РёР· ${versionCode} РѕРїСѓР±Р»РёРєРѕРІР°РЅ РІ С‚СЂРµРє ${options.track}`);
  } catch (error) {
    try {
      await callApi(token, "DELETE", `${API_ROOT}/${packageName}/edits/${edit.id}`);
    } catch {
      // edit РјРѕРі СѓР¶Рµ Р·Р°РєРѕРјРјРёС‚РёС‚СЊСЃСЏ РёР»Рё РёСЃС‚РµС‡СЊ вЂ” РїСЂРѕСЃС‚Рѕ РїСЂРѕРґРѕР»Р¶Р°РµРј
    }
    throw error;
  }
}

main().catch((error) => {
  console.error(`\nвњ— ${error.message}`);
  process.exit(1);
});
