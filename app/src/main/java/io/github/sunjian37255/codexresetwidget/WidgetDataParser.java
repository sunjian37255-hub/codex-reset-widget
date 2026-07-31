package io.github.sunjian37255.codexresetwidget;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.text.format.DateFormat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class WidgetDataParser {
    private static final long MINUTE = 60_000L;
    private static final long HOUR = 60L * MINUTE;
    private static final long DAY = 24L * HOUR;

    private WidgetDataParser() {
    }

    public static WidgetData parse(Context context, CodexResetRepository.Cache cache) {
        if (cache == null || cache.rawJson == null || cache.rawJson.trim().isEmpty()) {
            boolean error = cache != null && cache.lastError != null;
            return new WidgetData(
                    context.getString(error ? R.string.status_source_connection_failed : R.string.status_no_data),
                    context.getString(R.string.placeholder_value),
                    context.getString(R.string.detail_unofficial_signal),
                    context.getString(error ? R.string.footer_refresh_failed_tap : R.string.footer_tap_to_fetch),
                    error);
        }

        try {
            JSONObject root = new JSONObject(cache.rawJson);
            JSONArray events = root.optJSONArray("events");
            JSONObject monitor = root.optJSONObject("monitor");
            String monitorStatus = monitor == null ? "unknown" : monitor.optString("status", "unknown");
            long sourceGeneratedAt = parseIso(root.optString("generatedAt", ""));
            long now = System.currentTimeMillis();

            long nextScheduled = Long.MAX_VALUE;
            long latestScheduled = -1L;
            long latestScheduledAnnouncement = -1L;
            long latestCompleted = -1L;
            long latestEventAt = -1L;
            String latestKind = "";

            if (events != null) {
                for (int i = 0; i < events.length(); i++) {
                    JSONObject event = events.optJSONObject(i);
                    if (event == null) {
                        continue;
                    }
                    String kind = event.optString("kind", "");
                    long announcedAt = parseIso(event.optString("announcedAt", ""));
                    long effectiveAt = parseIso(event.optString("effectiveAt", ""));
                    long eventAt = announcedAt > 0 ? announcedAt : effectiveAt;
                    if (eventAt > latestEventAt) {
                        latestEventAt = eventAt;
                        latestKind = kind;
                    }

                    if ("reset_scheduled".equals(kind) && effectiveAt > 0) {
                        if (effectiveAt > now && effectiveAt < nextScheduled) {
                            nextScheduled = effectiveAt;
                        }
                        if (effectiveAt > latestScheduled) {
                            latestScheduled = effectiveAt;
                            latestScheduledAnnouncement = announcedAt;
                        }
                    } else if ("reset_completed".equals(kind)) {
                        long completedAt = effectiveAt > 0 ? effectiveAt : announcedAt;
                        if (completedAt > latestCompleted) {
                            latestCompleted = completedAt;
                        }
                    }
                }
            }

            boolean sourceError = !"ok".equalsIgnoreCase(monitorStatus);
            boolean refreshError = cache.lastError != null && !cache.lastError.trim().isEmpty();
            String footer = buildFooter(context, cache, sourceGeneratedAt, refreshError);

            if (sourceError) {
                return new WidgetData(
                        context.getString(R.string.status_source_abnormal),
                        context.getString(R.string.primary_data_delayed),
                        context.getString(R.string.detail_open_site_to_verify),
                        footer,
                        true);
            }

            if (nextScheduled != Long.MAX_VALUE) {
                return new WidgetData(
                        context.getString(R.string.status_reset_scheduled),
                        formatCountdown(context, nextScheduled - now),
                        context.getString(
                                R.string.detail_local_time,
                                formatDateTime(context, nextScheduled)),
                        footer,
                        refreshError);
            }

            boolean scheduledAwaitingConfirmation = latestScheduled > 0
                    && latestScheduled <= now
                    && latestScheduled > latestCompleted
                    && now - latestScheduled < 12L * HOUR
                    && latestScheduledAnnouncement > 0;
            if (scheduledAwaitingConfirmation) {
                return new WidgetData(
                        context.getString(R.string.status_waiting_confirmation),
                        context.getString(R.string.primary_scheduled_time_reached),
                        context.getString(
                                R.string.detail_no_completion_signal,
                                formatDateTime(context, latestScheduled)),
                        footer,
                        refreshError);
            }

            if (latestCompleted > 0 && isSameLocalDay(latestCompleted, now)) {
                return new WidgetData(
                        context.getString(R.string.status_reset_today),
                        formatTime(context, latestCompleted),
                        context.getString(R.string.detail_confirmed_local_time),
                        footer,
                        refreshError);
            }

            if ("limit_increase".equals(latestKind) && latestEventAt > 0 && now - latestEventAt < 2L * DAY) {
                return new WidgetData(
                        context.getString(R.string.status_limit_increase),
                        context.getString(R.string.primary_not_reset),
                        context.getString(
                                R.string.detail_published_at,
                                formatDateTime(context, latestEventAt)),
                        footer,
                        refreshError);
            }

            String detail = latestEventAt > 0
                    ? context.getString(
                            R.string.detail_latest_signal,
                            formatDateTime(context, latestEventAt))
                    : context.getString(R.string.detail_no_public_signal);
            return new WidgetData(
                    context.getString(R.string.status_no_new_reset),
                    context.getString(R.string.primary_keep_watching),
                    detail,
                    footer,
                    refreshError);
        } catch (Exception error) {
            return new WidgetData(
                    context.getString(R.string.status_parse_failed),
                    context.getString(R.string.primary_tap_to_retry),
                    context.getString(R.string.detail_api_may_have_changed),
                    cache.fetchedAt > 0
                            ? context.getString(
                                    R.string.footer_last_fetch,
                                    formatTime(context, cache.fetchedAt))
                            : context.getString(R.string.footer_no_cache),
                    true);
        }
    }

    private static String buildFooter(
            Context context,
            CodexResetRepository.Cache cache,
            long sourceGeneratedAt,
            boolean refreshError) {
        if (refreshError) {
            return cache.fetchedAt > 0
                    ? context.getString(
                            R.string.footer_refresh_failed_last_success,
                            formatTime(context, cache.fetchedAt))
                    : context.getString(R.string.footer_refresh_failed_tap);
        }
        long displayTime = sourceGeneratedAt > 0 ? sourceGeneratedAt : cache.fetchedAt;
        if (displayTime <= 0) {
            return context.getString(R.string.footer_auto_refresh);
        }
        boolean stale = System.currentTimeMillis() - displayTime > 2L * HOUR;
        return context.getString(
                stale ? R.string.footer_source_update_stale : R.string.footer_source_update,
                formatTime(context, displayTime));
    }

    private static String formatCountdown(Context context, long millis) {
        if (millis <= MINUTE) {
            return context.getString(R.string.countdown_imminent);
        }
        long totalMinutes = millis / MINUTE;
        int days = (int) (totalMinutes / (24L * 60L));
        int hours = (int) ((totalMinutes / 60L) % 24L);
        int minutes = (int) (totalMinutes % 60L);
        if (days > 0) {
            return context.getString(
                    R.string.countdown_two_units,
                    quantity(context, R.plurals.unit_day, days),
                    quantity(context, R.plurals.unit_hour, hours));
        }
        if (hours > 0) {
            return context.getString(
                    R.string.countdown_two_units,
                    quantity(context, R.plurals.unit_hour, hours),
                    quantity(context, R.plurals.unit_minute, minutes));
        }
        return quantity(context, R.plurals.unit_minute, minutes);
    }

    private static String quantity(Context context, int resource, int value) {
        return context.getResources().getQuantityString(resource, value, value);
    }

    private static long parseIso(String value) {
        if (value == null || value.isEmpty() || "null".equals(value)) {
            return -1L;
        }
        String[] patterns = {
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
        };
        for (String pattern : patterns) {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));
            format.setLenient(false);
            try {
                Date date = format.parse(value);
                if (date != null) {
                    return date.getTime();
                }
            } catch (ParseException ignored) {
                // Try the next supported ISO format.
            }
        }
        return -1L;
    }

    private static boolean isSameLocalDay(long first, long second) {
        Calendar a = Calendar.getInstance();
        Calendar b = Calendar.getInstance();
        a.setTimeInMillis(first);
        b.setTimeInMillis(second);
        return a.get(Calendar.ERA) == b.get(Calendar.ERA)
                && a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    private static String formatDateTime(Context context, long millis) {
        Locale locale = getLocale(context);
        String pattern = DateFormat.getBestDateTimePattern(locale, "MMMdjmm");
        return new SimpleDateFormat(pattern, locale).format(new Date(millis));
    }

    @SuppressWarnings("deprecation")
    private static Locale getLocale(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return configuration.getLocales().get(0);
        }
        return configuration.locale == null ? Locale.getDefault() : configuration.locale;
    }

    private static String formatTime(Context context, long millis) {
        java.text.DateFormat format = DateFormat.getTimeFormat(context);
        return format.format(new Date(millis));
    }
}
