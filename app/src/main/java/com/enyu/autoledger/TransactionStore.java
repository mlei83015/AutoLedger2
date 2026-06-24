package com.enyu.autoledger;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TransactionStore {
    private static final String PREF = "auto_ledger_store";
    private static final String KEY_TRANSACTIONS = "transactions_json";
    private static final String KEY_SEEN = "seen_hashes";

    public static synchronized boolean add(Context context, Transaction tx) {
        if (tx == null || tx.amount <= 0) return false;
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> seen = new HashSet<>(sp.getStringSet(KEY_SEEN, new HashSet<String>()));
        if (tx.hash != null && !tx.hash.isEmpty() && seen.contains(tx.hash)) {
            return false;
        }
        List<Transaction> list = getAll(context);
        list.add(tx);
        saveAll(context, list);
        if (tx.hash != null && !tx.hash.isEmpty()) {
            seen.add(tx.hash);
            if (seen.size() > 500) {
                // 避免太大：保留近期交易 hash 即可。StringSet 沒有順序，簡化處理為清掉一半不穩定項。
                Set<String> smaller = new HashSet<>();
                int i = 0;
                for (String h : seen) {
                    smaller.add(h);
                    if (++i >= 300) break;
                }
                seen = smaller;
            }
            sp.edit().putStringSet(KEY_SEEN, seen).apply();
        }
        return true;
    }

    public static synchronized List<Transaction> getAll(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_TRANSACTIONS, "[]");
        List<Transaction> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                list.add(Transaction.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        Collections.sort(list, new Comparator<Transaction>() {
            @Override
            public int compare(Transaction a, Transaction b) {
                return Long.compare(b.timeMillis, a.timeMillis);
            }
        });
        return list;
    }

    public static synchronized void saveAll(Context context, List<Transaction> list) {
        JSONArray arr = new JSONArray();
        if (list == null) list = new ArrayList<>();
        // 最多先存 1000 筆，自用版夠用，之後可改 SQLite。
        Collections.sort(list, new Comparator<Transaction>() {
            @Override
            public int compare(Transaction a, Transaction b) {
                return Long.compare(b.timeMillis, a.timeMillis);
            }
        });
        int limit = Math.min(list.size(), 1000);
        for (int i = 0; i < limit; i++) {
            try {
                arr.put(list.get(i).toJson());
            } catch (JSONException ignored) {
            }
        }
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TRANSACTIONS, arr.toString())
                .apply();
    }

    public static synchronized void clear(Context context) {
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_TRANSACTIONS)
                .remove(KEY_SEEN)
                .apply();
    }

    public static int expenseBetween(Context context, long start, long end) {
        int sum = 0;
        for (Transaction t : getAll(context)) {
            if ("expense".equals(t.direction) && t.timeMillis >= start && t.timeMillis < end) {
                sum += t.amount;
            }
        }
        return sum;
    }

    public static int incomeBetween(Context context, long start, long end) {
        int sum = 0;
        for (Transaction t : getAll(context)) {
            if ("income".equals(t.direction) && t.timeMillis >= start && t.timeMillis < end) {
                sum += t.amount;
            }
        }
        return sum;
    }

    public static long startOfDay(int offsetDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, offsetDays);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static String formatTime(long millis) {
        return new SimpleDateFormat("MM/dd HH:mm", Locale.TAIWAN).format(millis);
    }
}
