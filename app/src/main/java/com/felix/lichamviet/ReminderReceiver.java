package com.felix.lichamviet;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!context.getSharedPreferences("settings", Context.MODE_PRIVATE).getBoolean("reminders", false)) return;
        Calendar now = Calendar.getInstance();
        int d=now.get(Calendar.DAY_OF_MONTH), m=now.get(Calendar.MONTH)+1, y=now.get(Calendar.YEAR);
        int[] lunar = LunarCalendar.solarToLunar(d,m,y);
        if (lunar[0] != 1 && lunar[0] != 15) return;

        NotificationManager nm=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channel="lunar_reminders";
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(channel,"Nhắc lịch âm",NotificationManager.IMPORTANCE_DEFAULT));
        Intent open=new Intent(context,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(context,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        String title = lunar[0]==1 ? "Hôm nay là mùng 1 âm lịch" : "Hôm nay là ngày rằm";
        String body = "Âm lịch " + lunar[0] + "/" + lunar[1] + "/" + lunar[2] + " • " + LunarCalendar.yearCanChi(lunar[2]);
        android.app.Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new android.app.Notification.Builder(context, channel);
        else b = new android.app.Notification.Builder(context);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(title).setContentText(body)
                .setContentIntent(pi).setAutoCancel(true);
        nm.notify(1501,b.build());
    }
}
