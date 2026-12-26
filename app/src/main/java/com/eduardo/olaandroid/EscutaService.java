package com.eduardo.olaandroid;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Serviço em primeiro plano que escuta em ciclos com o SpeechRecognizer do Android.
 * Não é wake word de hardware: o microfone só fica ativo com o interruptor ligado,
 * a notificação fixa fica visível e o celular bloqueado no bolso pode não ouvir.
 *
 * 42.0: se outro áudio estiver tocando, houver chamada/conversa (ex.:
 * falando com a Android) ou outro microfone ativo, a escuta pausa e só
 * volta depois de um silêncio de segurança. Ela não pede foco de áudio,
 * para não abaixar nem cortar o som dos outros.
 */
public class EscutaService extends Service implements RecognitionListener {
    static final String ACTION_PARAR = "com.eduardo.olaandroid.PARAR";
    private static final String CANAL = "android18_escuta";
    private static final int NOTIF_ID = 41;
    private static final long COOLDOWN_MS = 2500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SpeechRecognizer recognizer;
    private AudioManager audioManager;
    private boolean callbacksAudioRegistrados;
    private Object callbackGravacao;
    private boolean pausadoPorAudio;
    private long ultimoAudioOcupado;
    private boolean escutando;
    private boolean disparando;
    // 141.0: reserva nos intervalos do reconhecedor (mesmo
    // conserto do chat): indicador firme e voz no intervalo
    // chama o reconhecedor na hora, sem ciclo liga/desliga.
    private int silenciosSeguidos141;
    private MicrofoneContinuo141 reserva141Obj;

    private MicrofoneContinuo141 reserva141() {
        if (reserva141Obj == null) {
            reserva141Obj = new MicrofoneContinuo141(() -> {
                if (!disparando && !pausadoPorAudio
                        && Config.ligado(this)
                        && !Config.chatDonoMicrofone141()) {
                    handler.removeCallbacks(iniciarEscuta);
                    iniciarEscuta.run();
                }
            });
        }
        return reserva141Obj;
    }

    private int gravacoesPermitidas141() {
        return (escutando || reserva141().ativo()) ? 1 : 0;
    }
    private long ultimoDisparo;
    private int errosSeguidos;
    private boolean parandoManual;
    // 24.0: comando ouvido fica pendente um tempo, escutando se ele continua
    // a frase; só executa depois de silêncio de verdade, sem cortar o pedido.
    private boolean temPendente;
    private String comandoPendente;
    private String ultimaParcialPendente = "";
    private static final long ESPERA_CONTINUACAO_MS = 3000;
    private final Runnable dispararPendente = () -> {
        if (!temPendente) return;
        String comando = comandoPendente;
        temPendente = false;
        comandoPendente = null;
        ultimaParcialPendente = "";
        disparar(comando);
    };
    // 42.0: confere de novo até o outro áudio/microfone liberar.
    private final Runnable verificarAudio = () -> atualizarPausaAudio(true);
    private final AudioManager.AudioPlaybackCallback callbackPlayback =
            new AudioManager.AudioPlaybackCallback() {
                @Override public void onPlaybackConfigChanged(
                        java.util.List<AudioPlaybackConfiguration> configs) {
                    handler.post(() -> atualizarPausaAudio(false));
                }
            };

    @Override
    public void onCreate() {
        super.onCreate();
        criarCanal();
        audioManager = AudioVivi.manager(this);
        registrarCallbacksAudio();
        // 42.0: sem TTS aquecido aqui. Este serviço não fala (desde a
        // 23.0 ela só escuta e faz), e o aquecimento mexia com o áudio
        // à toa, podendo brigar com o que Eduardo estivesse ouvindo.
    }

    private void registrarCallbacksAudio() {
        if (audioManager == null || callbacksAudioRegistrados) return;
        try {
            audioManager.registerAudioPlaybackCallback(callbackPlayback, handler);
            callbacksAudioRegistrados = true;
        } catch (Exception ignored) {
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                AudioManager.AudioRecordingCallback cb =
                        new AudioManager.AudioRecordingCallback() {
                            @Override public void onRecordingConfigChanged(
                                    java.util.List<android.media.AudioRecordingConfiguration> configs) {
                                handler.post(() -> atualizarPausaAudio(false));
                            }
                        };
                callbackGravacao = cb;
                audioManager.registerAudioRecordingCallback(cb, handler);
            } catch (Exception ignored) {
                callbackGravacao = null;
            }
        }
    }

    private void removerCallbacksAudio() {
        if (audioManager == null) return;
        try {
            audioManager.unregisterAudioPlaybackCallback(callbackPlayback);
        } catch (Exception ignored) {
        }
        callbacksAudioRegistrados = false;
        if (Build.VERSION.SDK_INT >= 29 && callbackGravacao != null) {
            try {
                audioManager.unregisterAudioRecordingCallback(
                        (AudioManager.AudioRecordingCallback) callbackGravacao);
            } catch (Exception ignored) {
            }
        }
        callbackGravacao = null;
    }

    /**
     * 42.0: pausa a escuta enquanto outro áudio toca, há
     * chamada/conversa ou outro microfone ativo; retoma só depois de
     * 2,5 s de silêncio, para não cortar o fim da fala dos outros nem
     * reiniciar o reconhecedor em cima da conversa com a Android.
     */
    private void atualizarPausaAudio(boolean retomarSeLivre) {
        if (!Config.ligado(this)) return;
        boolean ocupado = AudioVivi.ocupado(this, gravacoesPermitidas141());
        long agora = System.currentTimeMillis();
        if (ocupado) {
            ultimoAudioOcupado = agora;
            if (!pausadoPorAudio) {
                pausadoPorAudio = true;
                reserva141().parar();
                handler.removeCallbacks(iniciarEscuta);
                // Comando pendente cai: não executar por cima da
                // conversa/ligação que começou depois.
                handler.removeCallbacks(dispararPendente);
                temPendente = false;
                comandoPendente = null;
                ultimaParcialPendente = "";
                if (escutando) {
                    escutando = false;
                    try {
                        if (recognizer != null) recognizer.cancel();
                    } catch (Exception ignored) {
                    }
                }
                if (!disparando) {
                    atualizarNotificacao("Pausada: outro áudio tocando.");
                }
            }
            handler.removeCallbacks(verificarAudio);
            handler.postDelayed(verificarAudio, 1500);
            return;
        }
        if (!pausadoPorAudio) return;
        if (!retomarSeLivre || agora - ultimoAudioOcupado < 2500) {
            handler.removeCallbacks(verificarAudio);
            handler.postDelayed(verificarAudio, 2500);
            return;
        }
        pausadoPorAudio = false;
        handler.removeCallbacks(verificarAudio);
        if (!disparando) atualizarNotificacao("Fale: “Vivi”.");
        agendarEscuta(150);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_PARAR.equals(intent.getAction())) {
            parandoManual = true;
            // 103.0: Parar na notificacao tambem desliga o
            // microfone fixo guardado (so volta se ele ligar).
            Config.prefs(this).edit()
                    .putBoolean("microfone_fixo_ligado_v103", false)
                    .apply();
            Config.setLigado(this, false);
            Config.cancelarVigia(this);
            pararTudo();
            stopSelf();
            return START_NOT_STICKY;
        }
        // 141.0: chat em primeiro plano com microfone fixo e
        // o dono; este servico nao religa por cima dele.
        if (Config.chatDonoMicrofone141()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        Notification n = notificacao("Vivi", "");
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            } else {
                startForeground(NOTIF_ID, n);
            }
        } catch (Exception e) {
            // Sem permissão de microfone o Android pode recusar o serviço.
            stopSelf();
            return START_NOT_STICKY;
        }
        if (recognizer == null) {
            if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                atualizarNotificacao("Reconhecimento de fala não disponível neste celular.");
                return START_STICKY;
            }
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(this);
        }
        registrarCallbacksAudio();
        Config.agendarVigia(this, Config.VIGIA_INTERVALO_MS);
        handler.removeCallbacks(vigiaInterno);
        handler.postDelayed(vigiaInterno, 30000);
        // 42.0: se já há outro áudio/conversa, já nasce pausada.
        atualizarPausaAudio(false);
        agendarEscuta(100);
        return START_STICKY;
    }

    private void agendarEscuta(long atrasoMs) {
        handler.removeCallbacks(iniciarEscuta);
        if (!Config.ligado(this) || disparando) return;
        if (pausadoPorAudio) {
            handler.removeCallbacks(verificarAudio);
            handler.postDelayed(verificarAudio, 1500);
            return;
        }
        if (atrasoMs >= 150) reserva141().iniciar();
        handler.postDelayed(iniciarEscuta, atrasoMs);
    }

    private final Runnable vigiaInterno = new Runnable() {
        @Override public void run() {
            if (!Config.ligado(EscutaService.this)) return;
            if (pausadoPorAudio) atualizarPausaAudio(true);
            else if (!escutando && !disparando) agendarEscuta(100);
            handler.postDelayed(this, 30000);
        }
    };

    private final Runnable iniciarEscuta = () -> {
        reserva141().parar();
        if (!Config.ligado(this) || disparando || escutando || recognizer == null) return;
        if (Config.chatDonoMicrofone141()) {
            stopSelf();
            return;
        }
        // 42.0: nunca começar um ciclo por cima de outro áudio,
        // chamada/conversa ou microfone ocupado.
        if (pausadoPorAudio || AudioVivi.ocupado(this, 0)) {
            atualizarPausaAudio(false);
            return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        // 24.0: silêncio bem maior antes de fechar a fala. Parcial nunca
        // dispara; ele pode pausar no meio do pedido sem ser cortado.
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 15000L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 4000L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3500L);
        try {
            recognizer.startListening(i);
            escutando = true;
        } catch (Exception e) {
            escutando = false;
            agendarEscuta(2000);
        }
    };

    private void verificar(Bundle resultados, boolean parcial) {
        if (resultados == null || disparando || pausadoPorAudio) return;
        ArrayList<String> lista = resultados.getStringArrayList(
                parcial ? SpeechRecognizer.RESULTS_RECOGNITION
                        : SpeechRecognizer.RESULTS_RECOGNITION);
        if (lista == null || lista.isEmpty()) return;
        String ouvido = lista.get(0);
        if (!parcial && ouvido != null && !ouvido.trim().isEmpty()) {
            Config.prefs(this).edit()
                    .putString(Config.KEY_ULTIMO_OUVIDO, ouvido.trim()).apply();
        }
        // 24.0: parcial NUNCA dispara (antes cortava o pedido com 2 palavras).
        // Se já há comando pendente e ele continua falando, adia a execução.
        if (parcial) {
            if (temPendente && ouvido != null) {
                String p = ouvido.trim();
                if (!p.isEmpty() && !p.equals(ultimaParcialPendente)) {
                    ultimaParcialPendente = p;
                    adiarPendente();
                }
            }
            return;
        }
        // Continuação da frase depois de uma pausa: junta ao comando pendente
        // em vez de executar só a primeira parte.
        if (temPendente) {
            String texto = ouvido == null ? "" : ouvido.trim();
            if (!texto.isEmpty()) {
                String extra = Frase.extrairComando(texto);
                String parte = extra != null ? extra : texto;
                if (!parte.isEmpty()) {
                    comandoPendente = (comandoPendente == null
                            || comandoPendente.isEmpty())
                            ? parte : comandoPendente + " " + parte;
                }
                ultimaParcialPendente = "";
                adiarPendente();
                agendarEscuta(150);
            }
            return;
        }
        // 23.0: nome + comando junto executa; só o nome abre a conversa já
        // escutando. 24.0: espera a continuação antes de executar.
        for (String r : lista) {
            String comando = Frase.extrairComando(r);
            if (comando == null) continue;
            temPendente = true;
            comandoPendente = comando.isEmpty() ? null : comando;
            ultimaParcialPendente = "";
            adiarPendente();
            // Volta a escutar já, para pegar o resto se ele continuar.
            agendarEscuta(150);
            return;
        }
    }

    private void adiarPendente() {
        handler.removeCallbacks(dispararPendente);
        handler.postDelayed(dispararPendente, ESPERA_CONTINUACAO_MS);
    }

    private void disparar(String comando) {
        // 42.0: se outro áudio/conversa começou, não abrir a Vivi
        // por cima; pausa e descarta este disparo.
        if (pausadoPorAudio || AudioVivi.ocupado(this, gravacoesPermitidas141())) {
            atualizarPausaAudio(false);
            return;
        }
        long agora = System.currentTimeMillis();
        if (agora - ultimoDisparo < COOLDOWN_MS) return;
        ultimoDisparo = agora;
        disparando = true;
        escutando = false;
        reserva141().parar();
        handler.removeCallbacks(iniciarEscuta);
        try {
            if (recognizer != null) recognizer.cancel();
        } catch (Exception ignored) {
        }
        String hora = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        Config.prefs(this).edit().putString(Config.KEY_ULTIMO_DISPARO, hora).apply();
        atualizarNotificacao(comando == null
                ? "Pode falar o comando, senhor."
                : "Fazendo: " + comando);

        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) {
            try {
                v.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE));
            } catch (Exception ignored) {
            }
        }
        // 23.0: ela NÃO fala nada ao ouvir o nome. Só escuta o comando
        // e faz o que ele mandou, na conversa dela mesma.
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (comando == null) i.putExtra("ouvir_agora", true);
        else i.putExtra("comando_voz", comando);
        try {
            startActivity(i);
        } catch (Exception ignored) {
        }
        handler.postDelayed(() -> {
            disparando = false;
            atualizarPausaAudio(false);
            if (!pausadoPorAudio) atualizarNotificacao("Fale: “Vivi”.");
            agendarEscuta(200);
        }, comando == null ? 6000 : 8000);
    }

    private void pararTudo() {
        reserva141().parar();
        handler.removeCallbacks(iniciarEscuta);
        handler.removeCallbacks(vigiaInterno);
        handler.removeCallbacks(dispararPendente);
        handler.removeCallbacks(verificarAudio);
        removerCallbacksAudio();
        pausadoPorAudio = false;
        temPendente = false;
        comandoPendente = null;
        escutando = false;
        disparando = false;
        try {
            if (recognizer != null) {
                recognizer.cancel();
                recognizer.destroy();
            }
        } catch (Exception ignored) {
        }
        recognizer = null;
        stopForeground(STOP_FOREGROUND_REMOVE);
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // Fechar nos recentes não desliga: vigia religa se estava ativo direto.
        if (Config.ligado(this)) Config.agendarVigia(this, 5000);
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        boolean deveVoltar = !parandoManual && Config.ligado(this);
        pararTudo();
        if (deveVoltar) Config.agendarVigia(this, 5000);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // RecognitionListener
    @Override public void onReadyForSpeech(Bundle params) { escutando = true; }
    @Override public void onBeginningOfSpeech() {
        silenciosSeguidos141 = 0;
        // Ele voltou a falar com comando pendente: espera ele terminar.
        if (temPendente) adiarPendente();
    }
    @Override public void onRmsChanged(float rmsdB) { }
    @Override public void onBufferReceived(byte[] buffer) { }
    @Override public void onEndOfSpeech() { }

    @Override
    public void onError(int error) {
        escutando = false;
        if (disparando || pausadoPorAudio) return;
        // 42.0: microfone/áudio ocupado não se resolve insistindo:
        // pausa e só volta quando liberar.
        if (AudioVivi.ocupado(this, 0)) {
            atualizarPausaAudio(false);
            return;
        }
        // Silêncio com comando pendente: o temporizador executa; não reinicia
        // a escuta para não adiar nem pegar ruído como continuação.
        if (temPendente) return;
        errosSeguidos++;
        long atraso;
        switch (error) {
            case SpeechRecognizer.ERROR_NO_MATCH:
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                // 141.0: silencio repetido espaca o reinicio;
                // a reserva ouve no intervalo sem piscar.
                silenciosSeguidos141++;
                atraso = silenciosSeguidos141 <= 1 ? 300
                        : silenciosSeguidos141 == 2 ? 700
                        : silenciosSeguidos141 == 3 ? 1400
                        : 2200;
                break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
            case SpeechRecognizer.ERROR_AUDIO:
                // Outro aplicativo pode estar com o microfone: esperar
                // bem mais e não recriar o reconhecedor em cima.
                atraso = 4000;
                break;
            case SpeechRecognizer.ERROR_CLIENT:
                atraso = 2000;
                recriarRecognizer();
                break;
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
            case SpeechRecognizer.ERROR_SERVER:
                atraso = 5000;
                break;
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                atualizarNotificacao("Sem permissão de microfone. Abra o app e permita.");
                return;
            default:
                atraso = 2000;
                break;
        }
        if (errosSeguidos >= 25) {
            errosSeguidos = 0;
            recriarRecognizer();
        }
        agendarEscuta(atraso);
    }

    private void recriarRecognizer() {
        try {
            if (recognizer != null) {
                recognizer.cancel();
                recognizer.destroy();
            }
        } catch (Exception ignored) {
        }
        recognizer = null;
        try {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this);
                recognizer.setRecognitionListener(this);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onResults(Bundle results) {
        escutando = false;
        errosSeguidos = 0;
        silenciosSeguidos141 = 0;
        verificar(results, false);
        if (!disparando && !pausadoPorAudio) agendarEscuta(150);
    }

    @Override
    public void onPartialResults(Bundle partialResults) {
        verificar(partialResults, true);
    }

    @Override public void onEvent(int eventType, Bundle params) { }

    private void criarCanal() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null && nm.getNotificationChannel(CANAL) == null) {
            NotificationChannel canal = new NotificationChannel(CANAL,
                    "Vivi", NotificationManager.IMPORTANCE_LOW);
            canal.setDescription("Aviso fixo enquanto o microfone escuta “Vivi”.");
            nm.createNotificationChannel(canal);
        }
    }

    private Notification notificacao(String titulo, String texto) {
        Intent abrir = new Intent(this, MainActivity.class);
        abrir.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent piAbrir = PendingIntent.getActivity(this, 1, abrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent parar = new Intent(this, EscutaService.class).setAction(ACTION_PARAR);
        PendingIntent piParar = PendingIntent.getService(this, 2, parar,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CANAL)
                .setSmallIcon(R.drawable.ic_notificacao)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setContentIntent(piAbrir)
                .setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Parar", piParar).build())
                .build();
    }

    private void atualizarNotificacao(String texto) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NOTIF_ID, notificacao("Vivi", "")); // 104.0: sem aviso de status
    }
}
