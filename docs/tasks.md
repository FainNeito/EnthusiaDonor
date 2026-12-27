# EnthusiaDonor Tasks

## Live Glorious monthly award — 2026-11-01

- [x] Address PR review: strict package metadata, safe pre-write retry, audited interrupted-grant confirmation, and lease revalidation with row lock around the grant. Full offline suite: 251/251.
- [ ] Independently review and fault-test the lease fence against native MariaDB connection loss and simultaneous lease takeover; verify real Paper/LuckPerms and Tebex package payloads before activation. A database lock cannot make an external LuckPerms write atomic if the database connection fails during the write.
- [x] Reproduce both sides of the disconnect race in disposable MariaDB 11.8.3: recheck before write holds, but a write already past the check may finish after takeover (Roundtable 3470/3471). Real LuckPerms behavior and a cross-system fencing design remain open.
- [x] Run current PR6 code in disposable Paper 26.2 with saved LuckPerms 5.5.85: synthetic adapter grant, replay, rank preservation and audited recovery passed (3477/3478). This did not exercise the shared publisher or live Tebex data.
- [x] Identify sandbox/live gap and authoritative current main.
- [ ] Specify verified identities, official closed-month accounting, currency,
  idempotent shared finalization and safe optional LuckPerms grant lifecycle.
- [ ] Preserve official payment completeness metadata; the current parser
  silently skips records with missing player identity and cannot authorize a
  permanent award without an additional fail-closed input contract.
- [ ] Add focused regression proof and implement the domain, storage and
  platform adapters with network publisher fencing and durable uncertainty.
- [ ] Verify complete build, companion LuckPerms API, failure/restart and
  concurrency paths; deliver reviewable PR without production activation.
- [ ] Inventory sandbox features against actual live capabilities.

## Missed Devotee expiry reconciliation — 2026-10-15

- [x] Reproduce PR #3's identity, replacement-node and missing-default failures;
  repair them with permanent regressions. Prior name-only INACTIVE classifications
  are superseded by the stable binding requirement.
- [x] Repair verification: 263 local tests pass; 157 used API descriptors across
  20 interfaces match the live SMP LuckPerms JAR. Read-only unbound source probe
  holds all reviewed offline-ID accounts. Latest CI is reported on PR #3.
- [ ] Independently verify this offline-ID store's Minecraft UUID/customer mappings
  before enabling historical cleanup; unbound identities remain held.

- [x] Fetch canonical main and isolate `codex/devotee-reconciliation` from 3c50f934.
- [x] Specify official non-expired-package authority, paid-history and identity
  proof, repeated checks, higher-rank protection and failure boundaries in
  [devotee-reconciliation.md](devotee-reconciliation.md).
- [x] Implement disabled-by-default audit/enforce adapter on one Paper backend;
  preserve sandbox isolation and existing Tebex purchase/expiry commands.
- [x] Read-only real-source probe: five INACTIVE, two ACTIVE, two UNKNOWN among
  reviewed direct holders excluding already-cleaned ChrisD34; no ranks changed.
- [x] Local backend clean verify: 249 tests, no failures/errors/skips; Velocity
  clean verify passed. Optional linking without LuckPerms passed.
- [x] Actual SMP LuckPerms 5.5.85: 141 API method descriptors across 17 interfaces
  remain compatible with compile API 5.4. This is binary evidence, not runtime
  permission enforcement acceptance.
- [x] Inspect implementation-head b5be5dd PR #3 checks: Java 21/25 artifact jobs
  passed. Seven annotations concern existing runner/action/cache notices, not
  source failures. No submitted/inline reviews; CodeRabbit skipped automatically
  and requires a manual review trigger. Human/automated review remains pending.
- [ ] Merge, build from clean merged source, and stage only if authorized.
- [ ] Isolated enforcement acceptance, then separately authorized activation;
  no restart/reload is authorized. Local tests/probes are not live enforcement.

## Real purchase incident — 2026-10-09

- [x] Create approved dedicated database; keep restricted source address.
- [x] Prepare encrypted private backend/proxy pair; recheck smp-chatter metadata.
- [x] Review findings: add opt-in no-DDL publisher setup and preserve the default
  legacy runtime/exporters with an explicit donor-network choice (test.16).
- [ ] Confirm backend/proxy SQL access and TLS; workspace access was rejected.
- [ ] Provision schema from reviewed merged source and complete later activation.

- [x] Identify live configuration gap: real notifications default off; proxy
  relay disabled/unconfigured. Backend test.15 loaded; Tebex entitlement grant ran.
- [x] Prepare schema and Paper/Velocity CI coverage on Java 21/25 for review.
- [ ] Provision dedicated database/login after approval; validate TLS/reachability.
- [ ] Prepare matching private backend/proxy configuration outside Git.
- [ ] Deliver reviewed source PR and inspect exact-head CI findings.
- [ ] After authorized merge, clean-build and stage merged artifacts/configuration.
- [ ] Later authorized activation and real two-backend/smp-chatter acceptance.
- No restart/reload/message is authorized in this task. Preparation contract:
  [notification-readiness.md](notification-readiness.md).

## Delivery workflow — adopted 2026-10-04

- Follow [delivery-workflow.md](delivery-workflow.md): current canonical main,
  isolated review branch, SPEAR, exact-head PR checks, merged clean builds before
  production delivery. The original checkout is preserved.
- Current review baseline: test.15, not a canonical release. Source review, PR,
  proxy CI coverage, runtime compatibility and live acceptance remain open.
- Fresh transfer verification: backend `clean verify` passed 200 tests; Velocity
  `clean verify` passed. Neither result proves active server or Discord delivery.

## Current Testing Baseline
- Real payment announcements — test.15: authenticated Tebex polls feed a shared transactional observation/outbox ledger; signed Velocity chat and a separate real Discord webhook are opt-in. User selected smp-chatter. Contract and activation gates: [payment-announcements.md](payment-announcements.md). Stage only; no restart or notification sent during development.
- Glorious minimum — test.14: configurable `glorious.minimum-monthly-donation` in config.yml, default `"30.00"`. Monthly #1 must meet the inclusive monthly aggregate minimum. Test month-close/advance paths use the setting; official Tebex finalization and permission awards remain pending.
- Latest relay pair: `EnthusiaDonors-1.1.0-test.13.jar` (Paper) and `EnthusiaDonors-VelocityRelay-1.1.0-test.13.jar` (Velocity). 161 backend tests passed, including 12 relay tests; both artifacts compiled and packaging interoperability passed. Setup: [proxy-relay.md](proxy-relay.md). Live acceptance pending; relay disabled by default.
- Previous network-data baseline: `EnthusiaDonors-1.1.0-test.12.jar`; 149 tests passed. Setup and evidence: [network-data.md](network-data.md). No production cutover or PR performed.
- Last accepted head-fix JAR: `EnthusiaDonors-1.1.0-test.11.jar` (name-first donor skin lookup and operator diagnostics; user confirmed the head skin fix on 2026-10-01; broader acceptance remains pending).
- Previous test baseline: `EnthusiaDonors-1.1.0-test.6.jar`.
- Local build verification: 139 automated tests passed for test.11; the displayed `xenokuri` name resolved a texture from this workspace with a mismatched payment UUID. The test.6 MessageRaw payload was checked for the `ALL` target and preserved rich components.
- Network test broadcasts use the opt-in database relay in test.13; when it is disabled, the existing BungeeCord-compatible `MessageRaw` path remains. Explicitly confirm the network audience. Sandbox databases remain local to each backend.
- Remaining: live official Tebex versus dashboard comparison, PlaceholderAPI/hologram and multi-backend Paper/proxy test pass for network message visibility, donation/gift variants, reload behavior, profile/history persistence, webhook behavior, permissions, and restart recovery.

## Network-Wide Donor Platform
Status: **First shared snapshot slice implemented locally in test.12; MariaDB/two-backend acceptance pending**

Goal: Donation messages, monthly top donor, and donor data/profiles must be consistent and viewable from every server on the network. The current MessageRaw test broadcast shares chat only; sandbox donor data remains backend-local. Test.12 adds optional shared official public totals, ranks and display settings; histories, monthly awards and durable announcements remain planned.

### Immediate correction — official public donor data
- [x] Replace sandbox-funded public all-time/monthly placeholders and menus with official Tebex payment totals, using the established filters, exclusions, timezone, and refund policy (local implementation).
- [x] Keep `/edonors test` simulation data in the sandbox only; never let a test purchase change a public donor rank or profile (local implementation and tests).
- [x] Preserve the last valid official snapshot on refresh failure, identify missing configuration and stale data, and reject incomplete pagination (local implementation and tests).
- [ ] Compare displayed rankings with Tebex on a Paper test server before any PR or production replacement. The test.8 JAR is built locally.
- [x] Repair donor GUI head skin rendering. User confirmed the fix on 2026-10-01 after test.11; broader GUI/profile acceptance remains part of the final test pass.
- [ ] Confirm test.10 no longer produces Paper/authlib session-server timeout stack traces when opening donor menus, rendering broadcast previews, or resolving an offline test name. A first-time offline texture may remain neutral while Mojang is unreachable.
- Diagnostic available if head rendering recurs: `/edonors headcheck <official donor name>`. Running this command is not required to close the user-confirmed skin fix.

### Spec — authority and public contract
- [ ] Define one authoritative Tebex payment ledger and shared database, player UUID identity, package filters, refund/chargeback handling, gift buyer/recipient attribution, public profile fields, and privacy rules.
- [ ] Fix one network timezone and month boundary. Specify how a monthly winner is finalized once, how permanent Glorious history is retained, and how cancellation differs from paid-access expiry.
- [x] Define shared read states (`FOUND`, `NOT_FOUND`, `FAILED`) and stale-display behavior. A failed shared read must not erase cached donor totals or turn a profile into zero.

### Prove — cross-server and failure tests
- [ ] Add tests for duplicate/out-of-order Tebex events, reconciliation, refunds, gifts, month rollover, one-time awards, and announcement retries.
- [ ] Prove that two Paper backends show the same `/donors` profile, history, leaderboard, and PlaceholderAPI values before and after transfer, reload, and restart.
- [ ] Prove database outage/recovery retains the last valid display snapshot and that a proxy restart cannot duplicate a donation announcement.

### Engine — shared accounting and projections
- [ ] Add a single Tebex ingestion owner using verified webhooks and paginated payment reconciliation. Store unique payment/event IDs and apply state changes idempotently in a shared database.
- [ ] Build shared donor profile, all-time and monthly leaderboard snapshots from committed payments. Finalize the monthly winner in one transaction with a uniqueness guard.
- [x] Expose versioned, public-safe read projections to backend plugins. Keep Tebex secrets and payment writes out of display backends; keep sandbox and production storage separate.

### Architecture — network delivery and display
- [x] Add asynchronous publisher/reader snapshot integration for existing donor GUI, commands and PlaceholderAPI caches (local implementation; MariaDB/Paper acceptance pending).
- [ ] Store announcement events durably with payment changes. Add a Velocity relay that sends each event across the network with delivery/deduplication tracking and no originating-player requirement.
- [x] Build the Velocity test relay and backend local outbox with signed events, expiry, immutable IDs and durable claims/receipts (test.13, local implementation). Explicit test notices are connected; real payment-transaction outbox remains open above.
- [x] Prove local relay outage/restart, concurrent claim exclusion, signature rejection, conflict handling, expiry and partial-send/completion uncertainty (SQLite fixtures). MariaDB/Velocity/player-visible proof remains open.
- [ ] Define authenticated backend/proxy communication, least-privilege database access, cache invalidation or revision polling, and clear diagnostics for stale data.

### Refine — migration and acceptance
- [ ] Back up the existing production donor data, import and reconcile history, and compare old versus shared totals and monthly winners before any cutover.
- [ ] Test with at least two backends plus Velocity: simultaneous views, player transfer, proxy/backend restart, refunds, month rollover, outage recovery, and network-wide chat receipt.
- [ ] Verify the supported Paper/Leaf version and hologram/PlaceholderAPI client display. Approve production migration separately after the shared test environment passes.

## Completed Bulk Update — test.5

### Make the entire donor broadcast configurable
Status: **Implemented and built**

Move the remaining hard-coded broadcast presentation into config so the message can be restyled without rebuilding the plugin.

Planned configurable fields:
- Header text, including `$$ Donation Broadcast`
- Test/build marker text
- Top divider
- Bottom divider
- The 8 text rows aligned beside the player face
- Store CTA wording
- Store URL display text
- Purchase, subscription, gift, renewal, and Glorious variants

Requirements:
- Preserve the NotBounties-style 8x8 player-face rendering.
- Keep placeholders such as `<buyer>`, `<recipient>`, `<rank>`, `<month>`, and `<store>`.
- Continue supporting MiniMessage formatting.
- Keep this build isolated from live Tebex, production donor data, R2, and LuckPerms writes.

## Network-Wide Test Broadcasts — test.6
Status: **Implemented; live proxy verification pending**

- Sends the rendered component rows using the proxy's BungeeCord-compatible `MessageRaw` message for target `ALL`.
- Requires `broadcast.allow-network-audience: true` and `/edonors test audience network confirm`.
- The network audience resets on player leave; `/edonors test audience self` returns to private previews.
- Velocity must allow its BungeeCord plugin message channel. The sending backend needs at least one connected player to carry the message.
- Other backends do not need the plugin for receipt. Install test.6 on each test backend where staff need to originate test events.
- Test donor state is still local to the backend that records it; this change shares chat only, not sandbox profiles/leaderboards.

### Rank colors in donor broadcasts
Status: **Implemented and built**

Use the following exact rank styling whenever the `<rank>` placeholder is rendered in donor broadcasts:

- **Devotee**
  - Source formatting: `&#0007FF&l[&#070CFF&lD&#0E12FF&le&#1417FF&lv&#1B1DFF&lo&#2222FF&lt&#2927FF&le&#2F2DFF&le&#3632FF&l]`
  - Preserve the per-character blue gradient and bold styling.
  - Normalize the legacy hex/ampersand syntax internally so it renders safely through the broadcast component pipeline.

- **Avid**
  - `<#00C4FF><bold>[<#17CCFF><bold>A<#2ED3FF><bold>v<#44DBFF><bold>i<#5BE2FF><bold>d<#72EAFF><bold>]</bold><reset>`

- **Glorious**
  - `<b><gradient:#FF110A:#C70000>[Glorious]</gradient></b>`

Requirements:
- These styles apply to donor messages and any configurable broadcast templates using `<rank>`.
- Do not flatten the gradients to a single color.
- Do not include the testing marker as part of the rank text.
- Keep the rank strings configurable in the bulk-update config rather than hard-coding them.

## Live Glorious award implementation — work in progress

- User decisions: only months ending after activation; hold if a buyer cannot
  be verified, including gifts; default qualifying amount USD 30.00 configurable.
- Pure selection, strict source checks, journal and LuckPerms adapter have 25
  focused offline tests (Roundtable 3257/3259). They are not wired into runtime.
- Remaining: auditable buyer verification/review flow; closed-month scheduler and
  persisted activation; lease-fenced schema migration and MariaDB concurrency;
  real runtime integration and failure handling; full review/CI and PR. Do not
  activate or claim an automatic production award until these are complete.
- Closed-month award-cycle guard added and tested (29 focused tests, Roundtable
  3267/3268). A scan begun before month end cannot finalize that month. This
  remains isolated code; no scheduler, verification operator flow, or real grant
  is connected to the live plugin.
- Review journal and SQLite fixture implemented; 30 focused offline tests pass
  (Roundtable 3279/3280). The review queue adapter is pending its focused test.
  Authenticated review commands, authorization, payer evidence validation,
  real MariaDB concurrency, runtime wiring, PR and activation remain open.
- Review-to-award service assembled and tested with a local SQLite fixture: 32
  focused tests pass (Roundtable 3291/3292). Live publisher triggering, secure
  review commands, real database / LuckPerms acceptance and delivery remain.
- Source scan evidence now uses an immutable Tebex-created object (33 focused
  tests, Roundtable 3301/3302). Matching scans are not a transactional snapshot;
  publisher integration and completeness policy still need review.
- Publisher cycle and lease-bound service factory implemented in isolated source;
  37 focused offline tests pass (Roundtable 3315/3316). Runtime startup/scheduler
  hookup and authenticated reviewer interface remain unfinished and inactive.
- Disabled-by-default Paper publisher and restricted review command code now
  exists locally; full offline suite passed 240 tests, no skips (3330/3331).
  Paper/LuckPerms acceptance, MariaDB concurrency, uncertain-grant recovery,
  CI, review and PR remain. No production activation is authorized or implied.
- Isolated native MariaDB 11.8.3 concurrency and audited uncertain-confirmation
  fixtures passed (3338/3339 and 3346/3347); full offline Maven 241 tests passed
  (3340/3341). The confirmation is a human attestation and never grants a rank.
  Paper/LuckPerms acceptance, GRANTING recovery, review/CI/PR remain open.
- Legacy mode now rejects enabled live Glorious; full local package 242 tests
  passed (3361/3363). Disposable Paper reached donor startup and held without a
  publisher, but LuckPerms FAILED to load because its dependencies were unavailable
  under offline proxy. No successful Paper/LuckPerms acceptance is claimed.
- Activation is persisted before Tebex lookups; full offline suite passed 245
  tests including database-backed outage regression (3407/3408). Prior isolated
  Paper/LuckPerms synthetic grant and recovery probe passed before this change.
  End-to-end publisher, reviewer usability, CI, review and activation remain.
- Hold a closed month containing pending Tebex payments to avoid premature
  no-winner or wrong-winner decisions. Full offline suite 246/246 passed
  (3419/3420); final-source Paper/LuckPerms and live verification remain.
## Donation announcement details (2026-11-10)

- [ ] Validate package name parsing and announcement rendering with real Tebex-compatible fixtures.
- [ ] Identify an authoritative event source for gift buyer/recipient and renewal status; implement only after verified payload and deduplication behavior.
- [ ] Verify the actual configured store URL and end-to-end live delivery in a separately authorized activation.
- [ ] Verify the updated in-game donor message, divider wrapping, package hover, clickable store link and responsive interactive preview on actual supported clients; current HTML preview is local only.


## Donor head emojis - source queue (test.18)

- [x] Spec: head-emojis.md; fresh canonical main in an isolated branch.
- [x] Prove: new queue tests failed compilation before implementation. Reproduced
  optional LuckPerms class-link failure; fixed with a separate linking adapter.
- [x] Engine: counted official snapshots, exact identity/bindings, bounded profile
  reads, source PNG/YAML staging, stable glyphs and contextual owner permissions.
- [x] Architecture: no pack publishing/dispatch port; no rank or sandbox writes.
- [x] Refine: 225 backend tests pass; companion Velocity clean verify passes;
  123 compile API descriptors exist in actual TEST LuckPerms 5.5.87.
- [ ] GitHub exact-head CI and independent review; merge and clean merged build.
- [ ] Verified bindings for mismatched Tebex/Minecraft UUIDs; no name-only grants.
- [ ] Authorized TEST plugin startup, new paid-donor fixture, planned pack release
  and player rendering acceptance. Running plugin has not been replaced.
