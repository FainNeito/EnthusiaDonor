package com.enthusia.donors.glorious;

import com.enthusia.donors.config.DonorsConfig;
import com.enthusia.donors.model.PaymentRecord;
import com.enthusia.donors.storage.DonorRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.*;

/** Reconstruct the official board as of month close, using its Minecraft account even for gifts. */
public final class LeaderboardAward {
    private LeaderboardAward() {}

    public static MonthlyWinner.Decision decide(YearMonth month, List<PaymentRecord> payments,
                                                 DonorsConfig config, Set<String> exclusions, BigDecimal minimum) {
        if (minimum.compareTo(new BigDecimal("30.00")) < 0 || minimum.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Glorious requires at least $30.00");
        Instant start = month.atDay(1).atStartOfDay(config.timezone()).toInstant();
        Instant end = month.plusMonths(1).atDay(1).atStartOfDay(config.timezone()).toInstant();
        Map<UUID, BigDecimal> monthly = new HashMap<>();
        Map<UUID, BigDecimal> lifetime = new HashMap<>();
        Set<String> seen = new HashSet<>();
        for (PaymentRecord p : payments) {
            if (p.createdAt() == null || p.paymentIdHash() == null || p.paymentIdHash().isBlank()
                    || !seen.add(p.paymentIdHash().toLowerCase(Locale.ROOT))) return MonthlyWinner.Decision.hold();
            if (!p.createdAt().isBefore(end)) continue;
            boolean inMonth = !p.createdAt().isBefore(start);
            if (p.status() == null || p.amount() == null || p.packageIds() == null
                    || (inMonth && p.status().trim().equalsIgnoreCase("pending"))) return MonthlyWinner.Decision.hold();
            if (!DonorRepository.isCountable(p.amount(), p.status(), p.refundedOrChargeback(), p.manualPayment(),
                    new HashSet<>(p.packageIds()), p.paymentIdHash(), exclusions, config)) continue;
            if (p.playerUuid() == null || !"USD".equalsIgnoreCase(p.currency()) || p.amount().signum() < 0
                    || p.amount().stripTrailingZeros().scale() > 2) return MonthlyWinner.Decision.hold();
            lifetime.merge(p.playerUuid(), p.amount(), BigDecimal::add);
            if (inMonth) monthly.merge(p.playerUuid(), p.amount(), BigDecimal::add);
        }
        UUID top = monthly.keySet().stream()
                .min(DonorRepository.<UUID>monthlyOrder(monthly::get, lifetime::get, id -> id)).orElse(null);
        if (top == null || monthly.get(top).compareTo(minimum) < 0) return MonthlyWinner.Decision.none();
        return new MonthlyWinner.Decision(MonthlyWinner.Status.WINNER, top, monthly.get(top));
    }
}
