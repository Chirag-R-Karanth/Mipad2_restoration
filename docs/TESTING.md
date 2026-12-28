# Test plan and evidence standard

Use `python -m unittest discover -s tests -v` for host audit. Android tests: pin toolchain, run Gradle unit/lint/instrumentation when actually implemented; capture exact commands and relevant output. Test API22 emulator if available; exact tablet required separately. ADB writes and reboot for device validation require owner approval.

| ID | Case | Expected |
|---|---|---|
| A01 | Missing adb, bad path, no devices | Actionable failure; no extra commands |
| A02 | Unauthorized/offline/multiple/emulator/TCP | Stop; no probes/writes |
| A03 | Single authorized target | Allowlisted read-only queries; redacted JSON; failure explicitly distinguished |
| A04 | Product/API mismatch | Do not treat as verified; stop further actions |
| A05 | Battery/ABI/Google services unknown | Mark unknown; no firmware suitability inferred |
| Z01 | 00:00, 12:00, 23:59 | 12:00 AM, 12:00 PM, 11:59 PM and correct date |
| Z02 | :01, :59, :00; suspend/resume/time change | One correct chime per boundary while active, no duplicate/catch-up, zero volume silent |
| Z03 | No network, idle, dimming | Full-screen matrix HH:mm + AM/PM only; no date/solid variant/theme toggle/animation/seconds; indicators fade and user can escape |
| U01 | Swipe pages both directions | Exact order, sliders not mistaken for swipe, clear dots |
| T01 | Month transitions/leap dates/task restart | Proper calendar alignment, local persistence, offline data marked |
| T02 | OAuth denied/expired, weather timeout | Local working, clear errors, no credentials logged |
| C01 | gCMOB missing/incompatible/installed | Meaningful fallback or native launch; no fake feed |
| C02 | Actual footage and return | Owner validates image/latency, handles network drop; no recording |
| H01 | unsupported SDK/device | Unavailable/disabled, no simulated states in release |
| H02 | Device discovery and commands | Only supported capabilities, confirmed service state, pending/error/retry; owner validates devices |
| H03 | Samsung washer + All off | Four tiles exactly (Philips light, Atomberg fan, Samsung washer, LG TV); Samsung status-only; no washer command, no duplicate TV/washer; confirm and show per-device errors |
| M01 | Media session absent/permission denied | Open-player fallback, no false metadata |
| M02 | Real player/volume/skip | Works only where session supports, volume physical |
| R01 | App crash/restart/reboot (approved) | Recovers when default HOME selected, stock launcher/settings escape |
| R02 | Sustained session | Measure before/after PSS, CPU, battery temp and responsiveness for 60 min; target <150 MB launcher PSS idle as a goal, not measured fact; zero active camera decoder off-page |
| R04 | Page brightness | Dark theme always; user-adjustable dim Zen and brighter Camera/Home where supported; no artificial camera darkening, no global brightness changes, restored on exit; safe temperature |
| R03 | Rollback | Export local app data if needed; restore original launcher/approved settings; verify original app intact |

## Report format (mandatory per phase)
- Phase/component, date/time zone, branch, commit SHA, author; environment/tool versions, actual device vs emulator vs mock, firmware API/ABI (redacted).
- Objective, scope, changed files, architecture decisions, source links and rationale.
- Test cases by ID: command, precondition, expected, actual, status PASS/FAIL/BLOCKED/NOT RUN, runtime, redacted evidence path or excerpt. Don't use PASS for a test not run. Include negatives/failure recovery, test count and logs where safe.
- Physical validation: explicit owner approval, observed result, measured battery/device/resource values if actually sampled, no invented figures. Report what couldn't be measured.
- Risks, outstanding defects, unsupported features, recovery steps and results; compatibility matrix and next steps. Record whether device state was changed.
- Git diff review: component scope, no unexpected deletion/secrets; PR link and integration checks.
