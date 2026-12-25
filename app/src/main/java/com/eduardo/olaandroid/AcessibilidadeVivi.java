package com.eduardo.olaandroid;

import android.accessibilityservice.AccessibilityService;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acessibilidade (33.0): só funciona se Eduardo ativar a Vivi nas
 * configurações oficiais do Android. Com isso ela lê o texto da tela
 * quando ele pedir e faz gestos do sistema (voltar, tela inicial,
 * persiana, print) por comando dele. Nada é enviado para fora.
 */
public class AcessibilidadeVivi extends AccessibilityService {
    static AcessibilidadeVivi instancia;

    @Override
    protected void onServiceConnected() {
        instancia = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        instancia = this;
    }

    @Override
    public void onInterrupt() {}

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (instancia == this) instancia = null;
        return super.onUnbind(intent);
    }

    boolean voltar() { return performGlobalAction(GLOBAL_ACTION_BACK); }

    boolean telaInicial() { return performGlobalAction(GLOBAL_ACTION_HOME); }

    boolean persiana() { return performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS); }

    boolean recentes() { return performGlobalAction(GLOBAL_ACTION_RECENTS); }

    boolean bloquear() {
        return Build.VERSION.SDK_INT >= 28
                && performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    }

    boolean print() {
        return Build.VERSION.SDK_INT >= 30
                && performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
    }

    /** Texto visível na tela agora, sem repetir, com limite de tamanho. */
    String lerTela() {
        AccessibilityNodeInfo raiz = getRootInActiveWindow();
        if (raiz == null) return null;
        List<String> linhas = new ArrayList<>();
        coletar(raiz, linhas, 0);
        StringBuilder sb = new StringBuilder();
        for (String linha : linhas) {
            if (sb.length() + linha.length() > 2500) break;
            if (sb.length() > 0) sb.append("\n");
            sb.append("• ").append(linha);
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private void coletar(AccessibilityNodeInfo no, List<String> linhas, int nivel) {
        if (no == null || nivel > 14 || linhas.size() >= 60) return;
        CharSequence texto = no.getText();
        if (texto == null || texto.toString().trim().isEmpty()) {
            texto = no.getContentDescription();
        }
        if (texto != null) {
            String limpo = texto.toString().trim().replaceAll("\\s+", " ");
            if (!limpo.isEmpty() && !linhas.contains(limpo)) linhas.add(limpo);
        }
        for (int i = 0; i < no.getChildCount(); i++) {
            coletar(no.getChild(i), linhas, nivel + 1);
        }
    }
}
