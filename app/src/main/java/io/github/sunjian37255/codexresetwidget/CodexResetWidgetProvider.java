package io.github.sunjian37255.codexresetwidget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;

public final class CodexResetWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH =
            "io.github.sunjian37255.codexresetwidget.action.REFRESH";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && ACTION_REFRESH.equals(intent.getAction())) {
            WidgetUpdater.showRefreshing(context);
            RefreshScheduler.enqueue(context);
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        WidgetUpdater.renderCached(context, appWidgetManager, appWidgetIds);
        RefreshScheduler.enqueue(context);
    }

    @Override
    public void onEnabled(Context context) {
        WidgetUpdater.renderCached(context);
        RefreshScheduler.enqueue(context);
    }
}
