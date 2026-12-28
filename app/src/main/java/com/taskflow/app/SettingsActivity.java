package com.taskflow.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import java.util.Calendar;

public class SettingsActivity extends Activity {
    private static final String CHANNEL_ID="taskflow_reminders";
    private static final int REQUEST_NOTIFICATIONS=4102;
    private SharedPreferences prefs;
    private LinearLayout page;
    private Switch reminderSwitch;
    private TextView reminderTime;
    @Override public void onCreate(Bundle state){
        super.onCreate(state);prefs=getSharedPreferences("taskflow_settings",MODE_PRIVATE);createChannel();build();
    }
    private void build(){
        page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(20),dp(22),dp(20),dp(24));page.setBackgroundColor(bg());
        ScrollView scroll=new ScrollView(this);LinearLayout content=new LinearLayout(this);content.setOrientation(1);scroll.addView(content);
        TextView back=label("‹  BACK",11,cyan(),true);content.addView(back);back.setOnClickListener(v->finish());
        TextView heading=label("Your workspace.\nYour rules.",29,fg(),true);heading.setPadding(0,dp(18),0,dp(8));content.addView(heading);
        content.addView(label("PERSONALIZE TASKFLOW",10,muted(),true));
        section(content,"APPEARANCE");
        LinearLayout themeCard=card(content);themeCard.addView(label("Color theme",14,fg(),true));
        Spinner theme=new Spinner(this);String[] themes={"System default","Dark","Light"};theme.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,themes));
        theme.setSelection(prefs.getInt("theme_mode",0));themeCard.addView(theme);
        theme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int pos,long id){prefs.edit().putInt("theme_mode",pos).apply();Toast.makeText(SettingsActivity.this,"Theme preference saved. Full theme refresh is applied when the app restarts.",Toast.LENGTH_SHORT).show();}
        });
        section(content,"REMINDERS");
        LinearLayout rem=card(content);
        reminderSwitch=new Switch(this);reminderSwitch.setText("Daily planning reminder");reminderSwitch.setTextColor(fg());
        reminderSwitch.setChecked(prefs.getBoolean("daily_reminder",false));rem.addView(reminderSwitch);
        reminderTime=label("Reminder time: "+String.format("%02d:%02d",prefs.getInt("reminder_hour",9),prefs.getInt("reminder_minute",0)),12,muted(),false);
        reminderTime.setPadding(0,dp(9),0,dp(8));rem.addView(reminderTime);
        Button choose=new Button(this);choose.setText("Choose reminder time");choose.setAllCaps(false);rem.addView(choose);
        choose.setOnClickListener(v->{Calendar c=Calendar.getInstance();new TimePickerDialog(this,(tp,h,m)->{prefs.edit().putInt("reminder_hour",h).putInt("reminder_minute",m).apply();reminderTime.setText("Reminder time: "+String.format("%02d:%02d",h,m));if(reminderSwitch.isChecked())scheduleReminder();},prefs.getInt("reminder_hour",9),prefs.getInt("reminder_minute",0),true).show();});
        reminderSwitch.setOnCheckedChangeListener((b,on)->{if(on)enableReminder();else{prefs.edit().putBoolean("daily_reminder",false).apply();cancelReminder();}});
        Button test=new Button(this);test.setText("Send test notification");test.setAllCaps(false);rem.addView(test);test.setOnClickListener(v->showTestNotification());
        section(content,"DATA & PRIVACY");
        LinearLayout data=card(content);
        Button export=new Button(this);export.setText("Export task backup");export.setAllCaps(false);data.addView(export);export.setOnClickListener(v->startActivity(new Intent(this,BackupActivity.class).setAction("EXPORT")));
        Button importB=new Button(this);importB.setText("Restore task backup");importB.setAllCaps(false);data.addView(importB);importB.setOnClickListener(v->startActivity(new Intent(this,BackupActivity.class).setAction("IMPORT")));
        Button clear=new Button(this);clear.setText("Clear completed tasks");clear.setAllCaps(false);data.addView(clear);clear.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Delete all completed tasks from this device?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{TaskDbHelper db=new TaskDbHelper(this);int n=db.clearCompleted();db.close();Toast.makeText(this,n+" completed tasks removed",Toast.LENGTH_SHORT).show();}).show());
        section(content,"ACCOUNT");
        LinearLayout account=card(content);account.addView(label("Sign in to your TaskFlow account to prepare for account-based access.",12,muted(),false));
        Button signIn=new Button(this);signIn.setText("Open account");signIn.setAllCaps(false);account.addView(signIn);signIn.setOnClickListener(v->startActivity(new Intent(this,AccountActivity.class)));
        section(content,"ABOUT");
        TextView about=label("TASKFLOW  •  PERSONAL EDITION\nOffline tasks are stored on this device. Cloud task sync is not enabled yet.",11,muted(),false);about.setGravity(Gravity.CENTER);about.setPadding(0,dp(22),0,dp(12));content.addView(about);
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        Button backButton=new Button(this);backButton.setText("Done");backButton.setAllCaps(false);page.addView(backButton,new LinearLayout.LayoutParams(-1,dp(48)));backButton.setOnClickListener(v->finish());
        setContentView(page);
    }
    private void section(LinearLayout p,String title){TextView t=label(title,10,cyan(),true);t.setPadding(0,dp(22),0,dp(9));p.addView(t);}
    private LinearLayout card(LinearLayout p){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(13),dp(14),dp(13));c.setBackground(round(panel(),16));p.addView(c);return c;}
    private void enableReminder(){
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},REQUEST_NOTIFICATIONS);return;}
        prefs.edit().putBoolean("daily_reminder",true).apply();scheduleReminder();Toast.makeText(this,"Daily reminder enabled",0).show();
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==REQUEST_NOTIFICATIONS){boolean ok=g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED;if(ok){prefs.edit().putBoolean("daily_reminder",true).apply();scheduleReminder();}else{reminderSwitch.setChecked(false);prefs.edit().putBoolean("daily_reminder",false).apply();}}}
    private void scheduleReminder(){
        AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE);if(a==null)return;
        Intent i=new Intent(this,ReminderReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(this,701,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));
        Calendar c=Calendar.getInstance();c.set(Calendar.HOUR_OF_DAY,prefs.getInt("reminder_hour",9));c.set(Calendar.MINUTE,prefs.getInt("reminder_minute",0));c.set(Calendar.SECOND,0);
        if(c.getTimeInMillis()<=System.currentTimeMillis())c.add(Calendar.DAY_OF_YEAR,1);
        a.setInexactRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
    }
    private void cancelReminder(){AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE);Intent i=new Intent(this,ReminderReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(this,701,i,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));if(a!=null)a.cancel(pi);pi.cancel();}
    private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL_ID,"Task reminders",NotificationManager.IMPORTANCE_DEFAULT);c.setDescription("TaskFlow planning reminders");((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
    private void showTestNotification(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},REQUEST_NOTIFICATIONS);return;}NotificationManager m=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(m!=null)m.notify(702,buildNotification(this));}
    static Notification buildNotification(Context c){Notification.Builder b=new Notification.Builder(c).setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("A fresh start with TaskFlow").setContentText("Take a moment to review your plans for today.").setAutoCancel(true);if(Build.VERSION.SDK_INT>=26)b.setChannelId(CHANNEL_ID);return b.build();}
    private int bg(){return prefs.getInt("theme_mode",0)==2?0xFFF4F7FC:0xFF080D19;}
    private int panel(){return prefs.getInt("theme_mode",0)==2?0xFFFFFFFF:0xFF111A2C;}
    private int fg(){return prefs.getInt("theme_mode",0)==2?0xFF17243A:0xFFF1F6FF;}
    private int muted(){return prefs.getInt("theme_mode",0)==2?0xFF64748B:0xFF8B9BB5;}
    private int cyan(){return 0xFF43A8FF;}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable round(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
}
