package web;

import java.util.ArrayList;
import notification.NotificationChannel;

/** Decorator: forwards to the real channel (Email/SMS) and keeps a log for the web page. */
public class LoggingNotification implements NotificationChannel {
    private NotificationChannel delegate;
    private final ArrayList<String> log = new ArrayList<String>();

    public LoggingNotification(NotificationChannel delegate) {
        this.delegate = delegate;
    }

    public void setDelegate(NotificationChannel delegate) {
        this.delegate = delegate;
    }

    @Override
    public void send(String recipient, String message) {
        delegate.send(recipient, message);
        String kind = delegate.getClass().getSimpleName().replace("Notification", "").toUpperCase();
        log.add("[" + kind + " to " + recipient + "] " + message);
    }

    public ArrayList<String> getLog() {
        return log;
    }
}
