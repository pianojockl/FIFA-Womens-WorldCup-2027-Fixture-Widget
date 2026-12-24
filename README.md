# Women's World Cup 2027 Fixtures Widget

Native Android app for the FIFA Women's World Cup Brazil 2027 (24 June – 25 July 2027), with fixtures, results, group standings, knockout bracket, favorite-team filter, calendar integration and home-screen widgets.

This is an unofficial fan app. It is not affiliated with, endorsed by, or sponsored by FIFA, the tournament organizers, or any football federation.

## Features

- Fixture list with grouped, results and bracket views
- Next-match countdown hero card
- Live and finished score display with expandable goalscorer lists (including penalties and own goals)
- Match details screen with lineups (formation, starting XI, substitutes), cards, substitutions, possession, attendance, weather and referee
- Group tables with the top two qualification positions highlighted
- Knockout bracket (Round of 16 through the Final and third-place match)
- Favorite teams, persisted locally and usable as a filter (star in the toolbar or tap a team in Groups view)
- Add a match to the device calendar or share it
- Light and dark theme, plus German and English with a per-app language setting
- Settings screen for language, appearance, hide-finished default and favorite teams
- About screen with data-source, license and credit information
- Schedule and next-match home-screen widgets
- Offline bundled fallback schedule with automatic online updates

## Data Source

The app reads a static JSON snapshot generated from FIFA's public match API (`api.fifa.com/api/v3`) for the FIFA Women's World Cup competition (competition `103`, season `289120`).

A GitHub Actions workflow (`.github/workflows/sync-data.yml`) runs `scripts/fetch_fifa.py` on a schedule and commits the updated snapshot to:

`https://raw.githubusercontent.com/pianojockl/FIFA-Womens-WorldCup-2027-Fixture-Widget/main/app/src/main/assets/worldcup_2027.json`

The script is standard-library Python only. It:

- Downloads the 64-match calendar from FIFA's API.
- Fetches match detail/timelines for started and finished matches to populate scores and goalscorers.
- Normalizes placeholders such as `1A` / `W49` / `RU61` into readable labels like "Winner Group A" and "Winner match 49".
- Adds stable match numbers, stage keys, country codes and host city names.

The app never calls FIFA's API at runtime. It refreshes once per day outside the tournament and every 30 minutes during the tournament window (23 June – 26 July 2027), falling back to the bundled asset and then to the last cached copy when offline.

The bundled schedule is derived from FIFA's public match data. See `THIRD_PARTY_NOTICES.md`.

## Privacy and Permissions

- No ads, no analytics, no account system, no proprietary SDKs
- No user data collection
- Internet/network state: used only to download the public schedule JSON from GitHub over HTTPS
- Boot completed: used to reschedule the background update job
- Calendar and share actions use standard Android intents and require no app permissions

## APK herunterladen

Nach jedem grünen Build auf `main` wird ein minifizierter Release-Build
(R8 + Resource-Shrinking) als Rolling Release `latest` aktualisiert:

**[worldcup2027.apk herunterladen](https://github.com/pianojockl/FIFA-Womens-WorldCup-2027-Fixture-Widget/releases/download/latest/worldcup2027.apk)**

- Signiert mit dem CI-Debug-Keystore, damit Test-APKs über bestehende
  Installationen aktualisieren.
- `worldcup2027-<version>.apk` und `mapping.txt.gz` liegen ebenfalls im Release.
- Installation: Datei aufs Gerät kopieren und öffnen, oder
  `adb install -r worldcup2027.apk`.

## Build

Mit JDK 17/21 und installiertem Android SDK (minSdk 23, compileSdk 35):

```bash
./gradlew :app:assembleRelease testDebugUnitTest lintDebug
```

GitHub Actions baut, testet und lintet jeden Push. Jeder grüne Build auf
`main` aktualisiert das Rolling Release `latest`; Tags (`v*`) erzeugen ein
versioniertes Release mit versionierter APK und Mapping.

## Updating The Bundled Schedule

Run:

```bash
python3 scripts/fetch_fifa.py
```

The script only rewrites `app/src/main/assets/worldcup_2027.json` when the schedule or results have changed. The GitHub Actions sync workflow performs the same step automatically.
