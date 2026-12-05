# Ассеты и тексты для Google Play

Приложение двуязычное: **English (default)** и Русский. Лейбл на устройстве —
`Little Wanderer` / `Маленький странник`, в листинге — `Little Wanderer: Voyager 1` /
`Маленький странник: Вояджер 1`.

| Файл | Куда | Требования |
| --- | --- | --- |
| `icon-512.png` | Store listing → App icon | 512×512 PNG, без альфа-канала |
| `feature-graphic-1024x500.png` | Feature graphic, en-US | 1024×500 PNG/JPEG |
| `feature-graphic-1024x500-ru.png` | Feature graphic, ru-RU | 1024×500 PNG/JPEG |
| `screenshots/01-hero.png` … `04-widget-settings.png` | Phone screenshots | PNG, 1080×1920, от 2 до 8 штук |
| `listing.md` | Общие поля (категория, контакты, Data safety) | — |
| `listing-en.md`, `listing-ru.md` | Тексты листинга по языкам | — |
| `release-notes-en.txt`, `release-notes-ru.txt` | Release notes для API | до 500 символов |

Скриншоты сняты с release-сборки на эмуляторе (1080×1920, 9:16) и проходят ограничение Play
по соотношению сторон (не более 2:1). Для ru-RU отдельный набор не нужен: Play покажет
набор по умолчанию.

## Как пересобрать ассеты

```bash
python tools/render_store_assets.py
```

Скрипт рендерит `ic_launcher_foreground.xml` и фон иконки в PNG и собирает feature graphic
на двух языках. Скриншоты снимаются с устройства/эмулятора вручную (см. `docs/publishing.md`).
