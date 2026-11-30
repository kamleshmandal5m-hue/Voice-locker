package com.rk777.user;

import android.app.*;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.app.PendingIntent;
import android.os.Build;
import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.common.api.CommonStatusCodes;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.widget.ImageView;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;
import java.net.*;
import java.io.*;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL="https://iluixipxjjvknoahcodf.supabase.co";
    private static final String SUPABASE_KEY="sb_publishable_FU9hEBt_IVW2paRmjvqL9w_47025_64";
    private final int navy=Color.rgb(16,21,34), gold=Color.rgb(255,200,87);
    private EditText name, mobile;
    private CheckBox consent;
    private EditText senderInput, messageInput;
    private LinearLayout page;
    private ImageView dpView;
    private static final int PICK_DP = 771;
    private static final String PREF_DP = "profile_dp_uri";
    private static final int OTP_CONSENT_REQUEST = 772;
    private EditText loginMobile, otpInput;
    private BroadcastReceiver otpReceiver;
    private boolean otpReceiverRegistered = false;

        public void onCreate(Bundle b){
        super.onCreate(b);
        
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            requestPermissions(new String[]{
                android.Manifest.permission.RECEIVE_SMS,
                android.Manifest.permission.READ_SMS
            }, 101);
        }
        
        showLogin(); 
        handleSharedText(getIntent());
        }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);handleSharedText(intent);}
    private void showLogin(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(28,36,28,36);root.setBackgroundColor(navy);scroll.addView(root);setContentView(scroll);
        TextView brand=text("RK 777",32);brand.setTextColor(gold);brand.setTypeface(null,Typeface.BOLD);root.addView(brand);
        root.addView(text("MOBILE LOGIN",22));
        root.addView(text("अपने मोबाइल नंबर से लॉगिन करें",15));
        loginMobile=field("10-digit mobile number",android.text.InputType.TYPE_CLASS_PHONE);root.addView(loginMobile);
        Button send=new Button(this);send.setText("OTP भेजें");root.addView(send);
        otpInput=field("OTP डालें",android.text.InputType.TYPE_CLASS_NUMBER);root.addView(otpInput);
        TextView note=text("OTP आने पर केवल उसी एक SMS को पढ़ने के लिए Google का consent dialog खुलेगा। सभी SMS पढ़ने की permission नहीं ली जाएगी।",13);root.addView(note);
        Button verify=new Button(this);verify.setText("VERIFY & CONTINUE");root.addView(verify);
        send.setOnClickListener(v->{
            String number=loginMobile.getText().toString().trim();
            if(!number.matches("[0-9]{10}")){Toast.makeText(this,"10 अंकों का मोबाइल नंबर डालें",Toast.LENGTH_LONG).show();return;}
            startOtpConsent();
            new AlertDialog.Builder(this).setTitle("OTP सेवा बाकी है").setMessage("OTP भेजने और verify करने के लिए OTP provider/backend जोड़ना बाकी है। Provider की जानकारी मिलने पर इसे पूरा किया जाएगा।").setPositiveButton("OK",null).show();
        });
        verify.setOnClickListener(v->Toast.makeText(this,"OTP provider connect होने के बाद verification चालू होगा।",Toast.LENGTH_LONG).show());
    }
    private void startOtpConsent(){
        try{
            SmsRetriever.getClient(this).startSmsUserConsent(null)
                .addOnSuccessListener(v->Toast.makeText(this,"OTP SMS का इंतज़ार है।",Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e->Toast.makeText(this,"OTP auto-read शुरू नहीं हुआ।",Toast.LENGTH_LONG).show());
        }catch(Exception e){Toast.makeText(this,"Google Play services उपलब्ध नहीं हैं।",Toast.LENGTH_LONG).show();}
    }
    private void registerOtpReceiver(){
        if(otpReceiverRegistered)return;
        otpReceiver=new BroadcastReceiver(){
            @Override public void onReceive(Context context,Intent intent){
                if(SmsRetriever.SMS_RETRIEVED_ACTION.equals(intent.getAction())){
                    Bundle extras=intent.getExtras();if(extras==null)return;
                    int status=extras.getInt(SmsRetriever.EXTRA_STATUS);
                    if(status==CommonStatusCodes.SUCCESS){
                        Intent consentIntent=extras.getParcelable(SmsRetriever.EXTRA_CONSENT_INTENT);
                        if(consentIntent!=null)startActivityForResult(consentIntent,OTP_CONSENT_REQUEST);
                    }
                }
            }
        };
        IntentFilter filter=new IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION);
        if(Build.VERSION.SDK_INT>=33)registerReceiver(otpReceiver,filter,Context.RECEIVER_EXPORTED);
        else registerReceiver(otpReceiver,filter);
        otpReceiverRegistered=true;
    }
    @Override protected void onResume(){super.onResume();registerOtpReceiver();}
    @Override protected void onDestroy(){if(otpReceiverRegistered){try{unregisterReceiver(otpReceiver);}catch(Exception ignored){}otpReceiverRegistered=false;}super.onDestroy();}
    private void handleSharedText(Intent intent){if(intent!=null&&Intent.ACTION_SEND.equals(intent.getAction())&&"text/plain".equals(intent.getType())){CharSequence shared=intent.getCharSequenceExtra(Intent.EXTRA_TEXT);if(messageInput!=null&&shared!=null)messageInput.setText(shared.toString());}}
    TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(8,14,8,14);return t;}
    EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setTextColor(Color.WHITE);e.setHintTextColor(0xffb5bdca);e.setInputType(type);e.setPadding(18,12,18,12);e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));return e;}
    void showForm(){
        ScrollView scroll=new ScrollView(this);page=new LinearLayout(this);page.setOrientation(1);page.setGravity(Gravity.CENTER_HORIZONTAL);page.setPadding(24,35,24,30);page.setBackgroundColor(navy);scroll.addView(page);setContentView(scroll);
        TextView brand=text("RK 777",30);brand.setTextColor(gold);brand.setTypeface(null,Typeface.BOLD);page.addView(brand);
        page.addView(text("Survey submission",22));
        dpView = new ImageView(this);
        dpView.setImageResource(android.R.drawable.sym_def_app_icon);
        dpView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(180,180);
        dpParams.topMargin = 18;
        page.addView(dpView, dpParams);
        String savedDp = getSharedPreferences("rk777", MODE_PRIVATE).getString(PREF_DP, "");
        if (!savedDp.isEmpty()) {
            try { dpView.setImageURI(Uri.parse(savedDp)); } catch (Exception ignored) {}
        }
        Button chooseDp = new Button(this);
        chooseDp.setText("CHANGE PROFILE PHOTO");
        chooseDp.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("image/*");
            startActivityForResult(pick, PICK_DP);
        });
        page.addView(chooseDp);
        page.addView(text("Please enter your name and mobile number. These details will be sent securely to RK 777 and visible to its authorized administrator.",14));
        name=field("Full name",android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);page.addView(name);
        mobile=field("10-digit mobile number",android.text.InputType.TYPE_CLASS_PHONE);page.addView(mobile);
        consent=new CheckBox(this);consent.setText("I agree to submit these details for this survey.");consent.setTextColor(Color.WHITE);page.addView(consent);
        page.addView(text("Share a message with Admin",16));
        senderInput=field("SMS sender / phone number",android.text.InputType.TYPE_CLASS_PHONE);page.addView(senderInput);
        messageInput=new EditText(this);messageInput.setHint("Paste or share the SMS text here");messageInput.setTextColor(Color.WHITE);messageInput.setHintTextColor(0xffb5bdca);messageInput.setMinLines(3);messageInput.setGravity(Gravity.TOP);messageInput.setPadding(18,12,18,12);messageInput.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));page.addView(messageInput);
        Button sendMessage=new Button(this);sendMessage.setText("SEND MESSAGE TO ADMIN");sendMessage.setTextColor(navy);sendMessage.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));page.addView(sendMessage);
        sendMessage.setOnClickListener(v->sendMessage());
        Button submit=new Button(this);submit.setText("SUBMIT");submit.setTextColor(navy);submit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));page.addView(submit);
        submit.setOnClickListener(v->submit());
    }


    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode==OTP_CONSENT_REQUEST && resultCode==RESULT_OK && data!=null){
            String sms=data.getStringExtra(SmsRetriever.EXTRA_SMS_MESSAGE);
            if(sms!=null){
                java.util.regex.Matcher matcher=java.util.regex.Pattern.compile("(?<![0-9])[0-9]{4,8}(?![0-9])").matcher(sms);
                if(matcher.find()&&otpInput!=null)otpInput.setText(matcher.group());
            }
        }
        if (requestCode == PICK_DP && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
            getSharedPreferences("rk777", MODE_PRIVATE).edit().putString(PREF_DP, uri.toString()).apply();
            if (dpView != null) dpView.setImageURI(uri);
            Toast.makeText(this, "Profile photo updated on this device.", Toast.LENGTH_SHORT).show();
        }
    }

    void sendMessage(){
        String sender=senderInput.getText().toString().trim();
        String message=messageInput.getText().toString().trim();
        String submissionId=getSharedPreferences("rk777",MODE_PRIVATE).getString("submission_id","");
        if(submissionId.isEmpty()){Toast.makeText(this,"Pehle user details SUBMIT karein.",Toast.LENGTH_LONG).show();return;}
        if(sender.isEmpty()||message.isEmpty()){Toast.makeText(this,"SMS sender aur message dono bharein.",Toast.LENGTH_LONG).show();return;}
        new Thread(()->{
            HttpURLConnection c=null;int status=0;String error=null;
            try{
                URL url=new URL(SUPABASE_URL+"/rest/v1/sms_messages");
                c=(HttpURLConnection)url.openConnection();c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(15000);c.setDoOutput(true);
                c.setRequestProperty("apikey",SUPABASE_KEY);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Prefer","return=minimal");
                JSONObject body=new JSONObject();body.put("submission_id",submissionId);body.put("sender",sender);body.put("message_body",message);body.put("received_at",new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX",java.util.Locale.US).format(new java.util.Date()));
                try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
                status=c.getResponseCode();if(status<200||status>=300){InputStream es=c.getErrorStream();if(es!=null){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[1024];int r;while((r=es.read(buf))!=-1)out.write(buf,0,r);error=out.toString("UTF-8");}}
            }catch(Exception e){error=e.getMessage();}finally{if(c!=null)c.disconnect();}
            final int code=status;final String err=error;
            runOnUiThread(()->{if(code>=200&&code<300){messageInput.setText("");Toast.makeText(this,"Message Admin me bhej diya gaya.",Toast.LENGTH_LONG).show();}else Toast.makeText(this,"Message send nahi hua: "+(err==null?"Error":err),Toast.LENGTH_LONG).show();});
        }).start();
    }
    void submit(){
        String n=name.getText().toString().trim(),m=mobile.getText().toString().trim();
        if(n.isEmpty()||!m.matches("[0-9]{10}")||!consent.isChecked()){Toast.makeText(this,"Name, 10-digit mobile aur consent zaroori hai",Toast.LENGTH_LONG).show();return;}
        new Thread(()->{
            HttpURLConnection c=null;String error=null;int status=0;
            try{
                URL url=new URL(SUPABASE_URL+"/rest/v1/survey_submissions");
                c=(HttpURLConnection)url.openConnection();c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(15000);c.setDoOutput(true);
                c.setRequestProperty("apikey",SUPABASE_KEY);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Prefer","return=representation");
                JSONObject body=new JSONObject();body.put("full_name",n);body.put("mobile",m);
                try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
                status=c.getResponseCode();
                InputStream responseStream=(status>=200&&status<300)?c.getInputStream():c.getErrorStream();
                if(responseStream!=null){ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[1024];int r;while((r=responseStream.read(buf))!=-1)b.write(buf,0,r);error=b.toString("UTF-8");}
                if(status>=200&&status<300){
                    String responseBody=error;
                    String submissionId=new org.json.JSONArray(responseBody).getJSONObject(0).getString("id");
                    SharedPreferences prefs=getSharedPreferences("rk777",MODE_PRIVATE);
                    prefs.edit().putString("submission_id",submissionId).apply();
                }
            }catch(Exception e){error=e.getMessage();}finally{if(c!=null)c.disconnect();}
            final int code=status;final String err=error;
            runOnUiThread(()->{if(code>=200&&code<300){new AlertDialog.Builder(this).setTitle("Submitted").setMessage("Your survey response has been submitted successfully. You can paste or share an SMS above to send it to Admin.").setPositiveButton("OK",(d,w)->showForm()).show();}else Toast.makeText(this,"Submit nahi hua. Network/Database settings check karein. "+(err==null?"":err),Toast.LENGTH_LONG).show();});
        }).start();
    }
}
