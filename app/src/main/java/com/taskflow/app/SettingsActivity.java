package com.taskflow.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

public class SettingsActivity extends Activity {
    private static final String CHANNEL_ID = "taskflow_reminders";
    private static final int REQUEST_NOTIFICATIONS = 4102;
    private SharedPreferences prefs;
    private Switch reminderSwitch;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("taskflow_settings", MODE_PRIVATE);
        createChannel();

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(24), dp(22), dp(24));
        page.setBackgroundColor(0xFF080D19);

        TextView eyebrow = label("TASKFLOW  /  SETTINGS", 11, 0xFF43D3FF, true);
        eyebrow.setLetterSpacing(.12f);
        page.addView(eyebrow);
        TextView heading = label("Make TaskFlow\nyours.", 30, 0xFFF1F6FF, true);
        heading.setPadding(0, dp(14), 0, dp(8));
        page.addView(heading);
        page.addView(label("Control reminders and personalize your workspace.", 14, 0xFF8B9BB5, false));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(round(0xFF111A2C, 18));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(26), 0, dp(14));
        page.addView(card, cp);

        card.addView(label("DAILY REMINDER", 11, 0xFF43D3FF, true));
        TextView description = label("Get a gentle reminder every day at approximately 9:00 AM.", 13, 0xFF8B9BB5, false);
        description.setPadding(0, dp(8), 0, dp(12));
        card.addView(description);

        reminderSwitch = new Switch(this);
        reminderSwitch.setText("Daily task reminder");
        reminderSwitch.setTextColor(0xFFF1F6FF);
        reminderSwitch.setChecked(prefs.getBoolean("daily_reminder", false));
        card.addView(reminderSwitch);
        reminderSwitch.setOnCheckedChangeListener((button, enabled) -> {
            if (enabled) enableReminder();
            else {
                prefs.edit().putBoolean("daily_reminder", false).apply();
                cancelReminder();
                Toast.makeText(this, "Daily reminder turned off", Toast.LENGTH_SHORT).show();
            }
        });

        Button test = new Button(this);
        test.setText("Send test notification");
        test.setAllCaps(false);
        page.addView(test, new LinearLayout.LayoutParams(-1, dp(52)));
        test.setOnClickListener(v -> showTestNotification());

        TextView appearance = label("APP APPEARANCE", 11, 0xFF43D3FF, true);
        appearance.setPadding(0, dp(25), 0, dp(8));
        page.addView(appearance);
        TextView theme = label("Midnight navy  •  Electric blue  •  Silver", 14, 0xFFF1F6FF, true);
        theme.setPadding(dp(15), dp(17), dp(15), dp(17));
        theme.setBackground(round(0xFF111A2C, 14));
        page.addView(theme);

        TextView about = label("TASKFLOW  •  VERSION 1.0\nYour tasks stay saved on this device.", 11, 0xFF8B9BB5, false);
        about.setGravity(Gravity.CENTER);
        about.setPadding(0, dp(30), 0, dp(15));
        page.addView(about);

        Button back = new Button(this);
        back.setText("Back to dashboard");
        back.setAllCaps(false);
        page.addView(back, new LinearLayout.LayoutParams(-1, dp(50)));
        back.setOnClickListener(v -> finish());
        setContentView(page);
    }

    private void enableReminder() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
            return;
        }
        prefs.edit().putBoolean("daily_reminder", true).apply();
        scheduleReminder();
        Toast.makeText(this, "Daily reminder enabled", Toast.LENGTH_SHORT).show();
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            boolean granted = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
            if (granted) {
                prefs.edit().putBoolean("daily_reminder", true).apply();
                scheduleReminder();
                Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show();
            } else {
                reminderSwitch.setChecked(false);
                prefs.edit().putBoolean("daily_reminder", false).apply();
                Toast.makeText(this, "Allow notifications in Android settings to use reminders", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void scheduleReminder() {
        AlarmManager alarms = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarms == null) return;
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(this, 701, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Calendar when = Calendar.getInstance();
        when.set(Calendar.HOUR_OF_DAY, 9);
        when.set(Calendar.MINUTE, 0);
        when.set(Calendar.SECOND, 0);
        if (when.getTimeInMillis() <= System.currentTimeMillis()) when.add(Calendar.DAY_OF_YEAR, 1);
        alarms.setInexactRepeating(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pending);
    }

    private void cancelReminder() {
        AlarmManager alarms = (AlarmManager) getSystemService(ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(this, 701, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        if (alarms != null) alarms.cancel(pending);
        pending.cancel();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Task reminders", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Daily reminders to review your tasks");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void showTestNotification() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
            Toast.makeText(this, "Allow notifications, then tap the test button again", Toast.LENGTH_LONG).show();
            return;
        }
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(702, buildNotification(this));
    }

    static Notification buildNotification(android.content.Context context) {
        Notification.Builder builder = new Notification.Builder(context)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("A fresh start with TaskFlow")
                .setContentText("Take a moment to review your tasks for today.")
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT >= 26) builder.setChannelId(CHANNEL_ID);
        return builder.build();
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        return t;
    }
    private android.graphics.drawable.GradientDrawable round(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
}
