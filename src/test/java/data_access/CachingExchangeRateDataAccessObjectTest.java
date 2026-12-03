package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.ExchangeRate;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.convert_currency.ExchangeRateDataAccessInterface;
import use_case.convert_currency.ExchangeRateUnavailableException;

class CachingExchangeRateDataAccessObjectTest {
    private static final LocalDate DEC_7 = LocalDate.of(2026, 12, 7);

    @TempDir
    Path tempDir;

    /** A fake rate source that counts calls and can be switched off like a lost connection. */
    private static final class FakeRates implements ExchangeRateDataAccessInterface {
        private int calls;
        private double rate = 5.0;
        private boolean online = true;

        @Override
        public ExchangeRate getRate(String from, String to) throws ExchangeRateUnavailableException {
            calls++;
            if (!online) {
                throw new ExchangeRateUnavailableException("check your internet connection.");
            }
            return new ExchangeRate(from, to, rate);
        }
    }

    private String cacheFile() {
        return tempDir.resolve("cache.json").toString();
    }

    @Test
    void secondRequestSameDayUsesTheCache() throws Exception {
        final FakeRates api = new FakeRates();
        final CachingExchangeRateDataAccessObject cache =
                new CachingExchangeRateDataAccessObject(api, cacheFile(), () -> DEC_7);

        assertEquals(5.0, cache.getRate("CAD", "CNY").getRate());
        api.rate = 6.0;
        final ExchangeRate again = cache.getRate("CAD", "CNY");

        assertEquals(1, api.calls);
        assertEquals(5.0, again.getRate());
        assertEquals("CAD", again.getFromCurrency());
        assertEquals("CNY", again.getToCurrency());
    }

    @Test
    void nextDayFetchesAFreshRate() throws Exception {
        final FakeRates api = new FakeRates();
        final AtomicReference<LocalDate> today = new AtomicReference<>(DEC_7);
        final CachingExchangeRateDataAccessObject cache =
                new CachingExchangeRateDataAccessObject(api, cacheFile(), today::get);

        cache.getRate("CAD", "CNY");
        today.set(DEC_7.plusDays(1));
        api.rate = 6.0;

        assertEquals(6.0, cache.getRate("CAD", "CNY").getRate());
        assertEquals(2, api.calls);
    }

    @Test
    void eachCurrencyPairIsCachedSeparately() throws Exception {
        final FakeRates api = new FakeRates();
        final CachingExchangeRateDataAccessObject cache =
                new CachingExchangeRateDataAccessObject(api, cacheFile(), () -> DEC_7);

        cache.getRate("CAD", "CNY");
        cache.getRate("CAD", "INR");
        cache.getRate("CAD", "CNY");

        assertEquals(2, api.calls);
    }

    @Test
    void cacheSurvivesRestartAndWorksOffline() throws Exception {
        final FakeRates api = new FakeRates();
        new CachingExchangeRateDataAccessObject(api, cacheFile(), () -> DEC_7)
                .getRate("CAD", "CNY");

        // Restart the app with no internet: today's rate still comes from the saved cache.
        final FakeRates offline = new FakeRates();
        offline.online = false;
        final CachingExchangeRateDataAccessObject restarted =
                new CachingExchangeRateDataAccessObject(offline, cacheFile(), () -> DEC_7);

        assertEquals(5.0, restarted.getRate("CAD", "CNY").getRate());
        assertEquals(0, offline.calls);
    }

    @Test
    void offlineWithNothingCachedTodayStillReportsTheError() throws Exception {
        final FakeRates api = new FakeRates();
        new CachingExchangeRateDataAccessObject(api, cacheFile(), () -> DEC_7)
                .getRate("CAD", "CNY");

        // Yesterday's cached rate is not reused, so the use case shows the usual error.
        final FakeRates offline = new FakeRates();
        offline.online = false;
        final CachingExchangeRateDataAccessObject nextDay = new CachingExchangeRateDataAccessObject(
                offline, cacheFile(), () -> DEC_7.plusDays(1));

        assertThrows(ExchangeRateUnavailableException.class,
                () -> nextDay.getRate("CAD", "CNY"));
    }

    @Test
    void damagedCacheFileIsIgnored() throws Exception {
        Files.write(tempDir.resolve("cache.json"), "not json".getBytes(StandardCharsets.UTF_8));
        final FakeRates api = new FakeRates();
        final CachingExchangeRateDataAccessObject cache =
                new CachingExchangeRateDataAccessObject(api, cacheFile(), () -> DEC_7);

        assertEquals(5.0, cache.getRate("CAD", "CNY").getRate());
        assertEquals(1, api.calls);
    }

    @Test
    void unwritableCacheFileDoesNotBreakConversion() throws Exception {
        final Path folder = tempDir.resolve("a-folder");
        Files.createDirectory(folder);
        final FakeRates api = new FakeRates();
        final CachingExchangeRateDataAccessObject cache =
                new CachingExchangeRateDataAccessObject(api, folder.toString(), () -> DEC_7);

        assertEquals(5.0, cache.getRate("CAD", "CNY").getRate());
    }

    @Test
    void cacheFileIsReadable() throws IOException, ExchangeRateUnavailableException {
        new CachingExchangeRateDataAccessObject(new FakeRates(), cacheFile(), () -> DEC_7)
                .getRate("CAD", "CNY");
        final String json = new String(Files.readAllBytes(tempDir.resolve("cache.json")),
                StandardCharsets.UTF_8);
        assertEquals(true, json.contains("\"CAD-CNY\"") && json.contains("2026-12-07"));
    }
}
