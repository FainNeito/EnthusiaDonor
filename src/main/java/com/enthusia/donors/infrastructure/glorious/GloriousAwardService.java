package com.enthusia.donors.infrastructure.glorious;

import com.enthusia.donors.config.DonorsConfig;
import com.enthusia.donors.glorious.*;
import com.enthusia.donors.tebex.StableAwardScan;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.function.Predicate;

/** One publisher lease's award workflow. Call start at activation, before any month closes. */
public final class GloriousAwardService {
    private final JdbcAwardJournal journal;
    private final String token;
    private final long epoch;
    private final ActivationBoundary boundary;
    private final AwardCoordinator coordinator;
    private final Predicate<UUID> storedMembership;

    private GloriousAwardService(JdbcAwardJournal journal,String token,long epoch,ActivationBoundary boundary,
                                 AwardCoordinator.Grant grant, Predicate<UUID> storedMembership) {
        this.storedMembership = Objects.requireNonNull(storedMembership);
        this.journal=journal;this.token=token;this.epoch=epoch;this.boundary=boundary;
        this.coordinator=new AwardCoordinator(new PublisherAwardJournal(journal,token,epoch,boundary.timezone()),grant);
    }
    /** Persists the first activation boundary using database time and checks the active lease. */
    public static GloriousAwardService start(JdbcAwardJournal journal,String token,long epoch,ZoneId timezone,AwardCoordinator.Grant grant) throws Exception {
        return start(journal, token, epoch, timezone, grant, ignored -> false);
    }

    public static GloriousAwardService start(JdbcAwardJournal journal, String token, long epoch, ZoneId timezone,
                                             AwardCoordinator.Grant grant, Predicate<UUID> storedMembership) throws Exception {
        Objects.requireNonNull(journal);Objects.requireNonNull(grant);
        return new GloriousAwardService(journal,token,epoch,journal.activate(token,epoch,timezone),grant,storedMembership);
    }
    public ActivationBoundary boundary() {return boundary;}
    public Optional<AwardDecision> status(YearMonth month) throws Exception {return journal.findDecision(token,epoch,month);}
    /** Caller must independently verify durable permanent membership before attesting. */
    public void confirmUncertain(YearMonth month,UUID winner,UUID reviewer,String evidenceDigest) throws Exception {
        journal.confirmUncertain(token,epoch,month,winner,reviewer,evidenceDigest);
    }

    public AwardCoordinator.Result evaluate(YearMonth month,Instant now,StableAwardScan scan,
                            DonorsConfig config,Set<String> exclusions,BigDecimal minimum) throws Exception {
        checkSource(scan,config);
        Instant end=month.plusMonths(1).atDay(1).atStartOfDay(boundary.timezone()).toInstant();
        if (!boundary.mayFinalize(month,now) || scan.startedAt().isBefore(end)
                || scan.finishedAt().isBefore(scan.startedAt()) || scan.finishedAt().isAfter(now))
            return AwardCoordinator.Result.HELD;
        var existing=journal.findDecision(token,epoch,month);
        if(existing.isPresent()) {
            var state=existing.get().state();
            if(state==AwardDecision.State.AWARDED)return AwardCoordinator.Result.ALREADY_RECORDED;
            if(state==AwardDecision.State.NO_WINNER)return AwardCoordinator.Result.NO_WINNER;
            if (state == AwardDecision.State.GRANTING || state == AwardDecision.State.UNCERTAIN) {
                // Read outside the transaction. Recheck ownership and the immutable claim at commit.
                var claim = existing.get();
                if (storedMembership.test(claim.winner()) && journal.acknowledgeStoredMembership(token, epoch, claim))
                    return AwardCoordinator.Result.AWARDED;
                return AwardCoordinator.Result.UNCERTAIN;
            }
        }
        var decision = LeaderboardAward.decide(month, scan.payments(), config, exclusions, minimum);
        // A late correction cannot replace a READY claim or interrupt later months.
        if (existing.isPresent() && !Objects.equals(existing.get().winner(), decision.playerId()))
            return AwardCoordinator.Result.HELD;
        return coordinator.process(month, decision);
    }
    private void checkSource(StableAwardScan scan,DonorsConfig config) {
        Objects.requireNonNull(scan);Objects.requireNonNull(config);
        if(!scan.belongsTo(config.tebexApiKey()) || !boundary.timezone().equals(config.timezone()))
            throw new IllegalArgumentException("Award scan source or timezone does not match configuration");
    }
}
