package com.eduardo.olaandroid;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Ler notificações (33.0): só funciona se Eduardo ativar a Vivi nas
 * configurações oficiais do Android. Guarda as últimas neste celular,
 * para ela responder "o que chegou?" quando ele pedir. Nada sai daqui.
 */
public class NotificacoesVivi extends NotificationListenerService {
    static final String KEY = "notificacoes_guardadas_v33";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            if (sbn == null || getPackageName().equals(sbn.getPackageName())) return;
            Notification n = sbn.getNotification();
            if (n == null || (n.flags & Notification.FLAG_ONGOING_EVENT) != 0) return;
            Bundle extras = n.extras;
            String titulo = extras == null ? ""
                    : String.valueOf(extras.getCharSequence(Notification.EXTRA_TITLE, ""));
            String texto = extras == null ? ""
                    : String.valueOf(extras.getCharSequence(Notification.EXTRA_TEXT, ""));
            if (texto.isEmpty() && extras != null) {
                texto = String.valueOf(
                        extras.getCharSequence(Notification.EXTRA_BIG_TEXT, ""));
            }
            titulo = titulo.trim();
            texto = texto.trim();
            if (titulo.isEmpty() && texto.isEmpty()) return;
            if (titulo.length() > 120) titulo = titulo.substring(0, 120);
            if (texto.length() > 240) texto = texto.substring(0, 240);
            String app = sbn.getPackageName();
            try {
                app = String.valueOf(getPackageManager().getApplicationLabel(
                        getPackageManager().getApplicationInfo(app, 0)));
            } catch (Exception ignored) {}
            JSONArray lista;
            try {
                lista = new JSONArray(Config.prefs(this).getString(KEY, "[]"));
            } catch (Exception e) {
                lista = new JSONArray();
            }
            JSONObject o = new JSONObject();
            o.put("app", app);
            o.put("titulo", titulo);
            o.put("texto", texto);
            o.put("quando", System.currentTimeMillis());
            lista.put(o);
            while (lista.length() > 50) lista.remove(0);
            Config.prefs(this).edit().putString(KEY, lista.toString()).apply();
        } catch (Exception ignored) {}
    }
}
