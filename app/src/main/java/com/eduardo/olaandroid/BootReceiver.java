package com.eduardo.olaandroid;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String acao = intent == null ? null : intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(acao)
                && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(acao)) return;
        if (!Config.ligado(context)) return;
        Config.agendarVigia(context, Config.VIGIA_INTERVALO_MS);
        Config.cancelarRenovacaoDiaria(context); // 84.0: sem renovação automática
        boolean temMicrofone = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
        if (temMicrofone) {
            try {
                context.startForegroundService(new Intent(context, EscutaService.class));
                return;
            } catch (Exception ignored) {
                // Android pode barrar serviço de microfone logo após reiniciar.
            }
        }
        avisarParaAbrir(context);
    }

    private void avisarParaAbrir(Context context) {
        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String canal = "android18_escuta";
        if (nm.getNotificationChannel(canal) == null) {
            nm.createNotificationChannel(new NotificationChannel(canal,
                    "Vivi escutando", NotificationManager.IMPORTANCE_LOW));
        }
        Intent abrir = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 3, abrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(context, canal)
                .setSmallIcon(R.drawable.ic_notificacao)
                .setContentTitle("Vivi")
                .setContentText("Toque para voltar a escutar “Vivi”.")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        try {
            nm.notify(42, n);
        } catch (Exception ignored) {
        }
    }
}
