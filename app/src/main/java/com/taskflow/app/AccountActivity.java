package com.taskflow.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class AccountActivity extends Activity {
    private EditText email,password,name;
    private TextView status;
    private boolean signup=false;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private SharedPreferences securePrefs;
    @Override protected void onCreate(Bundle b){super.onCreate(b);build();try{
        MasterKey key=new MasterKey.Builder(this).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();
        securePrefs=EncryptedSharedPreferences.create(this,"taskflow_secure_session",key,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
    }catch(Exception e){status.setText("Secure session storage is unavailable on this device.");}}
    private void build(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(25),dp(22),dp(22));root.setBackgroundColor(0xFF080D19);
        TextView back=txt("‹  BACK",11,0xFF43D3FF,true);root.addView(back);back.setOnClickListener(v->finish());
        TextView title=txt("Your TaskFlow\naccount.",30,0xFFF1F6FF,true);title.setPadding(0,dp(24),0,dp(8));root.addView(title);
        root.addView(txt("Sign in or create an account. Your local tasks remain on this device.",13,0xFF8B9BB5,false));
        name=field("Display name (for sign up)");root.addView(name);
        email=field("Email address");root.addView(email);
        password=field("Password");password.setInputType(129);root.addView(password);
        Button mode=new Button(this);mode.setText("Switch to create account");mode.setAllCaps(false);root.addView(mode);mode.setOnClickListener(v->{signup=!signup;name.setVisibility(signup?0:8);mode.setText(signup?"Switch to sign in":"Switch to create account");});
        Button submit=new Button(this);submit.setText("Continue");submit.setAllCaps(false);root.addView(submit);submit.setOnClickListener(v->authenticate());
        Button signout=new Button(this);signout.setText("Sign out on this device");signout.setAllCaps(false);root.addView(signout);signout.setOnClickListener(v->{if(securePrefs!=null){securePrefs.edit().clear().apply();status.setText("Signed out locally.");}});
        status=txt("",12,0xFF43D3FF,false);status.setPadding(0,dp(15),0,0);root.addView(status);
        TextView note=txt("Account sign-in is separate from task cloud sync. Tasks are still stored offline; remote synchronization will be added and tested separately.",11,0xFF8B9BB5,false);note.setPadding(0,dp(24),0,0);root.addView(note);
        setContentView(root);
    }
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(0xFF8B9BB5);e.setTextColor(0xFFF1F6FF);e.setPadding(dp(12),dp(10),dp(12),dp(10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(54));p.setMargins(0,dp(12),0,0);e.setLayoutParams(p);return e;}
    private void authenticate(){
        String em=email.getText().toString().trim(),pw=password.getText().toString();
        if(em.isEmpty()||pw.length()<6){status.setText("Enter a valid email and a password of at least 6 characters.");return;}
        String url=BuildConfig.SUPABASE_URL,key=BuildConfig.SUPABASE_PUBLISHABLE_KEY;
        if(url.isEmpty()||key.isEmpty()||url.contains("YOUR_PROJECT")){status.setText("Supabase is not configured in the build yet.");return;}
        status.setText("Connecting securely…");
        String display=name.getText().toString().trim();
        worker.execute(()->{
            try{
                String endpoint=url.replaceAll("/+$","")+"/auth/v1/"+(signup?"signup":"token?grant_type=password");
                JSONObject payload=new JSONObject();payload.put("email",em);payload.put("password",pw);
                if(signup){JSONObject meta=new JSONObject();meta.put("display_name",display);payload.put("data",meta);}
                HttpURLConnection c=(HttpURLConnection)new URL(endpoint).openConnection();
                c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setDoOutput(true);
                c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("apikey",key);
                c.setRequestProperty("Authorization","Bearer "+key);
                try(OutputStream out=c.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
                int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();
                StringBuilder body=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)body.append(line);}
                JSONObject result=new JSONObject(body.toString());
                if(code>=200&&code<300){
                    String access=result.optString("access_token","");
                    if(!access.isEmpty()&&securePrefs!=null){securePrefs.edit().putString("access_token",access).putString("refresh_token",result.optString("refresh_token","")).putString("email",em).apply();}
                    runOnUiThread(()->status.setText(signup?"Account created. Check your email if confirmation is required.":"Signed in successfully."));
                }else{
                    String message=result.optString("msg",result.optString("message",result.optString("error_description","Request failed ("+code+")")));
                    runOnUiThread(()->status.setText(message));
                }
                c.disconnect();
            }catch(Exception ex){runOnUiThread(()->status.setText("Connection failed: "+ex.getMessage()));}
        });
    }
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT,1);return t;}
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    @Override protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
}
