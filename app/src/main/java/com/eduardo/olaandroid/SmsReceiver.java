package com.eduardo.olaandroid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

/** 79.0: guarda so remetente e hora do SMS que chegou, neste celular. */
public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        try {
            Bundle extras = intent.getExtras();
            if (extras == null) return;
            Object[] pdus = (Object[]) extras.get("pdus");
            if (pdus == null || pdus.length == 0) return;
            String formato = extras.getString("format");
            SmsMessage msg = SmsMessage.createFromPdu((byte[]) pdus[0], formato);
            String remetente = msg.getOriginatingAddress();
            Config.prefs(context).edit()
                    .putString("sms_ultimo_remetente_v79",
                            remetente == null ? "" : remetente)
                    .putLong("sms_ultimo_quando_v79", System.currentTimeMillis())
                    .apply();
        } catch (Exception ignored) {}
    }
}
