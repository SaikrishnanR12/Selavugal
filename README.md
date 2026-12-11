# Selavugal — expense tracker

A native Android app (Kotlin + Jetpack Compose + Room). No internet
permission is requested anywhere in the manifest, so it works fully
offline — every entry is stored in a local SQLite database on the
device via Room.

## What it does

- **Today tab** — opens straight to today's entries. Tap + to add an
  item, quantity, and cost (the ₹ symbol is built into the field, you
  never type it).
- **Ledger tab** — Week / Month / Year / All segmented views:
  - Week: day-wise bar chart + list, with prev/next week navigation.
  - Month: week-wise bar chart + full list of that month's entries
    (this is also your "home page" monthly summary).
  - Year: month-wise bar chart + month subtotals.
  - All: year-wise bar chart + year subtotals, across every year you
    have data for.

## How to build the APK

1. Open Android Studio → **Open** → select the `Selavugal` folder.
2. If prompted about the Gradle wrapper, let Android Studio generate
   it (or accept "Use default Gradle wrapper"). First sync needs
   internet to download Gradle/AndroidX/Compose — after that the app
   itself never touches the network.
3. Let Gradle sync finish (bottom status bar).
4. Build the APK: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
   Android Studio will show a notification with **locate** — click it
   to find the generated `.apk` under
   `app/build/outputs/apk/debug/app-debug.apk`.
5. To install straight to your phone: plug it in with USB debugging
   enabled and just hit the green **Run ▶** button instead — same
   app, no manual APK step needed.

## Notes

- `minSdk` is 26 (Android 8.0+), which covers effectively all active
  Android devices in 2026.
- Everything is native Compose/Canvas — no WebView, no JS bridge — so
  scrolling, charts, and navigation stay smooth even with years of data.
- To make a release build (smaller, obfuscated) use
  **Build → Generate Signed App Bundle / APK** and follow the signing
  wizard; `minifyEnabled`/`shrinkResources` are already turned on for
  the `release` build type.
