#!/usr/bin/env node
/**
 * Публикация AAB в Google Play через Play Developer API.
 *
 * Зависимостей нет: JWT подписывается встроенным crypto, запросы идут через fetch.
 * Требуется JSON-ключ service account с правами на приложение в Play Console.
 *
 * Примеры:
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

const USAGE = `Публикация AAB в Google Play

  node tools/play/publish.mjs --list
  node tools/play/publish.mjs --aab <path> --track <track> [опции]

Опции:
  --aab <path>            путь к .aab (обязателен, если не --list)
  --track <name>          internal | alpha | beta | production (по умолчанию internal)
  --status <status>       completed | draft | inProgress | halted (по умолчанию completed)
  --fraction <0..1>       доля раскатки для status=inProgress
  --notes <file>          файл с release notes (до 500 символов)
  --language <tag>        язык release notes (по умолчанию ru-RU)
  --name <text>           имя релиза (по умолчанию "release <versionCode>")
  --package <id>          applicationId (по умолчанию com.voyager.littlewanderer)
  --credentials <path>    JSON service account (или PLAY_SERVICE_ACCOUNT, по умолчанию
                          keystore/play-service-account.json)
  --list                  только показать треки приложения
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
      fail(`Неизвестный аргумент: ${arg}\n\n${USAGE}`);
    }
    const value = argv[i + 1];
    if (value === undefined || value.startsWith("--")) {
      fail(`Для ${arg} нужно значение\n\n${USAGE}`);
    }
    options[key] = value;
    i += 1;
  }
  return options;
}

function fail(message) {
  console.error(`✗ ${message}`);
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
    throw new Error(`Не удалось получить access token (${response.status}): ${text}`);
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
    const error = new Error(`${method} ${url} → ${response.status}\n${text}`);
    error.status = response.status;
    throw error;
  }
  return data;
}

function loadCredentials(path) {
  if (!existsSync(path)) {
    fail(
      `Не найден ключ service account: ${path}\n` +
        "Положите JSON-ключ в keystore/play-service-account.json (папка в .gitignore) " +
        "или укажите путь через --credentials / PLAY_SERVICE_ACCOUNT.",
    );
  }
  const credentials = JSON.parse(readFileSync(path, "utf8"));
  if (!credentials.client_email || !credentials.private_key) {
    fail(`В ${path} нет client_email/private_key — это точно JSON service account?`);
  }
  return credentials;
}

function validate(options) {
  if (!TRACKS.has(options.track)) {
    fail(`Неизвестный трек "${options.track}". Допустимо: ${[...TRACKS].join(", ")}`);
  }
  if (!STATUSES.has(options.status)) {
    fail(`Неизвестный статус "${options.status}". Допустимо: ${[...STATUSES].join(", ")}`);
  }
  if (options.status === "inProgress") {
    const fraction = Number(options.fraction ?? 0.1);
    if (!(fraction > 0 && fraction <= 1)) {
      fail("Для status=inProgress нужен --fraction от 0 до 1 (например, 0.1)");
    }
    options.fraction = fraction;
  }
  if (!options.list && !options.aab) {
    fail("Не указан --aab (или используйте --list, чтобы просто посмотреть треки)");
  }
  if (!options.list && !existsSync(options.aab)) {
    fail(`Файл AAB не найден: ${options.aab}`);
  }
}

async function main() {
  const options = parseArgs(process.argv.slice(2));
  validate(options);

  const credentialsPath = resolve(
    options.credentials ?? process.env.PLAY_SERVICE_ACCOUNT ?? "keystore/play-service-account.json",
  );
  const credentials = loadCredentials(credentialsPath);
  console.log(`→ service account: ${credentials.client_email}`);

  const token = await fetchAccessToken(credentials);
  const packageName = encodeURIComponent(options.package);
  const edit = await callApi(token, "POST", `${API_ROOT}/${packageName}/edits`, { body: "{}" });
  console.log(`→ edit ${edit.id}`);

  try {
    if (options.list) {
      const result = await callApi(token, "GET", `${API_ROOT}/${packageName}/edits/${edit.id}/tracks`);
      for (const track of result.tracks ?? []) {
        const releases = (track.releases ?? [])
          .map((release) => `${release.status}:${(release.versionCodes ?? []).join(",")}`)
          .join(" | ");
        console.log(`  ${track.track}${releases ? ` — ${releases}` : ""}`);
      }
      await callApi(token, "DELETE", `${API_ROOT}/${packageName}/edits/${edit.id}`);
      return;
    }

    console.log(`→ загружаю ${options.aab}`);
    const bundle = await callApi(
      token,
      "POST",
      `${UPLOAD_ROOT}/${packageName}/edits/${edit.id}/bundles?uploadType=media`,
      { body: readFileSync(options.aab), contentType: "application/octet-stream" },
    );
    const versionCode = String(bundle.versionCode);
    console.log(`→ версия ${versionCode} принята`);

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
        fail(`Файл release notes не найден: ${options.notes}`);
      }
      const notes = readFileSync(options.notes, "utf8").trim();
      if (!notes) {
        fail(`Файл release notes пустой: ${options.notes}`);
      }
      release.releaseNotes = [{ language: options.language, text: notes.slice(0, 500) }];
    }

    await callApi(
      token,
      "PUT",
      `${API_ROOT}/${packageName}/edits/${edit.id}/tracks/${options.track}`,
      { body: JSON.stringify({ track: options.track, releases: [release] }) },
    );
    console.log(`→ трек ${options.track}: ${options.status}${options.fraction ? ` (${options.fraction})` : ""}`);

    await callApi(token, "POST", `${API_ROOT}/${packageName}/edits/${edit.id}:commit`);
    console.log(`✓ релиз ${versionCode} опубликован в трек ${options.track}`);
  } catch (error) {
    try {
      await callApi(token, "DELETE", `${API_ROOT}/${packageName}/edits/${edit.id}`);
    } catch {
      // edit мог уже закоммититься или истечь — просто продолжаем
    }
    throw error;
  }
}

main().catch((error) => {
  console.error(`\n✗ ${error.message}`);
  process.exit(1);
});
