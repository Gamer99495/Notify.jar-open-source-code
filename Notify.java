package autoapk;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Looper;

/**
 * Posts a plain text notification from a root shell via app_process.
 * Usage: app_process /system/bin autoapk.Notify <tag> <text>
 */
public class Notify {
    private static final String CHANNEL_ID = "autoapk";

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("usage: Notify <tag> <text>");
            System.exit(2);
        }
        try {
            int id = Math.abs(args[0].hashCode());
            String text = args[1];

            Looper.prepareMainLooper();
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object thread = at.getMethod("systemMain").invoke(null);
            Context ctx = (Context) at.getMethod("getSystemContext").invoke(thread);

            NotificationManager nm =
                    (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);

            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) {
                nm.createNotificationChannel(new NotificationChannel(
                        CHANNEL_ID, "AutoAPK", NotificationManager.IMPORTANCE_HIGH));
                b = new Notification.Builder(ctx, CHANNEL_ID);
            } else {
                b = new Notification.Builder(ctx);
                b.setPriority(Notification.PRIORITY_HIGH);
                b.setDefaults(Notification.DEFAULT_ALL);
            }

            b.setSmallIcon(android.R.drawable.stat_notify_more)
             .setContentTitle("AutoAPK")
             .setContentText(text)
             .setStyle(new Notification.BigTextStyle().bigText(text))
             .setAutoCancel(true);

            nm.notify(args[0], id, b.build());
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }
}

