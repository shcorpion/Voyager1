# Публикация в Google Play — чек-лист

## Что уже готово в репозитории

- Release-подпись: `keystore.properties` (вне git) + `keystore/voyager-upload.p12` (upload-ключ).
- `bundleRelease` собирает подписанный AAB с включёнными R8 и shrinkResources.
- Иконка 512×512, feature graphic 1024×500, четыре скриншота 1080×1920 — в `store/`.
- Тексты листинга и Data safety — `store/listing-ru.md`.
- Политика конфиденциальности — `docs/privacy-policy.html` (GitHub Pages).
- `versionCode 2`, `versionName 1.1`, `minSdk 26`, `targetSdk 36`.

## 1. Ключ подписи

Ключ создан локально командой `keytool`; в репозиторий не попадает (`.gitignore`).

- `keystore/voyager-upload.p12` — сам ключ (PKCS12, alias `voyager-upload`).
- `keystore.properties` — путь и пароли. Пароли сгенерированы автоматически, лежат только в этом файле.
- **Сделайте резервную копию обоих файлов** в менеджере паролей или на диске вне проекта.
  Без upload-ключа нельзя выпускать обновления (ключ можно сбросить в Play Console, но это
  отдельная процедура).
- Файл `keystore.properties` на другой машине/в CI создаётся из `keystore.properties.example`.

Проверить, что в git не попали секреты:

```bash
git status --porcelain     # keystore.properties и keystore/ не должны появляться
```

## 2. Сборка AAB

```bash
./gradlew :app:bundleRelease
# app/build/outputs/bundle/release/app-release.aab
```

Проверка подписи:

```bash
jarsigner -verify app/build/outputs/bundle/release/app-release.aab
```

Release-APK (для локальной проверки, в Play не нужен):

```bash
./gradlew :app:assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

Не забудьте поднять `versionCode` перед каждой загрузкой в Play — повторный код загрузка отклонит.

## 3. Аккаунт разработчика

1. Регистрация в [Play Console](https://play.google.com/console): единоразовый взнос $25.
2. Подтверждение личности (паспорт/ID) и адреса, включение 2FA.
3. Для новых личных аккаунтов действует требование: **закрытое тестирование с 12 тестировщиками
   в течение 14 дней** до открытия production-доступа.

Это шаги, которые нельзя сделать через API или из терминала: они требуют входа в аккаунт,
верификации личности и юридических подтверждений.

## 4. Создание приложения

1. «Создать приложение» → название `Маленький странник`, язык по умолчанию `ru-RU`,
   тип «Приложение», бесплатное.
2. `applicationId` = `com.voyager.littlewanderer` — после первой загрузки изменить нельзя.
3. Play App Signing: для новых приложений включается автоматически. Наш `voyager-upload.p12` —
   upload-ключ, Google переподписывает APK своим ключом.

## 5. Store listing

Из `store/`:

- App icon → `icon-512.png`
- Feature graphic → `feature-graphic-1024x500.png`
- Phone screenshots → `screenshots/01-hero.png`, `02-stats.png`, `03-widget.png`,
  `04-widget-settings.png` (от 2 до 8 штук)
- Название, краткое и полное описание → `listing-ru.md`
- Категория: «Образование» (альтернатива — «Персонализация»)
- Email: `shcorpions@gmail.com`
- Политика конфиденциальности: `https://shcorpion.github.io/Voyager1/privacy-policy.html`

## 6. App content (перед отправкой на проверку)

- **Privacy policy** — ссылка выше.
- **App access** — «Вся функциональность доступна без специального доступа».
- **Ads** — «Приложение не содержит рекламы».
- **Content rating** — анкета; ожидаемая категория «Для всех».
- **Target audience** — 13+ (не выбирать «дети», иначе включается Families Policy).
- **Data safety** — «Данные не собираются и не передаются»; в приложении нет разрешений и сети.
- **News app / Government / Financial / Health** — нет.
- **Data deletion** — не требуется: аккаунтов и данных нет.

## 7. Тестирование и релиз

1. Internal testing → загрузить AAB → проверить установку по ссылке.
2. Closed testing (12 тестировщиков, 14 дней) — для нового личного аккаунта.
3. Production → staged rollout 10–20% → 100%.
4. Отзыв от Google обычно занимает от нескольких часов до пары дней.

## 8. Обновления

```bash
# поднять versionCode/versionName в app/build.gradle.kts
./gradlew :app:bundleRelease
# Play Console → Production → Create new release → загрузить AAB
```

## 9. Автоматизация через Play Developer API

Play Developer API умеет загружать AAB и управлять треками (`edits` → `bundles` → `tracks` →
`commit`), но требует:

1. Google Cloud проект + service account с JSON-ключом.
2. Приглашение этого service account в Play Console (Users and permissions) с правом
   «Release manager» для приложения.
3. Приложение уже создано вручную и у него прошли все декларации — API не создаёт приложение,
   не заполняет листинг и не проходит ревью.

Когда будет service account, пайплайн загрузки можно автоматизировать (например,
`gradle-play-publisher`, `fastlane supply` или прямые вызовы API). Сам аккаунт, верификация,
первая публикация и ревью остаются за вами.

### Готовый скрипт в репозитории

`tools/play/publish.mjs` — загрузка AAB без сторонних зависимостей:

```bash
node tools/play/publish.mjs --list                       # показать треки
node tools/play/publish.mjs \
  --aab app/build/outputs/bundle/release/app-release.aab \
  --track internal --notes store/release-notes-ru.txt     # внутреннее тестирование
node tools/play/publish.mjs --aab ... \
  --track production --status inProgress --fraction 0.1   # поэтапный production
```

Ключ кладётся в `keystore/play-service-account.json` (в `.gitignore`) или задаётся через
`PLAY_SERVICE_ACCOUNT`. Подробная настройка доступа — [tools/play/README.md](../tools/play/README.md).

## 10. Проверка перед загрузкой

- [ ] `versionCode` больше предыдущего.
- [ ] `./gradlew :app:bundleRelease` проходит, AAB подписан.
- [ ] Release-сборка установлена и проверена на устройстве (приложение и виджет).
- [ ] Скриншоты 1080×1920, не больше 2:1.
- [ ] Политика конфиденциальности открывается по публичному URL.
- [ ] Заполнены App content и Data safety.
