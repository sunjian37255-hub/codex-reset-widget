package io.github.sunjian37255.codexresetwidget;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class CodexResetRepository {
    public static final String API_URL = "https://codexreset.gitcdn.top/api/status.json";
    public static final String SITE_URL = "https://codexreset.gitcdn.top/";

    private static final String PREFS = "codex_reset_cache";
    private static final String KEY_JSON = "json";
    private static final String KEY_FETCHED_AT = "fetched_at";
    private static final String KEY_ERROR = "last_error";
    private static final int MAX_RESPONSE_BYTES = 1_048_576;

    private final SharedPreferences preferences;

    public CodexResetRepository(Context context) {
        preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void refresh() throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(API_URL).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "CodexResetWidget/1.1 Android");

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                throw new IllegalStateException("HTTP " + code);
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (BufferedInputStream input = new BufferedInputStream(connection.getInputStream())) {
                byte[] buffer = new byte[8_192];
                int total = 0;
                int count;
                while ((count = input.read(buffer)) != -1) {
                    total += count;
                    if (total > MAX_RESPONSE_BYTES) {
                        throw new IllegalStateException("响应过大");
                    }
                    output.write(buffer, 0, count);
                }
            }

            String raw = output.toString(StandardCharsets.UTF_8.name());
            validate(raw);
            preferences.edit()
                    .putString(KEY_JSON, raw)
                    .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                    .remove(KEY_ERROR)
                    .apply();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void validate(String raw) throws Exception {
        JSONObject root = new JSONObject(raw);
        if (root.optInt("schemaVersion", -1) < 1) {
            throw new IllegalStateException("未知数据格式");
        }
        JSONArray events = root.optJSONArray("events");
        if (events == null) {
            throw new IllegalStateException("缺少 events");
        }
    }

    public void recordError(Throwable error) {
        String message = error == null ? "未知错误" : error.getMessage();
        if (message == null || message.trim().isEmpty()) {
            message = error.getClass().getSimpleName();
        }
        preferences.edit().putString(KEY_ERROR, message).apply();
    }

    public Cache readCache() {
        return new Cache(
                preferences.getString(KEY_JSON, null),
                preferences.getLong(KEY_FETCHED_AT, 0L),
                preferences.getString(KEY_ERROR, null));
    }

    public static final class Cache {
        public final String rawJson;
        public final long fetchedAt;
        public final String lastError;

        Cache(String rawJson, long fetchedAt, String lastError) {
            this.rawJson = rawJson;
            this.fetchedAt = fetchedAt;
            this.lastError = lastError;
        }
    }
}
