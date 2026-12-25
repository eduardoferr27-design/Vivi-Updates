package com.eduardo.olaandroid;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 84.0: renovação automática DESATIVADA (última escolha dele).
 * Se algum alarme antigo ainda disparar, ele só se cancela:
 * nada reinicia, nada zera, nada avisa. Ela fica usando para
 * sempre e só reinicia/renova se ele mandar no chat.
 */
public class RenovacaoReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Config.cancelarRenovacaoDiaria(context);
    }
}
