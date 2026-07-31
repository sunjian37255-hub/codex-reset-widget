package io.github.sunjian37255.codexresetwidget;

import android.app.Activity;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(getString(R.string.app_name));
        setContentView(buildContent());
    }

    private View buildContent() {
        int pad = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.rgb(245, 246, 248));

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(28);
        title.setTextColor(Color.rgb(23, 26, 34));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title, matchWrap(dp(8)));

        TextView description = new TextView(this);
        description.setText(R.string.main_description);
        description.setTextSize(15);
        description.setTextColor(Color.rgb(75, 79, 90));
        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(0, 1.15f);
        root.addView(description, matchWrap(dp(24)));

        Button add = createButton(R.string.add_to_home);
        add.setOnClickListener(v -> pinWidget());
        root.addView(add, matchWrap(dp(12)));

        Button refresh = createButton(R.string.refresh_all_widgets);
        refresh.setOnClickListener(v -> {
            WidgetUpdater.showRefreshing(this);
            RefreshScheduler.enqueue(this);
            Toast.makeText(this, R.string.refresh_requested, Toast.LENGTH_SHORT).show();
        });
        root.addView(refresh, matchWrap(dp(12)));

        Button source = createButton(R.string.open_source_site);
        source.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(CodexResetRepository.SITE_URL))));
        root.addView(source, matchWrap(dp(24)));

        TextView note = new TextView(this);
        note.setText(R.string.main_note);
        note.setTextSize(12);
        note.setTextColor(Color.rgb(110, 114, 124));
        note.setGravity(Gravity.CENTER);
        root.addView(note, matchWrap(0));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        return scrollView;
    }

    private Button createButton(int textResource) {
        Button button = new Button(this);
        button.setText(textResource);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setMinHeight(dp(52));
        return button;
    }

    private void pinWidget() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            Toast.makeText(this, R.string.pin_manual_legacy, Toast.LENGTH_LONG).show();
            return;
        }
        AppWidgetManager manager = getSystemService(AppWidgetManager.class);
        ComponentName provider = new ComponentName(this, CodexResetWidgetProvider.class);
        if (manager == null || !manager.isRequestPinAppWidgetSupported()) {
            Toast.makeText(this, R.string.pin_not_supported, Toast.LENGTH_LONG).show();
            return;
        }
        Intent callbackIntent = new Intent(this, MainActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent callback = PendingIntent.getActivity(this, 0, callbackIntent, flags);
        boolean requested = manager.requestPinAppWidget(provider, null, callback);
        if (!requested) {
            Toast.makeText(this, R.string.pin_request_failed, Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap(int bottomMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = bottomMargin;
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
