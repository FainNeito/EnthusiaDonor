# Official donor display test.11 verification

## PR #3 review repairs — 2026-10-15

- Reproduced all three review findings on the PR branch before repair: two
  assertion failures and one primary-group error (review-fixes-red.log).
- Stable identity proof: offline Tebex customer IDs now require independently
  verified UUID/customer bindings. Query all bound IDs for active packages and
  include bindings in the confirmation fingerprint. Native UUID stores retain
  automatic UUID matching. Current-name-only evidence is not sufficient.
- Membership mutation: retain the validated node, recheck eligibility, then use
  an exact mutation predicate that cannot delete a temporary/contextual replacement.
- Primary fallback: establish a direct baseline default parent when needed and
  set a valid fallback before deletion. Failed preparation retains Devotee;
  already-correct stored primary values do not prevent saving.
- Full Java 25 clean verify: 263 tests, zero failures/errors/skips. Includes the
  three review reproductions plus additional identity alias/binding, actual
  mutation replacement, rejected/denied fallback and already-correct primary regressions.
  Velocity clean verify also passed; proxy source/version remain unchanged.
- Real source-only probe with no verified bindings: all nine reviewed accounts
  returned UNKNOWN and were held. This supersedes the earlier five-INACTIVE
  classification: those name-only results are not enforcement authorization.
  No live rank changes or configuration were performed.
- Actual SMP LuckPerms API compatibility expanded to 20 interfaces / 157 method
  descriptors, including the newly used inheritance builder; none are missing.
- Revised LOCAL UNMERGED test.17 backend SHA-256:
  d153838ec0f03aeaea8e2f50024e38c1a50665a4c4dbe807185d2e38f9cb69de.
  Prior test.17 artifact hashes describe the pre-repair review build only.
- Latest repair-head hosted CI must be inspected after push. Independent
  mappings for this offline-ID store, isolated enforcement acceptance, review,
  merge, merged-source build/staging and separately authorized activation remain
  open. No restart, reload, production upload, SQL, notification or rank mutation.

## Missed expiry reconciliation — test.17 (unmerged local review artifact)

- Base: canonical main 3c50f93486464dc8b90dd04345ee0101cdcd1254, fetched
  2026-10-15; isolated codex/devotee-reconciliation worktree.
- Genuine new-test red: ReconciliationTest compilation failed before policy/store
  types existed (reconciliation-red.log). Final Java 25 clean verify: 249 tests,
  zero failures/errors/skips, including 44 new entitlement tests. Velocity clean
  verify passed without proxy source/version changes.
- Source adapter was exercised read-only against real Tebex/Mojang: five reviewed
  paid accounts INACTIVE, two ACTIVE, two UNKNOWN. No LuckPerms mutation adapter
  was loaded by that probe. ChrisD34 was excluded because manual cleanup was
  already confirmed. These source classifications are not fresh rank writes or
  subscription lifecycle status claims.
- Actual live SMP LuckPerms-Bukkit-5.5.85.jar SHA-256
  dc637ce18f48d3b75a7ffd1784b85be16a627359090dfe5adf15dab6d145dc7d.
  All 141 compile API 5.4 method descriptors checked across 17 used interfaces
  exist in the live JAR. Optional startup/stop with all LuckPerms classes denied
  by an isolated classloader passes.
- Local backend test artifact: target/EnthusiaDonors-1.1.0-test.17.jar,
  SHA-256 0a362307894a95ba04039f52dcd2f6a66b401acccc9982551ddb69fe5276899a.
  This is not a merged production artifact and has not been uploaded.
- PR: https://github.com/FainNeito/EnthusiaDonor/pull/3, ready for review, not
  merged. Implementation head b5be5dd049a0d71e4f303e1ecdefbda4af1e64bd passed
  hosted Java 21 and 25 artifact jobs in run 38796877003 (backend and proxy).
  Inspected all seven annotations: existing action Node runtime deprecation,
  cold/duplicate caches and upcoming Ubuntu runner image notices. No source
  failure findings. No submitted reviews or inline review comments. CodeRabbit
  reported automatic review skipped for this OSS repository; this is not a
  completed review or approval. This follow-up changes evidence documentation only.
- Adapter remains disabled, defaults to audit, and must have one enforcement
  owner. Its optional real permission writes are separate from sandbox actions;
  earlier historical statements about this JAR excluding all LuckPerms writes
  do not describe this new opt-in adapter.
- Pending: review and latest-head hosted checks, isolated live enforcement including
  offline/renewal/overlap/save-failure acceptance, merged-source release and any
  later authorized staging/activation. No server config, ranks, SQL, restart,
  reload, message or subscription was modified by this implementation.

## Reviewed preparation — test.16

- Findings addressed: the publisher can register against externally provisioned
  schema with network.initialize-schema=false; missing configuration and the old
  NetworkSettings constructor retain automatic initialization. Legacy startup
  routing and packaged exporters/commands preserve canonical main's runtime;
  the newer adapter requires runtime.mode=donor-network. Invalid modes and
  incompatible legacy/network configuration fail before new workers start.
- SPEAR red: publisher-schema-red.log failed compilation before the new config
  accessor/initialization overload existed. Focused green: 13 tests. The first
  fixture denied SELECT statement creation too; it was corrected to deny CREATE
  operations while permitting reads. runtime-mode-red.log failed compilation
  before routing types existed; runtime-mode-green.log passed 15 focused tests.
- Final local clean verify: 205 tests, zero failures/errors/skips
  (test16-backend-build.log); proxy clean verify passed (test16-proxy-build.log).
- JAR audit: LegacyRuntime, R2UploadService, JsonExportService and DonorCommand
  are packaged in the backend again. Proxy retains its independent shaded build.
- Local unmerged Paper SHA-256: 40697BDBC8EA3AC5056F927DB28C6851AC2831963E59903C1487A6FBFCDA4341.
  Local unmerged Velocity SHA-256: D10FD636CB9B28AD01796AD9E4426B5B8A0CC146E8147AA4B326566D2F2C5BEA.
  Neither is a production artifact or staged file.
- The authenticated workspace SQL probe was denied by the source-host restriction
  (SQLState 28000, code 1698). This proves rejected workspace access only, not
  successful backend/proxy SQL connectivity or an established TLS session.
- Private configuration is DPAPI-encrypted outside Git, with matching source,
  database and signing settings. Notifications/relay remain disabled; smp-chatter
  webhook metadata verified through a read-only GET, with no message sent.
- No schema applied, production plugin file changed, merge, restart/reload,
  activation or payment replay. No project-local EARS/state helper exists.
- Exact-head GitHub checks and review records must be inspected after this update;
  earlier Java 21/25 success for f5dfee11 does not verify the test.16 head.

## Notification readiness — 2026-10-09

- Fetched canonical main again: eede9199d0ff6156ec4a6b05e46f1749e60f3eb4.
- Live read-only diagnosis and remaining gates are in notification-readiness.md.
- Backend clean verify passed 200 tests, zero failures/errors/skips
  (readiness-backend-build.log). Velocity clean verify passed
  (velocity-relay/readiness-proxy-build.log), running on local JDK 25 with
  compiler release 21. This is not a Java 21 runtime or live delivery test.
- CI now prepares both artifacts/checksums on Java 21 and 25; exact-head
  GitHub results must be inspected separately after the draft PR is opened.
- ops/donor-schema.sql matches the six runtime table definitions; the example
  configuration uses placeholders and disabled preparation flags. No schema was
  applied, credential created, production file changed, or server restarted.

## Workflow adoption — 2026-10-04

- Canonical main explicitly fetched at eede9199d0ff6156ec4a6b05e46f1749e60f3eb4.
- Accumulated source transferred to isolated `codex/donor-network-review` from
  that base; original working checkout preserved. No merge or production action.
- Backend `mvn --batch-mode --no-transfer-progress clean verify`: 200 tests,
  zero failures/errors/skips; BUILD SUCCESS (`workflow-backend-build.log`).
- Velocity `clean verify`: BUILD SUCCESS (`velocity-relay/workflow-proxy-build.log`).
- These are fresh local build results for unmerged test.15 source. No GitHub CI,
  active runtime, MariaDB or player/Discord acceptance is implied.
- Delivery gates and absent EARS/state tooling: [delivery-workflow.md](delivery-workflow.md).

## SPEAR state

- Spec: `docs/requirements.md` defines official Tebex as the sole source of public donor ranks, profiles, and placeholders. Simulated test donors stay in `/edonors test`.
- Prove: Focused tests cover official placeholder mapping, privacy, monthly rollover, counting policy, missing dates, and incomplete pagination.
- Engine: The test build reads the paginated Tebex Plugin API into a local cache under `testing/official-tebex/<key fingerprint>/donors.db`. It retains the last valid official snapshot on fetch failure. Local kill/death placeholders keep their separate stats cache.
- Architecture: The JAR excludes production R2 and LuckPerms write paths. PlaceholderAPI remains optional.
- GUI heads: Profile texture lookup is independent of broadcast skin-image download. Test.11 uses the current Mojang Java username first, then the Tebex payment UUID; it saves successful texture URLs under `testing/skins/head-textures.properties` and backs off for one minute after failures. `/edonors headcheck <name>` reports the read source. A resolved texture is written back to the open inventory slot.
- Refine: Run `mvn clean package`, inspect JAR contents, then complete the live checks below.

## Local artifact

- `C:\Users\p_ric\Downloads\EnthusiaDonors-1.1.0-test.11.jar`
- SHA-256: `1D34F7FC1EA1D6FF66577CE5388FA8C6AAC99335566271D6F99FA9B4306DBE78`
- `mvn clean package`: 139 tests passed. A direct local Mojang lookup for `xenokuri` returned a texture through the name route even with a deliberately mismatched payment UUID.
- No server installation or PR has been performed for test.11.

## Live test sequence

1. Back up the test server's current JAR and `plugins/EnthusiaDonors` data folder. Confirm `config.yml` contains the intended Tebex Plugin API key, timezone, package filters, exclusions, and refund policy. Keep the key out of logs and screenshots. Install test.11 and restart; config changes need a restart. Confirm `testing.yml` has `skins.network-enabled: true`.
2. Run `/edonors status` and `/edonors refresh`. Wait for `Official Tebex donor refresh complete` and an `OK` state. If the key is absent, pagination is incomplete, or an excluded transaction cannot be resolved, investigate the status and logs before comparing ranks. The old valid official snapshot should remain visible on fetch failure.
3. Compare `/edonors top monthly`, `/edonors top` and `/donors` monthly/all-time menus with the Tebex dashboard using the same timezone and counting filters. Check several ranked donors and totals, including refunds and excluded transactions.
4. Parse `%enthusiadonors_monthly_top_1_name%`, `%enthusiadonors_alltime_top_1_name%`, `%enthusiadonors_status%`, and kill/death placeholders through PlaceholderAPI. Confirm the donor values match official menus and the holograms after their refresh interval. Kill/death values remain local Bukkit statistics.
5. Run `/edonors test populate 10` or a simulated purchase. Confirm the `[TEST]` menu changes but the public `/donors` menus and donor placeholders do not. Recheck after a restart.
6. Check empty ranks, `privacy.show-amounts: false`, missing Tebex key, and failed refresh. Public donor values must never fall back to simulated donors.
7. Open monthly and all-time donor menus and public profiles. Check that known Java player heads show their skins after texture lookup, including an offline donor and the online viewer; navigate away and reopen to check caching. A synthetic `/edonors test` identity may retain the neutral texture. If official names load but every real head stays default, check server profile lookup/network errors and the `skins.network-enabled` setting.
8. Run `/edonors headcheck xenokuri` and several other displayed donor names after opening the menu. Confirm `texture available` and a Mojang name or payment UUID source; if neutral, record the reported status and check server HTTPS access to Mojang. During menu opens, broadcast previews, and offline test-name resolution, check for new Paper/authlib session-server timeout stack traces. Cached or online skins should remain during an outage; first-time offline heads can stay neutral until access returns.

Live Paper, PlaceholderAPI, hologram, and Tebex comparisons remain pending. This test JAR is not a production release.

## Shared snapshot slice — test.12

- Artifact: `C:\Users\p_ric\Downloads\EnthusiaDonors-1.1.0-test.12.jar`
- SHA-256: `E40510FAECBF5BF2B085B1E643D2BE1D41C56A3E6934AD4451A348D579392EFA`
- `mvn clean package`: 149 tests passed, zero failures/errors/skips. New network coverage: 10 tests. Shared projection fixtures use independent SQLite connections; MariaDB acceptance remains pending.
- Packaged JAR contains all network classes and declares MariaDB Connector/J 3.4.1 in `plugin.yml`. Source/destination hashes matched; Remote Desktop Commander confirmed the delivered file exists (544,861 bytes).
- Setup, contract and MariaDB/two-backend test sequence: [network-data.md](network-data.md).
- No server deployment, commit, push, PR or production migration performed in this slice.

## Velocity relay — test.13

- Paper artifact: `C:\Users\p_ric\Downloads\EnthusiaDonors-1.1.0-test.13.jar` (593,573 bytes).
- Paper SHA-256: `DDB64FCA5CF59FCE10A1E77A95A6D7D253C4215456FBC6D8EA31AF1B1FBEB6CC`.
- Velocity artifact: `C:\Users\p_ric\Downloads\EnthusiaDonors-VelocityRelay-1.1.0-test.13.jar` (5,508,257 bytes).
- Velocity SHA-256: `E0DCE800B8723AD75E88A944CCCE912F9B3478D7DB5CDFCFB2C066A7A0C80436`.
- SPEAR spec: [proxy-relay.md](proxy-relay.md). Red: initial `RelayTest` compilation failed before relay types existed. Green: 12 focused relay tests; the full backend suite passed 161 tests, with zero failures/errors/skips. Backend clean package passed, followed by package after the final operator-message refinement. Velocity clean package passed against API 3.4.0-SNAPSHOT.
- Relay tests cover HMAC round trips/tampering, immutable IDs, local restart and outage retry, concurrent and independent proxy claims, crash/restart suppression, no-player behavior, partial-send uncertainty, completion-write failure, malformed payload isolation, expiry, conflict isolation and rich component preservation. Persistence fixtures use SQLite; no MariaDB server was used.
- Artifact audit confirmed Paper core/backend classes, proxy metadata/entry point, relay core, packaged MariaDB driver and relocated Gson. Proxy JAR contains no Paper sandbox classes or embedded SLF4J API. Isolated classloader smoke test passed for an event signed by the packaged Paper JAR and verified by the shaded proxy JAR, including JSON equality and driver loading.
- Source/delivered hashes matched. Remote Desktop Commander verified both Downloads artifacts and sizes.
- Relay remains disabled by default. Live MariaDB/Velocity/Paper delivery, permissions, TLS, player-visible layout, no-origin-player testing, outage recovery and shutdown acceptance remain pending. Real Tebex ingestion and a payment-transaction outbox are not connected in this test slice.
- No server changes, commit, push, PR or production migration performed.

## Glorious monthly minimum — test.14

- Requirement: monthly #1 must donate at least $30.00 that month; configurable with `glorious.minimum-monthly-donation` in config.yml. Missing key defaults to 30.00; restart applies changes.
- SPEAR red: new GloriousMinimumTest failed compilation before the policy and configurable ledger entry points existed (`glorious-red.log`). Focused green: 53 tests passed before three additional attribution/winner/reversal regressions. Final clean package: 177 tests, zero failures/errors/skips (`glorious-build.log`).
- Sixteen new regressions cover the inclusive default, monthly aggregation versus lifetime, configurable higher/lower minimums, clock advance, refunds/chargebacks, gift payer attribution, sole monthly winner, zero donations, invalid input and configuration defaults/parsing.
- Both sandbox runtime award entry points pass the startup policy into the ledger. Existing permanent awards and separately labelled manual test awards remain intact. Sandbox Hall menus show the minimum.
- Artifact: `C:\Users\p_ric\Downloads\EnthusiaDonors-1.1.0-test.14.jar`. SHA-256: `E1900B8EAFC624710100ED7872646A3534A22ABA5810BE358A50EBB9D66F59F8`. ZIP audit confirms packaged GloriousPolicy.class, config.yml threshold and plugin.yml; copied artifact hash recorded.
- Local test implementation only: official Tebex monthly finalization, shared award history, LuckPerms grants and live Paper GUI acceptance are pending. No server upload/restart, commit, push or PR for this change. Existing proxy test.13 needs no code change for this eligibility rule.

## Real payment announcements — test.15

- SPEAR requirement/activation contract: payment-announcements.md. Initial PaymentAnnouncementsTest compile failed before notification types existed (announcements-red.log). Final focused suite contains 23 notification regressions; full clean package passed 200 tests with zero failures/errors/skips (announcements-build.log). Velocity clean package passed (announcements-proxy-build.log).
- Tests cover history/empty-baseline initialization, monthly-independent payment events, duplicate/restart/concurrent observation, legacy pending-to-complete parsing, reversals/free/manual/package/transaction exclusions, future/invalid identities, atomic rollback, durable independent claims, immutable payload retry, chat outage versus Discord progress, timeout/5xx uncertainty, bounded explicit 429 retry, expiry, public-safe rendering and strict publisher/relay configuration.
- Official successful complete reconciliations enqueue observations into the new opt-in adapter. Shared source identity survives publisher/key changes. Skin profile capture is scheduled on Paper's main thread; downloads and waits run off-thread. Pre-rendering occurs outside the shared observation transaction. Sandbox commands cannot reach the official adapter.
- Artifact audit confirmed all notification classes/config in the Paper JAR; proxy contains its MariaDB driver and no Paper sandbox classes. Signed relay protocol remains version 1.
- Paper: Downloads/EnthusiaDonors-1.1.0-test.15.jar, 676778 bytes, SHA-256 ECF0C0BBCDBC73D79011440E38EDDFBDCE061E6B22B6C6DCF166E09A559665B9.
- Proxy: Downloads/EnthusiaDonors-VelocityRelay-1.1.0-test.15.jar, 5508255 bytes, SHA-256 0CFD55384524A3D975B8978DA2AD9B6493A445666AE221EA553D9041A4C62DA0. Remote Desktop Commander checked the local artifacts.
- Verified existing webhook metadata and Discord channel read-only: Enthusia Purchases -> smp-chatter, channel 1410331662914555955. No webhook message was sent. The private existing URL is only in the inactive staged YAML outside this repository and on the same backend host; it is not logged or committed. Temporary Discord lookup credential file was removed.
- Staged on SMP 41f458f0: plugins/chapter 2 staging/EnthusiaDonors-1.1.0-test.15.jar, EnthusiaDonors-notifications-test15.staged.yml (notifications.enabled=false), EnthusiaDonors-test15-activation.md. First multi-file upload failed with Network Error; individual uploads succeeded and the final listing shows all files and expected sizes.
- Staged on Velocity 25319956: plugins/chapter 2 staging/EnthusiaDonors-VelocityRelay-1.1.0-test.15.jar and EnthusiaDonors-test15-activation.md. A proxy staging folder was created; existing active JAR/configuration were not replaced.
- Screenshots: ../artifacts/donor-test15-staging/backend.jpg and proxy.jpg. These prove remote file presence, not active plugin loading or client/Discord delivery. No restart, reload, test/real notification, commit, push, PR or production database provisioning occurred.
- Remaining acceptance: shared MariaDB schema/credentials and matching source/signing configuration, later approved plugin activation, baseline sync, subsequent actual payment shown across two backends and smp-chatter, live outage/shutdown recovery. Current official polling interval is 10 minutes; it can be reduced to 1 minute. Official Glorious finalization/permission grants are still separate work.
# Live Glorious work in progress — 2026-11-01

- Current-main isolated source branch `codex/glorious-monthly-awards` starts at
  `3c50f93486464dc8b90dd04345ee0101cdcd1254`. User selected only months ending
  after activation. No production or TEST activity occurred.
- A focused offline Java 25 Maven run passed 9 decision, verified customer
  mapping, tie, month-boundary, currency and uncertainty tests. This is partial
  domain evidence only. Real Tebex completeness, gift attribution, persistent
  shared decisions, publisher fencing and LuckPerms grants are not implemented
  or tested; the code is not connected to the live runtime.


## Focused offline evidence — 2026-11-01

The coordinated bounded offline Maven run passed 25 tests with no failures,
errors, or skips. It covers the closed-month policy, durable journal adapter
with SQLite, mocked LuckPerms grant, strict Tebex parsing and existing
pagination. Evidence: `operations/donor-network-verification-20261031/glorious-focused.log`
(in the enclosing Chapter 2 workspace), Roundtable claim 3257 / release 3259.
This is not proof of a complete Tebex snapshot, verified gift payer, MariaDB
concurrency, running Paper/LuckPerms integration, or live award. Runtime wiring,
auditable payer review, schema migration, and deployment remain unfinished.

## Closed-month orchestration — 2026-11-01

`MonthlyAwardCycle` holds unless activation permits the month, the caller has
verified the complete scan, and the scan started at or after the calendar month
ended and finished no later than the evaluation time. Unverified payers still
hold the full monthly result before any journal or LuckPerms call. Four new
focused tests plus the earlier suite passed: 29 total, no failures/errors/skips;
see `operations/donor-network-verification-20261031/glorious-cycle-focused.log`
and Roundtable claim 3267 / release 3268. This cycle is not yet wired to runtime;
the caller must establish completeness and independently verified payer mappings.

## Payer review journal — 2026-11-01

A lease-fenced local JDBC adapter now records an immutable payment-hash review
with month, payer UUID, reviewer UUID, evidence digest and database time.
Repeated identical reviews are idempotent; mismatches and changes after the
month has a decision fail. The API requires a future authenticated caller to
validate the underlying payment, reviewer permission and payer identity. Schema
is documentation only and has not been provisioned. A SQLite fixture covers
these conditions; 30 focused offline tests passed (Roundtable 3279/3280), see
`operations/donor-network-verification-20261031/glorious-review-focused.log`.
No real MariaDB, operator command or runtime integration is proven.

## Review-to-award integration — 2026-11-01

`GloriousAwardService` ties the lease-fenced journal, payer reviews, monthly
queue, decision and grant port together in an isolated adapter. The SQLite
integration test verifies a gift is held until a reviewer attests the buyer,
then awards the buyer once and does not grant again on replay. The full focused
run passed 32 tests, no failures/errors/skips (Roundtable 3291/3292), evidence
`operations/donor-network-verification-20261031/glorious-service-focused.log`.
The service is not wired to a live scheduler or verified scan; a boolean input
alone does not prove scan completeness. Reviewer authorization and evidence
validation, MySQL/MariaDB concurrency, runtime tests, PR and deployment remain.

## Restored Roundtable and scan evidence — 2026-11-01

The existing local Roundtable database and HTTP service were recovered; health
and configured identity were verified after the helper exited. No Minecraft
server was restarted. The payment award service now requires immutable scan
records created by the Tebex adapter after two matching strict scans, rather
than accepting a caller-supplied completeness boolean. This is evidence of
matching scans, not a transactional snapshot guarantee. Focused offline Maven
passed 33 tests with no failures/errors/skips (Roundtable 3301/3302), evidence
`operations/donor-network-verification-20261031/glorious-scan-focused.log`.
The live publisher lifecycle, authenticated review interface, real MariaDB
concurrency, actual LuckPerms acceptance, CI, review and PR remain unfinished.

## Publisher-cycle and review guards — 2026-11-01

Added an isolated publisher cycle that starts from the persisted activation
month, evaluates closed months in order, prevents overlapping scans, stops on
lease loss or unresolved awards, and permits a later tick after a scan failure.
The shared publisher can create a service fenced to its boot token and lease
epoch. Scan evidence is bound to the configured Tebex API key and timezone.
Review submission now rejects a hash unless the same post-close scan identifies
it as eligible in the requested month. Caller authorization and independent
payer verification are still required; no command is wired to this primitive.
The focused offline suite passed 37 tests, no failures/errors/skips, Roundtable
3315/3316, log `operations/donor-network-verification-20261031/glorious-review-guard-focused.log`.
These classes are not connected to Paper startup or live scheduling. Native
MariaDB concurrency, real LuckPerms/Paper integration, authenticated operator
workflow, complete verification, PR and activation remain open.

## Opt-in Paper hook and full local verification — 2026-11-01

The isolated source now connects the publisher cycle to successful official
refreshes when `glorious.live-enabled` is true, the backend is the shared
publisher and LuckPerms is available. Default is false. Added restricted payer
review commands, eligible-month/payment checks, durable reviewer evidence hashes,
and InnoDB schema instructions. Finalized months are reused during replay even
if later payment history changes; ambiguous grants still hold.

Full offline Maven test: 240 tests, zero failures/errors/skips; Roundtable
3330/3331 and `operations/donor-network-verification-20261031/glorious-full-offline.log`.
Static class-file comparison: all 20 referenced LuckPerms API method descriptors
from compiled `LuckPermsGloriousGrant` and `TestRuntime` were present in the
saved SMP `LuckPerms-Bukkit-5.5.85.jar`. This is not proof the saved JAR is
currently running or that Paper startup, runtime saves, or permission delivery
works. MariaDB concurrency, the real scan snapshot limitation, authorized review
workflow, uncertain-grant recovery, independent review/CI and PR are open.
No live schema, configuration, rank, server, or deployment was modified.

## MariaDB concurrency and uncertain recovery — 2026-11-01

A new disposable localhost MariaDB 11.8.3 fixture passed real InnoDB tests for
concurrent conflicting payer attestations, a single concurrent award claim,
uncertain state hold, stale publisher epoch, and the finalized-month review
fence. A second fresh fixture also verified concurrent uncertain-recovery
attestations permit exactly one audited confirmation. Both owned fixtures were
stopped and their loopback listeners were gone; no existing server or live data
was touched. Roundtable claims/releases: 3338/3339 and 3346/3347. Evidence:
`operations/donor-network-verification-20261031/glorious-mariadb-fixture-20261101/fixture.log`
and `operations/donor-network-verification-20261031/glorious-mariadb-recovery-fixture-20261101/fixture.log`.

An authorized reviewer may attest that an UNCERTAIN winner already has durable
permanent direct membership, recording reviewer UUID and evidence digest in an
atomic transaction. This neither checks LuckPerms nor changes a rank; false
attestations can falsely mark an award complete. GRANTING and absent memberships
remain held. Full offline Maven passed 241 tests, zero failures/errors/skips,
Roundtable 3340/3341, log `operations/donor-network-verification-20261031/glorious-recovery-full-offline.log`.
Real Paper/LuckPerms operation, authenticated command behavior in Paper, exact
production schema/version migration, Tebex buyer evidence and complete-snapshot
limits, independent code review, CI, PR and activation remain unverified.

## Glorious PR review remediation — 2026-11-01

The isolated PR6 fix accepts audited confirmation of interrupted GRANTING as well
as UNCERTAIN after independent verification of durable membership. Pre-write HELD
returns to READY, while uncertain writes do not retry. Strict award scans reject
missing, empty or malformed package metadata. The grant holds the publisher row
lock and revalidates database lease ownership after the user load and before the
save. Full offline Maven passed 251 tests, no failures, errors or skips (Roundtable
3456/3457, `operations/donor-network-verification-20261031/glorious-review-fixes-offline.log`).
This is not proof against connection loss during an external LuckPerms write;
native MariaDB concurrency/fault injection, actual Tebex payload compatibility,
Paper runtime and independent review remain open. No live servers were restarted.

The subsequent disposable native MariaDB disconnect fixture (3470/3471) killed
the locked connection at two explicit barriers and transferred lease ownership.
The pre-check disconnect stopped the synthetic write; the post-check disconnect
allowed the write to finish after takeover while the journal transaction failed.
This demonstrates the remaining race, not an atomic fix or real LuckPerms proof.
Official Tebex documentation illustrates numeric package IDs, but real store
payload completeness remains unverified. No production data was accessed.

At PR6 base `0bb6176565cfa0213f68944f49a757286e96aa76`, a new unmerged local
package passed 251 tests and a fresh isolated Paper 26.2 / saved LuckPerms 5.5.85
fixture passed synthetic permanent grant, replay, rank preservation and audited
recovery (3477/3478). The fixture-only JAR used standalone configuration and
did not exercise a publisher, live payment, or the MariaDB disconnect scenario.
The Paper fixture artifact SHA-256 was
`3f06c735190a7c586a17a16c063f91b591614a81a4cedc7ed90d472bda6baaa5`.
Evidence: `operations/donor-network-verification-20261031/glorious-paper-current-probe.log`
and `work/enthusia-dev-tools/runs/20261101T183531Z-1b754a391d/server.log`.

## Recovery, MariaDB and isolated Paper attempt — 2026-11-01

The full offline package passed 242 tests, zero failures/errors/skips; local
unmerged JAR SHA-256 `f0a98c6ed1cfd5d24a9da21ccdeb19003296e171cdafa22c283cdcd7b9a8a39c`.
A separate test-only JAR with fixture config overrides had SHA-256
`547b5eb9875f925a6384a9a86aca2083c36436b6f0c80e9953d20f7fdfac1c80`.
In fresh localhost Paper the donor sandbox started and explicitly held Glorious
when the shared publisher was not configured. The LuckPerms startup assertion
FAILED: its required runtime dependencies were absent and the fixture's offline
proxy refused downloads. The scenario was stopped after confirming that failure;
only its owned processes were terminated, and its port no longer listened.
This is not a passing Paper/LuckPerms integration test. Evidence:
`work/enthusia-dev-tools/runs/20261101T170454Z-712ae3bed8/server.log` and
`operations/donor-network-verification-20261031/glorious-final-local-package.log`.
Roundtable package/fixture claim 3361, release 3363.

The legacy runtime now rejects `glorious.live-enabled: true` instead of silently
ignoring it. Remaining: a vetted LuckPerms fixture with its dependencies available,
actual Paper permissions/grant testing, GRANTING recovery, manual review usability,
source snapshot limitations, independent review, CI, PR and activation.

## Activation boundary and isolated Paper proof — 2026-11-01

The configured publisher now attempts to persist the activation boundary before
starting either Tebex payment or exclusion lookups. An unsuccessful activation
attempt is held and does not block the existing public refresh. The full offline
suite passed 245 tests, zero failures/errors/skips, including a database-backed
regression showing activation survives a failed Tebex fetch and later service
creation (Roundtable 3407/3408; `operations/donor-network-verification-20261031/glorious-activation-db-full-offline.log`).

Earlier isolated Paper 26.2 + saved LuckPerms 5.5.85 synthetic tests passed:
LuckPerms loaded checksum-verified libraries; the Glorious adapter saved an
isolated synthetic membership, returned already-present on replay, preserved
existing permissions/primary group, and held on shutdown. SQLite audited
recovery confirmation made no rank change. The fixture predates the activation
sequencing change and does not prove publisher scheduling or live behavior.
Evidence: `operations/donor-network-verification-20261031/GLORIOUS-PAPER-PROBE-20261101.md`.
Real Tebex payer verification and complete-snapshot limits, Paper publisher
integration, GRANTING investigation, CI, independent review, PR and production
activation remain open. No existing server was restarted.

## Pending-payment finalization guard — 2026-11-01

A month with any Tebex payment still marked pending is held before a winner or
no-winner decision can be journaled; otherwise a later settlement could change
the winner. The conservative hold also applies to pending payments that might
later be excluded. Once all such payments reach terminal status, the usual
source, currency and independently verified-payer checks still apply. The
full offline Maven suite passed 246 tests, zero failures/errors/skips, including
pending-month no-decision and outside-month regressions (Roundtable 3419/3420;
`operations/donor-network-verification-20261031/glorious-pending-full-offline.log`).
The public `/donors glorious` response now reports availability rather than
claiming the implementation is disconnected when the publisher is active.
Prior native Paper/LuckPerms and MariaDB probes predate these final changes.

## Donor head queue - test.18

- Canonical main fetched at 3c50f93486464dc8b90dd04345ee0101cdcd1254;
  isolated codex/donor-head-emojis branch, independent of unmerged PR #3.
- Initial queue tests failed compilation before policy types existed. Later a
  classloader test reproduced absent-LuckPerms startup failure; it passes after
  separating the optional permission adapter. No historical red/green claim.
- Final Java 25 clean verify: 225 tests, zero failures/errors/skips; 20 new tests
  cover official/fake gating, UUID proof, permission retry, restart adoption,
  glyph/alias collisions, unchanged generated pack, corrupt files, failed skins,
  shutdown, concurrent operator edit, legacy hat composition and dimension limits.
- Velocity clean verify passed with unchanged proxy source/version (test.16).
- Actual TEST LuckPerms 5.5.87 SHA256:
  09d07b68965717976d2bab2f8d10436676f7c68d90bf6d24628cc0e5228bf406.
  All 123 compile API descriptors across 14 relevant interfaces are available.
- Local UNMERGED test.18 backend SHA256:
  dcba76384892967285faa0a9ebc26c25ca986b62d3a7451e604abce727ee62f6.
- Separate authorized TEST operation: 147 existing pack owners each granted only
  their own enthusia.donorhead.UUID node in server=test, all console-confirmed.
  These are cosmetic grants to the prior icon roster, not proof of paid ranks.
- No project-local EARS/state helper exists. Spec/tasks/tests provide the scoped
  SPEAR evidence; no automatic validator pass is claimed.
- Feature remains disabled by default and not activated on TEST or production.
  Names cannot bind this store's offline UUIDs automatically; verified player
  bindings and later approved startup are required. No restart or pack reload
  occurred during permission grants or feature work. Player acceptance pending.

## Official donor name reconciliation

- For public donor presentation, key verified names by the payment UUID. Do not change payment rows, totals, rank order, timestamps, source status, or permissions.
- Update when the same UUID is observed on the server. In parallel, a bounded off-thread Mojang UUID lookup can resolve names of offline Java accounts. An invalid/mismatched response retains the prior presentation, and a late response does not undo a newer observation. Do not look up ownership by a reused historical name.
- Apply the same snapshot to the monthly and all-time boards, public directory, profiles, and donor placeholders. Ambiguous name-only profile lookups must not pick a different donor; UUID lookup stays available.

Verification: Maven verify passed (255 passed, one skipped). Synthetic fixtures prove same-UUID rename, preservation across payment refreshes, stale observations, reused names, malformed profiles and UUID mismatches. No server activation or live payment/name lookup was exercised.

## December 27 2026 automatic monthly Glorious

- Reconciled draft fd1f83a with main b4a6938. The official monthly Minecraft account supersedes the earlier payer-review plan. See docs/glorious-live.md.
- Red before implementation. JdbcAwardJournalTest expected AWARDED at $30 without review and got HELD. The publisher stopped on an earlier hold, rescanned completed months and reported SAVED after lease loss.
- Green with offline Maven clean verify and a disposable MariaDB 11.4.5 on loopback. 381 tests passed, zero failed or skipped. The SQLite leaderboard and award winner agreed on split payments, exclusions and a lifetime tie. LuckPerms was mocked.
- MariaDbLeaseLossProbe verified pre-write rejection and no replay by a successor before or after the delayed external write. A database lock cannot cancel an already initiated external save. Inspect durable membership before confirming an ambiguous award.
- Review covered immutable source/month claims, exact UUID targeting, date boundaries, configuration defaults and preservation of other ranks. No live payments, permission changes, server changes or restarts. Isolated Paper/LuckPerms and store mapping checks remain before activation.

## December 27 publisher integration follow-up

- Red. The intercepted award HTTP requests used the production constant even on a loopback client. A clean isolated Paper publisher also failed to acquire its lease because DriverManager found no suitable MariaDB driver despite Paper loading the library.
- Use the injected loopback endpoint for both test scans. Production still uses the fixed Tebex HTTPS endpoint. Open shared projection and award connections directly with the plugin's MariaDB driver.
- Green. Offline clean verify with MariaDB 11.4.5 passed 382 tests with zero skips. The disconnect probe again prevented duplicate grants across takeover.
- Local Paper 26.4.1 build 90, LuckPerms 5.5.95 and an isolated MariaDB database with the documented schema passed together. A local probe injected a synthetic loopback client and explicitly triggered the publisher refresh with an earlier activation boundary. Three payments ($19 + $11 vs $29.99) produced the expected permanent global Glorious while preserving Founder. Two refreshes made four payment requests (two display reads and two matching scans). The console status command returned AWARDED and the correct UUID.
- The disposable fixture then simulated UNCERTAIN for that saved membership. The wrong UUID failed confirmation. The correct UUID produced exactly one audited recovery. An earlier two-boot SQLite probe on 58b1d32 observed AWARDED with one grant and ALREADY_RECORDED with zero on the second boot.
- Limits. These probes did not wait for a real calendar boundary, use live store credentials or test a production rollout. Validate store identity mapping and completeness before activation. A disconnect cannot cancel an in-flight external save.

## December 27 award boundary regression checks

- Reviewed against draft head 56b5624 and main b4a6938. The award uses the same
  payment eligibility and monthly ordering as the official leaderboard. Both
  attribute the payment to its Tebex player UUID, including gifts. The award
  rebuilds the closed month from verified history through its configured close.
- Red evidence in boundary-red.log. The strict scan accepted an abbreviated or
  nil UUID, the grant adapter accepted a different loaded account, and a changed
  READY winner interrupted processing of the next month.
- Green evidence in boundary-green.log. All 24 focused tests passed. Invalid
  UUIDs now fail the award scan, an inconsistent LuckPerms user is held before
  mutation, and a late correction holds the conflicting month while later months
  remain eligible for processing. The existing winner stays immutable.
- Offline Maven clean verify with MariaDB 11.4.5 passed all 385 tests, with zero
  failures or skips. The lease disconnect probe confirmed that a durable claim
  prevents a second grant attempt after takeover. A save already in flight can
  still complete after disconnect. Local evidence is under the D: glorious job.
- The Velocity relay passed local clean verify. A Paper 26.4.1 and LuckPerms
  5.5.95 loopback test used the real scheduler, a synthetic HTTP fixture and
  disposable MariaDB. The first one-minute poll before simulated UTC close
  recorded no award. The next poll and two matching scans granted permanent
  global Glorious to the UUID credited for $19 plus an $11 gift, preserving
  Founder and the primary group. A later poll with a higher corrected total
  for the other UUID preserved the original award. The database contained
  exactly one November award and no historical award. The initial fixture
  held safely when the test clock froze before scan completion. The corrected
  fixture used an advancing clock after the boundary. See scheduled-paper.log.
- GitHub's Java 21 and Java 25 checks passed on code commit 2ee80a9. The live
  award flag remains off by default. Store-side mapping and activation are
  outside this draft verification.

## PR 6 — delayed LuckPerms save recovery

- Requirement and plan. Preserve the claimed winner across publisher failure.
  Read durable membership before acknowledging an interrupted save. Recheck
  ownership and the claim under the journal lock. Never repeat a grant.
- Red on 789ef57. A cached, unsaved membership counted as present and a
  delayed durable save remained unresolved. Both regressions failed in
  `save-red.log`. After the change all 19 focused tests passed in `save-green.log`.
- Offline clean verify passed 388 tests with zero skips or failures. The
  Velocity relay build also passed. MariaDB 11.4.5 rejected the disconnected
  publisher before writing and allowed one simulated in-flight completion
  after takeover. The former owner, a wrong UUID and duplicate acknowledgement
  failed. The successor finalized once without another grant.
- Separate loopback Paper 26.4.1 and LuckPerms 5.5.95 probe with synthetic
  payments and a disposable donor database. A storage search found the saved
  winner and rejected an unsaved node on the gift buyer. Resetting the fixture
  decision to UNCERTAIN and refreshing with a fresh cycle restored AWARDED for
  November only. One permanent global Glorious node, Founder and the primary
  group were preserved. See `save-storage-paper.log`, `save-suite.log` and
  `save-relay.log` under the glorious job outputs.
- Review. These separate probes cover takeover and storage recovery. They do
  not simulate a network partition during an actual shared LuckPerms backend
  save. Validate the intended backend and store mapping before enablement.
  No production access, deployment or change to the disabled default.

## PR 6 — shared SQL storage and identity preflight

Tested 5404b96 with two isolated Paper 26.4.1 build 90 processes, LuckPerms
5.5.95, MariaDB 11.4.5 and SQL messaging on loopback. The goal was to verify
both fresh reads and updates to an already loaded user without touching live
ranks. Each run used a new database and synthetic UUID.

- Fresh read. The first server saved Founder and awarded Glorious through
  the adapter. The second started afterwards, returned ALREADY_PRESENT and
  confirmed the permanent global membership through storage search.
- Loaded user. The reader loaded Founder before the award and verified the
  absence of Glorious in storage. The writer then granted Glorious. The same
  cached user gained the node before an explicit reload. Both instances
  verified durable membership. Direct SQL counts after each run were one
  Founder and one Glorious for the fixture UUID.
- 25 focused leaderboard, placeholder, journal and permission tests and 14
  payment parser, completeness and pagination tests passed with zero skips.
  Job 20261227-012926-glorious-c0e85b14 contains shared-check.py and
  warm-check.py in work, with shared/warm writer and reader logs,
  preflight.log and store-parse.log in outputs.
- This validates a shared MariaDB setup. It does not identify the production
  backend, prove live gift attribution, or test a production payment. No
  deployment or enablement. See glorious-live.md for the read-only checks.

## PR 6 — verified Minecraft target for Glorious

- Read-only observations. The live publisher, Hub and proxy shared a MySQL
  destination, prefix, SQL messaging and direct Glorious membership sample.
  A gift lookup confirmed the official board credited the store customer while
  the package went to another player. Both leading store UUIDs resolved to
  unknown LuckPerms users. Matching display names returned different UUIDs.
  No private identifiers or inferred bindings were imported.
- Plan. Select the official leader using existing payment rules, resolve one
  source-specific reviewed link, pin both UUIDs, recheck under the lease and
  mapping locks, then verify the target in LuckPerms before any node change.
- Red. Before implementation an unmapped winner was awarded, an unknown
  account saved and a stale reverse index saved (mapping-red.log). A separate
  revoked-link test reached the save before the locked recheck was implemented
  (mapping-revoke-red.log).
- Green. Offline clean verify passed 395 tests with zero skips, including
  malformed and self-approved links, changed READY and interrupted claims,
  conflicting names, missing identity and no runner-up fallback. MariaDB
  disconnect checks and the Velocity relay build passed (mapping-final.log,
  mapping-relay.log).
- Isolated Paper 26.4.1 and LuckPerms 5.5.95 with MariaDB journal, distinct
  synthetic store and Minecraft UUIDs, $19 plus an $11 gift. The linked
  Minecraft account alone received Glorious. Founder and primary group stayed
  intact. The stored pair survived uncertain-save recovery (mapping-paper.log).
  Two isolated instances sharing MariaDB also held an unknown UUID before
  registration, then propagated the verified membership to a loaded reader.
  SQL counted one Founder and one Glorious (mapped-writer.log, mapped-reader.log).
  Evidence is in job 20261227-012926-glorious-c0e85b14.
- Review. The database reviewer is trusted to verify ownership and retain
  evidence. No automated ownership challenge is provided. The test database
  differs from production MySQL. No live schema, binding, rank, deployment or
  restart changes. Keep awards disabled until provisioning and link review.

## PR 6 — activation schema checks

- Requirement. Do not start the award clock against an incomplete schema.
  Check the runtime tables under the publisher lease before first activation.
  The historical payer review API is outside the leaderboard award path.
  Its table is omitted from new provisioning. Existing tables are untouched.
- Red. On 16ba861 three tests unexpectedly activated with a missing recovery
  table, a legacy award missing the store identity or no unique reverse
  account link. See activation-red.log.
- Green. All 17 journal tests passed. Offline clean verify passed 398 tests
  with zero skips. The relay build passed. The MariaDB disconnect fixture
  rejected incomplete provisioning, accepted the four runtime tables without
  a payer review table and passed all three takeover checks. Isolated Paper
  and LuckPerms passed the mapped UUID and uncertain recovery rehearsal with
  one eligible monthly award and zero historical grants.
- Provisioning. A disposable MariaDB rehearsal rejected wrong database and
  source targets and preserved existing rows on repeat. The three approved
  empty tables were created alongside the existing mapping table. Readback
  confirmed InnoDB, expected columns and primary keys, zero Glorious rows,
  all original tables and an active publisher lease. The new plugin was not
  deployed. No live account links, activation, rank changes or restarts.
- Review. Reconcile ownership independently before approving links. Verify
  reviewer and publisher permission separation and real feed completeness
  before activation. No real payment calls. Evidence under the glorious job
  outputs includes activation-suite.log, activation-relay.log,
  activation-paper.log and glorious-three-readback.txt.

## PR 6 — offline approval signatures

- Requirement. Allow independent approval without relying on provider-created
  database roles. Verify the exact reviewed link outside the database before
  making a grant. Keep live awards disabled by default.
- Red. A syntactically valid SQL row alone passed the old journal check on
  1235264 (signature-red.log). Green. 19 journal tests passed, including
  missing, malformed and swapped signatures and changed source, reviewer,
  target and evidence. Full offline clean verify passed 400 tests without
  failures or skips. The relay build and MariaDB takeover probe also passed.
- Rehearsal. Compiled the offline signing tool for Java 21. A disposable
  PKCS12 key signed synthetic data through its signing method. With a broad
  database account and separate public files, isolated Paper 26.4.1 and
  LuckPerms 5.5.95 verified the mapped account at $30 including gift credit,
  preserved Founder and recovered the interrupted award without replay.
  No historical grant. See signature-suite.log, signature-relay.log and
  signed-paper.log in the glorious test job. The interactive reviewer prompt
  was not part of the synthetic test.
- Limits. Files must be trusted separately from the database. Signatures
  establish reviewer approval only. They neither prove account control by
  themselves nor protect the entire journal from a privileged database writer.
  No real key, link, support request, permissions change, deployment or restart.

## December 27, 2026 — read-only payment feed rehearsal

- Goal. Reproduce the current official monthly standings with the publisher's
  filters and verify the provisional decision without invoking a grant.
- Red. The strict parser rejected Declined. After accepting that known status,
  older non-USD payments still held an uncontested USD leader. Synthetic
  regressions reproduced both failures in feed-red.log and feed-rank-red.log.
- Changes. Retain declined rows for completeness without giving them credit.
  Determine the qualifying monthly leaders before consulting lifetime amounts.
  Hold for foreign currency in the month or in a tied leader's required history.
  Unknown statuses and missing metadata still fail closed.
- Green. All 14 focused tests passed. Offline clean verify passed 403 tests
  with zero skips against a disposable MariaDB instance. Lease disconnect
  recovery and the relay build passed (feed-suite.log and feed-relay.log).
- Read-only check at 08:41 UTC. The draft client resolved all configured
  exclusions and found each in the feed. Two complete matching scans passed.
  The first two store UUIDs and amounts matched the SMP placeholders from
  the 08:32 UTC refresh. The provisional decision matched first place.
  This was a comparison of standings, not a proof of ownership, individual
  gift delivery or a post-close result. No payment bodies or secrets in the
  evidence. No server change, activation, claim or live rank write.
- Isolated signed-link rehearsal passed on Paper with LuckPerms and MariaDB.
  The mapped account received one simulated award, storage recovery passed
  and no earlier month was awarded (feed-signed.log).
