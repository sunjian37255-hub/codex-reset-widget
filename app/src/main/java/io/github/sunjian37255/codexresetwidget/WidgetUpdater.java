package io.github.sunjian37255.codexresetwidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.widget.RemoteViews;

public final class WidgetUpdater {
    private static final int ACCENT = Color.rgb(185, 255, 102);
    private static final int ERROR = Color.rgb(255, 138, 128);

    private WidgetUpdater() {
    }

    public static void renderCached(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, CodexResetWidgetProvider.class));
        renderCached(context, manager, ids);
    }

    public static void renderCached(Context context, AppWidgetManager manager, int[] ids) {
        if (ids == null || ids.length == 0) {
            return;
        }
        CodexResetRepository.Cache cache = new CodexResetRepository(context).readCache();
        WidgetData data = WidgetDataParser.parse(context, cache);
        RemoteViews views = buildViews(context, data);
        manager.updateAppWidget(ids, views);
    }

    public static void showRefreshing(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, CodexResetWidgetProvider.class));
        if (ids == null || ids.length == 0) {
            return;
        }
        WidgetData data = WidgetDataParser.parse(context, new CodexResetRepository(context).readCache());
        WidgetData refreshing = new WidgetData(
                data.status,
                data.primary,
                data.detail,
                context.getString(R.string.footer_refreshing),
                data.error);
        manager.updateAppWidget(ids, buildViews(context, refreshing));
    }

    private static RemoteViews buildViews(Context context, WidgetData data) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_codex_reset);
        views.setTextViewText(R.id.widget_refresh, context.getString(R.string.widget_refresh));
        views.setTextViewText(R.id.widget_status, data.status);
        views.setTextViewText(R.id.widget_primary, data.primary);
        views.setTextViewText(R.id.widget_detail, data.detail);
        views.setTextViewText(R.id.widget_footer, data.footer);
        views.setTextColor(R.id.widget_status, data.error ? ERROR : ACCENT);

        Intent openSite = new Intent(Intent.ACTION_VIEW, Uri.parse(CodexResetRepository.SITE_URL));
        int immutableFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent siteIntent = PendingIntent.getActivity(context, 100, openSite, immutableFlags);
        views.setOnClickPendingIntent(R.id.widget_root, siteIntent);

        Intent refresh = new Intent(context, CodexResetWidgetProvider.class)
                .setAction(CodexResetWidgetProvider.ACTION_REFRESH);
        PendingIntent refreshIntent = PendingIntent.getBroadcast(context, 101, refresh, immutableFlags);
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshIntent);
        return views;
    }
}
