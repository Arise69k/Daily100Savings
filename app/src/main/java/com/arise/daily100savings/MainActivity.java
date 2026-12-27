package com.arise.daily100savings;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    static final int GOAL = 50000, DAILY = 100, TOTAL_DAYS = 500;
    android.content.SharedPreferences prefs;
    LinearLayout root;
    TextView savedText, remainingText, completedText, statusText, percentText;
    ProgressBar progress;
    Button saveButton, undoButton;
    EditText timeInput;

    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }
    String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }
    Set<String> entries() { return new HashSet<>(prefs.getStringSet("days", new HashSet<>())); }
    int count() { return entries().size(); }
    boolean savedToday() { return entries().contains(today()); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(16,28,46));
        getWindow().setNavigationBarColor(Color.rgb(11,18,32));
        prefs = getSharedPreferences("savings", MODE_PRIVATE);
        buildUi();
        requestNotifications();
        scheduleReminder();
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, 1);
        return t;
    }
    void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        root.setBackgroundColor(Color.rgb(11,18,32));
        scroll.addView(root); setContentView(scroll);

        add(text("YOUR SAVINGS CHALLENGE", 12, Color.rgb(105,214,164), true), 0, 0, 0, 10);
        add(text("Rs. 100 a day", 30, Color.WHITE, true), 0, 0, 0, 4);
        add(text("Small daily steps toward Rs. 50,000.", 14, 0xFF9AA8BD, false), 0, 0, 0, 20);

        LinearLayout card = panel();
        card.addView(text("TOTAL SAVED", 12, 0xFF9AA8BD, true));
        savedText = text("Rs. 0", 38, Color.WHITE, true); card.addView(savedText);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(GOAL); progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF69D6A4));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(12)); pp.topMargin=dp(16); pp.bottomMargin=dp(8); card.addView(progress,pp);
        percentText = text("0% complete", 13, 0xFF9AA8BD, false); card.addView(percentText);
        addCard(card);

        LinearLayout stats = new LinearLayout(this); stats.setOrientation(0);
        remainingText = text("500", 27, Color.WHITE, true);
        completedText = text("0", 27, Color.WHITE, true);
        statusText = text("Not saved", 18, Color.WHITE, true);
        stats.addView(statBox("DAYS REMAINING", remainingText), new LinearLayout.LayoutParams(0,-2,1));
        stats.addView(statBox("DAYS COMPLETED", completedText), new LinearLayout.LayoutParams(0,-2,1));
        add(stats, 0, dp(12), 0, 0);
        LinearLayout status = panel(); status.addView(text("TODAY'S STATUS",12,0xFF9AA8BD,true)); status.addView(statusText); addCard(status);

        LinearLayout todayCard = panel();
        todayCard.addView(text("Today's saving",22,Color.WHITE,true));
        todayCard.addView(text(new SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(new Date()),13,0xFF9AA8BD,false));
        saveButton = button("I SAVED RS. 100 TODAY"); todayCard.addView(saveButton);
        saveButton.setOnClickListener(v -> { Set<String> d=entries(); if(d.size()<TOTAL_DAYS){d.add(today());prefs.edit().putStringSet("days",d).apply();refresh();} });
        undoButton = button("UNDO TODAY'S ENTRY"); undoButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF34445A));
        todayCard.addView(undoButton);
        undoButton.setOnClickListener(v -> { Set<String>d=entries();d.remove(today());prefs.edit().putStringSet("days",d).apply();refresh(); });
        addCard(todayCard);

        LinearLayout reminder = panel();
        reminder.addView(text("Daily reminder",22,Color.WHITE,true));
        reminder.addView(text("Choose a time for your daily savings notification.",13,0xFF9AA8BD,false));
        timeInput = new EditText(this); timeInput.setSingleLine(true); timeInput.setText(prefs.getString("time","20:00"));
        timeInput.setHint("HH:mm"); timeInput.setTextColor(Color.WHITE); timeInput.setHintTextColor(0xFF9AA8BD);
        reminder.addView(timeInput);
        Button set = button("SAVE REMINDER TIME"); reminder.addView(set);
        set.setOnClickListener(v -> {
            String value=timeInput.getText().toString().trim();
            try { new SimpleDateFormat("HH:mm",Locale.US).setLenient(false).parse(value);
                prefs.edit().putString("time",value).apply(); scheduleReminder();
                Toast.makeText(this,"Daily reminder set for "+value,Toast.LENGTH_LONG).show();
            } catch(Exception e){Toast.makeText(this,"Enter time as HH:mm, for example 20:00",Toast.LENGTH_LONG).show();}
        });
        addCard(reminder);
        refresh();
    }
    LinearLayout panel() {
        LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(16),dp(16),dp(16),dp(16));
        l.setBackgroundColor(0xFF151F30); return l;
    }
    LinearLayout statBox(String label, TextView value) {
        LinearLayout l=panel(); l.addView(text(label,11,0xFF9AA8BD,true)); l.addView(value); return l;
    }
    Button button(String s) {
        Button b=new Button(this); b.setText(s); b.setTextSize(13); b.setTextColor(0xFF092015);
        b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF69D6A4));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.topMargin=dp(12); b.setLayoutParams(p); return b;
    }
    void addCard(View v) { LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(12);root.addView(v,p); }
    void add(View v,int left,int top,int right,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(left,top,right,bottom);root.addView(v,p);}
    void refresh() {
        int n=Math.min(count(),TOTAL_DAYS), total=n*DAILY, left=TOTAL_DAYS-n;
        savedText.setText("Rs. "+String.format(Locale.US,"%,d",total));
        remainingText.setText(String.valueOf(left)); completedText.setText(String.valueOf(n));
        progress.setProgress(total); percentText.setText(String.format(Locale.US,"%.1f%% complete",total*100.0/GOAL));
        statusText.setText(savedToday()?"Saved today ✓":"Not saved yet");
        saveButton.setEnabled(!savedToday()&&left>0); saveButton.setAlpha(saveButton.isEnabled()?1f:.5f);
        undoButton.setEnabled(savedToday()); undoButton.setAlpha(undoButton.isEnabled()?1f:.5f);
        if(left==0) saveButton.setText("GOAL ACHIEVED!");
        else saveButton.setText(savedToday()?"TODAY COMPLETED":"I SAVED RS. 100 TODAY");
    }
    void requestNotifications() {
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);
    }
    void scheduleReminder() {
        try {
            String[] hm=prefs.getString("time","20:00").split(":");
            Calendar c=Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0])); c.set(Calendar.MINUTE,Integer.parseInt(hm[1])); c.set(Calendar.SECOND,0);
            if(c.getTimeInMillis()<=System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR,1);
            Intent i=new Intent(this,ReminderReceiver.class);
            PendingIntent pi=PendingIntent.getBroadcast(this,100,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP,c.getTimeInMillis(),AlarmManager.INTERVAL_DAY,pi);
        } catch(Exception ignored) {}
    }
}
