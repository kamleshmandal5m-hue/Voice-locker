package com.rk777.user;

import android.app.*;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

public class SmsCheckService extends Service {
    private static final String CHANNEL_ID = "RK777_Service";

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "SMS Service", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                builder = new Notification.Builder(this, CHANNEL_ID);
            } else {
                builder = new Notification.Builder(this);
            }
            Notification notification = builder
                    .setContentTitle("RK777 is Active")
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .build();

            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(1, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(1, notification);
            }
        } catch (Exception e) {
            Log.e("SmsService", "Foreground start error: " + e.getMessage());
        }

        // यहाँ आपका बाकी सर्विस का कोड (Supabase चेक करने वाला) रहेगा...
        // (जो मैंने पहले दिया था)
        
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
