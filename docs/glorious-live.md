# Automatic Glorious monthly award

## Decision and scope, December 27

Grant permanent global Glorious to the official monthly leaderboard’s first Minecraft UUID
when its total reaches at least $30.00 at calendar close in the configured timezone.
Include gifts exactly where the leaderboard credits them. Never substitute a buyer,
name match, runner-up or staff-selected UUID. Older payer review records have no
effect. The status and uncertain-save confirmation commands cannot change the winner.

## Execution

1. Persist the activation time on the shared publisher before fetching. The activation
   month is the first eligible month. No earlier month is backfilled.
2. After a successful official refresh, require two matching complete post-close
   Tebex scans. Use the board’s package, status, manual and payment exclusions,
   then order by month total descending, lifetime through close descending and
   Java UUID order ascending. The last key makes otherwise identical totals stable.
3. A pending payment in the month, missing required scan data, duplicate payment,
   unsupported counted currency or sub-cent amount holds the decision. A closed
   month below the minimum records no winner. Held months remain independent.
4. Durably claim the source and month before saving the winner’s permanent direct
   group. Preserve all other memberships and the primary group. An existing permanent
   global membership counts as fulfilled. Conflicting temporary or contextual nodes
   require investigation. No runner-up is awarded.
5. Cache finished months only for the current publisher cycle. On takeover, read
   durable decisions before attempting any grant. Check unresolved saves against LuckPerms storage.

## Rollout and recovery

Keep live awards disabled until the publisher, store UUID mapping, payment shape,
configured timezone, USD totals, exclusions and LuckPerms group have been checked
on an isolated server. Use donor-network publisher mode and a minimum of 30.00.
Readers do not grant. Test with a synthetic month and isolated permissions storage.
Do not enable while any legacy draft decision or in-flight save is unresolved.

`glorious.live-enabled` defaults to false. Before activation, provision and
review the four InnoDB tables in `glorious-schema.sql`, verify backup and
permissions, and perform separate Paper/LuckPerms and MariaDB concurrency tests.
For an `UNCERTAIN` or interrupted `GRANTING` decision, check
`/edonors glorious status <yyyy-mm>` for the recorded winner UUID. On the next
eligible refresh with a stable scan, the publisher searches LuckPerms storage
for direct `group.glorious` nodes. It requires exactly one positive, permanent,
context-free inheritance node for that UUID. A loaded user's cached membership
alone is insufficient. The publisher rechecks its lease and matches the source,
month, UUID and original state in the update to `AWARDED`. Recovery never adds
a node or calls save again.

If storage is unavailable, absent or conflicting, investigate before intervening.
Check the shared permissions store and allow outstanding saves to settle. Leave
unproven membership on hold. For manual recovery only, independently verify the
exact permanent global membership, retain evidence and use
`/edonors glorious confirm <yyyy-mm> <winner-uuid> <evidence-sha256> rank-verified`.
The command records the reviewer and decision together. It relies on human
attestation and makes no rank change.

## Disconnect behavior and rollout limits

A connection loss can still allow a previously submitted LuckPerms save to
finish after takeover. The two stores cannot commit atomically. Recovery checks
the resulting membership and prevents replay of the monthly grant. It cannot
prove which writer created the node. All publishers must share authoritative
LuckPerms storage. Verify storage search behavior and cross-server visibility
on the intended backend before activation. See `src/test/fixtures/MariaDbLeaseLossProbe.java`
and the isolated storage results in verification.md.

Two matching scans cannot guarantee a transactionally consistent Tebex snapshot.
Verify real store package metadata separately from the
[Tebex payment examples](https://docs.tebex.io/plugin/endpoints/payments).

## Award identity and late corrections

Tebex must supply a full, nonzero UUID, with or without hyphens. The publisher
verifies that LuckPerms loaded the same UUID before touching its memberships.
When verified data changes the winner after a READY claim, that month remains
held for review and the recorded UUID remains intact. Later months continue
independently. A finalized award is durable across subsequent refreshes.

The scheduled loopback test passed across a simulated UTC month boundary with
Paper, LuckPerms and MariaDB. It exercised gift attribution, the $30 threshold,
preservation of Founder and late data after finalization. See verification.md
for the evidence and limits. Deployment status is draft PR only.

## Read-only acceptance before enabling awards

1. On the publisher and another live server, compare LuckPerms storage type,
   user and group storage destinations, table prefix, split storage settings
   and messaging health. Compare locally without recording credentials.
   Confirm the global glorious group exists and an existing direct permanent
   member has the same UUID and membership on both. A matching group name
   alone cannot establish shared storage.
2. Check the official publisher's source, most recent successful refresh,
   configured timezone, manual and package exclusions and currency. Compare
   `%enthusiadonors_monthly_top_1_uuid%` and
   `%enthusiadonors_monthly_top_1_amount_raw%` with the official store data
   for the same time window. Treat a current month comparison as provisional.
3. For an ordinary purchase and a known gift, compare the store's credited
   Minecraft player UUID to the official ledger. Check package IDs, payment
   date, status, exclusions and USD amount. For gifts use the leaderboard's
   credited UUID even when the payer differs. Check the completeness of the
   paged source separately. A display name or dashboard total cannot establish
   the plugin feed's UUID or pagination. Leave awards off if evidence is missing.

The two-instance MariaDB and SQL messaging rehearsal passed on 5404b96.
These live checks remain separate from that result.
