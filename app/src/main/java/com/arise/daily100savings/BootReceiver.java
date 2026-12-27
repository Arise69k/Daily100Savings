package com.arise.daily100savings;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i) {
  if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) {
   android.content.SharedPreferences p=c.getSharedPreferences("savings",0);
   String[] hm=p.getString("time","20:00").split(":");
   java.util.Calendar cal=java.util.Calendar.getInstance();
   try {cal.set(java.util.Calendar.HOUR_OF_DAY,Integer.parseInt(hm[0]));cal.set(java.util.Calendar.MINUTE,Integer.parseInt(hm[1]));cal.set(java.util.Calendar.SECOND,0);
    if(cal.getTimeInMillis()<=System.currentTimeMillis())cal.add(java.util.Calendar.DAY_OF_YEAR,1);
    Intent in=new Intent(c,ReminderReceiver.class);
    android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(c,100,in,android.app.PendingIntent.FLAG_UPDATE_CURRENT|android.app.PendingIntent.FLAG_IMMUTABLE);
    ((android.app.AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).setInexactRepeating(android.app.AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),android.app.AlarmManager.INTERVAL_DAY,pi);
   } catch(Exception ignored) {}
  }
 }
}
