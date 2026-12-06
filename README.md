# qedopa watermark (Fabric, Minecraft 1.21.4)

Плашка по центру сверху экрана: `[иконка] t.me/qeodpaVisuals / <ping> ms / <fps> fps`

Сборка: `./gradlew build` (нужен JDK 25 для плагина Loom), готовый мод в `build/libs/`.
Либо через GitHub Actions: файл `.github/workflows/main.yml`.

Для запуска: Fabric Loader 0.18.0+ и Fabric API для 1.21.4.

## Шрифт

Текст рисуется шрифтом Inter (SIL Open Font License 1.1), файл
`src/main/resources/assets/qedopa_watermark/font/inter.ttf`.
Размеры 5.8 и 5.5 заданы в `inter_58.json` и `inter_55.json`.
Чтобы поменять шрифт, замени `inter.ttf` на другой TTF с тем же именем.
