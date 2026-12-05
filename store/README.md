# Ассеты и тексты для Google Play

Всё, что нужно загрузить в Play Console, лежит здесь.

| Файл | Куда | Требования |
| --- | --- | --- |
| `icon-512.png` | Store listing → App icon | 512×512 PNG, без альфа-канала |
| `feature-graphic-1024x500.png` | Store listing → Feature graphic | 1024×500 PNG/JPEG |
| `screenshots/01-hero.png` … `04-widget-settings.png` | Store listing → Phone screenshots | PNG, 1080×1920, от 2 до 8 штук |
| `listing-ru.md` | Store listing → тексты | — |

Скриншоты сняты с release-сборки на эмуляторе (1080×1920, 9:16), поэтому проходят ограничение
Play по соотношению сторон (не более 2:1).

## Как пересобрать ассеты

```bash
python tools/render_store_assets.py
```

Скрипт рендерит `ic_launcher_foreground.xml` и фон иконки в PNG и собирает feature graphic.
Скриншоты снимаются с устройства/эмулятора вручную (см. `docs/publishing.md`).
