# Satyavan — agent contract

## Mission
Restore this specific Mi Pad 2 as a five-page standalone appliance. Read MASTER.md, docs/HARDWARE.md, docs/DESIGN.md, docs/INTEGRATIONS.md, docs/BRANCH_POLICY.md, docs/SAFETY.md and docs/TESTING.md before touching code or device. Use phases/ROADMAP.md in order. Report blockers truthfully; never claim a feature works merely because a mock UI exists.

## Non-negotiable device gates
- Start with the read-only ADB audit. Check that one authorized physical target matches the expected Xiaomi tablet/latte evidence; do not infer from its user-editable name. Do not use ADB over TCP or exploit bootloader locks.
- No erase, reset, unlock, partition writes, flash, rooting, verified-boot changes, debloat, default launcher change, account changes or install without a separately described action and explicit owner approval for that action. Never use generic x86 Android system images as if they were tablet firmware. A good backup, exact matching recovery image, recovery procedure, adequate safe charge and written compatibility evidence are mandatory before any proposal for a destructive change.
- No bulk package removal or scripts copied from forums. Never disable System UI, Settings, package installer, permission controller, input, networking, recovery or the original launcher. No flash scripts in Phase 0.
- Never commit serials, device/user names, SSIDs, device IDs, camera endpoints/credentials/frames, accounts, tokens, private calendar data, personal logs, signing keys, stock ROM/APK binaries, or the About tablet photo. Use sanitized evidence and placeholders. Secrets remain on owner's machine. Do not request passwords in code or chat.
- Treat Android 5.1 as obsolete; prefer offline/isolated networking, require owner sign-off on account and CCTV exposure, no disabling TLS or sideloading random APKs.
- Do not use fake integration successes; report unsupported, disconnected, stale, unavailable and denied clearly. Never invent a device trait.

## Design
Preserve approved landscape 4:3 prototype and independent Nothing OS-inspired industrial typography; use strictly neutral black, white and gray including night mode (no red/accent colors). Preserve original matrix numerals and optional solid clock style, coherent spacing, contrast, alignment and device tiles per docs/DESIGN.md; do not copy proprietary fonts/widgets/OS interfaces; no animation on clock and no seconds; 12-hour time globally; minute/hour chimes enabled and respect physical media volume; no scenes; simple five-page swipe flow with small indicators; no generic SaaS chrome. Keep stock Android as operating system unless justified and approved. No always-on backend, cloud relay or mandatory extra hardware without explicit approval. Google Home primary conditional on SDK/ROM support; no undocumented Google APIs or credential workarounds.

## Repository discipline
- Integration branch is `satyavan` (formerly `main`); all *approved* modules and documentation live there. `scaffolding` is specs, design artifacts, test plans, host audit and related tests/reports, not implementation modules.
- Follow docs/BRANCH_POLICY.md: every component branch has **only its component source, necessary shared contracts/build metadata, component docs and tests/results**. Use component export plus path-scoped integration PRs, never merge a whole orphan branch over the integration branch and delete other modules. No generated caches, dependency vendoring or binaries.
- No force push, history rewrite, unrequested deletion, or blind PR merge. Review path diff and test results; integrate reviewed components on satyavan. Keep working tree clean; do not overwrite user edits.
- Update detailed phase reports and test evidence every milestone. Mark actual device tests NOT RUN when unavailable and distinguish mock/unit tests, emulator tests and real tablet tests. Record command, versions, expected/actual output, commit, redacted evidence and rollback result.
- Make small commits, use actionable PRs, report changes, failures, risks and next milestone. Stop at missing safety approval, do not silently bypass it.
