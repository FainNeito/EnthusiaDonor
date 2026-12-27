import com.enthusia.donors.glorious.*;
import java.sql.*;
import com.enthusia.donors.infrastructure.glorious.PublisherAwardJournal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Disposable loopback fixture; never points at a real donor database. */
public final class MariaDbLeaseLossProbe {
    static String url;
    static Connection open() throws SQLException {return DriverManager.getConnection(url,"root","");}
    static void check(boolean value,String message) {if(!value)throw new AssertionError(message);}
    static void await(CountDownLatch latch) {try {if(!latch.await(15,TimeUnit.SECONDS))throw new AssertionError("barrier timeout");}catch(InterruptedException ex){Thread.currentThread().interrupt();throw new IllegalStateException(ex);}}
    public static void main(String[] args) throws Exception {
        int port=Integer.parseInt(args[0]);
        url="jdbc:mariadb://127.0.0.1:"+port+"/mysql?connectTimeout=3000&socketTimeout=5000";
        try(Connection c=open();Statement s=c.createStatement()) {
            s.execute("CREATE DATABASE lease_fault_fixture");s.execute("USE lease_fault_fixture");
            s.execute("CREATE TABLE enthusiadonors_test_projection(source_id VARCHAR(64) PRIMARY KEY,revision BIGINT NOT NULL,owner_token VARCHAR(64),lease_until BIGINT NOT NULL,lease_epoch BIGINT NOT NULL) ENGINE=InnoDB");
            s.execute("CREATE TABLE enthusiadonors_glorious_control(source_id VARCHAR(64) PRIMARY KEY,activated_at BIGINT NOT NULL,timezone VARCHAR(80) NOT NULL) ENGINE=InnoDB");
            s.execute("CREATE TABLE enthusiadonors_glorious_awards(source_id VARCHAR(64) NOT NULL,month_key CHAR(7) NOT NULL,store_uuid CHAR(36),winner_uuid CHAR(36),state VARCHAR(16) NOT NULL,PRIMARY KEY(source_id,month_key)) ENGINE=InnoDB");
            s.execute("INSERT INTO enthusiadonors_test_projection VALUES('fixture',1,'owner',CAST(UNIX_TIMESTAMP(CURRENT_TIMESTAMP(3))*1000 AS SIGNED)+120000,1)");
        }
        url=url.replace("/mysql?","/lease_fault_fixture?");
        var store=UUID.randomUUID();
        var account=UUID.randomUUID();
        var signer=UUID.randomUUID();
        var folder=java.nio.file.Files.createTempDirectory("glorious-approval");
        var keys=java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        var sig=java.security.Signature.getInstance("Ed25519");
        sig.initSign(keys.getPrivate());
        sig.update(("glorious-account-v1\nfixture\n"+store+"\n"+account+"\n"+signer+"\n"+"a".repeat(64)+"\n")
                .getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        java.nio.file.Files.writeString(folder.resolve("reviewer.pub"), signer+" "+Base64.getEncoder().encodeToString(keys.getPublic().getEncoded()));
        java.nio.file.Files.writeString(folder.resolve(store+".sig"), Base64.getEncoder().encodeToString(sig.sign()));
        try(Connection c=open();Statement s=c.createStatement()) {
            s.execute("CREATE TABLE enthusiadonors_glorious_accounts(source_id VARCHAR(64),store_uuid CHAR(36),minecraft_uuid CHAR(36),reviewer_uuid CHAR(36),evidence_digest CHAR(64),PRIMARY KEY(source_id,store_uuid),UNIQUE(source_id,minecraft_uuid)) ENGINE=InnoDB");
            s.execute("INSERT INTO enthusiadonors_glorious_accounts VALUES('fixture','"+store+"','"+account+"','"+signer+"','"+"a".repeat(64)+"')");
        }
        AtomicLong connId=new AtomicLong();
        JdbcAwardJournal journal=new JdbcAwardJournal(()->{Connection c=open();try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT CONNECTION_ID()")){r.next();connId.set(r.getLong(1));}return c;},JdbcAwardJournal.Dialect.MARIADB,"fixture",AccountApprovals.load(folder));
        try {
            journal.activate("owner",1,ZoneOffset.UTC);
            throw new AssertionError("incomplete schema activated");
        } catch (SQLException expected) { }
        try (Connection c=open(); Statement s=c.createStatement()) {
            try (var rows=s.executeQuery("SELECT COUNT(*) FROM enthusiadonors_glorious_control")) {
                check(rows.next() && rows.getInt(1)==0,"partial schema started activation clock");
            }
            s.execute("CREATE TABLE enthusiadonors_glorious_recoveries(source_id VARCHAR(64),month_key CHAR(7),winner_uuid CHAR(36),reviewer_uuid CHAR(36),evidence_digest CHAR(64),resolved_at BIGINT,PRIMARY KEY(source_id,month_key)) ENGINE=InnoDB");
            s.executeUpdate("INSERT INTO enthusiadonors_glorious_control VALUES('fixture',1577836800000,'Z')");
        }
        check(journal.activate("owner",1,ZoneOffset.UTC).activatedAt().toEpochMilli()==1577836800000L,
                "valid schema lost activation boundary");
        System.out.println("PASS: incomplete schema held and four runtime tables accepted without payer reviews");
        var pool=Executors.newSingleThreadExecutor();
        try {
            var entered=new CountDownLatch(1);var resume=new CountDownLatch(1);var external=new AtomicInteger();
            final var enteredFirst=entered;final var resumeFirst=resume;
            Future<?> call=pool.submit(()->{try {journal.guardedGrant("owner",1,store,account,(id,valid)->{enteredFirst.countDown();await(resumeFirst);if(!valid.getAsBoolean())return AwardCoordinator.GrantResult.HELD;external.incrementAndGet();return AwardCoordinator.GrantResult.SAVED;});} catch(SQLException expected) { }});
            check(entered.await(10,TimeUnit.SECONDS),"guard did not enter");long killed=connId.get();
            try(Connection c=open();Statement s=c.createStatement()) {s.execute("KILL CONNECTION "+killed);s.executeUpdate("UPDATE enthusiadonors_test_projection SET owner_token='new',lease_epoch=2 WHERE source_id='fixture'");}
            resume.countDown();call.get(15,TimeUnit.SECONDS);check(external.get()==0,"lost lease changed external rank before recheck");
            System.out.println("PASS: disconnected lease is rejected before external write after lookup");

            try(Connection c=open();Statement s=c.createStatement()) {s.executeUpdate("UPDATE enthusiadonors_test_projection SET owner_token='owner',lease_epoch=3 WHERE source_id='fixture'");}
            entered=new CountDownLatch(1);resume=new CountDownLatch(1);final var checked=entered;final var continueWrite=resume;
            var month=YearMonth.of(2020,1);
            var winner=new MonthlyWinner.Decision(MonthlyWinner.Status.WINNER,account,new java.math.BigDecimal("30"));
            var decision=journal.decide("owner",3,ZoneOffset.UTC,AwardDecision.winner(month,account));
            check(journal.transition("owner",3,month,AwardDecision.State.READY,AwardDecision.State.GRANTING),"claim failed");
            Future<?> ambiguous=pool.submit(()->{try {journal.guardedGrant("owner",3,store,account,(id,valid)->{check(valid.getAsBoolean(),"lease check failed");checked.countDown();await(continueWrite);external.incrementAndGet();return AwardCoordinator.GrantResult.SAVED;});throw new AssertionError("lost DB transaction unexpectedly committed");}catch(SQLException expected) { }});
            check(entered.await(10,TimeUnit.SECONDS),"prewrite barrier timeout");killed=connId.get();
            try(Connection c=open();Statement s=c.createStatement()) {s.execute("KILL CONNECTION "+killed);s.executeUpdate("UPDATE enthusiadonors_test_projection SET owner_token='new',lease_epoch=4 WHERE source_id='fixture'");}
            var successor=new AwardCoordinator(new PublisherAwardJournal(journal,"new",4,ZoneOffset.UTC),
                    id->{external.incrementAndGet();return AwardCoordinator.GrantResult.SAVED;});
            check(successor.process(month,winner)==AwardCoordinator.Result.UNCERTAIN,"takeover replayed in-flight award");
            resume.countDown();ambiguous.get(15,TimeUnit.SECONDS);check(external.get()==1,"fixture failed to demonstrate delayed external write");
            check(successor.process(month,winner)==AwardCoordinator.Result.UNCERTAIN,"takeover replayed delayed save");
            check(external.get()==1 && journal.findDecision("new",4,month).orElseThrow().winner().equals(account),"winner changed or repeated");
            System.out.println("PASS: durable claim prevents second grant across takeover before and after delayed save");
            var claim=journal.findDecision("new",4,month).orElseThrow();
            try {
                journal.acknowledgeStoredMembership("owner",3,claim);
                throw new AssertionError("former publisher acknowledged a save");
            } catch (SQLException expected) { }
            var wrong=new AwardDecision(month,UUID.randomUUID(),claim.state());
            check(!journal.acknowledgeStoredMembership("new",4,wrong),"wrong account accepted");
            check(journal.acknowledgeStoredMembership("new",4,claim),"save not acknowledged");
            check(!journal.acknowledgeStoredMembership("new",4,claim),"duplicate acknowledgement");
            check(successor.process(month,winner)==AwardCoordinator.Result.ALREADY_RECORDED && external.get()==1,
                    "confirmed save replayed");
            System.out.println("PASS: successor alone acknowledges the exact delayed claim once without replay");
        } finally {pool.shutdownNow();}
    }
}
