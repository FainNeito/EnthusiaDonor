package com.enthusia.donors.glorious;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.enthusia.donors.infrastructure.glorious.GloriousAwardService;
import com.enthusia.donors.infrastructure.glorious.GloriousActivationSequencer;
import com.enthusia.donors.tebex.AwardScanFixture;
import java.nio.file.Path;
import java.sql.*;
import java.time.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JdbcAwardJournalTest {
    @TempDir Path folder;
    private static final ZoneId UTC=ZoneId.of("UTC");
    private Connection open() throws SQLException { return DriverManager.getConnection("jdbc:sqlite:"+folder.resolve("awards.db")); }
    private final UUID signer = UUID.randomUUID();
    private java.security.KeyPair keys;
    private AccountApprovals approvals;

    private void setup() throws Exception {
        keys = java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        java.nio.file.Files.writeString(folder.resolve("reviewer.pub"), signer + " "
                + java.util.Base64.getEncoder().encodeToString(keys.getPublic().getEncoded()));
        approvals = AccountApprovals.load(folder);
        try(Connection c=open();Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE enthusiadonors_test_projection(source_id TEXT PRIMARY KEY,revision INTEGER NOT NULL,owner_token TEXT,lease_until INTEGER,lease_epoch INTEGER)");
            s.executeUpdate("CREATE TABLE enthusiadonors_glorious_accounts(source_id TEXT,store_uuid TEXT,minecraft_uuid TEXT,reviewer_uuid TEXT,evidence_digest TEXT,PRIMARY KEY(source_id,store_uuid),UNIQUE(source_id,minecraft_uuid))");
            s.executeUpdate("CREATE TABLE enthusiadonors_glorious_control(source_id TEXT PRIMARY KEY,activated_at INTEGER NOT NULL,timezone TEXT NOT NULL)");
            s.executeUpdate("CREATE TABLE enthusiadonors_glorious_awards(source_id TEXT NOT NULL,month_key TEXT NOT NULL,store_uuid TEXT,winner_uuid TEXT,state TEXT NOT NULL,PRIMARY KEY(source_id,month_key))");
            s.executeUpdate("CREATE TABLE enthusiadonors_glorious_payer_reviews(source_id TEXT NOT NULL,month_key TEXT NOT NULL,payment_hash TEXT NOT NULL,payer_uuid TEXT NOT NULL,reviewer_uuid TEXT NOT NULL,evidence_digest TEXT NOT NULL,reviewed_at INTEGER NOT NULL,PRIMARY KEY(source_id,payment_hash))");
            s.executeUpdate("CREATE TABLE enthusiadonors_glorious_recoveries(source_id TEXT NOT NULL,month_key TEXT NOT NULL,winner_uuid TEXT NOT NULL,reviewer_uuid TEXT NOT NULL,evidence_digest TEXT NOT NULL,resolved_at INTEGER NOT NULL,PRIMARY KEY(source_id,month_key))");
        }
        try(Connection c=open();PreparedStatement p=c.prepareStatement("INSERT INTO enthusiadonors_test_projection VALUES ('test',1,'owner',?,7)")) {
            p.setLong(1,System.currentTimeMillis()+120_000);p.executeUpdate();
        }
    }
    private void link(UUID store, UUID player) throws Exception {
        try (var c = open(); var p = c.prepareStatement("INSERT INTO enthusiadonors_glorious_accounts VALUES ('test',?,?,?,?)")) {
            p.setString(1, store.toString());
            p.setString(2, player.toString());
            p.setString(3, signer.toString());
            p.setString(4, "a".repeat(64));
            p.executeUpdate();
        }
        var sig = java.security.Signature.getInstance("Ed25519");
        sig.initSign(keys.getPrivate());
        sig.update(("glorious-account-v1\ntest\n" + store + "\n" + player + "\n" + signer
                + "\n" + "a".repeat(64) + "\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        java.nio.file.Files.writeString(folder.resolve(store + ".sig"), java.util.Base64.getEncoder().encodeToString(sig.sign()));
    }
    private void seedActivation(Instant activation) throws SQLException {
        try(Connection c=open();PreparedStatement p=c.prepareStatement("INSERT INTO enthusiadonors_glorious_control VALUES ('test',?,'UTC')")) {p.setLong(1,activation.toEpochMilli());p.executeUpdate();}
    }
    @Test void activationIsPersistentAndOldMonthsCannotBeBackfilled() throws Exception {
        setup();var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        var first=journal.activate("owner",7,UTC);assertEquals(first,journal.activate("owner",7,UTC));
        assertThrows(SQLException.class,()->journal.activate("owner",7,ZoneId.of("America/Chicago")));
        assertThrows(SQLException.class,()->journal.decide("owner",7,UTC,AwardDecision.noWinner(YearMonth.now(UTC).minusMonths(1))));
        assertThrows(SQLException.class,()->journal.activate("other",7,UTC));
    }
    @Test void activationSurvivesFailedTebexFetchAndSubsequentRestart() throws Exception {
        setup();var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        var first=new java.util.concurrent.atomic.AtomicReference<ActivationBoundary>();
        var refresh=GloriousActivationSequencer.beforeFetch(Runnable::run,()->{
            try {first.set(journal.activate("owner",7,UTC));}catch(SQLException error){throw new IllegalStateException(error);}
        },()->java.util.concurrent.CompletableFuture.<String>failedFuture(new IllegalStateException("Tebex unavailable")));
        assertThrows(java.util.concurrent.CompletionException.class,refresh::join);assertNotNull(first.get());
        var restarted=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        assertEquals(first.get(),restarted.activate("owner",7,UTC));
        assertThrows(SQLException.class,()->restarted.decide("owner",7,UTC,AwardDecision.noWinner(YearMonth.from(first.get().activatedAt().atZone(UTC)).minusMonths(1))));
    }
    @Test void finalizationAndClaimAreUniqueAndFenced() throws Exception {
        setup();YearMonth previous=YearMonth.now(ZoneOffset.UTC).minusMonths(1);
        seedActivation(previous.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant());
        var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        UUID winner=UUID.fromString("00000000-0000-0000-0000-000000000001");
        var award=AwardDecision.winner(previous,winner);
        assertEquals(award,journal.decide("owner",7,UTC,award));
        assertEquals(award,journal.decide("owner",7,UTC,award));
        assertThrows(SQLException.class,()->journal.decide("owner",7,UTC,AwardDecision.winner(previous,UUID.randomUUID())));
        assertThrows(SQLException.class,()->journal.transition("owner",8,previous,AwardDecision.State.READY,AwardDecision.State.GRANTING));
        assertTrue(journal.transition("owner",7,previous,AwardDecision.State.READY,AwardDecision.State.GRANTING));
        assertFalse(journal.transition("owner",7,previous,AwardDecision.State.READY,AwardDecision.State.GRANTING));
        assertTrue(journal.transition("owner",7,previous,AwardDecision.State.GRANTING,AwardDecision.State.UNCERTAIN));
        assertFalse(journal.transition("owner",7,previous,AwardDecision.State.GRANTING,AwardDecision.State.AWARDED));
    }
    @Test void reviewsAreAuditedIdempotentAndCannotOverwriteOrCrossMonths() throws Exception {
        setup(); var month=YearMonth.now(UTC).minusMonths(1);
        seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        var payer=UUID.randomUUID();var reviewer=UUID.randomUUID();String payment="a".repeat(64), evidence="b".repeat(64);
        assertThrows(SQLException.class,()->journal.recordPayerReview("other",7,month,payment,payer,reviewer,evidence));
        assertThrows(IllegalArgumentException.class,()->journal.recordPayerReview("owner",7,month,"bad",payer,reviewer,evidence));
        journal.recordPayerReview("owner",7,month,payment,payer,reviewer,evidence);
        journal.recordPayerReview("owner",7,month,payment,payer,reviewer,evidence);
        assertEquals(java.util.Map.of(payment,payer),journal.reviewedPayers("owner",7,month));
        assertTrue(journal.reviewedPayers("owner",7,month.minusMonths(1)).isEmpty());
        assertThrows(SQLException.class,()->journal.recordPayerReview("owner",7,month,payment,UUID.randomUUID(),reviewer,evidence));
        assertThrows(SQLException.class,()->journal.recordPayerReview("owner",7,month.minusMonths(1),payment,payer,reviewer,evidence));
        journal.decide("owner",7,UTC,AwardDecision.noWinner(month));
        assertThrows(SQLException.class,()->journal.recordPayerReview("owner",7,month,"c".repeat(64),payer,reviewer,evidence));
        try(Connection c=open();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT reviewer_uuid,evidence_digest,reviewed_at FROM enthusiadonors_glorious_payer_reviews")) {
            assertTrue(r.next());assertEquals(reviewer.toString(),r.getString(1));assertEquals(evidence,r.getString(2));assertTrue(r.getLong(3)>0);assertFalse(r.next());
        }
    }
    @Test void serviceGrantsLeaderboardAccountOnceWithoutBuyerReview() throws Exception {
        setup();var month=YearMonth.now(UTC).minusMonths(1);
        var date=month.atDay(2).atStartOfDay(UTC).toInstant();seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);
        var payer=UUID.randomUUID();var recipient=UUID.randomUUID();var reviewer=UUID.randomUUID();String payment="a".repeat(64);
        link(recipient, recipient);
        int[] grants={0};var service=GloriousAwardService.start(journal,"owner",7,UTC,(player, valid)->{assertEquals(recipient,player);grants[0]++;return AwardCoordinator.GrantResult.SAVED;});
        var config=new com.enthusia.donors.config.DonorsConfig("test",10,10,3,1000,"tebex_payments_only",false,true,true,true,
                java.util.Set.of(),java.util.Set.of(),java.util.Set.of(),java.util.Set.of(),UTC,"$",true,10,"None","$0","-",true,false,
                Path.of("unused"),false,"","","","","","","",false,true,false,12);
        var record=new com.enthusia.donors.model.PaymentRecord(payment,recipient,"Recipient",new java.math.BigDecimal("30"),"USD","Complete",date,false,false,java.util.List.of(1),date);
        Instant scan=Instant.now().minusSeconds(1), now=Instant.now();
        var unsettled=new com.enthusia.donors.model.PaymentRecord(payment,recipient,"Recipient",new java.math.BigDecimal("30"),"USD","Pending",date,false,false,java.util.List.of(1),date);
        var unsettledScan=AwardScanFixture.create(scan,scan,java.util.List.of(unsettled));
        assertEquals(AwardCoordinator.Result.HELD,service.evaluate(month,now,unsettledScan,config,java.util.Set.of(),new java.math.BigDecimal("30")));
        assertTrue(journal.findDecision("owner",7,month).isEmpty());
        assertThrows(IllegalArgumentException.class,()->service.evaluate(month,now,AwardScanFixture.fromSource(scan,scan,java.util.List.of(record),"wrong"),config,java.util.Set.of(),new java.math.BigDecimal("30")));
        assertEquals(0,grants[0]);
        var scanEvidence=AwardScanFixture.create(scan,scan,java.util.List.of(record));
        var awarded=service.evaluate(month,now,scanEvidence,config,java.util.Set.of(),new java.math.BigDecimal("30"));
        assertEquals(AwardCoordinator.Result.AWARDED,awarded);assertEquals(1,grants[0]);
        assertEquals(AwardCoordinator.Result.ALREADY_RECORDED,service.evaluate(month,now,scanEvidence,config,java.util.Set.of(),new java.math.BigDecimal("30")));
        var laterScan=AwardScanFixture.create(scan,scan,java.util.List.of());
        assertEquals(AwardCoordinator.Result.ALREADY_RECORDED,service.evaluate(month,now,laterScan,config,java.util.Set.of(),new java.math.BigDecimal("30")));
        assertEquals(1,grants[0]);
    }
    @Test void uncertainRecoveryRequiresExactWinnerAndRecordsReviewerWithoutGranting() throws Exception {
        setup();var month=YearMonth.now(UTC).minusMonths(1);seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);UUID winner=UUID.randomUUID(),reviewer=UUID.randomUUID();
        journal.decide("owner",7,UTC,AwardDecision.winner(month,winner));
        assertThrows(SQLException.class,()->journal.confirmUncertain("owner",7,month,winner,reviewer,"b".repeat(64)));
        assertTrue(journal.transition("owner",7,month,AwardDecision.State.READY,AwardDecision.State.GRANTING));
        assertTrue(journal.transition("owner",7,month,AwardDecision.State.GRANTING,AwardDecision.State.UNCERTAIN));
        assertThrows(SQLException.class,()->journal.confirmUncertain("owner",8,month,winner,reviewer,"b".repeat(64)));
        assertThrows(SQLException.class,()->journal.confirmUncertain("owner",7,month,UUID.randomUUID(),reviewer,"b".repeat(64)));
        assertTrue(journal.confirmUncertain("owner",7,month,winner,reviewer,"b".repeat(64)));
        assertEquals(AwardDecision.State.AWARDED,journal.findDecision("owner",7,month).orElseThrow().state());
        assertThrows(SQLException.class,()->journal.confirmUncertain("owner",7,month,winner,reviewer,"b".repeat(64)));
        try(Connection c=open();Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT reviewer_uuid,evidence_digest FROM enthusiadonors_glorious_recoveries")) {
            assertTrue(r.next());assertEquals(reviewer.toString(),r.getString(1));assertEquals("b".repeat(64),r.getString(2));assertFalse(r.next());
        }
    }
    @Test void interruptedGrantCanBeConfirmedWithEvidenceWithoutGranting() throws Exception {
        setup();var month=YearMonth.now(UTC).minusMonths(1);seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);var winner=UUID.randomUUID();
        journal.decide("owner",7,UTC,AwardDecision.winner(month,winner));
        assertTrue(journal.transition("owner",7,month,AwardDecision.State.READY,AwardDecision.State.GRANTING));
        assertThrows(SQLException.class,()->journal.confirmUncertain("owner",7,month,UUID.randomUUID(),UUID.randomUUID(),"a".repeat(64)));
        assertTrue(journal.confirmUncertain("owner",7,month,winner,UUID.randomUUID(),"a".repeat(64)));
        assertEquals(AwardDecision.State.AWARDED,journal.findDecision("owner",7,month).orElseThrow().state());
    }
    @Test void guardedGrantChecksDatabaseLeaseBeforeCallingAdapter() throws Exception {
        setup();var journal=new JdbcAwardJournal(this::open,JdbcAwardJournal.Dialect.SQLITE,"test", approvals);var calls=new java.util.concurrent.atomic.AtomicInteger();
        assertThrows(SQLException.class,()->journal.guardedGrant("owner",8,UUID.randomUUID(),UUID.randomUUID(),(player,valid)->{calls.incrementAndGet();return AwardCoordinator.GrantResult.SAVED;}));
        assertEquals(0,calls.get());
        UUID store = UUID.randomUUID(), target = UUID.randomUUID();
        link(store, target);
        assertEquals(AwardCoordinator.GrantResult.HELD,journal.guardedGrant("owner",7,store,target,(player,valid)->{
            assertTrue(valid.getAsBoolean());calls.incrementAndGet();return AwardCoordinator.GrantResult.HELD;
        }));
        assertEquals(1,calls.get());
    }
    @Test void changedReadyWinnerHoldsOnlyItsMonthAcrossPublisherTicks() throws Exception {
        setup();
        var first = YearMonth.now(UTC).minusMonths(2);
        var next = first.plusMonths(1);
        seedActivation(first.atDay(1).atStartOfDay(UTC).toInstant());
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        UUID original = UUID.randomUUID(), late = UUID.randomUUID(), winner = UUID.randomUUID();
        link(winner, winner);
        journal.decide("owner", 7, UTC, AwardDecision.winner(first, original));
        var grants = new java.util.ArrayList<UUID>();
        var service = GloriousAwardService.start(journal, "owner", 7, UTC, (player, valid) -> {
            grants.add(player);
            return AwardCoordinator.GrantResult.SAVED;
        });
        var config = org.mockito.Mockito.mock(com.enthusia.donors.config.DonorsConfig.class);
        org.mockito.Mockito.when(config.timezone()).thenReturn(UTC);
        org.mockito.Mockito.when(config.tebexApiKey()).thenReturn("test");
        var now = Instant.now();
        var minimum = new java.math.BigDecimal("30");
        var scan = AwardScanFixture.create(now, now, java.util.List.of(
                payment(first, original, "a", "30"), payment(first, late, "b", "31"),
                payment(next, winner, "c", "30")));
        try (var cycle = new com.enthusia.donors.infrastructure.glorious.GloriousPublisherCycle(
                service.boundary(), () -> true, () -> java.util.concurrent.CompletableFuture.completedFuture(scan),
                (month, time, evidence) -> service.evaluate(month, time, evidence, config, java.util.Set.of(), minimum),
                Runnable::run, Clock.fixed(now, UTC))) {
            for (int i = 0; i < 2; i++)
                assertEquals(com.enthusia.donors.infrastructure.glorious.GloriousPublisherCycle.Result.HELD, cycle.tick().join());
        }
        assertEquals(AwardDecision.winner(first, original), service.status(first).orElseThrow());
        assertEquals(java.util.List.of(winner), grants);
    }
    private static com.enthusia.donors.model.PaymentRecord payment(YearMonth month, UUID id, String hash, String amount) {
        var date = month.atDay(2).atStartOfDay(UTC).toInstant();
        return new com.enthusia.donors.model.PaymentRecord(hash.repeat(64), id, "Recipient",
                new java.math.BigDecimal(amount), "USD", "Complete", date, false, false, java.util.List.of(1), date);
    }

    @Test void delayedSaveResolvesOnlyForTheClaimedWinnerWithoutAnotherWrite() throws Exception {
        setup();
        var month = YearMonth.now(UTC).minusMonths(1);
        seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        var winner = UUID.randomUUID();
        journal.decide("owner", 7, UTC, AwardDecision.winner(month, winner));
        assertTrue(journal.transition("owner", 7, month, AwardDecision.State.READY, AwardDecision.State.GRANTING));
        var stored = new java.util.concurrent.atomic.AtomicReference<UUID>();
        var service = GloriousAwardService.start(journal, "owner", 7, UTC, (id, valid) -> fail("replayed grant"),
                id -> id.equals(stored.get()));
        var config = org.mockito.Mockito.mock(com.enthusia.donors.config.DonorsConfig.class);
        org.mockito.Mockito.when(config.timezone()).thenReturn(UTC);
        org.mockito.Mockito.when(config.tebexApiKey()).thenReturn("test");
        var now = Instant.now();
        var scan = AwardScanFixture.create(now, now, java.util.List.of(payment(month, winner, "a", "30")));
        var minimum = new java.math.BigDecimal("30");
        assertEquals(AwardCoordinator.Result.UNCERTAIN, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        stored.set(winner);
        assertEquals(AwardCoordinator.Result.AWARDED, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertEquals(AwardCoordinator.Result.ALREADY_RECORDED, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertEquals(AwardDecision.State.AWARDED, service.status(month).orElseThrow().state());
    }

    @Test void unmappedLeaderCannotGrantToStoreUuidOrRunnerUp() throws Exception {
        setup();
        var month = YearMonth.now(UTC).minusMonths(1);
        seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        UUID store = UUID.randomUUID(), runner = UUID.randomUUID(), player = UUID.randomUUID();
        var grants = new java.util.ArrayList<UUID>();
        var service = GloriousAwardService.start(journal, "owner", 7, UTC, (id, valid) -> {
            grants.add(id);
            return AwardCoordinator.GrantResult.SAVED;
        });
        var config = org.mockito.Mockito.mock(com.enthusia.donors.config.DonorsConfig.class);
        org.mockito.Mockito.when(config.timezone()).thenReturn(UTC);
        org.mockito.Mockito.when(config.tebexApiKey()).thenReturn("test");
        var now = Instant.now();
        var scan = AwardScanFixture.create(now, now, java.util.List.of(
                payment(month, store, "a", "36"), payment(month, runner, "b", "30")));
        var minimum = new java.math.BigDecimal("30");
        assertEquals(AwardCoordinator.Result.HELD, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertTrue(grants.isEmpty());
        assertTrue(service.status(month).isEmpty());
        link(runner, runner);
        assertEquals(AwardCoordinator.Result.HELD, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        link(store, player);
        assertThrows(SQLException.class, () -> link(UUID.randomUUID(), player));
        assertEquals(AwardCoordinator.Result.AWARDED, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        var claim = service.status(month).orElseThrow();
        assertEquals(store, claim.storeUuid());
        assertEquals(player, claim.winner());
        assertEquals(AwardCoordinator.Result.ALREADY_RECORDED, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertEquals(java.util.List.of(player), grants);
    }

    @Test void revokedLinkCannotReachExternalSave() throws Exception {
        setup();
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        UUID store = UUID.randomUUID(), target = UUID.randomUUID();
        link(store, target);
        assertEquals(target, journal.verifiedAccount("owner", 7, store).orElseThrow());
        try (var c = open(); var statement = c.createStatement()) {
            statement.executeUpdate("UPDATE enthusiadonors_glorious_accounts SET evidence_digest='invalid'");
        }
        assertEquals(AwardCoordinator.GrantResult.HELD, journal.guardedGrant("owner", 7, store, target,
                (id, valid) -> AwardCoordinator.GrantResult.SAVED));
    }

    @Test void changedLinkCannotRedirectReadyOrInterruptedAward() throws Exception {
        setup();
        var month = YearMonth.now(UTC).minusMonths(1);
        seedActivation(month.atDay(1).atStartOfDay(UTC).toInstant());
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        UUID store = UUID.randomUUID(), original = UUID.randomUUID(), replacement = UUID.randomUUID();
        var claim = new AwardDecision(month, original, AwardDecision.State.READY, store);
        journal.decide("owner", 7, UTC, claim);
        link(store, replacement);
        var service = GloriousAwardService.start(journal, "owner", 7, UTC,
                (id, valid) -> fail("redirected grant"), id -> {
                    assertEquals(original, id);
                    return true;
                });
        var config = org.mockito.Mockito.mock(com.enthusia.donors.config.DonorsConfig.class);
        org.mockito.Mockito.when(config.timezone()).thenReturn(UTC);
        org.mockito.Mockito.when(config.tebexApiKey()).thenReturn("test");
        var now = Instant.now();
        var scan = AwardScanFixture.create(now, now, java.util.List.of(payment(month, store, "a", "30")));
        var minimum = new java.math.BigDecimal("30");
        assertEquals(AwardCoordinator.Result.HELD, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertEquals(claim, service.status(month).orElseThrow());
        assertTrue(journal.transition("owner", 7, month, AwardDecision.State.READY, AwardDecision.State.GRANTING));
        assertEquals(AwardCoordinator.Result.AWARDED, service.evaluate(month, now, scan, config, java.util.Set.of(), minimum));
        assertEquals(claim.begin().confirmed(), service.status(month).orElseThrow());
    }

    @Test void malformedOrSelfApprovedLinksCannotAuthorizeAnAward() throws Exception {
        setup();
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        UUID store = UUID.randomUUID(), player = UUID.randomUUID();
        link(store, player);
        try (var c = open(); var statement = c.createStatement()) {
            for (String change : java.util.List.of("source_id='different'", "source_id='test',minecraft_uuid='1-2-3-4-5'",
                    "minecraft_uuid='00000000-0000-0000-0000-000000000000'",
                    "minecraft_uuid='" + player + "', reviewer_uuid='" + player + "'", "reviewer_uuid=store_uuid")) {
                statement.executeUpdate("UPDATE enthusiadonors_glorious_accounts SET " + change);
                assertTrue(journal.verifiedAccount("owner", 7, store).isEmpty());
            }
        }
    }

    @Test void missingRecoveryTableDoesNotStartActivationClock() throws Exception {
        setup();
        try (var c = open(); var s = c.createStatement()) {
            s.execute("DROP TABLE enthusiadonors_glorious_recoveries");
        }
        assertActivationRejected();
    }

    @Test void legacySingleIdentityAwardsCannotActivate() throws Exception {
        setup();
        try (var c = open(); var s = c.createStatement()) {
            s.execute("ALTER TABLE enthusiadonors_glorious_awards DROP COLUMN store_uuid");
        }
        assertActivationRejected();
    }

    @Test void missingReverseAccountUniquenessCannotActivate() throws Exception {
        setup();
        try (var c = open(); var s = c.createStatement()) {
            s.execute("DROP TABLE enthusiadonors_glorious_accounts");
            s.execute("CREATE TABLE enthusiadonors_glorious_accounts(source_id TEXT,store_uuid TEXT,minecraft_uuid TEXT,reviewer_uuid TEXT,evidence_digest TEXT,PRIMARY KEY(source_id,store_uuid))");
        }
        assertActivationRejected();
    }

    private void assertActivationRejected() throws SQLException {
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        assertThrows(SQLException.class, () -> journal.activate("owner", 7, UTC));
        try (var c = open(); var s = c.createStatement();
             var rows = s.executeQuery("SELECT COUNT(*) FROM enthusiadonors_glorious_control")) {
            assertTrue(rows.next());
            assertEquals(0, rows.getInt(1));
        }
    }

    @Test void databaseRowAloneCannotApproveAnAccount() throws Exception {
        setup();
        UUID store = UUID.randomUUID(), target = UUID.randomUUID();
        link(store, target);
        java.nio.file.Files.delete(folder.resolve(store + ".sig"));
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        assertTrue(journal.verifiedAccount("owner", 7, store).isEmpty());
        assertEquals(AwardCoordinator.GrantResult.HELD, journal.guardedGrant("owner", 7, store, target,
                (id, valid) -> fail("unsigned grant")));
    }

    @Test void validLookingRowEditsAndSwappedSignaturesFailClosed() throws Exception {
        setup();
        var store = UUID.randomUUID();
        var minecraft = UUID.randomUUID();
        link(store, minecraft);
        var journal = new JdbcAwardJournal(this::open, JdbcAwardJournal.Dialect.SQLITE, "test", approvals);
        assertEquals(minecraft, journal.verifiedAccount("owner", 7, store).orElseThrow());
        assertFalse(approvals.accepts("another", store, minecraft, signer, "a".repeat(64)));
        assertFalse(approvals.accepts("test", store, minecraft, UUID.randomUUID(), "a".repeat(64)));
        assertFalse(approvals.accepts("test", store, UUID.randomUUID(), signer, "a".repeat(64)));
        assertFalse(approvals.accepts("test", store, minecraft, signer, "b".repeat(64)));
        var other = UUID.randomUUID();
        link(other, UUID.randomUUID());
        var file = folder.resolve(store + ".sig");
        java.nio.file.Files.writeString(file, java.nio.file.Files.readString(folder.resolve(other + ".sig")));
        assertEquals(AwardCoordinator.GrantResult.HELD, journal.guardedGrant("owner", 7, store, minecraft,
                (id, valid) -> fail("swapped approval")));
        java.nio.file.Files.writeString(file, "invalid!");
        assertTrue(journal.verifiedAccount("owner", 7, store).isEmpty());
        java.nio.file.Files.delete(folder.resolve("reviewer.pub"));
        assertThrows(java.io.IOException.class, () -> AccountApprovals.load(folder));
    }
}
