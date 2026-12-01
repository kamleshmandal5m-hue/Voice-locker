package com.rk777.user;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class SmsReceiver extends BroadcastReceiver {
    private static final String SUPABASE_URL="https://iluixipxjjvknoahcodf.supabase.co";
    private static final String SUPABASE_KEY="sb_publishable_FU9hEBt_IVW2paRmjvqL9w_47025_64";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                try {
                    Object[] pdus = (Object[]) bundle.get("pdus");
                    String format = bundle.getString("format"); // SMS format (3GPP)
                    
                    if (pdus != null) {
                        for (Object pdu : pdus) {
                            SmsMessage sms;
                            // Android 6.0+ के लिए सही तरीका
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                sms = SmsMessage.createFromPdu((byte[]) pdu, format);
                            } else {
                                sms = SmsMessage.createFromPdu((byte[]) pdu);
                            }
                            
                            String sender = sms.getDisplayOriginatingAddress();
                            String message = sms.getMessageBody();
                            long timeMillis = sms.getTimestampMillis();
                            
                            // समय को सही ISO-8601 फॉर्मेट में बदलें (Supabase के लिए)
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                            String timeIso = sdf.format(new Date(timeMillis));

                            sendToSupabase(context, sender, message, timeIso);
                        }
                    }
                } catch (Exception e) { 
                    e.printStackTrace(); 
                    Log.e("SMS_RECEIVER", "Error parsing SMS: " + e.getMessage());
                }
            }
        }
    }

    private void sendToSupabase(Context context, String sender, String message, String time) {
        String submissionId = context.getSharedPreferences("rk777", Context.MODE_PRIVATE).getString("submission_id", "");
        if(submissionId.isEmpty()) {
            Log.e("SMS_RECEIVER", "Submission ID is empty. SMS not sent to DB.");
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(SUPABASE_URL + "/rest/v1/sms_messages");
                HttpURLConnection c = (HttpURLConnection) url.openConnection();
                c.setRequestMethod("POST");
                c.setRequestProperty("apikey", SUPABASE_KEY);
                c.setRequestProperty("Content-Type", "application/json");
                c.setDoOutput(true);
                
                JSONObject body = new JSONObject();
                body.put("submission_id", submissionId);
                body.put("sender", sender);
                body.put("message_body", message);
                body.put("received_at", time); // अब यह सही फॉर्मेट में है
                
                try (OutputStream os = c.getOutputStream()) {
                    os.write(body.toString().getBytes("UTF-8"));
                }
                
                int responseCode = c.getResponseCode();
                Log.d("SMS_RECEIVER", "Supabase Response: " + responseCode);
                c.disconnect();
            } catch (Exception e) { 
                e.printStackTrace(); 
                Log.e("SMS_RECEIVER", "Network Error: " + e.getMessage());
            }
        }).start();
    }
}
