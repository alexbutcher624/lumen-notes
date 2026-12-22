# Lumen Notes

A fast, private, beautifully animated notes app for Android — built with Kotlin, Jetpack
Compose and Material 3. No accounts, no cloud, no ads: your notes never leave the device.

## Feature set

- **Rich note cards** — pinned section, color-coded cards, tag chips, checklist progress
- **Markdown-lite editor** — bold, italic, strikethrough, code, headings, lists, with a
  live rendered preview toggle (parser unit-tested)
- **Checklists** — add, check off and remove tasks per note; duplicated with the note
- **Organization** — pin, archive, trash with restore / delete-forever, **undo snackbar**
  when trashing, **duplicate note**, full-text search across titles, bodies and tags
- **Reminders** — set a date+time reminder on any note; fires a high-priority notification
  (AlarmManager + BroadcastReceiver, POST_NOTIFICATIONS handled at runtime)
- **Home-screen widget** — shows your 3 most recent notes; tap one to open it in the editor
- **Backup** — export all notes (incl. checklists) to JSON and import them back from Settings
- **Sorting** — last edited, date created, title
- **Personalization** — 7 note colors, and a Settings screen with system/light/dark theme
- **Polish** — Material 3 design, screen transitions, staggered list animations, custom
  adaptive launcher icon (glowing quill)
- **Share** — send any note as plain text to other apps
- **Privacy** — Room database stored locally only; no accounts, no network calls

## Tests

```bash
./gradlew testDebugUnitTest   # MarkdownParser + Room TypeConverter tests
```

## Architecture

```
com.lumenlabs.notes
├── data/          Room entities, DAO, database, repository
├── ui/theme/      Material 3 color scheme, typography
├── ui/list/       Note list screen + view model (search, tabs, sort, pin/archive/trash)
├── ui/editor/     Editor screen + view model (markdown, checklist, tags, colors)
└── ui/components/ Markdown renderer, note card
```

Single-activity app with Navigation Compose. State flows from Room via `StateFlow` in
view models; the editor auto-saves every change with an `updatedAt` timestamp.

## Build

Requires JDK 17 and Android Studio (or the Android SDK + Gradle 8.7+):

```bash
./gradlew assembleDebug   # debug APK
./gradlew assembleRelease # release APK (minified)
```

Output: `app/build/outputs/apk/`. Min SDK 26 (Android 8.0), target SDK 35.
