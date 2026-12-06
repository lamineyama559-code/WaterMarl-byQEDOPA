# qedopa watermark (Fabric, Minecraft 1.21.11)

Плашка по центру сверху экрана: `[иконка] t.me/qeodpaVisuals / <ping> ms / <fps> fps`

## Сборка

Нужны JDK 21 и интернет (Gradle сам скачает Minecraft и Fabric).

Windows:

    gradlew.bat build

Linux / macOS:

    chmod +x gradlew
    ./gradlew build

Готовый мод: `build/libs/qedopa-watermark-1.0.0.jar`
(файлы с `-sources` в имени не нужны).

## Установка

Положить jar в `.minecraft/mods` вместе с Fabric Loader 0.20.1+ и Fabric API для 1.21.11.
