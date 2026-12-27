package com.arise.daily100savings;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
 static final int GOAL=50000, DAILY=100, START=300, START_DAYS=3;
 SharedPreferences prefs; LinearLayout root; TextView saved,remaining,completed,status,percent,leftText,dateText,todayText,reminderInfo; ProgressBar bar; Button save,undo; EditText time;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
 String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 Set<String> entries(){return new HashSet<>(prefs.getStringSet("days",new HashSet<>()));}
 boolean savedToday(){return entries().contains(today());}
 int total(){return Math.min(GOAL,START+entries().size()*DAILY);}
 int left(){return GOAL-total();}
 int daysLeft(){return (left()+DAILY-1)/DAILY;}
 int done(){return Math.min(500,START_DAYS+entries().size());}
 TextView txt(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,1);return t;}
 LinearLayout panel(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(16),dp(16),dp(16),dp(16));l.setBackgroundColor(0xFF151F30);return l;}
 void card(View v){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(12);root.addView(v,p);}
 void add(View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);root.addView(v,p);}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(13);b.setAllCaps(false);b.setTextColor(0xFF092015);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF69D6A4));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.topMargin=dp(12);b.setLayoutParams(p);return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xFF101C2E);getWindow().setNavigationBarColor(0xFF0B1220);prefs=getSharedPreferences("savings",MODE_PRIVATE);build();askNotifications();ReminderScheduler.resume(this);}
 void build(){
  ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(28));root.setBackgroundColor(0xFF0B1220);sc.addView(root);setContentView(sc);
  add(txt("YOUR SAVINGS CHALLENGE",12,0xFF69D6A4,true),0);add(txt("Daily 100 Savings",29,Color.WHITE,true),5);add(txt("One small step every day. One big goal.",14,0xFF9AA8BD,false),4);
  LinearLayout totalCard=panel();totalCard.addView(txt("TOTAL SAVED",12,0xFF9AA8BD,true));saved=txt("",38,Color.WHITE,true);totalCard.addView(saved);bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(GOAL);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF69D6A4));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(12));bp.topMargin=dp(15);totalCard.addView(bar,bp);percent=txt("",13,0xFF9AA8BD,false);totalCard.addView(percent);leftText=txt("",14,Color.WHITE,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);totalCard.addView(leftText,lp);card(totalCard);
  LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);LinearLayout a=panel(),b=panel();a.addView(txt("DAYS REMAINING",11,0xFF9AA8BD,true));remaining=txt("",27,Color.WHITE,true);a.addView(remaining);b.addView(txt("DAYS COMPLETED",11,0xFF9AA8BD,true));completed=txt("",27,Color.WHITE,true);b.addView(completed);stats.addView(a,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams bp2=new LinearLayout.LayoutParams(0,-2,1);bp2.leftMargin=dp(10);stats.addView(b,bp2);add(stats,12);
  LinearLayout date=panel();date.addView(txt("EXPECTED GOAL ACHIEVEMENT",12,0xFF9AA8BD,true));dateText=txt("",22,0xFF69D6A4,true);date.addView(dateText);date.addView(txt("Full date including weekday, day, month and year. Estimate assumes daily savings continue without missed days.",12,0xFF9AA8BD,false));card(date);
  LinearLayout todayCard=panel();todayCard.addView(txt("TODAY'S STATUS",12,0xFF9AA8BD,true));status=txt("",18,Color.WHITE,true);todayCard.addView(status);todayText=txt("",13,0xFF9AA8BD,false);todayCard.addView(todayText);save=btn("I SAVED RS. 100 TODAY");todayCard.addView(save);undo=btn("UNDO TODAY'S ENTRY");undo.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF34445A));todayCard.addView(undo);card(todayCard);
  save.setOnClickListener(v->{if(savedToday()||left()<=0)return;Set<String>d=entries();d.add(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.scheduleNextDay(this);refresh();Toast.makeText(this,"Rs. 100 added. Hourly reminders paused until tomorrow.",Toast.LENGTH_LONG).show();});
  undo.setOnClickListener(v->{Set<String>d=entries();d.remove(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.resume(this);refresh();});
  LinearLayout rem=panel();rem.addView(txt("Hourly reminders",22,Color.WHITE,true));rem.addView(txt("Choose when reminders begin. If you have not marked today's saving complete, reminders repeat every hour until you do.",13,0xFF9AA8BD,false));time=new EditText(this);time.setSingleLine(true);time.setText(prefs.getString("time","20:00"));time.setHint("HH:mm (24-hour time)");time.setTextColor(Color.WHITE);time.setHintTextColor(0xFF9AA8BD);rem.addView(time);Button set=btn("SAVE REMINDER TIME");rem.addView(set);reminderInfo=txt("",12,0xFF9AA8BD,false);rem.addView(reminderInfo);card(rem);
  set.setOnClickListener(v->{String val=time.getText().toString().trim();try{SimpleDateFormat f=new SimpleDateFormat("HH:mm",Locale.US);f.setLenient(false);if(val.length()!=5||f.parse(val)==null)throw new Exception();prefs.edit().putString("time",val).apply();ReminderScheduler.resume(this);Toast.makeText(this,"Reminder time saved: "+val,Toast.LENGTH_LONG).show();refresh();}catch(Exception e){Toast.makeText(this,"Use HH:mm, for example 20:00",Toast.LENGTH_LONG).show();}});
  LinearLayout start=panel();start.addView(txt("STARTING PROGRESS",14,Color.WHITE,true));start.addView(txt("Already saved: Rs. 300\nCompleted days: 3\nDaily target: Rs. 100\nFinal goal: Rs. 50,000",13,0xFF9AA8BD,false));card(start);refresh();
 }
 void refresh(){int t=total(),r=left(),d=daysLeft();saved.setText("Rs. "+String.format(Locale.US,"%,d",t));remaining.setText(""+d);completed.setText(""+done());bar.setProgress(t);percent.setText(String.format(Locale.US,"%.1f%% complete",t*100.0/GOAL));leftText.setText("Rs. "+String.format(Locale.US,"%,d",r)+" remaining");status.setText(r==0?"GOAL ACHIEVED!":savedToday()?"Saved today ✓":"Not saved yet");todayText.setText(new SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(new Date()));Calendar c=Calendar.getInstance();if(r>0)c.add(Calendar.DAY_OF_YEAR,d);dateText.setText(new SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(c.getTime()));save.setEnabled(!savedToday()&&r>0);save.setAlpha(save.isEnabled()?1f:.5f);undo.setEnabled(savedToday());undo.setAlpha(undo.isEnabled()?1f:.5f);save.setText(r==0?"GOAL ACHIEVED!":savedToday()?"TODAY COMPLETED":"I SAVED RS. 100 TODAY");reminderInfo.setText(savedToday()?"Today's reminders are paused. They resume tomorrow.":"Reminders repeat hourly until today's saving is marked complete.");}
 void askNotifications(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);}
 @Override protected void onResume(){super.onResume();if(prefs!=null&&root!=null)refresh();}
}
