
package com.rk777.admin;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import org.json.JSONArray;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AdminSmsService extends Service {
    private boolean isRunning = true;
    private static final String SUPABASE_URL = "https://iluixipxjjvknoahcodf.supabase.co";
    private static final String SUPABASE_KEY = BuildConfig.SUPABASE_KEY;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Notification Channel banayein
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("admin_sms", "Admin SMS Alerts", NotificationManager.IMPORTANCE_HIGH);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        new Thread(() -> {
            int lastCount = -1;
            while (isRunning) {
                try {
                    URL url = new URL(SUPABASE_URL + "/rest/v1/sms_messages?select=id");
                    HttpURLConnection c = (HttpURLConnection) url.openConnection();
                    c.setRequestProperty("apikey", SUPABASE_KEY);
                    if (c.getResponseCode() == 200) {
                        InputStream is = c.getInputStream();
                        ByteArrayOutputStream b = new ByteArrayOutputStream();
                        byte[] buf = new byte[1024]; int r;
                        while ((r = is.read(buf)) != -1) b.write(buf, 0, r);
                        String res = b.toString("UTF-8");
                        JSONArray arr = new JSONArray(res);
                        int currentCount = arr.length();

                        if (lastCount != -1 && currentCount > lastCount) {
                            // Naya SMS aaya hai! Notification bhejo
                            Notification notification = new Notification.Builder(this, "admin_sms")
                                .setContentTitle("Naya SMS aaya hai!")
                                .setContentText("Admin App kholo aur REFRESH dabao.")
                                .setSmallIcon(android.R.drawable.ic_dialog_info)
                                .build();
                            NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                            if (manager != null) manager.notify(1, notification);
                        }
                        lastCount = currentCount;
                    }
                } catch (Exception e) { e.printStackTrace(); }

                try { Thread.sleep(15000); } catch (InterruptedException e) { break; }
            }
        }).start();

        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
