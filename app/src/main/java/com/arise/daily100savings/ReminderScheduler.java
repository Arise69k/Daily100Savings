package com.arise.daily100savings;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import java.text.SimpleDateFormat;
import java.util.*;
public final class ReminderScheduler {
 private static final int ID=100;
 private ReminderScheduler(){}
 private static String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 private static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,ID,new Intent(c,ReminderReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public static boolean savedToday(Context c){return contains(c,"days",today());}
 public static boolean missedToday(Context c){return contains(c,"missed",today());}
 private static boolean contains(Context c,String key,String day){Set<String>s=c.getSharedPreferences("savings",0).getStringSet(key,Collections.emptySet());return s!=null&&s.contains(day);}
 public static void markMissed(Context c){android.content.SharedPreferences p=c.getSharedPreferences("savings",0);Set<String> old=p.getStringSet("missed",Collections.emptySet());Set<String> copy=new HashSet<>(old==null?Collections.emptySet():old);copy.add(today());p.edit().putStringSet("missed",copy).apply();}
 public static void cancel(Context c){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.cancel(pi(c));}
 private static void set(Context c,long when){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi(c));}
 public static void scheduleNextDay(Context c){cancel(c);Calendar x=Calendar.getInstance();x.add(Calendar.DAY_OF_YEAR,1);x.set(Calendar.HOUR_OF_DAY,0);x.set(Calendar.MINUTE,0);x.set(Calendar.SECOND,0);x.set(Calendar.MILLISECOND,0);set(c,x.getTimeInMillis());}
 public static void scheduleNext(Context c){
  cancel(c);Calendar now=Calendar.getInstance();Calendar next=(Calendar)now.clone();int h=now.get(Calendar.HOUR_OF_DAY),m=now.get(Calendar.MINUTE);
  if(h<20){next.set(Calendar.HOUR_OF_DAY,h+1);next.set(Calendar.MINUTE,0);}
  else if(h==20&&m<10){next.set(Calendar.HOUR_OF_DAY,20);next.set(Calendar.MINUTE,10);}
  else {scheduleNextDay(c);return;}
  next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);set(c,next.getTimeInMillis());
 }
 public static void scheduleHourly(Context c){scheduleNext(c);}
 public static void resume(Context c){
  cancel(c);if(savedToday(c)||missedToday(c)){scheduleNextDay(c);return;}
  Calendar now=Calendar.getInstance();Calendar next=(Calendar)now.clone();int h=now.get(Calendar.HOUR_OF_DAY),m=now.get(Calendar.MINUTE);
  if(h<0){next.set(Calendar.HOUR_OF_DAY,0);next.set(Calendar.MINUTE,0);}
  else if(h<20){if(m==0){next.set(Calendar.HOUR_OF_DAY,h);next.set(Calendar.MINUTE,0);}else{next.set(Calendar.HOUR_OF_DAY,h+1);next.set(Calendar.MINUTE,0);}}
  else if(h==20&&m<10){next.set(Calendar.HOUR_OF_DAY,20);next.set(Calendar.MINUTE,10);}
  else {scheduleNextDay(c);return;}
  next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
  if(next.getTimeInMillis()<=System.currentTimeMillis())scheduleNextDay(c);else set(c,next.getTimeInMillis());
 }
}