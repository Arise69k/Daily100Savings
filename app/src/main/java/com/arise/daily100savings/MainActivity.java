package com.arise.daily100savings;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
 static final int GOAL=50000, DAILY=100, START=300, START_DAYS=3;
 static final int BG=0xFF0B1020, CARD=0xFF151F33, MUTED=0xFFA5B4C7, WHITE=0xFFF8FAFC, GREEN=0xFF34D399, BLUE=0xFF8AB4FF, RED=0xFFFB7185;
 SharedPreferences prefs; LinearLayout root; TextView daysLeft,completed,missed,status,todayText,dateText,percent,leftText,reminderInfo; ProgressBar bar; Button save,undo;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 Set<String> set(String key){Set<String>s=prefs.getStringSet(key,Collections.emptySet());return new HashSet<>(s==null?Collections.emptySet():s);}
 Set<String> entries(){return set("days");}
 boolean savedToday(){return entries().contains(today());}
 boolean missedToday(){return set("missed").contains(today());}
 int total(){return Math.min(GOAL,START+entries().size()*DAILY);}
 int left(){return Math.max(0,GOAL-total());}
 int daysLeftCount(){return (left()+DAILY-1)/DAILY;}
 int done(){return Math.min(500,START_DAYS+entries().size());}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout card(){LinearLayout l=column();l.setPadding(dp(18),dp(17),dp(18),dp(17));GradientDrawable panel=shape(CARD,22);panel.setStroke(dp(1),0xFF26344B);l.setBackground(panel);return l;}
 void add(View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);root.addView(v,p);}
 void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 TextView heading(String s){return text(s,12,MUTED,true);}
 Button button(String s,int color,int fg){Button b=new Button(this);b.setText(s);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(fg);b.setGravity(Gravity.CENTER);b.setIncludeFontPadding(false);b.setLetterSpacing(0.015f);b.setPadding(dp(16),0,dp(16),0);b.setMinHeight(dp(54));b.setMinimumHeight(dp(54));GradientDrawable base=shape(color,16);base.setStroke(dp(1),0x24FFFFFF);GradientDrawable mask=shape(Color.WHITE,16);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x35FFFFFF),base,mask));b.setElevation(dp(2));b.setStateListAnimator(null);b.setClickable(true);b.setFocusable(true);return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);prefs=getSharedPreferences("savings",MODE_PRIVATE);build();askNotifications();ReminderScheduler.resume(this);}
 void build(){
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);root=column();root.setPadding(dp(20),dp(20),dp(20),dp(30));root.setBackgroundColor(BG);sc.addView(root);setContentView(sc);
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setOrientation(0);
  LinearLayout brand=column();brand.addView(text("YOUR DAILY MONEY HABIT",11,GREEN,true));brand.addView(text("Daily 100",30,WHITE,true));top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  TextView badge=text("Rs. 50K GOAL",11,BLUE,true);badge.setPadding(dp(13),dp(10),dp(13),dp(10));badge.setBackground(shape(0xFF1D2B45,30));top.addView(badge);add(top,0);
  add(text("Every saved day brings the finish line closer.",14,MUTED,false),5);

  LinearLayout hero=card();hero.setPadding(dp(20),dp(20),dp(20),dp(20));hero.addView(heading("YOUR COUNTDOWN"));
  daysLeft=text("0",54,GREEN,true);LinearLayout.LayoutParams big=new LinearLayout.LayoutParams(-1,-2);big.topMargin=dp(3);hero.addView(daysLeft,big);
  hero.addView(text("saving days to go",15,WHITE,true));gap(hero,16);
  View line=new View(this);line.setBackgroundColor(0xFF30415A);hero.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));gap(hero,13);
  hero.addView(heading("YOU'RE ON TRACK TO FINISH"));
  dateText=text("",20,WHITE,true);LinearLayout.LayoutParams dateP=new LinearLayout.LayoutParams(-1,-2);dateP.topMargin=dp(6);hero.addView(dateText,dateP);
  leftText=text("",13,MUTED,false);LinearLayout.LayoutParams leftP=new LinearLayout.LayoutParams(-1,-2);leftP.topMargin=dp(5);hero.addView(leftText,leftP);add(hero,20);

  LinearLayout today=card();today.addView(heading("TODAY'S MOVE"));
  status=text("",19,WHITE,true);LinearLayout.LayoutParams stp=new LinearLayout.LayoutParams(-1,-2);stp.topMargin=dp(8);today.addView(status,stp);
  todayText=text("",13,MUTED,false);LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,-2);tp.topMargin=dp(4);today.addView(todayText,tp);
  save=button("I SAVED TODAY  ·  Rs. 100",GREEN,0xFF06291E);LinearLayout.LayoutParams sbp=new LinearLayout.LayoutParams(-1,dp(58));sbp.topMargin=dp(18);today.addView(save,sbp);
  undo=button("UNDO TODAY'S SAVING",0xFF263750,WHITE);LinearLayout.LayoutParams ubp=new LinearLayout.LayoutParams(-1,dp(50));ubp.topMargin=dp(10);today.addView(undo,ubp);add(today,14);
  save.setOnClickListener(v->{if(savedToday()||missedToday()||left()<=0)return;Set<String>d=entries();d.add(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.scheduleNextDay(this);refresh();Toast.makeText(this,"Great work! Today's Rs. 100 is recorded.",Toast.LENGTH_SHORT).show();});
  undo.setOnClickListener(v->{Set<String>d=entries();d.remove(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.resume(this);refresh();});

  LinearLayout progress=card();progress.addView(heading("YOUR PROGRESS"));
  LinearLayout progressRow=new LinearLayout(this);progressRow.setGravity(Gravity.CENTER_VERTICAL);
  percent=text("",26,GREEN,true);progressRow.addView(percent,new LinearLayout.LayoutParams(0,-2,1));progressRow.addView(text("of Rs. 50,000",13,MUTED,false));
  LinearLayout.LayoutParams prp=new LinearLayout.LayoutParams(-1,-2);prp.topMargin=dp(8);progress.addView(progressRow,prp);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(GOAL);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(GREEN));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2A3A52));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(9));bp.topMargin=dp(13);progress.addView(bar,bp);add(progress,14);

  LinearLayout stats=card();stats.addView(heading("YOUR JOURNEY SO FAR"));
  LinearLayout statRow=new LinearLayout(this);statRow.setOrientation(0);statRow.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout s1=column(),s2=column(),s3=column();s1.addView(text("COMPLETED",10,MUTED,true));completed=text("0",25,GREEN,true);s1.addView(completed);
  s2.addView(text("MISSED",10,MUTED,true));missed=text("0",25,RED,true);s2.addView(missed);s3.addView(text("GOAL",10,MUTED,true));s3.addView(text("500 days",18,WHITE,true));
  statRow.addView(s1,new LinearLayout.LayoutParams(0,-2,1));statRow.addView(s2,new LinearLayout.LayoutParams(0,-2,1));statRow.addView(s3,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams srp=new LinearLayout.LayoutParams(-1,-2);srp.topMargin=dp(12);stats.addView(statRow,srp);add(stats,14);

  LinearLayout reminders=card();reminders.addView(heading("DAILY REMINDERS"));
  TextView reminderCopy=text("We'll remind you every hour from 12:00 AM, with a final reminder at 8:10 PM. Saving early pauses reminders for the day.",13,WHITE,false);LinearLayout.LayoutParams rc=new LinearLayout.LayoutParams(-1,-2);rc.topMargin=dp(8);reminders.addView(reminderCopy,rc);
  reminderInfo=text("",12,GREEN,false);LinearLayout.LayoutParams ri=new LinearLayout.LayoutParams(-1,-2);ri.topMargin=dp(9);reminders.addView(reminderInfo,ri);add(reminders,14);
  refresh();
 }
 void refresh(){
  int t=total(),r=left(),d=daysLeftCount(),p=t*100/GOAL;
  daysLeft.setText(""+d);completed.setText(""+done());missed.setText(""+set("missed").size());bar.setProgress(t);percent.setText(p+"% COMPLETE");
  // Project from the next available saving day; missed days naturally move the estimate forward.
  Calendar finish=Calendar.getInstance();if(savedToday()||missedToday())finish.add(Calendar.DAY_OF_YEAR,1);finish.add(Calendar.DAY_OF_YEAR,Math.max(0,d-1));
  dateText.setText(new SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(finish.getTime()));
  leftText.setText("Rs. "+String.format(Locale.US,"%,d",r)+" left to reach your goal");
  todayText.setText(new SimpleDateFormat("EEEE  ·  d MMMM yyyy",Locale.getDefault()).format(new Date()));
  status.setText(r==0?"Goal achieved!":savedToday()?"Completed for today ✓":missedToday()?"Today was missed":"Your daily saving is still pending");
  save.setEnabled(!savedToday()&&!missedToday()&&r>0);save.setAlpha(save.isEnabled()?1f:.45f);undo.setEnabled(savedToday());undo.setAlpha(undo.isEnabled()?1f:.45f);
  reminderInfo.setText(savedToday()?"Done for today — reminders paused.":missedToday()?"Deadline passed — next reminders start tomorrow at midnight.":"Next reminder follows the hourly schedule; final reminder 8:10 PM.");
 }
 void askNotifications(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);}
 @Override protected void onResume(){super.onResume();if(prefs!=null&&root!=null)refresh();}
}