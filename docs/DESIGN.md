# Design baseline
Approved direction: minimal appliance, TPA Zen-inspired. No pinboard of generic cards; Home intentionally retains 2×2 contrasting tiles. Landscape 4:3. Use preview/index.html for visual reference only. Do not introduce icon bars, filler labels, gratuitous animations, gradients, excessive border radius or decorative numbering.

## Tokens
Surface #0C0C0C; inactive tiles #1B1B1B; text #D8D5CE; subdued text #888888; separators #292929; active tiles #D8D5CE with dark text #202020; night clock low-luminance warm red. Native system sans-serif or verified licensed bundled font; tabular digits. Scale to physical device; minimum 48dp interactive targets, robust text contrast, avoid clipping at user font scale. Generous spacing. 12-hour time with AM/PM on all pages.

## Zen
Two static blocks with split line, large digits, AM/PM below and date; no ticks, no seconds, no movement at minute transition except digit change. Screen opens here after reboot when selected as default Launcher; user can escape. Minute chime and distinctive hourly boundary chime; no stacked chimes at :00; play via media stream at current volume. Prevent duplicates on resuming and time jumps; no catch-up sound bursts. Use short original/appropriately licensed non-musical chime assets. Physical volume zero => silent. Night mode only affects brightness/appearance.

## Today
Top date/weather, two-column month calendar and today's agenda/tasks. Use native calendar dates, leading weekday alignment, real month transitions. Cached weather and entries must show recency or offline state. No dummy tasks in release.

## Cameras
Native gCMOB intent opens actual app; preview uses neutral labeled placeholders (not live feed). No account or screenshot collection. If it cannot run, report exact blocker.

## Home
2×2 hero tiles ordered Philips / Atomberg / Samsung / LG; active light tiles are warm white, inactive dark. Power icon if writable; light brightness slider if supported, fan step controls only if actual speed range discovered. TVs may be status only or basic power depending on traits. Washer below status only. Device unavailable != off, show distinct state. All off requires confirmation and only supported device selection; no scenes, no routines, no extra data charts.

## Music
Artwork (from actual player), text, progress, media controls and volume. If unavailable, show open provider / select player. Artwork placeholder no copyright dependency. Native external player stays native; no fake custom embedding.

## Navigation
Five small page dots; swipe horizontally, allow taps on indicators, no permanent Android navigation overlays inside other apps without explicit consent. Native Back preserved; hidden settings on Zen long press, with obvious escape and fallback. Avoid gesture conflict with sliders and vertical scroll. Respect touch exploration / accessibility.
