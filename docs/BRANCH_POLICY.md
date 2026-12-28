# Repository and branch policy
`satyavan` is the sole intended aggregate integration branch (rename the existing main branch, preserving history); it must eventually contain all reviewed source, tests, docs, sanitized reports and build instructions. A component branch is a deliberately scoped tree, not a clone of the full application with unrelated modules still present.

| Branch | Scope (plus own tests/docs/reports and minimal required shared/build files) |
|---|---|
| scaffolding | AGENTS, master, architecture/design, roadmap, test plans, host audit stubs/tools, preview, reports on scaffolding |
| core-launcher | Launcher app shell, navigation, settings, minimal contracts |
| zen-clock | Static clock, chime engine, night/screen policy |
| today-dashboard | local calendar, tasks, weather and sync adapters |
| camera-integration | package discovery, launch/return flow, gCMOB compatibility tests |
| smart-home | provider interfaces/adapters, Google Home flavor, device tile UI |
| music | player discovery, media session, volume/metadata UI |
| installer | PC audit/deploy/backup/rollback tooling and related docs |
| testing | cross-module test harness, QA procedures and sanitized evidence (no unrelated production sources) |
| satyavan | all approved components and unified build/tests/docs |

## Workflow that preserves scoped trees
1. Keep full development worktrees on private/local integration topic branches based on satyavan (names `integration/<component>-<change>` only while needed; they are integration staging, not published component snapshots).
2. Publish component-scoped branches from an initial common scaffold commit or a dedicated component-only worktree/export. Include shared interfaces/build glue only where indispensable; never copy all unrelated source. A minimal README states dependency/staging and integration SHA. Run component checks where feasible.
3. Do NOT directly merge a complete component snapshot/orphan tree into satyavan: absent paths can become deletions, and unrelated histories complicate merges. Create an integration topic branch from current satyavan, selectively copy/cherry-pick only the approved component paths and required shared build changes, stage explicitly, review diff for unexpected deletion or secrets; keep corresponding report/test evidence. Then open PR to satyavan with scope, commands, results, device status, risks.
4. Merge only reviewed passing PRs with no unrelated deletions; device tests not yet run explicitly marked and must not be used to claim hardware release readiness. Keep component branch source snapshots up-to-date via scoped exports, not whole-tree merges from satyavan.
5. No force pushes, no silent branch deletion, no duplicated binaries or caches. For any new branch with special scope, document the whitelist. All final released tests/builds run on satyavan.

## Report path
Each phase/component branch contains relevant `reports/<component>/PHASE-XX.md` (or one scaffold report). Integrate sanitized reports with their source in satyavan. Keep private raw logs outside Git.

## One-time branch migration
If the default branch is still `main`, the repository owner should use GitHub's Branches page → branch menu → Rename branch → `satyavan`. Verify the default branch changed; do not create a duplicate satyavan branch or delete main manually. Then fetch and update any local main worktree tracking. The scaffolding branch remains independent. Open its first reviewed integration PR against satyavan.
