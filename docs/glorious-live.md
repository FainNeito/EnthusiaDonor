# Automatic Glorious monthly award

## Decision and scope, December 27

Grant permanent global Glorious to the verified Minecraft account linked to the official monthly leader
when its total reaches at least $30.00 at calendar close in the configured timezone.
Include gifts exactly where the leaderboard credits them. Never infer a target from a name, gift recipient or runner-up. Older payer review records have no
effect. The status and uncertain-save confirmation commands cannot change the winner.

## Execution

1. Persist the activation time on the shared publisher before fetching. The activation
   month is the first eligible month. No earlier month is backfilled.
2. After a successful official refresh, require two matching complete post-close
   Tebex scans. Use the board’s package, status, manual and payment exclusions,
   then order by month total descending, lifetime through close descending and
   Java UUID order ascending. The last key makes otherwise identical totals stable.
3. A pending payment in the month, missing required scan data, duplicate payment,
   unknown status or counted sub-cent amount holds the decision. Declined
   payments stay in both scans and never add credit. Any counted non-USD payment
   in the award month holds the decision. Earlier non-USD payments require a
   hold only when a qualifying first-place tie needs lifetime totals for an
   affected account. No currency conversion is attempted. A closed
   month below the minimum records no winner. Held months remain independent.
4. Durably claim the source and month before saving the winner’s permanent direct
   group. Preserve all other memberships and the primary group. An existing permanent
   global membership counts as fulfilled. Conflicting temporary or contextual nodes
   require investigation. No runner-up is awarded.
5. Cache finished months only for the current publisher cycle. On takeover, read
   durable decisions before attempting any grant. Check unresolved saves against LuckPerms storage.

## Verified account links

Rank payments by the credited store UUID before resolving any Minecraft account.
Even identical UUIDs require a reviewed link. A trusted reviewer independently verifies ownership and signs each link.
The publisher needs a matching signature outside SQL even when the database
user has permission to modify the table.

1. Obtain an authenticated link between the exact credited store account and
   the server's authenticated Minecraft UUID. For example, verify the same
   single-use challenge in an authenticated store account and an authenticated
   network session. A display name, skin, gift delivery command or name lookup
   alone is insufficient. Use the UUID the network sees for linked Bedrock users.
2. Independently review the two identities and retain the evidence privately.
   Sign the finalized record as described below. An authorized operator can then insert the exact signed values with bound parameters.

   ```sql
   INSERT INTO enthusiadonors_glorious_accounts
       (source_id, store_uuid, minecraft_uuid, reviewer_uuid, evidence_digest)
   VALUES (?, ?, ?, ?, ?)
   ```

   Use the publisher source, canonical lowercase hyphenated nonzero UUIDs,
   an independent reviewer's UUID and the lowercase SHA-256 digest of the
   evidence. The digest is an audit reference. The signed digest binds the reviewed record to both account IDs. Never upsert or auto-import name matches.
3. Keep both uniqueness constraints. The publisher checks the link again under
   lock during the grant. LuckPerms must resolve the target UUID to a known
   name, resolve that name back to the target, and load the same user. If an
   unlinked leader wins, the month stays open for another eligible scan and
   status can show no decision. A changed link cannot redirect a READY claim.
   Recovery only checks the Minecraft UUID recorded at the original attempt.

For an older draft database keep awards disabled, back up the journal, create
the accounts table from `glorious-schema.sql` and add nullable `store_uuid CHAR(36)`
to `enthusiadonors_glorious_awards`. Reconcile any existing winner rows against
independent evidence first. Missing identity pairs fail closed. Never copy legacy
winner IDs into both fields by assumption or discard a claim to retry a grant.

## Reviewer signatures without database administration

Use a private directory on the independent reviewer's computer, outside the
checkout and server. Keep the private key, password and evidence off Bloom.
Use Java 21 or later. Generate one encrypted keystore per reviewer once,
retaining a secure backup. Enter a strong password at the prompt.

```text
keytool -genkeypair -alias glorious -keyalg Ed25519 -storetype PKCS12 -keystore reviewer.p12 -dname "CN=Glorious Reviewer"
```

For each completed review run the tool from the private directory. Substitute
the actual path to the tool and the identifiers. Verify the displayed source,
UUIDs and evidence hash before typing VERIFIED. Use the final record, never a
pending review template. The signer hashes the file and relies on the human
reviewer for its contents.

```text
java /path/to/ops/SignGlorious.java approve reviewer.p12 <reviewer-uuid> <source-id> <store-uuid> <minecraft-uuid> <final-record>
```

The tool prints the five SQL parameters and creates two public verification
files under `glorious-approvals`. Install only `reviewer.pub` and the applicable
`<store-uuid>.sig` files in `plugins/EnthusiaDonors/glorious-approvals/` on each
publisher. Verify the public key with the reviewer through a trusted channel.
Restrict writes to that directory independently of database access. Use one
pinned reviewer UUID and public key across publishers. Missing or invalid
reviewer configuration prevents startup of the award cycle. Each link is
verified during selection and under the lease before calling LuckPerms.
The signature covers the version, publisher source, both UUIDs, reviewer UUID
and evidence digest. No extra SQL column or database grant is needed.

To revoke a pending link, withdraw its signature on every publisher before
the next attempt. For key rotation, pause awards, investigate outstanding
claims, re-sign valid records with the new key and replace the pinned file
on every publisher before starting new cycles. Keys are loaded at cycle
initialization. A replacement signature cannot redirect a claimed month.
Removing a signature cannot cancel an in-flight save or remove an existing
rank. Do not restore a withdrawn signature from an older backup.

Prefer restricted SQL roles where available. This independent signature
check prevents a database writer alone from authorizing a fabricated account
pair. It cannot prevent a privileged SQL writer from deleting history or
blocking awards, or defend against someone controlling the plugin or its
trusted files. Preserve backups and review unexpected journal changes.

## Rollout and recovery

Keep live awards disabled until the publisher, store UUID mapping, payment shape,
configured timezone, USD totals, exclusions and LuckPerms group have been checked
on an isolated server. Use donor-network publisher mode and a minimum of 30.00.
Readers do not grant. Test with a synthetic month and isolated permissions storage.
Do not enable while any legacy draft decision or in-flight save is unresolved.

`glorious.live-enabled` defaults to false. Before activation, provision and
review the four runtime tables in `glorious-schema.sql` (control, accounts,
awards and recoveries). The legacy payer review table is unused by this flow.
Keep any existing historical records intact. Verify backups and permissions
and run isolated Paper/LuckPerms and MariaDB concurrency tests.

Before writing the activation boundary the publisher checks the four runtime
tables for required columns and unique keys. On MariaDB it requires InnoDB
for these tables and the existing publisher projection. A failed check holds
initialization without advancing the activation clock. No tables are created
by the plugin. This check does not establish write privileges or verify the
accuracy of existing account links.

For an `UNCERTAIN` or interrupted `GRANTING` decision, check
`/edonors glorious status <yyyy-mm>` for the store UUID and the Minecraft winner UUID. Use the latter for confirmation. On the next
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
verifies that LuckPerms loaded the linked Minecraft UUID before touching its memberships.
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
