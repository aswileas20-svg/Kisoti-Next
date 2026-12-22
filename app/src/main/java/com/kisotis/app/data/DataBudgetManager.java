
package com.kisotis.app.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.TrafficStats;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DataBudgetManager {

    private static final String PREFS = "kisoti_data_budget";

    private static final String KEY_DATE = "usage_date";
    private static final String KEY_USED = "used_bytes";
    private static final String KEY_LAST_TX = "last_tx";
    private static final String KEY_LAST_RX = "last_rx";

    public static final long DAILY_LIMIT_BYTES =
            260L * 1024L * 1024L;

    private final SharedPreferences preferences;

    public DataBudgetManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        synchronized (this) {
            resetIfNewDay();
            updateUsage();
        }
    }

    public synchronized boolean canUseData() {
        updateUsage();
        return getUsedBytes() < DAILY_LIMIT_BYTES;
    }

    public synchronized long getUsedBytes() {
        return preferences.getLong(KEY_USED, 0L);
    }

    public synchronized long getRemainingBytes() {
        return Math.max(
                0L,
                DAILY_LIMIT_BYTES - getUsedBytes()
        );
    }

    public synchronized boolean isLimitReached() {
        return getRemainingBytes() <= 0L;
    }

    public synchronized void updateUsage() {

        resetIfNewDay();

        long currentTx = TrafficStats.getUidTxBytes(
                android.os.Process.myUid()
        );

        long currentRx = TrafficStats.getUidRxBytes(
                android.os.Process.myUid()
        );

        if (currentTx < 0 || currentRx < 0) {
            return;
        }

        long lastTx = preferences.getLong(KEY_LAST_TX, currentTx);
        long lastRx = preferences.getLong(KEY_LAST_RX, currentRx);

        if (currentTx < lastTx || currentRx < lastRx) {
            saveCounters(currentTx, currentRx);
            return;
        }

        long newBytes =
                (currentTx - lastTx) + (currentRx - lastRx);

        long used = getUsedBytes();

        preferences.edit()
                .putLong(
                        KEY_USED,
                        Math.min(
                                DAILY_LIMIT_BYTES,
                                used + newBytes
                        )
                )
                .putLong(KEY_LAST_TX, currentTx)
                .putLong(KEY_LAST_RX, currentRx)
                .apply();
    }

    private void saveCounters(long tx, long rx) {
        preferences.edit()
                .putLong(KEY_LAST_TX, tx)
                .putLong(KEY_LAST_RX, rx)
                .apply();
    }

    private void resetIfNewDay() {

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date());

        String savedDate = preferences.getString(
                KEY_DATE,
                ""
        );

        if (!today.equals(savedDate)) {

            long tx = TrafficStats.getUidTxBytes(
                    android.os.Process.myUid()
            );

            long rx = TrafficStats.getUidRxBytes(
                    android.os.Process.myUid()
            );

            SharedPreferences.Editor editor =
                    preferences.edit();

            editor.putString(KEY_DATE, today);
            editor.putLong(KEY_USED, 0L);

            if (tx >= 0 && rx >= 0) {
                editor.putLong(KEY_LAST_TX, tx);
                editor.putLong(KEY_LAST_RX, rx);
            }

            editor.apply();
        }
    }

    public synchronized String getUsageText() {

        updateUsage();

        long usedMB = getUsedBytes() / (1024L * 1024L);
        long remainingMB =
                getRemainingBytes() / (1024L * 1024L);

        return usedMB + " MB used, "
                + remainingMB + " MB remaining";
    }
}

