# Donor test-build placeholder repair

## Scope and evidence

The test.6 JAR shows raw `%enthusiadonors_*%` tokens on donor and kill/death holograms. Test.7 added PlaceholderAPI but incorrectly used simulated sandbox donors for public ranks. Test.8 adds a read-only Tebex payment path and an isolated local cache. Production R2 and LuckPerms write paths remain disconnected.

## EARS requirements

- When a public donor leaderboard, profile, or `enthusiadonors` donor placeholder is requested, the test build shall use only payments read from the official Tebex Plugin API and the existing counting policy; simulated sandbox purchases shall never affect those public values.
- When the official Tebex key is missing or the first fetch has not completed, public donor displays shall identify the source as unavailable/loading rather than present sandbox values as real donations.
- When a Tebex refresh fails after a valid refresh, public donor displays shall retain the last valid official snapshot with a stale/error status; an incomplete page set shall not replace it.
- When an operator uses `/edonors test` controls, test purchases, gifts, previews, and virtual month behavior shall remain isolated from official Tebex totals, public donor profiles, and R2/LuckPerms writes.
- When PlaceholderAPI is installed, the test plugin shall register a persistent `enthusiadonors` expansion after its sandbox snapshot is ready.
- When PlaceholderAPI is absent, the test plugin shall start without linking or loading PlaceholderAPI classes.
- When a display requests a documented donor placeholder, the expansion shall resolve it from the current immutable official Tebex snapshot, including all-time, monthly, player, count, and status fields.
- When a display requests a documented kill/death placeholder, the expansion shall resolve it from local Bukkit player statistics held in a separate test-only stat store.
- When a leaderboard position has no entry, the expansion shall provide the documented empty display values rather than leaving a raw placeholder token.
- When `privacy.show-amounts` is false, the expansion shall suppress formatted and raw monetary values.
- When the plugin reloads or shuts down, the expansion shall use current settings and release its runtime resources.
- When a real donor's GUI head is shown, the menu shall resolve the player profile texture without requiring broadcast skin-image download, then write the textured item back into the open inventory. Synthetic test identities may retain the neutral head.
- When Mojang's profile service is slow or unavailable, head and preview lookups shall time out within the configured bound, retain previously cached textures, and avoid Paper's `PlayerProfile.update()` path that emits authlib timeout traces. A first-time offline head may remain neutral until a texture can be fetched.
- When an official donor has a valid current Java username, the texture reader shall resolve that name with Mojang before trying the Tebex payment UUID; an operator shall be able to inspect the result without exposing payment data or API keys.

## Glorious monthly minimum

- When official award payment package metadata is missing, empty, or malformed, the award scan shall hold instead of bypassing package exclusions.
- When LuckPerms confirms no rank mutation was attempted, the award shall return to a retryable state; an uncertain save shall remain held.
- When an authorized reviewer verifies durable direct membership for an interrupted or uncertain grant, the system shall record the evidence and mark the award complete without changing a rank.
- While a grant is in progress, the publisher shall hold the database lease row lock and revalidate the lease after loading the user and before saving the membership.
- The monthly #1 donor must contribute at least the configured `glorious.minimum-monthly-donation` during that calendar month to earn Glorious. Default: $30.00; equality qualifies.
- Rank by the official leaderboard store UUID, including gifts as the board counts them. Sum only that month. Break ties by lifetime through close and then ascending UUID. Do not reassign gift credit.
- Before any live Glorious grant, require a one-to-one link signed by the pinned independent reviewer for this publisher source, verify the Minecraft UUID through LuckPerms and pin both identities to the monthly claim. Hold missing or conflicting links without selecting a runner-up.
- If the leader falls below the minimum, close the month without an award. Preserve existing permanent awards and separately labelled manual test previews.
- Reject negative, malformed, sub-cent, or overflowing configuration values. Read this policy from config.yml at startup; restart to apply changes.
- Apply the rule to both explicit test month closure and virtual-clock advancement. The opt-in live publisher enforces a $30.00 floor after calendar close.

## Publisher schema privileges

- When runtime.mode is absent or legacy, the plugin shall retain the original
  leaderboard/export/command runtime. Donor-network displays and announcements
  shall require explicit runtime.mode: donor-network.
- When runtime.mode is invalid, or real notifications/shared snapshots are
  configured in legacy mode, startup shall reject the incompatible configuration.

- When network.initialize-schema is false, the publisher shall register its
  source in pre-provisioned tables without issuing CREATE TABLE statements.
- When that option is absent or the legacy NetworkSettings constructor is used,
  the publisher shall preserve its existing automatic schema initialization.
- When publisher tables are missing and initialization is disabled, the publisher
  shall retain cached data and report initialization failure; it shall not silently
  create schema or claim readiness.

## Verification boundary

The optional missed-expiry reconciliation requirements and activation boundary
are in [devotee-reconciliation.md](devotee-reconciliation.md). Its real permission
adapter is disabled by default and is independent of sandbox commands.

The shared data contract is in [network-data.md](network-data.md). The signed Velocity announcement/outbox contract and delivery uncertainty policy are in [proxy-relay.md](proxy-relay.md). Both are opt-in test features; real Tebex event ingestion and payment-transaction announcements remain separate ledger work.

Unit tests prove value mapping, source separation, and empty/privacy behavior. A clean Maven build and JAR inspection prove compilation and packaging. A live Paper server with a configured Tebex key, PlaceholderAPI, and the hologram plugin is still needed to prove the official totals and player-visible replacement.

## Donation announcement details (2026-11-10)

- When an official payment includes package names, the announcement shall display those names without enabling Discord mentions.
- When the store URL is configured, the announcement shall retain the clickable store link.
- When gift or renewal identity is not established by authoritative payment data, the announcement shall not assert that identity.
- When an in-game donation announcement has package names, it shall show the purchase or renewal package text and retain full abbreviated text on hover.
- When rendering the in-game announcement dividers, the plugin shall use a shorter divider to reduce wrapping on typical chat widths; client-specific wrapping remains an acceptance check.

## Donor head source queue

See [head-emojis.md](head-emojis.md). New assets shall never trigger an automatic
resource-pack reload or download. Owner permissions shall be restricted to the
configured local LuckPerms server context, and inherited ranks shall not establish
purchase eligibility. Unverified identity mismatches shall remain pending.
