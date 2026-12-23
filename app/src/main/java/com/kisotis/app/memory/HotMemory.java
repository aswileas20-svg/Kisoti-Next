
package com.kisotis.app.memory;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HotMemory {

    private static final String PREFS = "kisoti_hot_memory";
    private static final String KEY_ITEMS = "memory_items";

    private static final int MAX_ITEMS = 2000;

    private final SharedPreferences preferences;

    public HotMemory(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public synchronized void learn(
            String phrase,
            String correctedPhrase
    ) {
        if (phrase == null || correctedPhrase == null) {
            return;
        }

        phrase = phrase.trim();
        correctedPhrase = correctedPhrase.trim();

        if (phrase.isEmpty() || correctedPhrase.isEmpty()) {
            return;
        }

        try {
            JSONArray items = loadItems();

            String key = phrase.toLowerCase(Locale.ROOT);
            JSONObject updated = new JSONObject();

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);

                if (item == null) {
                    continue;
                }

                if (key.equals(
                        item.optString("phrase")
                                .toLowerCase(Locale.ROOT)
                )) {
                    updated = item;
                    break;
                }
            }

            updated.put("phrase", phrase);
            updated.put("correction", correctedPhrase);
            updated.put(
                    "count",
                    updated.optInt("count", 0) + 1
            );
            updated.put(
                    "lastUsed",
                    System.currentTimeMillis()
            );

            JSONArray result = new JSONArray();
            result.put(updated);

            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);

                if (item == null) {
                    continue;
                }

                if (!key.equals(
                        item.optString("phrase")
                                .toLowerCase(Locale.ROOT)
                )) {
                    result.put(item);
                }
            }

            while (result.length() > MAX_ITEMS) {
                result = removeOldest(result);
            }

            preferences.edit()
                    .putString(KEY_ITEMS, result.toString())
                    .apply();

        } catch (Exception ignored) {
        }
    }

    public synchronized String find(String phrase) {

        if (phrase == null || phrase.trim().isEmpty()) {
            return null;
        }

        String key = phrase.trim().toLowerCase(Locale.ROOT);
        JSONArray items = loadItems();

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);

            if (item == null) {
                continue;
            }

            if (key.equals(
                    item.optString("phrase")
                            .toLowerCase(Locale.ROOT)
            )) {
                item.put(
                        "lastUsed",
                        System.currentTimeMillis()
                );

                saveItems(items);

                return item.optString("correction", null);
            }
        }

        return null;
    }

    public synchronized int getItemCount() {
        return loadItems().length();
    }

    public synchronized void clear() {
        preferences.edit().remove(KEY_ITEMS).apply();
    }

    private JSONArray loadItems() {
        String data = preferences.getString(KEY_ITEMS, "[]");

        try {
            return new JSONArray(data);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void saveItems(JSONArray items) {
        preferences.edit()
                .putString(KEY_ITEMS, items.toString())
                .apply();
    }

    private JSONArray removeOldest(JSONArray items) {

        List<JSONObject> list = new ArrayList<>();

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);

            if (item != null) {
                list.add(item);
            }
        }

        Collections.sort(
                list,
                (a, b) -> Long.compare(
                        a.optLong("lastUsed", 0),
                        b.optLong("lastUsed", 0)
                )
        );

        JSONArray result = new JSONArray();

        for (int i = 1; i < list.size(); i++) {
            result.put(list.get(i));
        }

        return result;
    }
}
