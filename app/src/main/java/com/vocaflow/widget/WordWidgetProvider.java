package com.vocaflow.widget;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.util.*;

public class WordWidgetProvider extends AppWidgetProvider {

    static final String ACTION_NEXT_WORD = "com.vocaflow.widget.ACTION_NEXT_WORD";
    private static final String PREFS_NAME = "vocaflow_widget_prefs";
    private static final String KEY_OFFSET = "manual_offset";
    private static final String WEB_BASE_URL = "https://vocaflow-app.github.io/vocaflow/";

    static int getOffset(Context c) {
        return c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_OFFSET, 0);
    }

    static void stepOffset(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_OFFSET, sp.getInt(KEY_OFFSET, 0) + 1).apply();
    }

    static JSONObject word(Context c) {
        try {
            InputStream in = c.getAssets().open("words.json");
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
            in.close();

            JSONArray a = new JSONArray(b.toString("UTF-8"));
            if (a.length() == 0) return new JSONObject();

            long hourSlot = System.currentTimeMillis() / 3600000L;
            int index = (int) (((hourSlot + getOffset(c)) % a.length() + a.length()) % a.length());
            return a.getJSONObject(index);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static void refresh(Context c, AppWidgetManager m, int[] ids) {
        JSONObject w = word(c);
        String en = w.optString("english", "VocaFlow");
        String meaning = w.optString("meaning", "Kelime yüklenemedi");
        String pron = w.optString("pronunciation", "");

        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.word_widget);
            v.setTextViewText(R.id.word, en);
            v.setTextViewText(R.id.meaning, meaning);
            v.setTextViewText(R.id.foot, "Sonraki kelime · " + pron);

            Intent open = new Intent(c, MainActivity.class);
            open.setAction(Intent.ACTION_VIEW);
            open.setData(Uri.parse(WEB_BASE_URL + "?word=" + Uri.encode(en)));
            open.putExtra("word", en);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent op = PendingIntent.getActivity(
                    c, id, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.word, op);
            v.setOnClickPendingIntent(R.id.meaning, op);

            Intent si = new Intent(c, SpeakReceiver.class);
            si.putExtra("word", en);
            PendingIntent sp = PendingIntent.getBroadcast(
                    c, id + 50000, si, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.speak, sp);

            Intent ni = new Intent(c, RefreshReceiver.class);
            ni.setAction(ACTION_NEXT_WORD);
            PendingIntent np = PendingIntent.getBroadcast(
                    c, id + 90000, ni, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.foot, np);

            m.updateAppWidget(id, v);
        }
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        refresh(c, m, ids);
        schedule(c);
    }

    @Override
    public void onEnabled(Context c) {
        schedule(c);
    }

    static void schedule(Context c) {
        Intent i = new Intent(c, RefreshReceiver.class);
        PendingIntent p = PendingIntent.getBroadcast(
                c, 9001, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager a = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (a != null) {
            Calendar t = Calendar.getInstance();
            t.add(Calendar.HOUR_OF_DAY, 1);
            t.set(Calendar.MINUTE, 0);
            t.set(Calendar.SECOND, 5);
            a.setInexactRepeating(AlarmManager.RTC, t.getTimeInMillis(), AlarmManager.INTERVAL_HOUR, p);
        }
    }
}
