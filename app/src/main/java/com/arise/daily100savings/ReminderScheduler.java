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
 private static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,ID,new Intent(c,ReminderReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 public static boolean savedToday(Context c){String day=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());Set<String>s=c.getSharedPreferences("savings",0).getStringSet("days",Collections.emptySet());return s!=null&&s.contains(day);}
 public static void cancel(Context c){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.cancel(pi(c));}
 private static void set(Context c,long when){AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(a!=null)a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi(c));}
 public static void scheduleNextDay(Context c){cancel(c);String[]hm=c.getSharedPreferences("savings",0).getString("time","20:00").split(":");Calendar x=Calendar.getInstance();x.add(Calendar.DAY_OF_YEAR,1);x.set(Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0]));x.set(Calendar.MINUTE,Integer.parseInt(hm[1]));x.set(Calendar.SECOND,0);x.set(Calendar.MILLISECOND,0);set(c,x.getTimeInMillis());}
 public static void scheduleHourly(Context c){cancel(c);set(c,System.currentTimeMillis()+3600000L);}
 public static void resume(Context c){cancel(c);if(savedToday(c)){scheduleNextDay(c);return;}String[]hm=c.getSharedPreferences("savings",0).getString("time","20:00").split(":");Calendar x=Calendar.getInstance();x.set(Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0]));x.set(Calendar.MINUTE,Integer.parseInt(hm[1]));x.set(Calendar.SECOND,0);x.set(Calendar.MILLISECOND,0);set(c,x.getTimeInMillis()<=System.currentTimeMillis()?System.currentTimeMillis()+1000L:x.getTimeInMillis());}
}