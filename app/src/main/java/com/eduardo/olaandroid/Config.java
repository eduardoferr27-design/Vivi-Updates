package com.eduardo.olaandroid;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

final class Config {
    static final String PREFS = "ola_android";
    static final String KEY_LIGADO = "ligado";
    static final String KEY_V2_ATIVADO = "v2_ativado_direto";
    static final long VIGIA_INTERVALO_MS = 15 * 60 * 1000L;
    static final String KEY_ULTIMO_OUVIDO = "ultimo_ouvido";
    static final String KEY_ULTIMO_DISPARO = "ultimo_disparo";
    static final int VERSION_CODE = 20;
    static final String VERSION_NAME = "20.0";
    // Arquivo de versão no Drive do Eduardo (leitura pública por link, só o número da versão).
    static final String URL_VERSAO =
            "https://drive.google.com/uc?id=1mUj8hVy5aXgA6Ogqi0C-juQ8RBcYkuJi&export=download";
    // APK no Drive do Eduardo (privado). Preenchido após o primeiro envio.
    static final String URL_APK =
            "https://drive.google.com/file/d/1AAnXg1tRwtDdQ9_JVHXSDUkjRqECCRp2/view";
    // Download direto do mesmo APK, para baixar uma vez dentro do app.
    static final String URL_APK_DOWNLOAD =
            "https://drive.usercontent.google.com/download?id=1AAnXg1tRwtDdQ9_JVHXSDUkjRqECCRp2&export=download&confirm=t";

    private Config() {}

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Ativo direto por padrão: só fica desligado se ele parar no interruptor/notificação. */
    static boolean ligado(Context c) {
        SharedPreferences p = prefs(c);
        if (!p.getBoolean(KEY_V2_ATIVADO, false)) {
            p.edit().putBoolean(KEY_V2_ATIVADO, true).putBoolean(KEY_LIGADO, true).apply();
            return true;
        }
        return p.getBoolean(KEY_LIGADO, true);
    }

    static void agendarVigia(Context c, long atrasoMs) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = PendingIntent.getBroadcast(c, 7,
                    new Intent(c, VigiaReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + atrasoMs, pi);
        } catch (Exception ignored) {
        }
    }

    static void cancelarVigia(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = PendingIntent.getBroadcast(c, 7,
                    new Intent(c, VigiaReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.cancel(pi);
        } catch (Exception ignored) {
        }
    }

    static void setLigado(Context c, boolean ligado) {
        prefs(c).edit().putBoolean(KEY_LIGADO, ligado).apply();
    }

    /** Abre o assistente padrão do celular. Retorna false se nenhum caminho abriu. */
    static boolean abrirAssistente(Context c) {
        String[] acoes = {Intent.ACTION_ASSIST, Intent.ACTION_VOICE_COMMAND};
        for (String acao : acoes) {
            try {
                Intent i = new Intent(acao);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
                return true;
            } catch (Exception ignored) {
                // tenta o próximo caminho
            }
        }
        try {
            Intent i = new Intent(c, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            i.putExtra("mostrar_botao_assistente", true);
            c.startActivity(i);
        } catch (Exception ignored) {
        }
        return false;
    }
}
