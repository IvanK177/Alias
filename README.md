# Алиас+

Офлайн Android-игра для вечеринок и компаний на **Kotlin + Jetpack Compose (Material 3) + MVVM** с чистым минималистичным дизайном в палитре «Графит + Индиго».

## Возможности

- **Два игровых режима:**
  - **«Классика+»** — командная игра на время, свайпы карточек (вверх — угадано, вниз — пропуск) и дублирующие кнопки, опциональные «Табу» (3 запретных слова), разная цена слов (`1–3` балла), случайные модификаторы раунда и экран проверки слов.
  - **«Горячая картошка»** — скрытый таймер от `30` до `90` секунд, передача телефона по кругу после каждого угаданного слова, мигание и вибрация при срабатывании, выбор штрафа: **Без штрафа**, `−3 балла`, `−5 баллов` или **Выбывание**.
- **1 200 уникальных слов в 6 комбинируемых колодах** ([`app/src/main/assets/game_data.json`](app/src/main/assets/game_data.json)):
  - «Быт и жизнь» (200)
  - «Кино и музыка» (200)
  - «Интернет и игры» (200)
  - «Конфликт поколений» (200)
  - «Хардкор» (200 слов только на 2–3 балла)
  - «Путешествия и отдых» (200)
  - Плюс **15 случайных модификаторов раунда**.
  - Движок `WordDeckEngine` объединяет выбранные колоды, перемешивает их и исключает повторы до полного прохождения пула.
- **Статистика и «Номинации матча»** (работают в обоих режимах):
  - **«Слово-убийца»** — самое долгое слово в матче.
  - **«Пулемёт»** — команда с самой быстрой серией угадываний подряд.
  - **«Мастер скипов»** — команда с наибольшим числом пропусков.
- **Звуковые пакеты (`SoundPool`):**
  - «Классика», «Мемы» и «Без звука».
  - Отдельный сигнал за 3 секунды до конца раунда / взрыва и кастомный звук окончания раунда.
- **«Золотые моменты»:**
  - Опциональная запись аудио раунда в кэш приложения (`RECORD_AUDIO` запрашивается при включении).
  - Автоматический поиск фрагментов: пики громкости (смех/крики), самое долгое слово и последние 10 секунд раунда.
  - Мини-плеер, двусторонний ползунок (`RangeSlider`) для обрезки, экспорт через `MediaExtractor` + `MediaMuxer` (без FFmpeg) и системное меню Share.

## Стек

- **Язык:** Kotlin `2.0.21`
- **UI:** Jetpack Compose (BOM `2024.12.01`), Material 3, Navigation Compose
- **Архитектура:** MVVM (`ViewModel`, `StateFlow`)
- **Данные:** `kotlinx.serialization` JSON (100% офлайн)
- **Аудио:** `SoundPool`, `MediaRecorder`, `MediaPlayer`, `MediaExtractor` + `MediaMuxer`
- **Сборка:** Gradle `8.9`, AGP `8.7.3`, `minSdk 26`, `targetSdk 35`, `compileSdk 35`

## Требования для сборки

- JDK **17** (`JAVA_HOME`)
- Android SDK **35** (`platforms;android-35`, `build-tools;35.0.0`, `platform-tools`)

> Это нативное Android-приложение на Gradle (не веб-проект), поэтому `npm run dev` здесь не используется.

## Команды для сборки APK

### Windows (PowerShell)

```powershell
# Укажи пути к JDK 17 и Android SDK (если не заданы глобально в системе)
$env:JAVA_HOME = "$env:LOCALAPPDATA\Android\jdk-17"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

# Сборка отладочного APK (debug)
.\gradlew.bat assembleDebug

# Запуск юнит-тестов
.\gradlew.bat testDebugUnitTest

# Сборка подписанного релизного APK (release)
.\gradlew.bat assembleRelease

# Тесты + релизная сборка одной командой
.\gradlew.bat testDebugUnitTest assembleRelease
```

### Linux / macOS (Bash)

```bash
# Сборка отладочного APK (debug)
./gradlew assembleDebug

# Запуск юнит-тестов
./gradlew testDebugUnitTest

# Сборка подписанного релизного APK (release)
./gradlew assembleRelease
```

### Где лежат готовые APK

- **Debug:** `app/build/outputs/apk/debug/app-debug.apk`
- **Release (подписанный):** `app/build/outputs/apk/release/app-release.apk`

### Установка APK на телефон через ADB

```powershell
adb install -r app\build\outputs\apk\release\app-release.apk
```

### Генерация ключа подписи на новом ПК

Файл `release.jks` добавлен в `.gitignore` и не хранится в репозитории. Чтобы собрать подписанный релизный APK после клонирования, создай свой ключ в корне проекта (или замени значения в `signingConfigs.release` в `app/build.gradle.kts`):

```bash
keytool -genkeypair -keystore release.jks -alias alias_release \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass aliasparty2026 -keypass aliasparty2026 \
  -dname "CN=AliasPlus, OU=Mobile, O=AliasParty, L=Moscow, ST=Moscow, C=RU"
```

### Проверка подписи готового APK

```powershell
& "$env:ANDROID_HOME\build-tools\35.0.0\apksigner.bat" verify --verbose app\build\outputs\apk\release\app-release.apk
```

## Замена звуков

Все звуковые эффекты находятся в `app/src/main/res/raw/`. Чтобы заменить любой звук на свой `.mp3` или `.wav`, удали старый файл и положи новый с тем же базовым именем (правка кода не требуется):

| Событие | «Классика» | «Мемы» |
|---|---|---|
| Угадано слово | `classic_correct` | `meme_correct` |
| Пропуск слова | `classic_skip` | `meme_skip` |
| Тиканье (5, 4, 2, 1 сек) | `classic_tick` | `meme_tick` |
| Осталось 3 секунды | `classic_countdown_3s` | `meme_countdown_3s` |
| Пульс «Горячей картошки» | `classic_tension` | `meme_tension` |
| Конец раунда | `classic_round_end` | `meme_round_end` |
| Взрыв таймера | `classic_explosion` | `meme_explosion` |

## Структура проекта

```text
app/src/main/
├── assets/game_data.json          # 1 200 слов (6 колод × 200) и 15 модификаторов
├── res/raw/                       # Звуковые пакеты (классика и мемы)
├── res/drawable/                  # Векторная адаптивная иконка
└── java/com/aliasparty/game/
    ├── audio/                     # SoundPoolManager, MediaRoundRecorder, AudioClipTrimmer, ClipAudioPlayer
    ├── data/model/                # Модели, WordDeckEngine, MatchStatsCollector, GoldenMomentsBuilder
    ├── data/repository/           # Офлайн-загрузка game_data.json
    └── ui/
        ├── components/            # SwipeableWordCard, DeckSelectorSection, SoundPackSelector, GoldenMomentsToggle
        ├── navigation/            # AliasNavGraph
        ├── screens/               # Home, Setup, RoundPrep, Game, RoundReview, HotPotato*, GoldenMoments, Victory
        ├── theme/                 # Палитра «Графит + Индиго», типографика, тема
        └── viewmodel/             # GameViewModel
```
