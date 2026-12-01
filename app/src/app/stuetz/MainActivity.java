package app.stuetz;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.TextView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final Locale DE = Locale.GERMANY;
    private static final long DAY_CHECK_MS = 30_000;

    private PushupStore store;
    private TextView count, date, monthLabel, monthValue, yearLabel, yearValue;
    private String currentDay = "";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable dayCheck = new Runnable() {
        @Override
        public void run() {
            // Rolls the display over to a fresh day at midnight while the app is open.
            if (!PushupStore.today().equals(currentDay)) {
                render(false);
            }
            handler.postDelayed(this, DAY_CHECK_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new PushupStore(this);
        count = (TextView) findViewById(R.id.count);
        date = (TextView) findViewById(R.id.date);
        monthLabel = (TextView) findViewById(R.id.monthLabel);
        monthValue = (TextView) findViewById(R.id.monthValue);
        yearLabel = (TextView) findViewById(R.id.yearLabel);
        yearValue = (TextView) findViewById(R.id.yearValue);

        bind(R.id.btnPlus, 1);
        bind(R.id.btnPlus5, 5);
        bind(R.id.btnPlus10, 10);
        bind(R.id.btnMinus, -1);
    }

    private void bind(int id, final int delta) {
        findViewById(id).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String day = PushupStore.today();
                if (delta < 0 && store.get(day) == 0) {
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    return;
                }
                store.add(day, delta);
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                render(true);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        render(false);
        handler.postDelayed(dayCheck, DAY_CHECK_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(dayCheck);
    }

    private void render(boolean bump) {
        currentDay = PushupStore.today();
        Date now = new Date();
        NumberFormat nf = NumberFormat.getIntegerInstance(DE);

        String text = nf.format(store.get(currentDay));
        count.setTextSize(text.length() <= 3 ? 128 : text.length() == 4 ? 104 : 84);
        count.setText(text);
        date.setText(new SimpleDateFormat("EEEE, d. MMMM", DE).format(now));

        monthLabel.setText(new SimpleDateFormat("MMMM", DE).format(now).toUpperCase(DE));
        monthValue.setText(nf.format(store.sumWithPrefix(currentDay.substring(0, 7))));
        yearLabel.setText(currentDay.substring(0, 4));
        yearValue.setText(nf.format(store.sumWithPrefix(currentDay.substring(0, 4))));

        if (bump) {
            count.animate().cancel();
            count.setScaleX(1.08f);
            count.setScaleY(1.08f);
            count.animate().scaleX(1f).scaleY(1f).setDuration(180).start();
        }
    }
}
