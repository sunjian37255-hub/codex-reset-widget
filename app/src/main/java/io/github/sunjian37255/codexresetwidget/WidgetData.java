package io.github.sunjian37255.codexresetwidget;

public final class WidgetData {
    public final String status;
    public final String primary;
    public final String detail;
    public final String footer;
    public final boolean error;

    WidgetData(String status, String primary, String detail, String footer, boolean error) {
        this.status = status;
        this.primary = primary;
        this.detail = detail;
        this.footer = footer;
        this.error = error;
    }
}
