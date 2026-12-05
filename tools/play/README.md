# Автоматическая публикация в Google Play

Скрипт `publish.mjs` загружает AAB в выбранный трек через Play Developer API. Зависимостей нет,
нужен только JSON-ключ service account.

## 1. Доступ в Play Console

1. Откройте [Play Console](https://play.google.com/console) → **Настройки → Доступ к API**
   (Setup → API access).
2. Привяжите Google Cloud проект (или создайте новый) и включите **Google Play Android
   Developer API** — Play Console даёт ссылку на нужную страницу Cloud.
3. Создайте **service account** (в Play Console или в Cloud Console → IAM → Service accounts).
4. В Cloud Console для этого service account создайте ключ **JSON** и скачайте его.
5. В Play Console → **Пользователи и права** (Users and permissions) найдите service account
   по email и выдайте права:
   - `Release manager` (или точечно: «Выпуск в тестовые треки» + «Выпуск в production»);
   - доступ к нужному приложению (или ко всему аккаунту).
6. Приложение `com.voyager.littlewanderer` должно быть **уже создано** в Play Console — API
   не умеет создавать приложения.

Service account не может войти в Play Console как человек: он только получает токен по ключу.

## 2. Ключ

Положите JSON в `keystore/play-service-account.json` (папка в `.gitignore`) или укажите путь:

```bash
export PLAY_SERVICE_ACCOUNT=/path/to/service-account.json
```

Проверка, что нет утечки в git:

```bash
git status --porcelain   # файла быть не должно
```

## 3. Команды

Посмотреть треки и текущие релизы:

```bash
node tools/play/publish.mjs --list
```

Внутреннее тестирование:

```bash
./gradlew :app:bundleRelease
node tools/play/publish.mjs \
  --aab app/build/outputs/bundle/release/app-release.aab \
  --track internal \
  --notes store/release-notes-en.txt
```

Production поэтапно (10%):

```bash
node tools/play/publish.mjs \
  --aab app/build/outputs/bundle/release/app-release.aab \
  --track production --status inProgress --fraction 0.1
```

Черновик без отправки на ревью:

```bash
node tools/play/publish.mjs --aab ... --track internal --status draft
```

## 4. Ограничения

- `versionCode` должен быть больше загруженного ранее — поднимайте в `app/build.gradle.kts`.
- Первый релиз требует заполненных App content и листинга: API вернёт ошибку с описанием,
  пока декларации не готовы.
- Для production нужны пройденные декларации и (для новых личных аккаунтов) 14 дней closed
  testing с 12 тестировщиками.
- Отзыв и ревью Google автоматизировать нельзя.
- Скрипт не печатает приватный ключ и не сохраняет токен на диск.
