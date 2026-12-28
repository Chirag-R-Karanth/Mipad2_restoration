# Design baseline
Approved direction: minimal appliance, TPA Zen-inspired with an independent Nothing OS-inspired industrial design language. Use monochrome, custom dot-matrix numerals, readable geometric typography and precise spacing; do not reproduce Nothing OS's proprietary typography, widgets, launcher or exact layout. No pinboard of generic cards; Home intentionally retains 2×2 contrasting tiles. Landscape 4:3. Use preview/index.html for visual reference only. Do not introduce icon bars, filler labels, gratuitous animations, gradients, excessive border radius or decorative numbering.

## Tokens
Surface #0B0B0B; inactive tiles #181818; text #E8E8E8; subdued text #969696; separators #303030; active tiles #E8E8E8 with dark text #202020; selected page dot white, inactive dots #575757; night clock dim gray #626262. Pure neutral grayscale, including the night mode; no red or other chromatic accents. Preferred typographic direction: geometric sans-serif headings (Space Grotesk if legitimately bundled with license; native system sans fallback), restrained monospaced labels (IBM Plex Mono if legitimately bundled with license; native monospace fallback) and original 5×7 matrix numerals. The preview uses local font fallbacks, not externally fetched fonts. No proprietary font assets. Large headings with tight optical tracking, small labels with restrained tracking, tabular quantities and a predictable baseline grid. Prefer small radii (3–8dp), restrained borders, generous whitespace, no gradient or shadows. State is distinguished through text, fill, contrast and position, not color alone. Scale to physical device; minimum 48dp interactive targets, robust text contrast, avoid clipping at user font scale. Generous spacing. 12-hour time with AM/PM on all pages.

## Zen
Two static near-black split-panel blocks, custom 5×7 dot-matrix hour/minute digits by default, AM/PM below in tracked mono type and uppercase date. Keep optional solid tabular digits using the same blocks for legibility. The original static Zen layout is retained; no ticks, no seconds, no movement at minute transition except digit change. Screen opens here after reboot when selected as default Launcher; user can escape. Minute chime and distinctive hourly boundary chime; no stacked chimes at :00; play via media stream at current volume. Prevent duplicates on resuming and time jumps; no catch-up sound bursts. Use short original/appropriately licensed non-musical chime assets. Physical volume zero => silent. Night mode only affects brightness/appearance.

## Today
Bold compact date/weather, restrained monospaced secondary labels and a small neutral date marker paired with a visible light fill, two-column month calendar and today's agenda/tasks. Use native calendar dates, leading weekday alignment, real month transitions. Cached weather and entries must show recency or offline state. No dummy tasks in release.

## Cameras
Native gCMOB intent opens actual app; preview uses neutral labeled placeholders (not live feed). No account or screenshot collection. If it cannot run, report exact blocker.

## Home
2×2 hero tiles ordered Philips / Atomberg / Samsung / LG; active light tiles are off-white, inactive dark. Round power buttons, segmented fan speed controls, a restrained high-contrast activity dot paired with text and active surface, no generic gradients. Power icon if writable; light brightness slider if supported, fan step controls only if actual speed range discovered. TVs may be status only or basic power depending on traits. Washer below status only. Device unavailable != off, show distinct state. All off requires confirmation and only supported device selection; no scenes, no routines, no extra data charts.

## Music
Artwork (from actual player), text, progress, media controls and volume. If unavailable, show open provider / select player. Artwork placeholder no copyright dependency. Native external player stays native; no fake custom embedding.

## Navigation
Five small page dots with one white selected dot; swipe horizontally, allow taps on indicators, no permanent Android navigation overlays inside other apps without explicit consent. Native Back preserved; hidden settings on Zen long press, with obvious escape and fallback. Avoid gesture conflict with sliders and vertical scroll. Respect touch exploration / accessibility.

## Matrix implementation & polish
Draw the original 5×7 glyphs as small circles using native Canvas or static lightweight views; cache per digit and update only on minute/time-zone changes. Do not animate the digits, use blinking lights, implement a dot texture across all text, or copy Nothing's proprietary Ndot font. In the native application the clock style can be switched from hidden settings; the HTML demo exposes a temporary toggle. No account, backend or new service is needed for these styling changes. Third-party app surfaces stay native.
