# Маленький странник

Приложение о Вояджере 1: расстояние до Земли, скорость, время сигнала и виджет 2×1 для главного экрана.

- `app/` — Android-приложение (Kotlin + Jetpack Compose).
- `store/` — ассеты и тексты для Google Play (иконка, feature graphic, скриншоты, описание).
- `docs/` — политика конфиденциальности и инструкция по публикации.
- `tools/render_store_assets.py` — рендер иконки и feature graphic из векторных drawable.

## Сборка

```bash
./gradlew :app:assembleDebug      # debug APK
./gradlew :app:bundleRelease      # signed AAB для Google Play
```

Release-подпись берётся из `keystore.properties` (в репозиторий не попадает). Без этого файла
release-сборка остаётся неподписанной; debug-сборка работает всегда.

```properties
# keystore.properties (см. keystore.properties.example)
storeFile=keystore/voyager-upload.p12
storePassword=***
keyAlias=voyager-upload
keyPassword=***
```

AAB после сборки: `app/build/outputs/bundle/release/app-release.aab`.

## Публикация

Пошаговый чек-лист — [docs/publishing.md](docs/publishing.md).
Политика конфиденциальности — [shcorpion.github.io/Voyager1/privacy-policy.html](https://shcorpion.github.io/Voyager1/privacy-policy.html).

## Данные

Приложение не собирает персональные данные, не содержит рекламы и аналитики и не использует сеть.
Расстояние и время сигнала рассчитываются на устройстве по открытым данным NASA / JPL.
