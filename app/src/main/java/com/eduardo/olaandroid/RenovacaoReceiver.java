package com.eduardo.olaandroid;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 63.0: renovação geral todo dia. À meia-noite ela reinicia o ciclo
 * e confere tudo (escuta, microfone, memória, instruções, ajudante e
 * cérebros ligados/desligados — sem ler chave nem segredo); à 1h da
 * manhã confirma renovada. Fora dessa uma hora nada bloqueia pelo
 * tempo dela. Reagenda o próximo dia sozinha.
 */
public class RenovacaoReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String etapa = intent == null ? null
                : intent.getStringExtra("etapa");
        SharedPreferences p = Config.prefs(context);
        String quando = new SimpleDateFormat("dd/MM HH:mm",
                Locale.forLanguageTag("pt-BR")).format(new Date());
        if ("uma_hora".equals(etapa)) {
            // 1h: renovação geral terminada, contadores zerados juntos.
            p.edit().putInt("tempo_usos_dia_v62", 0)
                    .putInt("cerebro_sem_resposta_i", 0)
                    .putLong("tempo_ultimo_aviso_v62", 0L)
                    .putString("renovacao_ultima_conferencia",
                            "renovada geral em " + quando)
                    .apply();
        } else {
            // Meia-noite: reinicia e confere tudo.
            boolean mic = context.checkSelfPermission(
                    Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
            String memoria = p.getString("chat_memoria_v5", "");
            String instrucoes = p.getString("chat_instrucoes_v5", "");
            String resumo = "conferi tudo em " + quando
                    + ": escuta " + (Config.ligado(context) ? "ligada" : "desligada")
                    + ", microfone " + (mic ? "ok" : "sem permissão")
                    + ", memória " + (memoria != null && memoria.length() > 2 ? "ok" : "vazia")
                    + ", instruções " + (instrucoes != null && !instrucoes.trim().isEmpty() ? "ok" : "vazias")
                    + ", ajudante " + (p.getBoolean("ia_ajudante_ligada_v61", true) ? "ligada" : "desligada")
                    + ", cérebro sem chave " + (p.getBoolean("cerebro_sem_chave_v31", true) ? "ligado" : "desligado")
                    + ", Gemini " + (p.getBoolean("gemini_ligado_v10", false) ? "ligado" : "desligado");
            p.edit().putInt("tempo_usos_dia_v62", 0)
                    .putInt("cerebro_sem_resposta_i", 0)
                    .putLong("tempo_ultimo_aviso_v62", 0L)
                    .putString("renovacao_ultima_conferencia", resumo)
                    .apply();
        }
        Config.agendarRenovacaoDiaria(context);
    }
}
