# Master specification

## Goal and constraints
A local-first, full-screen Android launcher named Satyavan for a Xiaomi Mi Pad 2 (2015, likely codename latte). Retain a real operating system and use an appliance-like interface over it. 64 GB internal storage, 2 GB RAM, Intel x86-class hardware, 2048×1536 assumed native panel (audit actual), worn battery. Android 5.1 / API 22, MIUI 9.6.2.0 LACCNFD confirmed by owner's screenshot. Security patch 2017-03-01. No assumed root, bootloader status, Google services or newer ROM.

## Five surfaces (fixed order, swipe both directions)
| Page | Required behaviour |
|---|---|
| Zen | Fullscreen, borderless, original 5×7 dot-matrix HH:mm and small AM/PM only; no date (on Today), solid digits, flip, seconds, theme/style toggles or persistent nav; permanent dark scheme in neutral grayscale; each minute soft audible chime, distinct hour chime at :00 instead of double chime; respect physical media volume, no forced volume or DND bypass; long press settings; clock offline |
| Today | Month calendar with selected day, agenda, weather for configured location, local tasks with done toggle; Google Calendar/Tasks when supported and explicitly authenticated; cache dated data offline; no backend |
| Cameras | Launch existing verified gCMOB APK installed by owner; prefer its own multi-channel feed; no custom RTSP backend; if missing, show setup/retry; native app cannot be embedded by normal launcher |
| Home | Original contrasting 2×2 tiles: Philips light, Atomberg fan, Samsung washer, LG TV. Samsung washer is status-only and must never receive power/start/stop or All off commands. No separate Samsung TV or duplicate washer. Actual device discovery and capabilities from Google Home when compatible; no scenes. Power for TV only if exposed, no pretend controls. All off only for explicitly selected controllable devices with confirmation and clear partial failure |
| Music | Album cover, title, artist, play/pause/skip and volume via Android MediaSession when available; open configurable music player/browser (owner's preference: Brave and YouTube Music if supported); local music fallback. No untrusted patched APK, no guarantee of ad blocking, no DRM circumvention |

## Design baseline
Independent industrial, Nothing OS-inspired minimalist direction: neutral black/white/gray only, no red; full-screen matrix-only clock without date or style switch; geometric sans headings and monospaced utility labels. Preserve the five-page layout and 2×2 appliance tiles. Follow docs/DESIGN.md and preview/index.html for visual/interaction rules, not exact imitation of proprietary interfaces.

## Behaviour
- Landscape locked where possible; startup to Zen after user-selected default HOME; native Android back and emergency exit to Settings/stock launcher retained. No lock-task kiosk requiring destructive provisioning.
- Launcher pages use horizontal swipe, indicators fade when idle. For external apps: launch intent, system back/recents or confirmed opt-in edge overlay/accessibility gesture only if reliable and privacy acceptable. Normal launcher cannot render/replace gCMOB or Brave's UI. Prefer Back-to-Satyavan button/stock navigation fallback over fragile hacks.
- Offline: Zen and task data work without network; calendar/weather last known data clearly marked stale; home/camera/music show unavailable rather than reporting false success.
- Make configuration local preferences/SQLite, local backups; no hardcoded camera credentials, passwords or endpoint URLs. No busy polling, no long wake locks, no continuous camera decode while Zen foreground, no constant clock redraw except minute/change.
- User controls display brightness and sleep; dark theme only. Set dimmer Zen and brighter Cameras/Home per-page brightness preferences with Activity-scoped screen brightness where supported; restore previous brightness on page exit, respect user settings, and do not globally alter Android/device brightness or an external app's window without separate approval. No mandatory quiet hours. Minute and hourly chimes enabled initially, volume hardware-controlled; chime when launcher is active (background audio behaviour a separate explicit choice).
- Do not assume automatic power-on after power loss, charging caps, screen-off wake or device-owner APIs on this firmware. Test.
- Use native Android Views + Java or lightweight Kotlin, baseline minSdk 22, no Compose/Electron. Android build tooling on PC need not be as old as device; pin dependencies and validate D8/API checks. Build a distinct modern flavor minSdk >=29 for Google Home only after ROM/API gate.
- Security: account sign-in/Google Home/remote CCTV only after risk assessment; prefer isolated legacy tablet and supported authentication. Never lower TLS/security checks. No backend unless owner later approves an alternative.

## Exit criteria
See docs/TESTING.md. No component considered complete before reported unit checks, build, relevant device validation and explicit gaps. Whole device restore is not the first milestone.
