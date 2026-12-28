# Phased implementation & gates
Every phase: branch-scoped code/docs/tests, detailed report, reviewed PR targeting satyavan, redacted evidence. Stop on blockers and missing approval.

| Phase | Scope | Pass gate |
|---|---|---|
| 0 | Read-only target audit, host tests, ROM/security/app research | Verified device match or clear blocker, battery condition discussed, exact compatibility decision; no device writes |
| 1 | Native shell + Zen baseline | API22 build, full-screen static 12-hour dot-matrix HH:mm + AM/PM only, no date, style/theme switch, seconds/flip, chimes at boundary, volume zero silent, back/stock launcher escape; owner authorizes reversible install |
| 2 | Today | Correct month/date/time; local tasks persist, offline cache; only supported authorized sync |
| 3 | Cameras + Music (separate branches) | Official installed apps launch and recover; permission flow; actual physical gCMOB playback/user-entered login and chosen player validated; fallbacks if unsupported |
| 4 | Home | Capability interface and tile states; mock tests only in debug; Google SDK only if modern device supported; actual owner-supervised device discovery/action tests; Samsung washer status-only, exact four tiles with LG TV only; unavailable otherwise |
| 5 | Installer and reliability | Reversible deployment and optional individually approved debloat; documented rollback, reboot return (if owner approves), idle and per-page brightness recovery, network recovery, resource checks |
| 6 | Aggregate release | Integration build, test suite, physical acceptance evidence, security/privacy review, user approval; tag only verified version |

Do not conflate a successful emulator build with real Intel hardware compatibility. If Google Home is blocked, ship a useful offline MVP with explicit limitation, not a fake working home.
