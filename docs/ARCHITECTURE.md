# Architecture
Local-first Android appliance: launcher Activity (View-based) -> page controllers -> repositories -> native OS services & optional authorized APIs. No local server, remote backend, Electron, Docker, separate database daemon, account duplication. Storage: SQLite/SharedPreferences, Android account/provider only where supported, app-private file cache.

## Proposed aggregate tree (to be built)
```
app/                   native shell + reusable layouts
modules/zen/           clock source, minute scheduler, chime and display policy
modules/today/         calendar, tasks, weather & cache
modules/camera/        external gCMOB intents
modules/home/          capability-based state and UI; disabled baseline adapter
modules/music/         external provider and MediaSession bridge
contracts/             shared models, lifecycle & providers
installer/             read-only audit; gated deployment once built
tests/                 host tests + module/instrumentation harness
reports/               sanitized per-phase results
docs/                  design, recovery plan, build/architecture decisions
```

API22 baseline app flavor excludes modern Google SDK entirely. Modern flavor with minSdk 29+ developed only after credible device support and toolchain verified; use actual SDK instructions rather than guessing dependency versions. Prefer Java/native Views for MVP to avoid heavy runtime; Kotlin acceptable if tested against API22. Pin Gradle wrapper, Android plugin, JDK and dependencies after verified build, use latest secure compatible libraries (not arbitrary old APK). Build APK locally, no native ARM dependencies for launcher.

Page controller renders immutable state; suspend expensive operations when off-page. Real provider returns capabilities + freshness; represent pending/error without optimistic permanent power state. Android native app integration via PackageManager launch intents with null-handling; cross-app gestures optional and gated. Foreground Zen minute scheduling uses wall clock next minute with lifecycle-safe Handler and time-change broadcasts, no 1s redraw or accumulated ticks; no background keepalive hack. Full-screen matrix canvas reads HH:mm and AM/PM only; Today owns date display. Apply owner-configured page brightness via Activity window only where supported (Zen dimmer, Camera/Home brighter), restore previous window policy when leaving; external native apps retain their own window settings. Dark theme permanent, no light/night toggle. Audio uses short loaded sample on media stream, no forced audio volume.

Threading: UI on main thread; disk/network off main; bounded timeouts; retries/backoff. Local DB versioning and backup/restore without destructive migration. Security: least privilege, no embedded secrets, ordinary TLS validation, no unnecessary permissions. No account or network dependency for Zen or local tasks.
