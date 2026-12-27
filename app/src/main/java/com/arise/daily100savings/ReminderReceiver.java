package com.arise.daily100savings;
import android.app.*;
import android.content.*;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i) {
  if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)return;
  NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(new NotificationChannel("savings","Savings reminder",NotificationManager.IMPORTANCE_DEFAULT));
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"savings"):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Daily savings reminder").setContentText("Save your Rs. 100 today and update your challenge.").setAutoCancel(true);
  nm.notify(1001,b.build());
 }
}
