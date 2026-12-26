package com.eduardo.olaandroid;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

/**
 * Vigia leve: se a escuta deve ficar ativa direto e o Android matou o serviço,
 * tenta religar. Também reagenda a próxima conferência.
 */
public class VigiaReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Config.ligado(context)) return;
        Config.agendarVigia(context, Config.VIGIA_INTERVALO_MS);
        // 141.0: chat em primeiro plano e o dono do
        // microfone; nao religar o servico por cima dele.
        if (Config.chatDonoMicrofone141()) return;
        boolean temMicrofone = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
        if (!temMicrofone) return;
        try {
            context.startForegroundService(new Intent(context, EscutaService.class));
        } catch (Exception ignored) {
            // Android pode barrar início em segundo plano; ao abrir o app ele religa.
        }
    }
}
