package com.bookbloom.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.widget.RemoteViews;

public class BookBloomWidgetProvider extends AppWidgetProvider {
    static final String PREFS = "book_bloom_widget";
    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, BookBloomWidgetProvider.class));
        for (int id : ids) update(context, manager, id);
    }
    private static void update(Context context, AppWidgetManager manager, int id) {
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_book_bloom);
        views.setTextViewText(R.id.widget_title, prefs.getString("title", "Ouvre Book Bloom pour synchroniser"));
        int progress = prefs.getInt("progress", 0);
        views.setTextViewText(R.id.widget_progress, progress + "%");
        views.setProgressBar(R.id.widget_bar, 100, progress, false);
        views.setTextViewText(R.id.widget_page, prefs.getString("pageInfo", "Ta lecture à portée de main"));
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) {
            android.app.PendingIntent pending = android.app.PendingIntent.getActivity(context, 0, launch,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.widget_root, pending);
        }
        manager.updateAppWidget(id, views);
    }
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id);
    }
}
