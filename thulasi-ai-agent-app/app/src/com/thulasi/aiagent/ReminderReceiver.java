package com.thulasi.aiagent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
    public void onReceive(Context ctx, Intent intent) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel("reminder","Daily reminder",NotificationManager.IMPORTANCE_HIGH));
        }
        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        android.app.Notification.Builder b = Build.VERSION.SDK_INT>=26
            ? new android.app.Notification.Builder(ctx,"reminder")
            : new android.app.Notification.Builder(ctx);
        b.setSmallIcon(android.R.drawable.ic_dialog_info)
         .setContentTitle("Thulasi AI Agent")
         .setContentText("Hello Thulasi, pending work mudinjidha? Promise time kodu!")
         .setContentIntent(pi).setAutoCancel(true);
        nm.notify(1,b.build());
    }
}
