package com.vocaflow.widget;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

public class RefreshReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        if (i != null && WordWidgetProvider.ACTION_NEXT_WORD.equals(i.getAction())) {
            WordWidgetProvider.stepOffset(c);
        }
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, WordWidgetProvider.class));
        WordWidgetProvider.refresh(c, m, ids);
    }
}
