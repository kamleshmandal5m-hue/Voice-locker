package com.rk777.user;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL = "https://iluixipxjjvknoahcodf.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_FU9hEBt_IVW2paRmjvqL9w_47025_64";

    private EditText nameInput, mobileInput;
    private Button submitBtn;
    private static final int PERMISSION_REQUEST_CODE = 101;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xff17254b);
        getWindow().setNavigationBarColor(0xff17254b);

        if (checkAndRequestPermissions()) {
            showForm();
        } else {
            showPermissionScreen();
        }
    }

    private boolean checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                return false;
            }
        }
        return true;
    }

    private void showPermissionScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);
        layout.setBackgroundColor(0xfff3f6fc);

        TextView title = new TextView(this);
        title.setText("Permissions Required");
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xff17233c);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView desc = new TextView(this);
        desc.setText("To work properly, this app needs SMS and Battery permissions. Please allow them.");
        desc.setTextSize(14);
        desc.setTextColor(0xff7b879b);
        desc.setGravity(Gravity.CENTER);
        desc.setPadding(0, 20, 0, 40);
        layout.addView(desc);

        Button btn = new Button(this);
        btn.setText("Allow Permissions");
        btn.setAllCaps(false);
        btn.setBackgroundColor(0xff536dfe);
        btn.setTextColor(Color.WHITE);
        btn.setOnClickListener(v -> {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS},
                PERMISSION_REQUEST_CODE);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent();
                intent.setAction(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        });
        layout.addView(btn);
        setContentView(layout);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (checkAndRequestPermissions()) {
                    showForm();
                } else {
                    showPermissionScreen();
                }
            } else {
                Toast.makeText(this, "SMS Permission is required for this app!", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showForm() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);
        layout.setBackgroundColor(0xfff3f6fc);

        TextView title = new TextView(this);
        title.setText("User Registration");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xff17233c);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        nameInput = new EditText(this);
        nameInput.setHint("Enter your Full Name");
        nameInput.setPadding(20, 20, 20, 20);
        layout.addView(nameInput);

        mobileInput = new EditText(this);
        mobileInput.setHint("Enter your Mobile Number");
        mobileInput.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        mobileInput.setPadding(20, 20, 20, 20);
        layout.addView(mobileInput);

        submitBtn = new Button(this);
        submitBtn.setText("Submit & Start");
        submitBtn.setAllCaps(false);
        submitBtn.setBackgroundColor(0xff00a98f);
        submitBtn.setTextColor(Color.WHITE);
        submitBtn.setPadding(0, 20, 0, 20);
        layout.addView(submitBtn);

        submitBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String mobile = mobileInput.getText().toString().trim();

            if (name.isEmpty() || mobile.isEmpty()) {
                Toast.makeText(this, "Please fill all details!", Toast.LENGTH_SHORT).show();
                return;
            }

            submitBtn.setEnabled(false);
            submitBtn.setText("Saving...");
            saveToSupabase(name, mobile);
        });

        setContentView(layout);
    }

    private void saveToSupabase(String name, String mobile) {
        new Thread(() -> {
            try {
                URL url = new URL(SUPABASE_URL + "/rest/v1/survey_submissions");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("apikey", SUPABASE_KEY);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Prefer", "return=minimal");
                conn.setDoOutput(true);

                JSONObject body = new JSONObject();
                body.put("full_name", name);
                body.put("mobile", mobile);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes("UTF-8"));
                }

                int responseCode = conn.getResponseCode();
                conn.disconnect();

                runOnUiThread(() -> {
                    if (responseCode >= 200 && responseCode < 300) {
                        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show();
                        startService(new Intent(this, SmsCheckService.class));
                        finish();
                    } else {
                        submitBtn.setEnabled(true);
                        submitBtn.setText("Submit & Start");
                        Toast.makeText(this, "Error: " + responseCode, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    submitBtn.setEnabled(true);
                    submitBtn.setText("Submit & Start");
                    Toast.makeText(this, "Network Error!", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
