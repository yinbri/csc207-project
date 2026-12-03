package data_access;

import entity.ExchangeRate;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.convert_currency.ExchangeRateDataAccessInterface;
import use_case.convert_currency.ExchangeRateUnavailableException;

/**
 * Decorator that adds a daily cache to any {@link ExchangeRateDataAccessInterface}.
 *
 * <p>The exchange rate API only updates its rates once a day, so calling it on every Convert
 * click is slow and fails without internet. This class implements the same interface as the
 * object it wraps (usually {@link ExchangeRateApiDataAccessObject}). The first time a currency
 * pair is requested on a given day it asks the wrapped object and remembers the answer; later
 * requests that day are answered from the cache. The cache is saved to a JSON file so it
 * survives restarting the app.</p>
 *
 * <p>Neither the wrapped class nor the Convert Currency use case had to change: the decorator
 * is plugged in by {@code AppBuilder}.</p>
 */
public class CachingExchangeRateDataAccessObject implements ExchangeRateDataAccessInterface {

    private final ExchangeRateDataAccessInterface wrapped;
    private final Path cacheFile;
    private final Supplier<LocalDate> today;

    /** Cached rates by "FROM-TO" key, e.g. "CAD-CNY". */
    private final Map<String, CachedRate> cache = new HashMap<>();

    /**
     * Creates the caching decorator.
     *
     * @param wrapped where rates come from when they are not cached yet (e.g. the real API)
     * @param cacheFilePath JSON file used to keep the cache between runs
     * @param today supplies today's date (LocalDate::now in the app, a fixed date in tests)
     */
    public CachingExchangeRateDataAccessObject(ExchangeRateDataAccessInterface wrapped,
                                               String cacheFilePath,
                                               Supplier<LocalDate> today) {
        this.wrapped = wrapped;
        this.cacheFile = Paths.get(cacheFilePath);
        this.today = today;
        load();
    }

    @Override
    public ExchangeRate getRate(String fromCurrency, String toCurrency)
            throws ExchangeRateUnavailableException {
        final String key = fromCurrency + "-" + toCurrency;
        final LocalDate date = today.get();
        final CachedRate cached = cache.get(key);
        if (cached != null && cached.date.equals(date)) {
            return new ExchangeRate(fromCurrency, toCurrency, cached.rate);
        }

        final ExchangeRate fresh = wrapped.getRate(fromCurrency, toCurrency);
        cache.put(key, new CachedRate(fresh.getRate(), date));
        save();
        return fresh;
    }

    private void load() {
        if (!Files.exists(cacheFile)) {
            return;
        }
        try {
            final String text = new String(Files.readAllBytes(cacheFile), StandardCharsets.UTF_8);
            final JSONObject root = new JSONObject(text);
            for (String key : root.keySet()) {
                final JSONObject entry = root.getJSONObject(key);
                cache.put(key, new CachedRate(entry.getDouble("rate"),
                        LocalDate.parse(entry.getString("date"))));
            }
        } catch (IOException | JSONException | DateTimeParseException ex) {
            // A missing or damaged cache only means we ask the wrapped source again.
            cache.clear();
        }
    }

    private void save() {
        final JSONObject root = new JSONObject();
        for (Map.Entry<String, CachedRate> entry : cache.entrySet()) {
            final JSONObject value = new JSONObject();
            value.put("rate", entry.getValue().rate);
            value.put("date", entry.getValue().date.toString());
            root.put(entry.getKey(), value);
        }
        try {
            Files.write(cacheFile, root.toString(2).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            // The cache is only an optimisation; failing to save it must not break conversion.
        }
    }

    /** A cached rate and the day it was fetched. */
    private static final class CachedRate {
        private final double rate;
        private final LocalDate date;

        private CachedRate(double rate, LocalDate date) {
            this.rate = rate;
            this.date = date;
        }
    }
}
