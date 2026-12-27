package com.enthusia.donors.glorious;

import com.enthusia.donors.config.DonorsConfig;
import com.enthusia.donors.model.PaymentRecord;
import com.enthusia.donors.storage.DonorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class LeaderboardAwardTest {
    private static final YearMonth MONTH = YearMonth.of(2026,12);
    private static final ZoneId ZONE = ZoneId.of("America/New_York");
    private static final Instant START = MONTH.atDay(1).atStartOfDay(ZONE).toInstant();
    private static final Instant END = MONTH.plusMonths(1).atDay(1).atStartOfDay(ZONE).toInstant();
    private static final UUID A = new UUID(0,1), B = new UUID(0,2);
    private final DonorsConfig config = new DonorsConfig("test",10,10,3,1000,"tebex_payments_only",false,false,false,false,
            Set.of(),Set.of(),Set.of(),Set.of(),ZONE,"$",true,10,"None","$0","-",true,false,
            Path.of("unused"),false,"","","","","","","",false,true,false,12);
    private PaymentRecord payment(String key, UUID id, String value, Instant date) {
        return new PaymentRecord(key.repeat(64),id,"Player",new BigDecimal(value),"USD","Complete",date,false,false,List.of(1),END);
    }
    private MonthlyWinner.Decision decide(List<PaymentRecord> payments) {
        return LeaderboardAward.decide(MONTH,payments,config,Set.of("f".repeat(64)),new BigDecimal("30.00"));
    }
    @Test void matchesOfficialSqliteBoardIncludingLifetimeTieAndExclusions(@TempDir Path dir) throws Exception {
        var repo = new DonorRepository(dir,null);
        repo.init();
        var rows = List.of(payment("a",A,"30",START),payment("b",B,"15",START),
                payment("c",B,"15",END.minusSeconds(1)),payment("d",B,"1",START.minusSeconds(1)),
                payment("f",A,"200",START));
        repo.upsertPayments(rows);
        var leader = repo.rebuildTotals(config,Set.of("f".repeat(64)),END.minusSeconds(1))
                .stream().filter(d -> d.monthlyRank()==1).findFirst().orElseThrow();
        assertEquals(B,leader.uuid());
        assertEquals(leader.uuid(),decide(rows).playerId());
        assertEquals(A,decide(rows.subList(0,3).reversed()).playerId());
    }
    @Test void belowMinimumAndNewMonthAreExcluded() {
        assertEquals(MonthlyWinner.Status.NO_WINNER,decide(List.of(payment("a",A,"29.99",START),
                payment("b",A,"100",END),payment("c",B,"100",START.minusSeconds(1)))).status());
    }
    @Test void historicalCurrencyOnlyBlocksWhenNeededForFirstPlaceTie() {
        var old = new PaymentRecord("e".repeat(64), A, "Player", new BigDecimal("90"), "EUR",
                "Complete", START.minusSeconds(1), false, false, List.of(1), END);
        var first = payment("a", A, "30", START);
        var second = payment("b", B, "29", START);
        assertEquals(A, decide(List.of(old, first, second)).playerId());
        assertEquals(B, decide(List.of(first, old, payment("b", B, "31", START))).playerId());
        assertEquals(MonthlyWinner.Status.HOLD, decide(List.of(first, payment("b", B, "30.00", START), old)).status());
        assertEquals(MonthlyWinner.Status.NO_WINNER, decide(List.of(old, second)).status());
    }
    @Test void evenSmallForeignPaymentDuringMonthHoldsDecision() {
        var foreign = new PaymentRecord("e".repeat(64), B, "Player", BigDecimal.ONE, "EUR",
                "Complete", START, false, false, List.of(1), END);
        assertEquals(MonthlyWinner.Status.HOLD, decide(List.of(payment("a", A, "31", START), foreign)).status());
    }
    @Test void invalidRowsCannotAward() {
        var row = payment("a",A,"30",START);
        assertEquals(MonthlyWinner.Status.HOLD,decide(List.of(row,row)).status());
        assertEquals(MonthlyWinner.Status.HOLD,decide(List.of(payment("a",null,"31",START))).status());
        assertEquals(MonthlyWinner.Status.HOLD,decide(List.of(payment("a",A,"30.001",START))).status());
    }
}
