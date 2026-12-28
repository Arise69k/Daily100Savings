package com.arise.daily100savings;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
 static final int GOAL=50000, DAILY=100, START=300, START_DAYS=3;
 static final int BG=0xFF0B1020, CARD=0xFF151F33, MUTED=0xFFA5B4C7, WHITE=0xFFF8FAFC, GREEN=0xFF34D399, BLUE=0xFF38BDF8, YELLOW=0xFFFFD93D, RED=0xFFFB7185;
 SharedPreferences prefs; LinearLayout root; TextView daysLeft,completed,missed,status,todayText,dateText,percent,leftText,reminderInfo; ProgressBar bar; Button save,undo;
 static final int PICK_NOTIFICATION_SOUND=41;
 MediaPlayer soundPreview;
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
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setClipToPadding(false);
  root=column();root.setPadding(dp(18),dp(18),dp(18),dp(30));root.setBackgroundColor(BG);sc.addView(root);setContentView(sc);

  LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout brand=column();brand.addView(text("YOUR SAVINGS JOURNEY",10,GREEN,true));brand.addView(text("Daily 100",30,WHITE,true));
  header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  TextView goalPill=text("GOAL  ·  Rs. 50,000",11,BLUE,true);goalPill.setPadding(dp(12),dp(10),dp(12),dp(10));goalPill.setBackground(shape(0xFF1D2B45,30));header.addView(goalPill);add(header,0);
  add(text("One small step every day.",14,MUTED,false),4);

  // Compact dashboard: countdown first, then a single progress line ending at the goal.
  LinearLayout hero=column();hero.setPadding(dp(20),dp(20),dp(20),dp(19));
  GradientDrawable heroBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF173B4A,0xFF17304A,0xFF202B50});heroBg.setCornerRadius(dp(26));heroBg.setStroke(dp(1),0xFF386074);hero.setBackground(heroBg);
  TextView daysCaption=text("DAYS LEFT",12,0xFFB9D8E2,true);daysCaption.setGravity(Gravity.CENTER);hero.addView(daysCaption);
  daysLeft=text("0",58,0xFF76F0C2,true);daysLeft.setGravity(Gravity.CENTER);daysLeft.setIncludeFontPadding(false);LinearLayout.LayoutParams countP=new LinearLayout.LayoutParams(-1,-2);countP.topMargin=dp(2);hero.addView(daysLeft,countP);
  LinearLayout dateRow=new LinearLayout(this);dateRow.setGravity(Gravity.CENTER_VERTICAL);dateRow.setPadding(0,dp(10),0,0);
  TextView calendar=text("GOAL DATE",9,0xFFB9D8E2,true);dateRow.addView(calendar);
  dateText=text("",14,WHITE,true);dateText.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);dateRow.addView(dateText,new LinearLayout.LayoutParams(0,-2,1));hero.addView(dateRow);
  View divider=new View(this);divider.setBackgroundColor(0x557DB3C0);LinearLayout.LayoutParams dv=new LinearLayout.LayoutParams(-1,dp(1));dv.topMargin=dp(15);hero.addView(divider,dv);
  LinearLayout progressLine=new LinearLayout(this);progressLine.setGravity(Gravity.CENTER_VERTICAL);
  percent=text("",12,YELLOW,true);progressLine.addView(percent);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF24496B));
  LinearLayout.LayoutParams barP=new LinearLayout.LayoutParams(0,dp(10),1);barP.leftMargin=dp(12);barP.rightMargin=dp(12);progressLine.addView(bar,barP);
  TextView goalEnd=text("50,000",12,WHITE,true);progressLine.addView(goalEnd);
  LinearLayout.LayoutParams progressP=new LinearLayout.LayoutParams(-1,-2);progressP.topMargin=dp(17);hero.addView(progressLine,progressP);
  leftText=text("",11,0xFFB9D8E2,false);leftText.setGravity(Gravity.CENTER);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);hero.addView(leftText,lp);
  add(hero,dp(18));

  // Today's action is isolated and unmistakable.
  LinearLayout action=card();action.setPadding(dp(19),dp(18),dp(19),dp(18));
  action.addView(heading("TODAY"));
  status=text("",18,WHITE,true);LinearLayout.LayoutParams statusP=new LinearLayout.LayoutParams(-1,-2);statusP.topMargin=dp(7);action.addView(status,statusP);
  todayText=text("",12,MUTED,false);LinearLayout.LayoutParams todayP=new LinearLayout.LayoutParams(-1,-2);todayP.topMargin=dp(4);action.addView(todayText,todayP);
  save=button("SAVE TODAY  ·  Rs. 100",GREEN,0xFF06291E);LinearLayout.LayoutParams saveP=new LinearLayout.LayoutParams(-1,dp(58));saveP.topMargin=dp(17);action.addView(save,saveP);
  undo=button("Undo today's entry",0xFF263750,WHITE);LinearLayout.LayoutParams undoP=new LinearLayout.LayoutParams(-1,dp(46));undoP.topMargin=dp(9);action.addView(undo,undoP);add(action,dp(14));
  save.setOnClickListener(v->{if(savedToday()||missedToday()||left()<=0)return;Set<String>d=entries();d.add(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.scheduleNextDay(this);((android.app.NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(1001);refresh();Toast.makeText(this,"Well done! Today's Rs. 100 is recorded.",Toast.LENGTH_SHORT).show();});
  undo.setOnClickListener(v->{Set<String>d=entries();d.remove(today());prefs.edit().putStringSet("days",d).apply();ReminderScheduler.resume(this);refresh();});

  LinearLayout stats=card();stats.addView(heading("YOUR TRACK RECORD"));
  LinearLayout statRow=new LinearLayout(this);statRow.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout s1=column(),s2=column(),s3=column();
  s1.addView(text("COMPLETED",9,MUTED,true));completed=text("0",27,GREEN,true);s1.addView(completed);
  s2.addView(text("MISSED",9,MUTED,true));missed=text("0",27,RED,true);s2.addView(missed);
  s3.addView(text("DAILY GOAL",9,MUTED,true));s3.addView(text("Rs. 100",17,WHITE,true));
  statRow.addView(s1,new LinearLayout.LayoutParams(0,-2,1));statRow.addView(s2,new LinearLayout.LayoutParams(0,-2,1));statRow.addView(s3,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams sr=new LinearLayout.LayoutParams(-1,-2);sr.topMargin=dp(12);stats.addView(statRow,sr);add(stats,dp(14));

  LinearLayout reminders=card();reminders.addView(heading("REMINDERS"));
  TextView reminderCopy=text("Hourly reminders start at midnight. The final reminder is at 8:10 PM. Saving for the day pauses reminders.",13,WHITE,false);LinearLayout.LayoutParams rc=new LinearLayout.LayoutParams(-1,-2);rc.topMargin=dp(8);reminders.addView(reminderCopy,rc);
  reminderInfo=text("",12,GREEN,false);LinearLayout.LayoutParams ri=new LinearLayout.LayoutParams(-1,-2);ri.topMargin=dp(9);reminders.addView(reminderInfo,ri);add(reminders,dp(14));

  // Visible notification sound settings.
  LinearLayout sound=card();sound.addView(heading("NOTIFICATION SOUND"));
  TextView soundCopy=text("Choose the sound you want for your daily savings reminders.",13,WHITE,false);LinearLayout.LayoutParams soundCp=new LinearLayout.LayoutParams(-1,-2);soundCp.topMargin=dp(8);sound.addView(soundCopy,soundCp);
  Button chooseSound=button("CHOOSE SOUND FROM PHONE",0xFF24527A,WHITE);LinearLayout.LayoutParams chooseP=new LinearLayout.LayoutParams(-1,dp(52));chooseP.topMargin=dp(13);sound.addView(chooseSound,chooseP);
  chooseSound.setOnClickListener(v->{try{Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);pick.addCategory(Intent.CATEGORY_OPENABLE);pick.setType("audio/*");pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(pick,PICK_NOTIFICATION_SOUND);}catch(Exception e){Toast.makeText(this,"No audio picker is available",Toast.LENGTH_SHORT).show();}});
  Button defaultSound=button("USE DEFAULT SOUND",0xFF263750,WHITE);LinearLayout.LayoutParams defaultP=new LinearLayout.LayoutParams(-1,dp(48));defaultP.topMargin=dp(8);sound.addView(defaultSound,defaultP);
  defaultSound.setOnClickListener(v->{prefs.edit().remove("notification_sound_uri").apply();Toast.makeText(this,"Default notification sound selected",Toast.LENGTH_SHORT).show();});
  Button previewSound=button("PREVIEW SELECTED SOUND",0xFF244B3D,0xFFE7FFF3);LinearLayout.LayoutParams previewP=new LinearLayout.LayoutParams(-1,dp(48));previewP.topMargin=dp(8);sound.addView(previewSound,previewP);
  previewSound.setOnClickListener(v->{try{if(soundPreview!=null){soundPreview.release();soundPreview=null;}String selected=prefs.getString("notification_sound_uri",null);if(selected!=null){soundPreview=new MediaPlayer();soundPreview.setDataSource(this,Uri.parse(selected));soundPreview.setOnCompletionListener(mp->{mp.release();if(soundPreview==mp)soundPreview=null;});soundPreview.prepare();soundPreview.start();}else{android.media.Ringtone tone=android.media.RingtoneManager.getRingtone(this,android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION));if(tone!=null)tone.play();else Toast.makeText(this,"No default notification sound is available",Toast.LENGTH_SHORT).show();}}catch(Exception e){Toast.makeText(this,"Could not preview this sound. Choose another audio file.",Toast.LENGTH_LONG).show();}});
  add(sound,dp(14));
  refresh();
 }
 void refresh(){
  int t=total(),r=left(),d=daysLeftCount();double p=t*100.0/GOAL;
  daysLeft.setText(""+d);completed.setText(""+done());missed.setText(""+set("missed").size());bar.setProgress((int)Math.round(t*1000.0/GOAL),true);percent.setText(String.format(Locale.US,"%.1f%%",p));
  // Project from the next available saving day; missed days naturally move the estimate forward.
  Calendar finish=Calendar.getInstance();if(savedToday()||missedToday())finish.add(Calendar.DAY_OF_YEAR,1);finish.add(Calendar.DAY_OF_YEAR,Math.max(0,d-1));
  dateText.setText(new SimpleDateFormat("EEEE, d MMMM yyyy",Locale.getDefault()).format(finish.getTime()));
  leftText.setText("Rs. "+String.format(Locale.US,"%,d",r)+" remaining");
  todayText.setText(new SimpleDateFormat("EEEE  ·  d MMMM yyyy",Locale.getDefault()).format(new Date()));
  status.setText(r==0?"Goal achieved!":savedToday()?"Completed for today ✓":missedToday()?"Today was missed":"Your daily saving is still pending");
  save.setEnabled(!savedToday()&&!missedToday()&&r>0);save.setAlpha(save.isEnabled()?1f:.45f);undo.setEnabled(savedToday());undo.setAlpha(undo.isEnabled()?1f:.45f);
  reminderInfo.setText(savedToday()?"Done for today — reminders paused.":missedToday()?"Deadline passed — next reminders start tomorrow at midnight.":"Next reminder follows the hourly schedule; final reminder 8:10 PM.");
 }
 void askNotifications(){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);}
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==PICK_NOTIFICATION_SOUND&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION));prefs.edit().putString("notification_sound_uri",uri.toString()).apply();Toast.makeText(this,"Custom notification sound saved",Toast.LENGTH_SHORT).show();build();}catch(Exception e){Toast.makeText(this,"Could not save access to this audio file",Toast.LENGTH_LONG).show();}}}
 @Override protected void onDestroy(){if(soundPreview!=null){soundPreview.release();soundPreview=null;}super.onDestroy();}
 @Override protected void onResume(){super.onResume();if(prefs!=null&&root!=null)refresh();}
}