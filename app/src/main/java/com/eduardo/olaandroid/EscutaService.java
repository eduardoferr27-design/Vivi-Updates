package com.eduardo.olaandroid;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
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
import android.speech.tts.TextToSpeech;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Serviço em primeiro plano que escuta em ciclos com o SpeechRecognizer do Android.
 * Não é wake word de hardware: o microfone só fica ativo com o interruptor ligado,
 * a notificação fixa fica visível e o celular bloqueado no bolso pode não ouvir.
 */
public class EscutaService extends Service implements RecognitionListener {
    static final String ACTION_PARAR = "com.eduardo.olaandroid.PARAR";
    private static final String CANAL = "android18_escuta";
    private static final int NOTIF_ID = 41;
    private static final long COOLDOWN_MS = 8000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SpeechRecognizer recognizer;
    private TextToSpeech tts;
    private boolean ttsPronto;
    private boolean escutando;
    private boolean disparando;
    private long ultimoDisparo;
    private int errosSeguidos;
    private boolean parandoManual;

    @Override
    public void onCreate() {
        super.onCreate();
        criarCanal();
        // TTS pré-inicializado e aquecido já na criação do serviço, para a
        // resposta sair o mais rápido possível (meta: cerca de 1 segundo).
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("pt", "BR"));
                ttsPronto = r != TextToSpeech.LANG_MISSING_DATA
                        && r != TextToSpeech.LANG_NOT_SUPPORTED;
                if (ttsPronto) {
                    try {
                        tts.playSilentUtterance(1, TextToSpeech.QUEUE_FLUSH, "aquecer");
                    } catch (Exception ignored) {
                    }
                }
            }
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_PARAR.equals(intent.getAction())) {
            parandoManual = true;
            Config.setLigado(this, false);
            Config.cancelarVigia(this);
            pararTudo();
            stopSelf();
            return START_NOT_STICKY;
        }
        Notification n = notificacao("Vivi escutando",
                "Fale: “Vivi”.");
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
        Config.agendarVigia(this, Config.VIGIA_INTERVALO_MS);
        handler.removeCallbacks(vigiaInterno);
        handler.postDelayed(vigiaInterno, 30000);
        agendarEscuta(100);
        return START_STICKY;
    }

    private void agendarEscuta(long atrasoMs) {
        handler.removeCallbacks(iniciarEscuta);
        if (!Config.ligado(this) || disparando) return;
        handler.postDelayed(iniciarEscuta, atrasoMs);
    }

    private final Runnable vigiaInterno = new Runnable() {
        @Override public void run() {
            if (!Config.ligado(EscutaService.this)) return;
            if (!escutando && !disparando) agendarEscuta(100);
            handler.postDelayed(this, 30000);
        }
    };

    private final Runnable iniciarEscuta = () -> {
        if (!Config.ligado(this) || disparando || escutando || recognizer == null) return;
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        i.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, getPackageName());
        // Resultados parciais ligados: dispara assim que a frase aparece,
        // sem esperar o fim da fala. Ciclos longos = menos reinícios/sons.
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 10000L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L);
        i.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1200L);
        try {
            recognizer.startListening(i);
            escutando = true;
        } catch (Exception e) {
            escutando = false;
            agendarEscuta(2000);
        }
    };

    private void verificar(Bundle resultados, boolean parcial) {
        if (resultados == null || disparando) return;
        ArrayList<String> lista = resultados.getStringArrayList(
                parcial ? SpeechRecognizer.RESULTS_RECOGNITION
                        : SpeechRecognizer.RESULTS_RECOGNITION);
        if (lista == null || lista.isEmpty()) return;
        String ouvido = lista.get(0);
        if (!parcial && ouvido != null && !ouvido.trim().isEmpty()) {
            Config.prefs(this).edit()
                    .putString(Config.KEY_ULTIMO_OUVIDO, ouvido.trim()).apply();
        }
        if (Frase.contemFrase(lista)) disparar();
    }

    private void disparar() {
        long agora = System.currentTimeMillis();
        if (agora - ultimoDisparo < COOLDOWN_MS) return;
        ultimoDisparo = agora;
        disparando = true;
        escutando = false;
        handler.removeCallbacks(iniciarEscuta);
        try {
            if (recognizer != null) recognizer.cancel();
        } catch (Exception ignored) {
        }
        String hora = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        Config.prefs(this).edit().putString(Config.KEY_ULTIMO_DISPARO, hora).apply();
        atualizarNotificacao("Ouvi você, senhor. Abrindo o assistente…");

        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null) {
            try {
                v.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE));
            } catch (Exception ignored) {
            }
        }
        if (ttsPronto && tts != null) {
            tts.speak("À disposição, senhor", TextToSpeech.QUEUE_FLUSH, null, "android-18");
        }
        // Abre o assistente na hora, sem esperar a fala terminar.
        Config.abrirAssistente(this);
        handler.postDelayed(() -> {
            disparando = false;
            atualizarNotificacao("Fale: “Vivi”.");
            agendarEscuta(200);
        }, 4000);
    }

    private void pararTudo() {
        handler.removeCallbacks(iniciarEscuta);
        handler.removeCallbacks(vigiaInterno);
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
        try {
            if (tts != null) {
                tts.stop();
                tts.shutdown();
            }
        } catch (Exception ignored) {
        }
        tts = null;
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
    @Override public void onBeginningOfSpeech() { }
    @Override public void onRmsChanged(float rmsdB) { }
    @Override public void onBufferReceived(byte[] buffer) { }
    @Override public void onEndOfSpeech() { }

    @Override
    public void onError(int error) {
        escutando = false;
        if (disparando) return;
        errosSeguidos++;
        long atraso;
        switch (error) {
            case SpeechRecognizer.ERROR_NO_MATCH:
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                atraso = 150;
                break;
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
            case SpeechRecognizer.ERROR_CLIENT:
                atraso = 800;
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
        verificar(results, false);
        if (!disparando) agendarEscuta(150);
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
                    "Vivi escutando", NotificationManager.IMPORTANCE_LOW);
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
        if (nm != null) nm.notify(NOTIF_ID, notificacao("Vivi escutando", texto));
    }
}
