package com.arise.daily100savings;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(ReminderScheduler.savedToday(c)||ReminderScheduler.missedToday(c)){ReminderScheduler.scheduleNextDay(c);return;}
  java.util.Calendar now=java.util.Calendar.getInstance();
  boolean finalNotice=now.get(java.util.Calendar.HOUR_OF_DAY)==20&&now.get(java.util.Calendar.MINUTE)>=10;
  if(finalNotice)ReminderScheduler.markMissed(c);
  if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);return;}
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  Uri alertSound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
  if(alertSound==null)alertSound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
  if(Build.VERSION.SDK_INT>=26){
   NotificationChannel channel=new NotificationChannel("savings_v2","Savings reminders",NotificationManager.IMPORTANCE_HIGH);
   channel.setDescription("Short sound alerts for your daily savings reminders");
   channel.setSound(alertSound,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
   nm.createNotificationChannel(channel);
  }
  Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent content=PendingIntent.getActivity(c,101,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"savings_v2"):new Notification.Builder(c);
  n.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(finalNotice?"Daily saving marked as missed":"Daily 100 reminder").setContentText(finalNotice?"The 8:10 PM deadline passed. Your goal estimate has been adjusted.":"You still have time to complete today's Rs. 100 saving.").setContentIntent(content).setAutoCancel(true);
  if(Build.VERSION.SDK_INT<26)n.setSound(alertSound);
  nm.notify(1001,n.build());
  if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);
 }
}
