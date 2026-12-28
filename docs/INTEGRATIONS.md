# Integration implementation contract

## Smart home
The user already controls Philips light, Atomberg fan, Samsung TV, LG TV and washer from Google Home; TV/washer have limited capabilities. Use Google Home as the first choice, not separate sign-ins for every manufacturer. Current developer prerequisites: https://developers.home.google.com/apis/android/sdk (Android 10+ for testing, relevant Google account, supported hub for Matter when needed). Do not import this SDK into the API22 baseline. Current device support/traits: https://developers.home.google.com/apis/android/supported-device-types ; https://developers.home.google.com/apis/android/data-model ; https://developers.home.google.com/apis/android/device .
- Define SmartHomeProvider with discovery, observeState, setPower, setBrightness, setFanSpeed and availability/capability metadata. Result statuses: success (confirmed by service), pending, unsupported, unavailable, permission denied, failure; never infer success from button clicks.
- Modern flavor: follow official Google Home SDK onboarding, app registration and permission/grant flow, discover authorized devices; verify actual supported traits and attributes/commands. SDK sample presence is not proof. No undocumented OAuth scopes, endpoints, tokens or credential scraping.
- API22 flavor: feature unavailable unless a supported official route is proven; optional deep link to legitimately installed compatible Google Home app, not fake controls. If owner approves local alternatives later, assess exact Philips product (Hue vs WiZ), Atomberg model, Samsung and LG model. No assumption that Google links reveal local API credentials.
- Device power tests must be owner supervised. Do not start or stop washer remotely; show status where permitted. All-off action requires confirmation and reports individual outcomes.
- Keep provider test doubles only in debug/test. Release must not show simulated success.

## Google calendar and tasks
Read Android CalendarContract if a compatible sync provider exists and user grants READ_CALENDAR; local entries initially; write only if requested and authorized. Use official Google Tasks API only with supported OAuth flow on a secure compatible device, correct least privilege scopes, secure token storage, and explicit consent. If Android 5.1 auth/TLS unsupported, local task SQLite/Calendar fallback; do not ask for tokens/passwords or save them in repo. Handle sync conflicts with IDs, timestamps, tombstones and non-destructive local data migration. No external backend required.

## Weather
Open-Meteo HTTPS with owner-configurable coarse location (Bengaluru default, no GPS needed) and cached response. Review usage terms before shipping. Fetch no more often than 30 minutes, backoff, show last updated time; no trust-all certificates. Offline weather shows unavailable/cached. Source: https://open-meteo.com/en/docs .

## CCTV
gCMOB user-installed via trusted official source if a compatible version exists. The launcher discovers launchable installed package on device; package name candidate com.mm.android.direct.g_CMOB_XU, verify before hardcoding. Check minSdk, supported ABIs, native ARM translation on Intel device, signatures from authentic distribution, actual local DVR login and decoding with user. Do not download from random APK mirrors. User enters credentials within official app only. No recording/relay or cloud camera changes. No automatic app launch from boot before owner configures.

## Music
Brave + music.youtube.com preferred if a supported compatible browser is available. Test actual login/stream, not only app install; browser ad blocking not guaranteed, use legitimate supported options, no random cracked/modified apps. Default to configurable launch intent; optional VLC/local music for offline usage. For a custom now-playing view use Android MediaSessionManager + user-granted notification listener where supported. Treat ability to view notification metadata and control media as opt-in; no storing private notifications. Do not assume web player publishes a session; show open player when no active session. Never reproduce music or album art in repository.
