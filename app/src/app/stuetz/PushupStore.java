package app.stuetz;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * Stores one push-up count per calendar day, keyed "yyyy-MM-dd".
 * Month / year totals are sums over keys sharing the "yyyy-MM" / "yyyy" prefix.
 */
final class PushupStore {
    private static final String PREFS = "pushups";
    private final SharedPreferences prefs;

    PushupStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    int get(String day) {
        return prefs.getInt(day, 0);
    }

    /** Adds delta to the day's count (never below 0) and returns the new value. */
    int add(String day, int delta) {
        int next = Math.max(0, get(day) + delta);
        prefs.edit().putInt(day, next).apply();
        return next;
    }

    int sumWithPrefix(String prefix) {
        int sum = 0;
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            Object v = e.getValue();
            if (e.getKey().startsWith(prefix) && v instanceof Integer) {
                sum += (Integer) v;
            }
        }
        return sum;
    }
}
