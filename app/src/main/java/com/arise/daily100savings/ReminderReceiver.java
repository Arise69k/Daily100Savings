package com.arise.daily100savings;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(ReminderScheduler.savedToday(c)||ReminderScheduler.missedToday(c)){ReminderScheduler.scheduleNextDay(c);return;}
  java.util.Calendar now=java.util.Calendar.getInstance();
  boolean finalNotice=now.get(java.util.Calendar.HOUR_OF_DAY)==20&&now.get(java.util.Calendar.MINUTE)>=10;
  if(finalNotice)ReminderScheduler.markMissed(c);
  if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);return;}
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("savings","Savings reminders",NotificationManager.IMPORTANCE_HIGH));
  Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent content=PendingIntent.getActivity(c,101,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"savings"):new Notification.Builder(c);
  n.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(finalNotice?"Daily saving marked as missed":"Daily 100 reminder").setContentText(finalNotice?"The 8:10 PM deadline passed. Your goal estimate has been adjusted.":"You still have time to complete today's Rs. 100 saving.").setContentIntent(content).setAutoCancel(true);
  nm.notify(1001,n.build());
  if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);
 }
}