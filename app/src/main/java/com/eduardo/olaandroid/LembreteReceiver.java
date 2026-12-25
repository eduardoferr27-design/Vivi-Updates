package com.eduardo.olaandroid;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/** Mostra a notificação do lembrete na hora marcada. */
public class LembreteReceiver extends BroadcastReceiver {
    static final String CANAL = "android18_lembretes";

    @Override
    public void onReceive(Context c, Intent intent) {
        String texto = intent.getStringExtra("texto");
        if (texto == null || texto.trim().isEmpty()) texto = "Lembrete, senhor.";
        NotificationManager nm = (NotificationManager)
                c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel canal = new NotificationChannel(CANAL,
                    "Lembretes da Vivi", NotificationManager.IMPORTANCE_HIGH);
            canal.setDescription("Avisa na hora dos lembretes que o senhor pediu");
            nm.createNotificationChannel(canal);
        }
        Intent abrir = new Intent(c, MainActivity.class);
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, (int) System.currentTimeMillis(),
                abrir, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CANAL)
                : new Notification.Builder(c);
        b.setSmallIcon(R.drawable.ic_notificacao)
                .setContentTitle("Vivi — lembrete")
                .setContentText(texto)
                .setStyle(new Notification.BigTextStyle().bigText(texto))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_REMINDER);
        try {
            nm.notify((int) (System.currentTimeMillis() & 0x7fffffff), b.build());
        } catch (Exception ignored) {
        }
    }
}
