package com.eduardo.olaandroid;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.util.Calendar;

final class Config {
    static final String PREFS = "ola_android";
    static final String KEY_LIGADO = "ligado";
    static final String KEY_V2_ATIVADO = "v2_ativado_direto";
    static final long VIGIA_INTERVALO_MS = 15 * 60 * 1000L;
    static final String KEY_ULTIMO_OUVIDO = "ultimo_ouvido";
    static final String KEY_ULTIMO_DISPARO = "ultimo_disparo";
    static final int VERSION_CODE = 145;
    static final String VERSION_NAME = "145.0";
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

    // 141.0: dono unico do microfone. Com o chat em primeiro
    // plano e o microfone fixo ligado, quem ouve e o chat; o
    // servico de escuta e a vigia nao podem religar por cima
    // (dois reconhecedores disputando faziam o indicador do
    // celular ligar e desligar sem parar). O chat renova este
    // sinal a cada ciclo da vigia dele; sinal velho = sem dono.
    private static volatile long chatDonoMicrofone141Ms;

    static void marcarChatDonoMicrofone141() {
        chatDonoMicrofone141Ms = System.currentTimeMillis();
    }

    static void liberarChatDonoMicrofone141() {
        chatDonoMicrofone141Ms = 0L;
    }

    static boolean chatDonoMicrofone141() {
        long sinal = chatDonoMicrofone141Ms;
        return sinal > 0
                && System.currentTimeMillis() - sinal < 4000L;
    }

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

    /**
     * 84.0: SEM renovação automática (última escolha dele, print de
     * 2026-12-25 às 13:13). Ela fica usando para sempre, sem
     * reiniciar nada; só reinicia/renova se ele mandar. O método
     * antigo de agendar virou cancelamento, para qualquer chamada
     * velha desligar o alarme em vez de ligar.
     */
    static void agendarRenovacaoDiaria(Context c) {
        cancelarRenovacaoDiaria(c);
    }

    /** Cancela os alarmes de meia-noite (63) e 1h (64) já agendados. */
    static void cancelarRenovacaoDiaria(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(
                    Context.ALARM_SERVICE);
            if (am == null) return;
            for (int codigo : new int[]{63, 64}) {
                PendingIntent pi = PendingIntent.getBroadcast(c, codigo,
                        new Intent(c, RenovacaoReceiver.class),
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE);
                am.cancel(pi);
                pi.cancel();
            }
        } catch (Exception ignored) {
        }
    }

    private static void agendarEtapaRenovacao(Context c, int hora,
            int codigo, String etapa) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(
                    Context.ALARM_SERVICE);
            if (am == null) return;
            Calendar quando = Calendar.getInstance();
            quando.set(Calendar.HOUR_OF_DAY, hora);
            quando.set(Calendar.MINUTE, 0);
            quando.set(Calendar.SECOND, 0);
            quando.set(Calendar.MILLISECOND, 0);
            if (quando.getTimeInMillis() <= System.currentTimeMillis())
                quando.add(Calendar.DAY_OF_YEAR, 1);
            Intent i = new Intent(c, RenovacaoReceiver.class);
            i.putExtra("etapa", etapa);
            PendingIntent pi = PendingIntent.getBroadcast(c, codigo, i,
                    PendingIntent.FLAG_UPDATE_CURRENT
                            | PendingIntent.FLAG_IMMUTABLE);
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                        quando.getTimeInMillis(), pi);
            } catch (Exception semExato) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                        quando.getTimeInMillis(), pi);
            }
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
