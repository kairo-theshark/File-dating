# File-dating

[Русский](#русский) | [English](#english)

---

## Русский

**File-dating** — это автономное Android-приложение для разбора памяти телефона с механикой свайпов. Идея простая: вместо бесконечных списков и папок вы просматриваете крупные или старые файлы по одной карточке и сразу решаете их судьбу.

### Как это работает

1. **Начальный экран** — выбор категории, информация о том, до какого момента хранится история пропущенных файлов (14 дней), и кнопка её сброса.
2. **Свайп влево** — файл не удаляется сразу, а попадает в очередь на удаление. Наверху виден счётчик и объём памяти, который освободится.
3. **Свайп вправо** — оставить файл. Он скрывается из выдачи на 14 дней, чтобы не мешать разбору.
4. **Звёздочка (Любимое)** — помечает важные файлы и приложения. Они попадают в отдельный раздел «Любимое» и никогда не сбрасываются вместе с обычной историей.
5. **Потянуть описание вверх** — карточка плавно раскрывается целиком: под превью открываются полный путь, EXIF-данные, статистика пакета или плеер со звуком и перемоткой.
6. **Отмена (Undo)** — возвращает последнюю смахнутую карточку обратно в стопку.

### Категории

* **Фото** — снимки и скриншоты из `MediaStore.Images`.
* **Видео** — ролики из `MediaStore.Video`. На верхней карточке видео крутится без звука в цикле; при раскрытии карточки можно включить звук, перемотать или открыть ролик во внешнем плеере.
* **Файлы** — содержимое `Download`, `Documents` и любые файлы тяжелее 5 МБ во внутренней памяти (системная папка `Android/`, скрытые файлы и папки с точкой в начале, а также фото и видео исключены).
* **Приложения** — только пользовательские приложения с реальным суммарным весом (APK + данные + кэш) и датой последнего запуска.

### Безопасное удаление и приватность

* **Фото и видео** не стираются напрямую — они отправляются в системную корзину Android одним пакетным запросом (`MediaStore.createTrashRequest`).
* **Обычные файлы** удаляются с накопителя напрямую (перед удалением в очереди показывается явное предупреждение).
* **Приложения** удаляются через стандартный системный диалог Android.
* **Полный офлайн:** из итогового манифеста приложения при сборке принудительно вырезаются разрешения `INTERNET` и `ACCESS_NETWORK_STATE`. Приложение физически не может выходить в сеть.

### Установка и сборка

В репозитории публикуется как исходный код, так и готовые APK-сборки в разделе [Releases](../../releases) на GitHub.

Для самостоятельной сборки из исходников (требуется Android 11+ / API 30+ на устройстве):

```bash
./gradlew assembleDebug
```

---

## English

**File-dating** is an offline Android storage cleaner built around a card-swiping workflow. Instead of digging through nested folders, you review photos, videos, large files, and installed apps one card at a time.

### How It Works

1. **Home screen** — pick a category, check the exact date until which your skip history is kept (14 days), or reset that history at any time.
2. **Swipe left** — move the item to the deletion queue without removing it immediately. A badge tracks how many items are queued and how much space will be freed.
3. **Swipe right** — keep the item. It stays hidden for 14 days so you do not see the same files over and over.
4. **Star (Favorites)** — mark items you want to protect permanently. Starred items move to the Favorites category and are never cleared when resetting the 14-day history.
5. **Pull details up** — the card expands smoothly as a single surface, revealing full file paths, EXIF metadata, app storage breakdown, or full video controls with sound and scrubbing.
6. **Undo** — brings back the last swiped or starred card.

### Categories

* **Photos** — images indexed via `MediaStore.Images`.
* **Videos** — videos indexed via `MediaStore.Video`. The top card plays a muted loop automatically; expanding the card enables audio, timeline scrubbing, and an external player shortcut.
* **Files** — files inside `Download`, `Documents`, and any file over 5 MB in internal storage (strictly excluding `Android/`, dot-prefixed hidden entries, photos, and videos).
* **Apps** — user-installed apps (`FLAG_SYSTEM == 0`), displaying combined APK + data + cache size and last usage time.

### Safe Deletion and Privacy

* **Photos & Videos** are moved to the Android system trash in a single batch (`MediaStore.createTrashRequest`).
* **Regular Files** are deleted directly from storage with an explicit permanent-deletion warning in the queue.
* **Apps** are uninstalled through the standard Android system prompt.
* **Strict offline guarantee:** `INTERNET` and `ACCESS_NETWORK_STATE` are stripped from the merged manifest (`tools:node="remove"`). Everything runs locally on your device.

### Download and Build

Both the source code and prebuilt Android APKs (in GitHub [Releases](../../releases)) are distributed through this repository.

To build from source (Android 11+ / API 30+):

```bash
./gradlew assembleDebug
```
