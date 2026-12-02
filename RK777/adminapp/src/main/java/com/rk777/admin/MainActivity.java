RK777/adminapp/src/main/java/com/rk777/admin/MainActivity.java

package com.rk777.admin;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL = "https://iluixipxjjvknoahcodf.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_FU9hEBt_IVW2paRmjvqL9w_47025_64";
    private static final String ADMIN_USER = "admin";
    private String currentPassword = "1234";

    private final int bg=0xfff3f6fc, ink=0xff17233c, muted=0xff7b879b, white=Color.WHITE;
    private final int[] accents={0xff536dfe,0xff00a98f,0xffff9b45,0xffdf5b91,0xff2799d6,0xff9270df};
    private LinearLayout list;
    private TextView totalText,statusText,updatedText;
    private Button refreshButton;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xff17254b);
        getWindow().setNavigationBarColor(0xff17254b);
        if(android.os.Build.VERSION.SDK_INT>=21) getWindow().getDecorView().setSystemUiVisibility(0);
        
        SharedPreferences prefs = getSharedPreferences("admin_prefs", MODE_PRIVATE);
        currentPassword = prefs.getString("admin_pass", "1234");

        showLoginScreen(); 
    }

    private void showLoginScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setBackgroundColor(0xff080f20);
        page.setPadding(dp(30), dp(30), dp(30), dp(30));

        TextView title = text("ADMIN LOGIN", 24, white, true);
        title.setGravity(Gravity.CENTER);
        page.addView(title, lp(-1, -2));

        TextView sub = text("Enter your credentials to continue", 12, 0xff9ba9c0, false);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = lp(-1, -2); subLp.topMargin = dp(5); subLp.bottomMargin = dp(20);
        page.addView(sub, subLp);

        EditText etUser = new EditText(this);
        etUser.setHint("Username (e.g. admin)");
        etUser.setSingleLine(true);
        etUser.setTextColor(Color.WHITE);
        etUser.setHintTextColor(0xff7b879b);
        etUser.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff00a98f));
        page.addView(etUser, lp(-1, dp(50)));

        EditText etPass = new EditText(this);
        etPass.setHint("Password");
        etPass.setSingleLine(true);
        etPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPass.setTextColor(Color.WHITE);
        etPass.setHintTextColor(0xff7b879b);
        etPass.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff00a98f));
        LinearLayout.LayoutParams passLp = lp(-1, dp(50)); passLp.topMargin = dp(15);
        page.addView(etPass, passLp);

        Button btnLogin = new Button(this);
        btnLogin.setText("LOGIN");
        btnLogin.setTextColor(Color.WHITE);
        btnLogin.setBackground(gradient(0xff00a98f, 0xff007b66, 12));
        LinearLayout.LayoutParams btnLp = lp(-1, dp(50)); btnLp.topMargin = dp(25);
        page.addView(btnLogin, btnLp);

        btnLogin.setOnClickListener(v -> {
            String u = etUser.getText().toString().trim();
            String p = etPass.getText().toString().trim();
            if (u.equals(ADMIN_USER) && p.equals(currentPassword)) {
                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                showDashboard(); 
                loadSubmissions();
            } else {
                Toast.makeText(this, "Invalid Username or Password!", Toast.LENGTH_SHORT).show();
            }
        });

        setContentView(page);
    }

    private void showSettingsScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xff080f20);
        LinearLayout page = column();
        pad(page, 20, 20, 20, 20);
        scroll.addView(page);

        TextView back = text("‹  BACK", 13, 0xff8edfff, true);
        back.setOnClickListener(v -> { showDashboard(); loadSubmissions(); });
        page.addView(back, lp(-1, 42));

        TextView title = text("CHANGE PASSWORD", 22, white, true);
        LinearLayout.LayoutParams tp = lp(-1, -2); tp.topMargin = dp(20);
        page.addView(title, tp);

        EditText etOld = new EditText(this);
        etOld.setHint("Current Password");
        etOld.setSingleLine(true);
        etOld.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etOld.setTextColor(Color.WHITE);
        etOld.setHintTextColor(0xff7b879b);
        etOld.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffff5365));
        LinearLayout.LayoutParams oldLp = lp(-1, dp(50)); oldLp.topMargin = dp(20);
        page.addView(etOld, oldLp);

        EditText etNew = new EditText(this);
        etNew.setHint("New Password");
        etNew.setSingleLine(true);
        etNew.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etNew.setTextColor(Color.WHITE);
        etNew.setHintTextColor(0xff7b879b);
        etNew.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff00a98f));
        LinearLayout.LayoutParams newLp = lp(-1, dp(50)); newLp.topMargin = dp(15);
        page.addView(etNew, newLp);

        Button btnSave = new Button(this);
        btnSave.setText("SAVE NEW PASSWORD");
        btnSave.setTextColor(Color.WHITE);
        btnSave.setBackground(gradient(0xff00a98f, 0xff007b66, 12));
        LinearLayout.LayoutParams btnLp = lp(-1, dp(50)); btnLp.topMargin = dp(25);
        page.addView(btnSave, btnLp);

        btnSave.setOnClickListener(v -> {
            String oldP = etOld.getText().toString().trim();
            String newP = etNew.getText().toString().trim();

            if (oldP.equals(currentPassword)) {
                if (newP.length() >= 4) {
                    currentPassword = newP;
                    getSharedPreferences("admin_prefs", MODE_PRIVATE).edit().putString("admin_pass", newP).apply();
                    Toast.makeText(this, "Password Changed Successfully!", Toast.LENGTH_LONG).show();
                    showDashboard();
                } else {
                    Toast.makeText(this, "New password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Current Password is incorrect!", Toast.LENGTH_SHORT).show();
            }
        });

        setContentView(scroll);
    }

    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private GradientDrawable gradient(int a,int b,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b}); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    private void pad(View v,int l,int t,int r,int b){v.setPadding(dp(l),dp(t),dp(r),dp(b));}

    private void showDashboard(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff080f20);
        LinearLayout page=column();pad(page,12,12,12,22);scroll.addView(page);setContentView(scroll);

        LinearLayout hero=column();pad(hero,16,15,16,16);hero.setBackground(gradient(0xff5146d8,0xff087fbd,18));
        TextView brand=text("RK 777  •  CONTROL CENTER",10,0xffdceaff,true);hero.addView(brand);
        TextView title=text("Admin Dashboard",23,white,true);LinearLayout.LayoutParams titleLp=lp(-2,-2);titleLp.topMargin=dp(7);hero.addView(title,titleLp);
        TextView sub=text("Live survey submissions overview",11,0xffd9eaff,false);LinearLayout.LayoutParams subLp=lp(-2,-2);subLp.topMargin=dp(3);hero.addView(sub,subLp);
        page.addView(hero,lp(-1,-2));

        LinearLayout summary=row();LinearLayout.LayoutParams sumLp=lp(-1,-2);sumLp.topMargin=dp(10);page.addView(summary,sumLp);
        LinearLayout total=column();pad(total,13,10,12,10);total.setBackground(shape(0xff15223a,16));
        total.addView(text("TOTAL ENTRIES",9,0xffaebbd2,true));
        totalText=text("—",27,0xff42e0c1,true);LinearLayout.LayoutParams numLp=lp(-2,-2);numLp.topMargin=dp(2);total.addView(totalText,numLp);
        total.addView(text("All submissions",9,0xffaebbd2,false));
        summary.addView(total,new LinearLayout.LayoutParams(0,dp(83),1));
        LinearLayout sync=column();pad(sync,13,10,12,10);sync.setBackground(shape(0xff15223a,16));
        sync.addView(text("STATUS",9,0xffaebbd2,true));
        statusText=text("●  CONNECTING",15,0xffffc45e,true);LinearLayout.LayoutParams statusLp=lp(-1,-2);statusLp.topMargin=dp(9);sync.addView(statusText,statusLp);
        sync.addView(text("Tap refresh to sync",9,0xffaebbd2,false));
        LinearLayout.LayoutParams syncLp=new LinearLayout.LayoutParams(0,dp(83),1);syncLp.leftMargin=dp(9);summary.addView(sync,syncLp);

        LinearLayout section=row();LinearLayout.LayoutParams sectionLp=lp(-1,-2);sectionLp.topMargin=dp(16);page.addView(section,sectionLp);
        TextView heading=text("Recent submissions",17,white,true);section.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        
        Button settingsButton=new Button(this);settingsButton.setText("⚙️");settingsButton.setTextSize(14);settingsButton.setTextColor(white);settingsButton.setAllCaps(false);
        settingsButton.setBackground(gradient(0xff536dfe,0xff2799d6,12));settingsButton.setPadding(0,0,0,0);
        LinearLayout.LayoutParams setLp = lp(40,36); setLp.rightMargin = dp(8);
        section.addView(settingsButton, setLp);
        settingsButton.setOnClickListener(v->showSettingsScreen());

        refreshButton=new Button(this);refreshButton.setText("↻ Refresh");refreshButton.setTextSize(11);refreshButton.setTextColor(white);refreshButton.setAllCaps(false);
        refreshButton.setBackground(gradient(0xffff9a25,0xffff5365,12));refreshButton.setPadding(dp(10),0,dp(10),0);
        section.addView(refreshButton,lp(94,36));refreshButton.setOnClickListener(v->loadSubmissions());

        LinearLayout statusRow=row();LinearLayout.LayoutParams srp=lp(-1,-2);srp.topMargin=dp(7);page.addView(statusRow,srp);
        updatedText=text("Newest entries appear first  •  #1 = oldest",9,0xff9ba9c0,false);statusRow.addView(updatedText);
        list=column();LinearLayout.LayoutParams listLp=lp(-1,-2);listLp.topMargin=dp(8);page.addView(list,listLp);

        TextView footer=text("RK 777  •  ADMIN PANEL",9,0xff71809b,true);footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp=lp(-1,-2);flp.topMargin=dp(16);page.addView(footer,flp);
    }

    private void loadSubmissions(){
        if(totalText!=null)statusText.setText("Syncing latest submissions…
