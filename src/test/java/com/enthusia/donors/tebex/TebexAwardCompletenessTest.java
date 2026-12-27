package com.enthusia.donors.tebex;

import org.junit.jupiter.api.Test;
import java.util.logging.Logger;
import java.net.URI;
import java.net.http.*;
import java.util.concurrent.CompletableFuture;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class TebexAwardCompletenessTest {
    private final TebexClient client=new TebexClient(Logger.getAnonymousLogger());
    private static String page(String payment) {return "{\"data\":["+payment+"],\"current_page\":1,\"last_page\":1,\"total\":1,\"per_page\":25}";}
    private static final String COMPLETE="{\"id\":1,\"packages\":[{\"id\":123}],\"amount\":\"30.00\",\"status\":\"Complete\",\"date\":\"2026-10-01T00:00:00Z\",\"currency\":{\"iso_4217\":\"USD\"},\"player\":{\"uuid\":\"365bfa21803249ee9b634fe890c9d43f\",\"name\":\"Donor\"}}";
    @Test void missingOrMalformedPackageMetadataCannotBypassExclusions() {
        String packages="\"packages\":[{\"id\":123}],";
        for(String replacement:java.util.List.of("", "\"packages\":null,", "\"packages\":[],", "\"packages\":[{}],", "\"packages\":[\"bad\"],"))
            assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(COMPLETE.replace(packages,replacement))));
    }
    @Test void validPageCanBeUsedForFurtherAwardVerification() {
        assertEquals(1,client.parseAwardPayments(page(COMPLETE)).payments().size());
    }
    @Test void missingIdentityCannotBeSilentlyIgnoredForAnAward() {
        String missing=COMPLETE.replace("\"uuid\":\"365bfa21803249ee9b634fe890c9d43f\",","");
        assertTrue(client.parsePayments(page(missing)).payments().isEmpty());
        assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(missing)));
    }
    @Test void declinedPaymentsRemainInScanButCannotContributeToTheLeaderboard() {
        var rows = client.parseAwardPayments(page(COMPLETE.replace("Complete", "Declined"))).payments();
        assertEquals(1, rows.size());
        var row = rows.getFirst();
        assertEquals("Declined", row.status());
        var config = mock(com.enthusia.donors.config.DonorsConfig.class);
        when(config.timezone()).thenReturn(java.time.ZoneOffset.UTC);
        when(config.countRefundedPayments()).thenReturn(true);
        when(config.countChargebackPayments()).thenReturn(true);
        var decision = com.enthusia.donors.glorious.LeaderboardAward.decide(
                java.time.YearMonth.of(2026, 10), rows, config, java.util.Set.of(), new java.math.BigDecimal("30"));
        assertEquals(com.enthusia.donors.glorious.MonthlyWinner.Status.NO_WINNER, decision.status());
    }
    @Test void unknownStatusAndMissingCurrencyAreHeld() {
        assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(COMPLETE.replace("Complete","Mystery"))));
        assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(COMPLETE.replace("\"currency\":{\"iso_4217\":\"USD\"},",""))));
    }
    @Test void inconsistentPageCountsAreHeld() {
        assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(COMPLETE).replace("\"total\":1","\"total\":2")));
        assertThrows(TebexClient.TebexException.class,()->client.parseAwardPayments(page(COMPLETE).replace(",\"total\":1","")));
    }
    @Test void stableScanEvidenceHasImmutableRecordsAndValidTimeOrder() {
        var now=java.time.Instant.parse("2026-11-01T00:00:00Z");
        var payments=new java.util.ArrayList<>(client.parseAwardPayments(page(COMPLETE)).payments());
        var scan=new StableAwardScan(now,now,payments,"test");payments.clear();
        assertEquals(1,scan.payments().size());
        assertThrows(UnsupportedOperationException.class,()->scan.payments().clear());
        assertTrue(scan.belongsTo("test"));assertFalse(scan.belongsTo("other"));
        assertThrows(IllegalArgumentException.class,()->new StableAwardScan(now,now.minusSeconds(1),java.util.List.of(),"test"));
        assertFalse(java.lang.reflect.Modifier.isPublic(StableAwardScan.class.getDeclaredConstructors()[0].getModifiers()));
    }
    @Test void bothAwardScansStayOnTheConfiguredLoopbackFixture() {
        var endpoint = URI.create("http://127.0.0.1:12345/payments");
        var local = new TebexClient(Logger.getAnonymousLogger(), endpoint);
        var config = mock(com.enthusia.donors.config.DonorsConfig.class);
        when(config.tebexApiKey()).thenReturn("local-test");
        when(config.timeoutSeconds()).thenReturn(3);
        when(config.maxPages()).thenReturn(10);
        var http = mock(HttpClient.class);
        var builder = mock(HttpClient.Builder.class, RETURNS_SELF);
        when(builder.build()).thenReturn(http);
        @SuppressWarnings("unchecked") HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(page(COMPLETE));
        when(http.sendAsync(any(), org.mockito.ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
                .thenReturn(CompletableFuture.completedFuture(response));
        try (var factory = mockStatic(HttpClient.class)) {
            factory.when(HttpClient::newBuilder).thenReturn(builder);
            assertEquals(1, local.fetchVerifiedAwardPayments(config).join().payments().size());
        }
        verify(http,times(2)).sendAsync(argThat(req -> req.uri().equals(URI.create(endpoint+"?paged=1&page=1"))),any());
    }
    @Test void abbreviatedOrNilAccountCannotBecomeAnAwardTarget() {
        for (String id : java.util.List.of("1-2-3-4-5", "00000000000000000000000000000000")) {
            String body = page(COMPLETE.replace("365bfa21803249ee9b634fe890c9d43f", id));
            assertThrows(TebexClient.TebexException.class, () -> client.parseAwardPayments(body));
        }
    }
}
