package com.arise.daily100savings;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(ReminderScheduler.savedToday(c)){ReminderScheduler.scheduleNextDay(c);return;}
  if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){ReminderScheduler.scheduleHourly(c);return;}
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("savings","Savings reminders",NotificationManager.IMPORTANCE_DEFAULT));
  Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent content=PendingIntent.getActivity(c,101,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"savings"):new Notification.Builder(c);
  n.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Time to save Rs. 100").setContentText("You haven't marked today's saving complete. Tap to update your progress.").setContentIntent(content).setAutoCancel(true);
  nm.notify(1001,n.build());ReminderScheduler.scheduleHourly(c);
 }
}