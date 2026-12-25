package com.eduardo.olaandroid;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.os.Build;

import java.util.List;

/**
 * 42.0: não brigar pelo microfone nem cortar o áudio dos outros.
 *
 * A Vivi não pede foco de áudio para escutar (pedir foco abaixaria ou
 * pausaria o que está tocando). Em vez disso, ela confere se já existe
 * chamada/conversa, outro áudio tocando ou outra gravação ativa e, se
 * houver, pausa a escuta dela até ficar livre de novo. Assim, falando
 * com a Android (ou em ligação, música ou vídeo), a Vivi não fica
 * reiniciando o reconhecedor por cima.
 */
final class AudioVivi {
    private AudioVivi() {}

    static AudioManager manager(Context c) {
        try {
            return (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        } catch (Exception e) {
            return null;
        }
    }

    /** Chamada, conversa por voz, toque ou redirecionamento em andamento. */
    static boolean modoOcupado(AudioManager am) {
        if (am == null) return false;
        try {
            int modo = am.getMode();
            return modo == AudioManager.MODE_RINGTONE
                    || modo == AudioManager.MODE_IN_CALL
                    || modo == AudioManager.MODE_IN_COMMUNICATION
                    || modo == AudioManager.MODE_CALL_SCREENING
                    || modo == AudioManager.MODE_CALL_REDIRECT
                    || modo == AudioManager.MODE_COMMUNICATION_REDIRECT;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Outro áudio tocando (música, vídeo, voz de assistente, ligação,
     * alarme, toque, jogo...). Bip de sistema e clique de notificação
     * não contam, para o bip do próprio reconhecedor não pausar a Vivi.
     */
    static boolean playbackAtivo(AudioManager am) {
        return playbackAtivo(am, true);
    }

    static boolean playbackAtivo(AudioManager am, boolean avisosCurtos) {
        if (am == null) return false;
        try {
            List<AudioPlaybackConfiguration> configs =
                    am.getActivePlaybackConfigurations();
            if (configs != null && !configs.isEmpty()) {
                for (AudioPlaybackConfiguration config : configs) {
                    if (config == null) continue;
                    AudioAttributes attrs = config.getAudioAttributes();
                    if (attrs == null) return true;
                    int uso = attrs.getUsage();
                    int tipo = attrs.getContentType();
                    if (uso == AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
                            || uso == AudioAttributes.USAGE_NOTIFICATION_EVENT
                            || tipo == AudioAttributes.CONTENT_TYPE_SONIFICATION) {
                        continue;
                    }
                    // No microfone do chat, um aviso curto de
                    // notificação não cancela o que ele está falando.
                    if (!avisosCurtos
                            && (uso == AudioAttributes.USAGE_NOTIFICATION
                            || uso == AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT
                            || uso == AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED
                            || uso == AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST)) {
                        continue;
                    }
                    return true;
                }
                return false;
            }
            // Reserva para aparelho que não lista as reproduções.
            return am.isMusicActive();
        } catch (Exception e) {
            try {
                return am.isMusicActive();
            } catch (Exception ignored) {
                return false;
            }
        }
    }

    /**
     * Outra gravação usando o microfone além das permitidas (a da
     * própria Vivi). O Android pode não mostrar gravação de outro
     * aplicativo; por isso isto é só um sinal a mais, junto do modo
     * de chamada/conversa e do áudio tocando.
     */
    static boolean gravacaoExterna(AudioManager am, int permitidas) {
        if (am == null || Build.VERSION.SDK_INT < 29) return false;
        try {
            List<?> configs = am.getActiveRecordingConfigurations();
            return configs != null && configs.size() > permitidas;
        } catch (Exception e) {
            return false;
        }
    }

    /** Verdadeiro quando a Vivi deve pausar a escuta dela. */
    static boolean ocupado(Context c, int gravacoesPermitidas) {
        return ocupado(c, gravacoesPermitidas, true);
    }

    static boolean ocupado(Context c, int gravacoesPermitidas,
                           boolean avisosCurtos) {
        AudioManager am = manager(c);
        return modoOcupado(am) || playbackAtivo(am, avisosCurtos)
                || gravacaoExterna(am, gravacoesPermitidas);
    }
}
