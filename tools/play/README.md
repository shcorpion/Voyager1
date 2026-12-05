# РђРІС‚РѕРјР°С‚РёС‡РµСЃРєР°СЏ РїСѓР±Р»РёРєР°С†РёСЏ РІ Google Play

РЎРєСЂРёРїС‚ `publish.mjs` Р·Р°РіСЂСѓР¶Р°РµС‚ AAB РІ РІС‹Р±СЂР°РЅРЅС‹Р№ С‚СЂРµРє С‡РµСЂРµР· Play Developer API. Р—Р°РІРёСЃРёРјРѕСЃС‚РµР№ РЅРµС‚,
РЅСѓР¶РµРЅ С‚РѕР»СЊРєРѕ JSON-РєР»СЋС‡ service account.

## 1. Р”РѕСЃС‚СѓРї РІ Play Console

1. РћС‚РєСЂРѕР№С‚Рµ [Play Console](https://play.google.com/console) в†’ **РќР°СЃС‚СЂРѕР№РєРё в†’ Р”РѕСЃС‚СѓРї Рє API**
   (Setup в†’ API access).
2. РџСЂРёРІСЏР¶РёС‚Рµ Google Cloud РїСЂРѕРµРєС‚ (РёР»Рё СЃРѕР·РґР°Р№С‚Рµ РЅРѕРІС‹Р№) Рё РІРєР»СЋС‡РёС‚Рµ **Google Play Android
   Developer API** вЂ” Play Console РґР°С‘С‚ СЃСЃС‹Р»РєСѓ РЅР° РЅСѓР¶РЅСѓСЋ СЃС‚СЂР°РЅРёС†Сѓ Cloud.
3. РЎРѕР·РґР°Р№С‚Рµ **service account** (РІ Play Console РёР»Рё РІ Cloud Console в†’ IAM в†’ Service accounts).
4. Р’ Cloud Console РґР»СЏ СЌС‚РѕРіРѕ service account СЃРѕР·РґР°Р№С‚Рµ РєР»СЋС‡ **JSON** Рё СЃРєР°С‡Р°Р№С‚Рµ РµРіРѕ.
5. Р’ Play Console в†’ **РџРѕР»СЊР·РѕРІР°С‚РµР»Рё Рё РїСЂР°РІР°** (Users and permissions) РЅР°Р№РґРёС‚Рµ service account
   РїРѕ email Рё РІС‹РґР°Р№С‚Рµ РїСЂР°РІР°:
   - `Release manager` (РёР»Рё С‚РѕС‡РµС‡РЅРѕ: В«Р’С‹РїСѓСЃРє РІ С‚РµСЃС‚РѕРІС‹Рµ С‚СЂРµРєРёВ» + В«Р’С‹РїСѓСЃРє РІ productionВ»);
   - РґРѕСЃС‚СѓРї Рє РЅСѓР¶РЅРѕРјСѓ РїСЂРёР»РѕР¶РµРЅРёСЋ (РёР»Рё РєРѕ РІСЃРµРјСѓ Р°РєРєР°СѓРЅС‚Сѓ).
6. РџСЂРёР»РѕР¶РµРЅРёРµ `com.voyager.littlewanderer` РґРѕР»Р¶РЅРѕ Р±С‹С‚СЊ **СѓР¶Рµ СЃРѕР·РґР°РЅРѕ** РІ Play Console вЂ” API
   РЅРµ СѓРјРµРµС‚ СЃРѕР·РґР°РІР°С‚СЊ РїСЂРёР»РѕР¶РµРЅРёСЏ.

Service account РЅРµ РјРѕР¶РµС‚ РІРѕР№С‚Рё РІ Play Console РєР°Рє С‡РµР»РѕРІРµРє: РѕРЅ С‚РѕР»СЊРєРѕ РїРѕР»СѓС‡Р°РµС‚ С‚РѕРєРµРЅ РїРѕ РєР»СЋС‡Сѓ.

## 2. РљР»СЋС‡

РџРѕР»РѕР¶РёС‚Рµ JSON РІ `keystore/play-service-account.json` (РїР°РїРєР° РІ `.gitignore`) РёР»Рё СѓРєР°Р¶РёС‚Рµ РїСѓС‚СЊ:

```bash
export PLAY_SERVICE_ACCOUNT=/path/to/service-account.json
```

РџСЂРѕРІРµСЂРєР°, С‡С‚Рѕ РЅРµС‚ СѓС‚РµС‡РєРё РІ git:

```bash
git status --porcelain   # С„Р°Р№Р»Р° Р±С‹С‚СЊ РЅРµ РґРѕР»Р¶РЅРѕ
```

## 3. РљРѕРјР°РЅРґС‹

РџРѕСЃРјРѕС‚СЂРµС‚СЊ С‚СЂРµРєРё Рё С‚РµРєСѓС‰РёРµ СЂРµР»РёР·С‹:

```bash
node tools/play/publish.mjs --list
```

Р’РЅСѓС‚СЂРµРЅРЅРµРµ С‚РµСЃС‚РёСЂРѕРІР°РЅРёРµ:

```bash
./gradlew :app:bundleRelease
node tools/play/publish.mjs \
  --aab app/build/outputs/bundle/release/app-release.aab \
  --track internal \
  --notes store/release-notes-en.txt
```

Production РїРѕСЌС‚Р°РїРЅРѕ (10%):

```bash
node tools/play/publish.mjs \
  --aab app/build/outputs/bundle/release/app-release.aab \
  --track production --status inProgress --fraction 0.1
```

Р§РµСЂРЅРѕРІРёРє Р±РµР· РѕС‚РїСЂР°РІРєРё РЅР° СЂРµРІСЊСЋ:

```bash
node tools/play/publish.mjs --aab ... --track internal --status draft
```

## 4. РћРіСЂР°РЅРёС‡РµРЅРёСЏ

- `versionCode` РґРѕР»Р¶РµРЅ Р±С‹С‚СЊ Р±РѕР»СЊС€Рµ Р·Р°РіСЂСѓР¶РµРЅРЅРѕРіРѕ СЂР°РЅРµРµ вЂ” РїРѕРґРЅРёРјР°Р№С‚Рµ РІ `app/build.gradle.kts`.
- РџРµСЂРІС‹Р№ СЂРµР»РёР· С‚СЂРµР±СѓРµС‚ Р·Р°РїРѕР»РЅРµРЅРЅС‹С… App content Рё Р»РёСЃС‚РёРЅРіР°: API РІРµСЂРЅС‘С‚ РѕС€РёР±РєСѓ СЃ РѕРїРёСЃР°РЅРёРµРј,
  РїРѕРєР° РґРµРєР»Р°СЂР°С†РёРё РЅРµ РіРѕС‚РѕРІС‹.
- Р”Р»СЏ production РЅСѓР¶РЅС‹ РїСЂРѕР№РґРµРЅРЅС‹Рµ РґРµРєР»Р°СЂР°С†РёРё Рё (РґР»СЏ РЅРѕРІС‹С… Р»РёС‡РЅС‹С… Р°РєРєР°СѓРЅС‚РѕРІ) 14 РґРЅРµР№ closed
  testing СЃ 12 С‚РµСЃС‚РёСЂРѕРІС‰РёРєР°РјРё.
- РћС‚Р·С‹РІ Рё СЂРµРІСЊСЋ Google Р°РІС‚РѕРјР°С‚РёР·РёСЂРѕРІР°С‚СЊ РЅРµР»СЊР·СЏ.
- РЎРєСЂРёРїС‚ РЅРµ РїРµС‡Р°С‚Р°РµС‚ РїСЂРёРІР°С‚РЅС‹Р№ РєР»СЋС‡ Рё РЅРµ СЃРѕС…СЂР°РЅСЏРµС‚ С‚РѕРєРµРЅ РЅР° РґРёСЃРє.
