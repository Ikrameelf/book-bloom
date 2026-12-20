package com.bookbloom.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.widget.RemoteViews;
import java.io.File;

public class BookBloomRecentWidgetProvider extends AppWidgetProvider {
    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, BookBloomRecentWidgetProvider.class));
        for (int id : ids) update(context, manager, id);
    }
    private static void update(Context context, AppWidgetManager manager, int id) {
        android.content.SharedPreferences prefs = context.getSharedPreferences(BookBloomWidgetProvider.PREFS, Context.MODE_PRIVATE);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_book_bloom_shelf);
        setBook(context, views, R.id.shelf_book_one, R.id.shelf_cover_one, prefs.getString("recent1", ""), "recentCover1");
        setBook(context, views, R.id.shelf_book_two, R.id.shelf_cover_two, prefs.getString("recent2", ""), "recentCover2");
        setBook(context, views, R.id.shelf_book_three, R.id.shelf_cover_three, prefs.getString("recent3", ""), "recentCover3");
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) {
            android.app.PendingIntent pending = android.app.PendingIntent.getActivity(context, 1, launch,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.shelf_root, pending);
        }
        manager.updateAppWidget(id, views);
    }
    private static void setBook(Context context, RemoteViews views, int titleId, int imageId, String title, String key) {
        views.setTextViewText(titleId, title == null || title.trim().isEmpty() ? "＋" : title.trim());
        String path = context.getSharedPreferences(BookBloomWidgetProvider.PREFS, Context.MODE_PRIVATE).getString(key, "");
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                android.graphics.Bitmap bitmap = BitmapFactory.decodeFile(path);
                if (bitmap != null) views.setImageViewBitmap(imageId, bitmap);
            }
        }
    }
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) update(context, manager, id);
    }
}