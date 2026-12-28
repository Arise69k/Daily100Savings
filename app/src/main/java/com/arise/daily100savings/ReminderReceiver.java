package com.arise.daily100savings;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.*;
public class ReminderReceiver extends BroadcastReceiver {
 public static final String ACTION_SAVE_TODAY = "com.arise.daily100savings.SAVE_TODAY";
 public static final String ACTION_RESTORE_REMINDER = "com.arise.daily100savings.RESTORE_REMINDER";
 private static String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 @Override public void onReceive(Context c,Intent i){
  if(ACTION_SAVE_TODAY.equals(i.getAction())){
   android.content.SharedPreferences p=c.getSharedPreferences("savings",0);
   Set<String> old=p.getStringSet("days",Collections.emptySet());
   Set<String> days=new HashSet<>(old==null?Collections.emptySet():old);
   days.add(today());
   p.edit().putStringSet("days",days).apply();
   NotificationManager manager=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
   if(manager!=null)manager.cancel(1001);
   ReminderScheduler.scheduleNextDay(c);
   return;
  }
  if(ReminderScheduler.savedToday(c)||ReminderScheduler.missedToday(c)){ReminderScheduler.scheduleNextDay(c);return;}
  java.util.Calendar now=java.util.Calendar.getInstance();
  boolean finalNotice=now.get(java.util.Calendar.HOUR_OF_DAY)==20&&now.get(java.util.Calendar.MINUTE)>=10;
  if(finalNotice)ReminderScheduler.markMissed(c);
  if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);return;}
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  android.content.SharedPreferences soundPrefs=c.getSharedPreferences("savings",0);
  String chosenSound=soundPrefs.getString("notification_sound_uri","");
  Uri alertSound=chosenSound.isEmpty()?RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION):Uri.parse(chosenSound);
  if(alertSound==null)alertSound=RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
  String channelId="savings_sound_"+(chosenSound.isEmpty()?"default":Integer.toHexString(chosenSound.hashCode()));
  if(Build.VERSION.SDK_INT>=26){
   NotificationChannel channel=new NotificationChannel(channelId,"Savings reminders",NotificationManager.IMPORTANCE_HIGH);
   channel.setDescription("Your selected sound for daily savings reminders");
   channel.setSound(alertSound,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
   nm.createNotificationChannel(channel);
  }
  Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent content=PendingIntent.getActivity(c,101,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channelId):new Notification.Builder(c);
  n.setSmallIcon(android.R.drawable.ic_dialog_info)
   .setContentTitle(finalNotice?"Daily saving marked as missed":"Daily 100 reminder")
   .setContentText(finalNotice?"The 8:10 PM deadline passed. Your goal estimate has been adjusted.":"You still have time to complete today's Rs. 100 saving. Open the app and tap Save Today to record your saving.")
   .setContentIntent(content);
  if(!finalNotice){
   Intent restoreIntent=new Intent(c,ReminderReceiver.class).setAction(ACTION_RESTORE_REMINDER);
   PendingIntent restorePending=PendingIntent.getBroadcast(c,103,restoreIntent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   n.setDeleteIntent(restorePending).setOngoing(true).setAutoCancel(false);
  }else{
   n.setOngoing(false).setAutoCancel(true);
  }
  if(Build.VERSION.SDK_INT<26)n.setSound(alertSound);
  nm.notify(1001,n.build());
  if(finalNotice)ReminderScheduler.scheduleNextDay(c);else ReminderScheduler.scheduleNext(c);
 }
}
