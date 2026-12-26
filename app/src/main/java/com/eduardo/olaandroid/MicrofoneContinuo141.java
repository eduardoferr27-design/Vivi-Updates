package com.eduardo.olaandroid;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;

/**
 * 141.0: escuta de reserva nos intervalos do reconhecedor.
 *
 * O SpeechRecognizer do Android nao e continuo: cada silencio
 * encerra a sessao, o indicador de microfone do celular apaga e
 * o reinicio acende de novo — era o "liga e desliga bugando"
 * que Eduardo via com o botao ligado direto. Nos intervalos
 * entre uma sessao e outra, este gravador leve mantem o
 * microfone aberto (indicador firme) e detecta voz de verdade
 * (energia acima do ruido do ambiente): se ele comecar a falar
 * no intervalo, o reconhecedor volta na hora, sem perder o
 * comeco da frase. Ele para ANTES de o reconhecedor comecar,
 * para nunca disputar o microfone com ele nem silenciar a
 * captura do servico de reconhecimento. Nada e gravado em
 * arquivo nem enviado: so o nivel do som e medido e descartado.
 */
final class MicrofoneContinuo141 {
    interface AoOuvirVoz {
        void vozDetectada();
    }

    private final Handler principal = new Handler(Looper.getMainLooper());
    private final AoOuvirVoz aoOuvirVoz;
    private AudioRecord gravador;
    private Thread fio;
    private volatile boolean ativo;
    private volatile long ultimoDisparoMs;

    MicrofoneContinuo141(AoOuvirVoz aoOuvirVoz) {
        this.aoOuvirVoz = aoOuvirVoz;
    }

    boolean ativo() {
        return ativo;
    }

    synchronized void iniciar() {
        if (ativo) return;
        int taxa = 16000;
        int minimo = AudioRecord.getMinBufferSize(taxa,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        if (minimo <= 0) return;
        AudioRecord novo = null;
        int[] fontes = {
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                MediaRecorder.AudioSource.MIC};
        for (int fonte : fontes) {
            try {
                novo = new AudioRecord(fonte, taxa,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        Math.max(minimo, taxa));
                if (novo.getState() == AudioRecord.STATE_INITIALIZED)
                    break;
                novo.release();
                novo = null;
            } catch (Exception e) {
                novo = null;
            }
        }
        if (novo == null) return;
        try {
            novo.startRecording();
        } catch (Exception e) {
            try { novo.release(); } catch (Exception ignored) {}
            return;
        }
        if (novo.getRecordingState()
                != AudioRecord.RECORDSTATE_RECORDING) {
            try { novo.release(); } catch (Exception ignored) {}
            return;
        }
        gravador = novo;
        ativo = true;
        fio = new Thread(this::lerNivel, "vivi-microfone-141");
        fio.setDaemon(true);
        fio.start();
    }

    synchronized void parar() {
        ativo = false;
        AudioRecord atual = gravador;
        gravador = null;
        fio = null;
        if (atual != null) {
            try { atual.stop(); } catch (Exception ignored) {}
            try { atual.release(); } catch (Exception ignored) {}
        }
    }

    private void lerNivel() {
        short[] quadro = new short[1024];
        double ruido = 250.0;
        int quadrosComVoz = 0;
        while (ativo) {
            AudioRecord atual = gravador;
            if (atual == null) return;
            int lidos;
            try {
                lidos = atual.read(quadro, 0, quadro.length);
            } catch (Exception e) {
                return;
            }
            if (lidos <= 0) {
                if (!ativo) return;
                try { Thread.sleep(30L); }
                catch (InterruptedException e) { return; }
                continue;
            }
            double soma = 0;
            for (int i = 0; i < lidos; i++) {
                double v = quadro[i];
                soma += v * v;
            }
            double rms = Math.sqrt(soma / lidos);
            // Ruido do ambiente acompanha devagar; voz e energia
            // bem acima dele, sustentada por dois quadros.
            if (rms < ruido * 2.0) ruido = ruido * 0.95 + rms * 0.05;
            double limiar = Math.max(900.0, ruido * 3.5);
            if (rms > limiar) {
                quadrosComVoz++;
            } else {
                quadrosComVoz = 0;
            }
            long agora = System.currentTimeMillis();
            if (quadrosComVoz >= 2
                    && agora - ultimoDisparoMs > 1200L) {
                ultimoDisparoMs = agora;
                quadrosComVoz = 0;
                if (aoOuvirVoz != null)
                    principal.post(aoOuvirVoz::vozDetectada);
            }
        }
    }
}
