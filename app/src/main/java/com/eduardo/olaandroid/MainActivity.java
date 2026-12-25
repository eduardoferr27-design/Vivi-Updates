package com.eduardo.olaandroid;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AlarmManager;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.media.ThumbnailUtils;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.graphics.RectF;
import java.nio.ByteBuffer;
import android.util.Base64;
import android.util.Size;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.OutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final String KEY_HISTORICO = "chat_historico_v5";
    private static final String KEY_MEMORIA = "chat_memoria_v5";
    private static final String KEY_INSTRUCOES = "chat_instrucoes_v5";
    // Fábrica de IAs / ferramentas / conta local (9.0) — tudo só neste celular.
    private static final String KEY_ASSISTENTES = "fabrica_assistentes_v9";
    private static final String KEY_ASSISTENTE_ATIVA = "fabrica_ativa_v9";
    private static final String KEY_FERRAMENTAS = "ferramentas_v9";
    private static final String KEY_LOGIN_NOME = "conta_local_nome_v9";
    private static final String KEY_LOGIN_HASH = "conta_local_hash_v9";
    private static final String KEY_LOGIN_ATIVO = "conta_local_ativo_v9";
    private static final String KEY_CONTINUA = "conversa_continua_v9";
    private static final String KEY_MELHORIAS = "melhorias_decisoes_v9";
    // Cérebro Gemini (10.0): chave do próprio Eduardo, só neste celular.
    private static final String KEY_GEMINI_CHAVE = "gemini_chave_v10";
    private static final String KEY_GEMINI_LIGADO = "gemini_ligado_v10";
    // Aparência (15.0): ela muda a própria aparência por comando, salvo no celular.
    private static final String KEY_AP_FUNDO = "aparencia_fundo_nivel_v15";
    private static final String KEY_AP_TEMA_CLARO = "aparencia_tema_claro_v15";
    private static final String KEY_AP_BOTOES = "aparencia_botoes_nivel_v15";
    private static final String KEY_AP_LETRA = "aparencia_letra_nivel_v15";
    // 18.0: ela responde falando sempre (escrito ou voz), salvo comando contrário.
    private static final String KEY_FALA_AUTO = "resposta_falada_sempre_v18";
    // 20.0: autoatualização (token do GitHub só neste celular) e foto do avatar.
    private static final String KEY_GITHUB_TOKEN = "github_token_v20";
    private String urlApkRemota;
    private String comandoAguardandoSim;
    private static final String[] GEMINI_MODELOS =
            {"gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-flash-latest"};
    private static final String ID_PADRAO = "android18";
    private boolean sessaoDesbloqueada;
    private boolean ultimaPorVoz;
    private String aguardandoConfirmacao;
    private String editandoAssistenteId;
    private String tipoFerramenta = "app";
    private Bitmap fotoEditando;
    // Editor 19.0: manual com deslizadores suaves, desfazer e original guardado.
    private Bitmap fotoOriginalEditor;
    private Bitmap fotoBaseAjustes;
    private final java.util.ArrayDeque<Bitmap> pilhaDesfazerEditor =
            new java.util.ArrayDeque<>();
    private int ajusteBrilho, ajusteContraste, ajusteCor, ajusteNitidez;
    private boolean ajustandoDeslizadores;
    private SeekBar deslBrilho, deslContraste, deslCor, deslNitidez;
    private static final String[] GEMINI_MODELOS_IMAGEM =
            {"gemini-2.5-flash-image", "gemini-3.1-flash-image-preview",
             "gemini-2.5-flash-image-preview"};
    // Editor ampliado (17.0)
    private static final String[][] ACOES_FOTO = {
            {"☀️  Mais clara", "clara"}, {"🌙  Mais escura", "escura"},
            {"◐  Mais contraste", "contraste_mais"},
            {"◑  Menos contraste", "contraste_menos"},
            {"🎨  Cor mais forte", "cor_mais"}, {"🎨  Cor mais fraca", "cor_menos"},
            {"🔍  Nitidez", "nitidez"}, {"🌫️  Desfocar", "desfocar"},
            {"⚫  Preto e branco", "pb"}, {"🟤  Sépia", "sepia"},
            {"🔃  Inverter cores", "inverter"}, {"🔄  Girar", "girar"},
            {"🪞  Espelhar", "espelhar"}, {"⬛  Cortar quadrado", "quadrado"},
            {"📺  Cortar 16:9", "corte169"}, {"📱  Cortar 4:5", "corte45"},
            {"🖼️  Fundo desfocado", "fundo_desfocado"},
            {"⬛  Borda preta", "fundo_preto"}, {"⬜  Borda branca", "fundo_branco"},
            {"✨  Melhorar qualidade", "melhorar"}, {"🛠️  Restaurar foto", "restaurar"}};
    // Anexo da conversa (16.0): botão + ao lado do microfone.
    private Bitmap anexoFoto;
    private Uri anexoVideoUri;
    private Uri videoParaJuntar;
    private Uri anexoCameraUri;
    private LinearLayout areaAnexo;
    private ImageView fotoEditorPreview;
    private boolean comandoRapidoExecutado;
    private final java.util.List<String> filaPermissoes = new ArrayList<>();

    private Switch interruptor;
    private TextView estado;
    private TextView detalhe;
    private Button botaoAtualizar;
    private Button itemMenuAtualizar;
    private TextView textoVersao;
    private ProgressBar progressoAtualizacao;
    private TextView statusAtualizacao;
    private int versaoRemota;
    private String nomeVersaoRemota;
    private boolean baixandoAtualizacao;
    private int tentativasDownloadAtualizacao;
    private long downloadAtualizacaoId = -1;
    private boolean ajustandoInterruptor;
    private TextView bateriaEstado;
    private boolean pediuPermissaoNestaAbertura;

    private LinearLayout areaConversa;
    private ScrollView scrollConversa;
    private EditText campoTexto;
    private Button botaoMicrofone;
    private LinearLayout areaMemoria;
    private EditText campoInstrucoes;
    private TextToSpeech tts;
    private boolean ttsPronto;
    private SpeechRecognizer reconhecedor;
    private boolean ouvindoChat;
    private String ultimaResposta = "";

    // Avatar interativo (animação simples sobre a foto, sem deformar o rosto)
    private ImageView avatarFoto;
    private TextView avatarExpressao;
    private TextView avatarFala;
    private View avatarBoca;
    private View avatarPalpebraEsq;
    private View avatarPalpebraDir;
    private boolean falandoAgora;
    private final Runnable animarBoca = new Runnable() {
        @Override public void run() {
            if (!falandoAgora || avatarBoca == null) return;
            float destino = avatarBoca.getScaleY() > 1.4f ? 0.65f : 1.9f;
            avatarBoca.animate().scaleY(destino).setDuration(115).start();
            avatarHandler.postDelayed(this, 145);
        }
    };
    private ObjectAnimator avatarRespiracao;
    private final Handler avatarHandler = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> toquesPorRegiao = new HashMap<>();
    private boolean avatarReagindo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (prefs().getBoolean(KEY_LOGIN_ATIVO, false) && !sessaoDesbloqueada) {
            mostrarTela("bloqueio");
        } else {
            mostrarTela("chat");
        }
        iniciarTts();
        verificarAtualizacao(false);
        garantirEscutaDireta();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        atualizarEstado();
    }

    @Override
    protected void onResume() {
        super.onResume();
        garantirEscutaDireta();
        atualizarEstado();
        if ("permissoes".equals(telaAtual)) montarPermissoes();
    }

    @Override
    protected void onDestroy() {
        avatarHandler.removeCallbacksAndMessages(null);
        if (avatarRespiracao != null) avatarRespiracao.cancel();
        if (reconhecedor != null) reconhecedor.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    private void garantirEscutaDireta() {
        if (!Config.ligado(this) || ouvindoChat) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            ligar();
        } else if (!pediuPermissaoNestaAbertura) {
            pediuPermissaoNestaAbertura = true;
            pedirPermissoesELigar();
        }
    }

    // ---------- Tela ----------
    private String telaAtual = "chat";
    private final Runnable piscadaAvatar = new Runnable() {
        @Override public void run() {
            if (!"avatar".equals(telaAtual) && !"chat".equals(telaAtual)) return;
            if (!avatarReagindo) {
                if (avatarPalpebraEsq != null && avatarPalpebraDir != null) {
                    avatarPalpebraEsq.setVisibility(View.VISIBLE);
                    avatarPalpebraDir.setVisibility(View.VISIBLE);
                    avatarHandler.postDelayed(() -> {
                        if (avatarPalpebraEsq != null) avatarPalpebraEsq.setVisibility(View.INVISIBLE);
                        if (avatarPalpebraDir != null) avatarPalpebraDir.setVisibility(View.INVISIBLE);
                    }, 130);
                } else if (avatarFoto != null) {
                    // Tela antiga do avatar: piscada simulada por leve inclinação,
                    // sem carinha em texto e sem deformar o rosto.
                    avatarFoto.animate().scaleY(0.992f).setDuration(90)
                            .withEndAction(() -> {
                                if (avatarFoto != null) avatarFoto.animate()
                                        .scaleY(1f).setDuration(120).start();
                            }).start();
                }
            }
            avatarHandler.postDelayed(this, 4200);
        }
    };
    // ---------- Aparência (15.0) ----------
    private boolean temaClaro() {
        return prefs().getBoolean(KEY_AP_TEMA_CLARO, false);
    }
    private int nivelFundo() {
        return Math.max(-3, Math.min(3, prefs().getInt(KEY_AP_FUNDO, 0)));
    }
    private int nivelBotoes() {
        return Math.max(-2, Math.min(2, prefs().getInt(KEY_AP_BOTOES, 0)));
    }
    private int nivelLetra() {
        return Math.max(-2, Math.min(3, prefs().getInt(KEY_AP_LETRA, 0)));
    }
    private int tamanhoBotaoPequeno() { return dp(48 + nivelBotoes() * 8); }
    private int tamanhoLetraConversa() { return 18 + nivelLetra() * 2; }
    /** No tema claro, texto branco vira escuro e cinza-claro vira cinza-escuro. */
    private int corAdaptada(int cor) {
        if (!temaClaro()) return cor;
        if (cor == Color.WHITE) return Color.rgb(20, 20, 20);
        if (cor == Color.LTGRAY) return Color.rgb(60, 60, 60);
        if (cor == Color.GRAY) return Color.rgb(95, 95, 95);
        if (cor == Color.BLACK) return Color.WHITE;
        return cor;
    }
    private int corCampo() {
        return temaClaro() ? Color.rgb(245, 245, 245) : Color.rgb(35, 35, 35);
    }
    private void aplicarAparencia() {
        // Reconstrói a tela atual já com o ajuste novo (histórico é recarregado).
        mostrarTela(telaAtual);
    }

    private FrameLayout molduraBase() {
        FrameLayout moldura = new FrameLayout(this);
        moldura.setBackgroundColor(temaClaro() ? Color.WHITE : Color.BLACK);
        ImageView fundoFoto = new ImageView(this);
        fundoFoto.setImageResource(R.drawable.fundo_android);
        fundoFoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        // Nível 0 = 14.0 (alpha 0,48, véu 120); cada passo clareia/escurece.
        float alpha = Math.max(0.10f, Math.min(0.90f, 0.48f + nivelFundo() * 0.13f));
        fundoFoto.setAlpha(alpha);
        moldura.addView(fundoFoto, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        int veuBase = temaClaro() ? 165 : 120;
        int veuAlfa = Math.max(15, Math.min(235, veuBase - nivelFundo() * 38));
        View veu = new View(this);
        veu.setBackgroundColor(temaClaro()
                ? Color.argb(veuAlfa, 255, 255, 255)
                : Color.argb(veuAlfa, 0, 0, 0));
        moldura.addView(veu, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        return moldura;
    }

    private void mostrarTela(String tela) {
        telaAtual = tela;
        if (!"avatar".equals(tela) && !"chat".equals(tela)) {
            avatarHandler.removeCallbacks(piscadaAvatar);
            if (avatarRespiracao != null) avatarRespiracao.cancel();
            avatarFoto = null; avatarExpressao = null; avatarFala = null;
            avatarBoca = null; avatarPalpebraEsq = null; avatarPalpebraDir = null;
        }
        // Referências da tela anterior não valem mais.
        interruptor = null; estado = null; detalhe = null; bateriaEstado = null;
        areaMemoria = null; campoInstrucoes = null;
        botaoAtualizar = null; itemMenuAtualizar = null; progressoAtualizacao = null;
        statusAtualizacao = null; textoVersao = null;
        switch (tela) {
            case "menu": montarMenu(); break;
            case "avatar": montarAvatar(); break;
            case "memoria": montarMemoria(); break;
            case "instrucoes": montarInstrucoes(); break;
            case "escuta": montarEscuta(); break;
            case "bateria": montarBateria(); break;
            case "atualizacao": montarAtualizacao(); break;
            case "avisos": montarAvisos(); break;
            case "comandos": montarComandos(); break;
            case "fabrica": montarFabrica(); break;
            case "assistente_form": montarFormularioAssistente(); break;
            case "ferramentas": montarFerramentas(); break;
            case "conta": montarConta(); break;
            case "bloqueio": montarBloqueio(); break;
            case "privacidade": montarPrivacidade(); break;
            case "melhorias": montarMelhorias(); break;
            case "cerebro": montarCerebro(); break;
            case "meus_apps": montarMeusAplicativos(); break;
            case "aparencia": montarAparencia(); break;
            case "editor_foto": montarEditorFoto(); break;
            case "permissoes": montarPermissoes(); break;
            case "mudanca_codigo": montarMudancaCodigo(); break;
            default: telaAtual = "chat"; montarChat(); carregarConversa(); break;
        }
        if ("memoria".equals(telaAtual)) carregarMemoria();
        atualizarEstado();
        if (versaoRemota > Config.VERSION_CODE) refletirAtualizacaoDisponivel();
    }

    @Override
    public void onBackPressed() {
        if ("bloqueio".equals(telaAtual)) super.onBackPressed();
        else if ("chat".equals(telaAtual)) super.onBackPressed();
        else mostrarTela("chat");
    }

    private LinearLayout cabecalhoSecao(LinearLayout raiz, String titulo) {
        LinearLayout topo = new LinearLayout(this);
        topo.setOrientation(LinearLayout.HORIZONTAL);
        topo.setGravity(Gravity.CENTER_VERTICAL);
        Button voltar = botaoPequeno("←");
        voltar.setContentDescription("Voltar para a conversa");
        voltar.setOnClickListener(v -> mostrarTela("chat"));
        topo.addView(voltar, new LinearLayout.LayoutParams(tamanhoBotaoPequeno(), tamanhoBotaoPequeno()));
        TextView t = texto(titulo, 26, Color.WHITE, true);
        t.setPadding(dp(12), 0, 0, 0);
        topo.addView(t);
        raiz.addView(topo);
        return topo;
    }

    private ScrollView rolagem(FrameLayout moldura, LinearLayout raiz) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(dp(16), dp(16), dp(16), dp(32));
        scroll.addView(raiz);
        moldura.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        return scroll;
    }

    private void montarChat() {
        // 18.0: igual ao vídeo — só a Vivi quadrada no meio, lá em cima,
        // nome embaixo dela, chat embaixo. Sem toque longo na foto nem carinhas.
        // Opções antigas: toque longo na foto.
        FrameLayout moldura = new FrameLayout(this);
        moldura.setBackgroundColor(temaClaro() ? Color.WHITE : Color.BLACK);
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(dp(12), dp(10), dp(12), dp(10));
        moldura.addView(raiz, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout areaAvatar = new LinearLayout(this);
        areaAvatar.setOrientation(LinearLayout.VERTICAL);
        areaAvatar.setGravity(Gravity.CENTER_HORIZONTAL);
        int lado = dp(132);
        FrameLayout quadro = new FrameLayout(this);
        GradientDrawable fundoQuadro = new GradientDrawable();
        fundoQuadro.setColor(Color.BLACK);
        fundoQuadro.setCornerRadius(dp(18));
        quadro.setBackground(fundoQuadro);
        quadro.setClipToOutline(true);
        avatarFoto = new ImageView(this);
        Bitmap fotoSalvaAvatar = fotoAvatarSalva();
        if (fotoSalvaAvatar != null) {
            avatarFoto.setImageBitmap(fotoSalvaAvatar);
        } else try {
            Bitmap original = BitmapFactory.decodeResource(getResources(),
                    R.drawable.fundo_android);
            int corte = Math.min(original.getWidth(), original.getHeight());
            avatarFoto.setImageBitmap(Bitmap.createBitmap(
                    original, 0, 0, corte, corte));
        } catch (Exception e) {
            avatarFoto.setImageResource(R.drawable.fundo_android);
        }
        avatarFoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        avatarFoto.setContentDescription("Vivi. Toque nela para reagir. "
                + "Toque longo abre as opções.");
        quadro.addView(avatarFoto, new FrameLayout.LayoutParams(lado, lado));
        // Pálpebras simuladas (piscada) e boca que mexe enquanto ela fala.
        avatarPalpebraEsq = new View(this);
        avatarPalpebraDir = new View(this);
        for (View palpebra : new View[]{avatarPalpebraEsq, avatarPalpebraDir}) {
            GradientDrawable g = new GradientDrawable();
            g.setColor(Color.argb(110, 70, 45, 35));
            g.setCornerRadius(dp(6));
            palpebra.setBackground(g);
            palpebra.setVisibility(View.INVISIBLE);
        }
        FrameLayout.LayoutParams pe = new FrameLayout.LayoutParams(dp(17), dp(4));
        pe.leftMargin = dp(49); pe.topMargin = dp(27);
        quadro.addView(avatarPalpebraEsq, pe);
        FrameLayout.LayoutParams pd = new FrameLayout.LayoutParams(dp(17), dp(4));
        pd.leftMargin = dp(68); pd.topMargin = dp(27);
        quadro.addView(avatarPalpebraDir, pd);
        avatarBoca = new View(this);
        GradientDrawable boca = new GradientDrawable();
        boca.setColor(Color.argb(140, 120, 45, 55));
        boca.setCornerRadius(dp(8));
        avatarBoca.setBackground(boca);
        avatarBoca.setVisibility(View.INVISIBLE);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(17), dp(4));
        bp.leftMargin = dp(58); bp.topMargin = dp(41);
        quadro.addView(avatarBoca, bp);
        final long[] toqueInicio = {0L};
        final boolean[] toqueLongoFeito = {false};
        final Runnable abrirOpcoes = () -> {
            toqueLongoFeito[0] = true;
            vibrarLeve();
            mostrarTela("menu");
        };
        quadro.setOnTouchListener((v, evento) -> {
            if (evento.getAction() == MotionEvent.ACTION_DOWN) {
                toqueInicio[0] = System.currentTimeMillis();
                toqueLongoFeito[0] = false;
                avatarHandler.postDelayed(abrirOpcoes, 650);
                return true;
            }
            if (evento.getAction() == MotionEvent.ACTION_UP) {
                avatarHandler.removeCallbacks(abrirOpcoes);
                if (!toqueLongoFeito[0] && v.getWidth() > 0 && v.getHeight() > 0) {
                    reagirAoToque(evento.getX() / v.getWidth(),
                            evento.getY() / v.getHeight());
                    v.performClick();
                }
                return true;
            }
            if (evento.getAction() == MotionEvent.ACTION_CANCEL) {
                avatarHandler.removeCallbacks(abrirOpcoes);
                return true;
            }
            return true;
        });
        areaAvatar.addView(quadro, new LinearLayout.LayoutParams(lado, lado));
        TextView nome = texto(nomeAtiva(), 20, Color.WHITE, true);
        nome.setGravity(Gravity.CENTER);
        nome.setPadding(0, dp(6), 0, dp(2));
        areaAvatar.addView(nome);
        avatarExpressao = null;
        avatarFala = null;
        raiz.addView(areaAvatar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        scrollConversa = new ScrollView(this);
        scrollConversa.setBackgroundColor(Color.TRANSPARENT);
        areaConversa = new LinearLayout(this);
        areaConversa.setOrientation(LinearLayout.VERTICAL);
        areaConversa.setPadding(dp(6), dp(8), dp(6), dp(8));
        scrollConversa.addView(areaConversa);
        raiz.addView(scrollConversa, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        areaAnexo = new LinearLayout(this);
        areaAnexo.setOrientation(LinearLayout.VERTICAL);
        raiz.addView(areaAnexo);
        desenharAnexoPendente();
        LinearLayout linhaEntrada = new LinearLayout(this);
        linhaEntrada.setOrientation(LinearLayout.HORIZONTAL);
        linhaEntrada.setGravity(Gravity.CENTER_VERTICAL);
        Button botaoMais = botaoPequeno("+");
        botaoMais.setTextSize(26);
        botaoMais.setContentDescription("Enviar foto ou vídeo");
        botaoMais.setOnClickListener(v -> menuAnexo());
        linhaEntrada.addView(botaoMais, new LinearLayout.LayoutParams(tamanhoBotaoPequeno(), tamanhoBotaoPequeno()));
        botaoMicrofone = botaoPequeno("🎤");
        botaoMicrofone.setContentDescription("Falar por áudio");
        botaoMicrofone.setOnClickListener(v -> ouvirChat());
        linhaEntrada.addView(botaoMicrofone, new LinearLayout.LayoutParams(tamanhoBotaoPequeno(), tamanhoBotaoPequeno()));
        campoTexto = new EditText(this);
        campoTexto.setHint("Escreva para " + nomeAtiva() + "…");
        campoTexto.setHintTextColor(corAdaptada(Color.GRAY));
        campoTexto.setTextColor(corAdaptada(Color.WHITE));
        campoTexto.setTextSize(tamanhoLetraConversa());
        campoTexto.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        campoTexto.setMinLines(1);
        campoTexto.setMaxLines(3);
        GradientDrawable fundoCampo = new GradientDrawable();
        fundoCampo.setColor(corCampo());
        fundoCampo.setCornerRadius(dp(24));
        fundoCampo.setStroke(dp(1), Color.rgb(90, 90, 90));
        campoTexto.setBackground(fundoCampo);
        campoTexto.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        cp.setMargins(dp(8), dp(8), dp(8), dp(8));
        linhaEntrada.addView(campoTexto, cp);
        Button enviar = botaoPequeno("➤");
        enviar.setContentDescription("Enviar mensagem");
        enviar.setOnClickListener(v -> enviarTexto());
        linhaEntrada.addView(enviar, new LinearLayout.LayoutParams(tamanhoBotaoPequeno(), tamanhoBotaoPequeno()));
        raiz.addView(linhaEntrada);
        setContentView(moldura);
        iniciarRespiracaoAvatar();
    }

    // ---------- Anexo foto/vídeo (16.0): botão + ao lado do microfone ----------
    private void menuAnexo() {
        String[] opcoes = {"📷  Tirar foto", "🖼️  Foto da galeria",
                "🎬  Gravar vídeo", "🎞️  Vídeo da galeria"};
        new AlertDialog.Builder(this)
                .setTitle("Enviar para ela")
                .setItems(opcoes, (d, qual) -> {
                    try {
                        if (qual == 0) {
                            anexoCameraUri = criarMidiaPendente(false);
                            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            if (anexoCameraUri != null) {
                                i.putExtra(MediaStore.EXTRA_OUTPUT, anexoCameraUri);
                                i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            }
                            startActivityForResult(i, 53);
                        } else if (qual == 1) {
                            Intent i = new Intent(Intent.ACTION_PICK,
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            i.setType("image/*");
                            startActivityForResult(i, 51);
                        } else if (qual == 2) {
                            anexoCameraUri = criarMidiaPendente(true);
                            Intent i = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
                            if (anexoCameraUri != null) {
                                i.putExtra(MediaStore.EXTRA_OUTPUT, anexoCameraUri);
                                i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            }
                            startActivityForResult(i, 54);
                        } else {
                            Intent i = new Intent(Intent.ACTION_PICK,
                                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
                            i.setType("video/*");
                            startActivityForResult(i, 52);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Não consegui abrir, senhor.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private Uri criarMidiaPendente(boolean video) {
        try {
            ContentValues valores = new ContentValues();
            valores.put(MediaStore.MediaColumns.DISPLAY_NAME,
                    "vivi-" + System.currentTimeMillis()
                            + (video ? ".mp4" : ".jpg"));
            valores.put(MediaStore.MediaColumns.MIME_TYPE,
                    video ? "video/mp4" : "image/jpeg");
            if (Build.VERSION.SDK_INT >= 29) {
                valores.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        (video ? Environment.DIRECTORY_MOVIES
                                : Environment.DIRECTORY_PICTURES) + "/Vivi");
                valores.put(MediaStore.MediaColumns.IS_PENDING, 1);
            }
            return getContentResolver().insert(video
                    ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
        } catch (Exception e) {
            return null;
        }
    }

    private void concluirMidiaPendente(Uri uri) {
        if (uri == null || Build.VERSION.SDK_INT < 29) return;
        try {
            ContentValues valores = new ContentValues();
            valores.put(MediaStore.MediaColumns.IS_PENDING, 0);
            getContentResolver().update(uri, valores, null, null);
        } catch (Exception ignored) {}
    }

    private void desenharAnexoPendente() {
        if (areaAnexo == null) return;
        areaAnexo.removeAllViews();
        if (anexoFoto == null && anexoVideoUri == null) return;
        LinearLayout cartao = cartao();
        if (anexoFoto != null) {
            cartao.addView(texto("🖼️  Foto pronta, senhor. Escreva ou fale "
                    + "o que quer mudar nela que eu edito com IA, igual à "
                    + "Android. Ou toque numa opção:",
                    16, Color.WHITE, true));
            ImageView previa = new ImageView(this);
            previa.setImageBitmap(anexoFoto);
            previa.setScaleType(ImageView.ScaleType.FIT_CENTER);
            previa.setAdjustViewBounds(true);
            cartao.addView(previa, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(220)));
            Button editarIa = botao("✨  Editar com IA (falar ou escrever o pedido)", true);
            editarIa.setOnClickListener(v -> pedirEdicaoIa(anexoFoto));
            cartao.addView(editarIa);
            Button manual = botao("🎛️  Editor manual (deslizadores)", false);
            manual.setOnClickListener(v -> {
                prepararEditorFoto(anexoFoto);
                mostrarTela("editor_foto");
            });
            cartao.addView(manual);
            Button salvar = botao("💾  Salvar cópia na galeria", false);
            salvar.setOnClickListener(v -> {
                fotoEditando = anexoFoto;
                salvarFotoEditada();
            });
            cartao.addView(salvar);
        } else {
            cartao.addView(texto("🎞️  Vídeo pronto para enviar, senhor. "
                    + "Escreva ou fale o que quer, ou toque abaixo:",
                    16, Color.WHITE, true));
            Bitmap mini = miniaturaVideo(anexoVideoUri);
            if (mini != null) {
                ImageView previa = new ImageView(this);
                previa.setImageBitmap(mini);
                previa.setScaleType(ImageView.ScaleType.FIT_CENTER);
                previa.setAdjustViewBounds(true);
                cartao.addView(previa, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(220)));
            }
            Button assistir = botao("▶️  Assistir", false);
            assistir.setOnClickListener(v -> assistirVideo(anexoVideoUri));
            cartao.addView(assistir);
            Button editar = botao("✂️  Editar com editor do celular", false);
            editar.setOnClickListener(v -> editarVideo(anexoVideoUri));
            cartao.addView(editar);
            Button cortar = botao("✂️  Cortar vídeo (começo e fim)", false);
            cortar.setOnClickListener(v -> pedirCorteVideo(anexoVideoUri));
            cartao.addView(cortar);
            Button juntar = botao("🎞️  Juntar com outro vídeo", false);
            juntar.setOnClickListener(v -> {
                videoParaJuntar = anexoVideoUri;
                Intent i = new Intent(Intent.ACTION_PICK,
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
                i.setType("video/*");
                startActivityForResult(i, 55);
            });
            cartao.addView(juntar);
            Button legenda = botao("💬  Legenda no vídeo", false);
            legenda.setOnClickListener(v -> Toast.makeText(this,
                    "Legenda queimada no vídeo eu não faço aqui dentro, "
                    + "senhor. Use Editar com editor do celular.",
                    Toast.LENGTH_LONG).show());
            cartao.addView(legenda);
        }
        Button tirar = botao("✖  Tirar anexo", false);
        tirar.setOnClickListener(v -> {
            anexoFoto = null;
            anexoVideoUri = null;
            desenharAnexoPendente();
        });
        cartao.addView(tirar);
        areaAnexo.addView(cartao);
    }

    private Bitmap miniaturaVideo(Uri uri) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                return getContentResolver().loadThumbnail(
                        uri, new Size(640, 640), null);
            }
            String caminho = null;
            Cursor c = getContentResolver().query(uri,
                    new String[]{MediaStore.Video.Media.DATA}, null, null, null);
            if (c != null) {
                if (c.moveToFirst()) caminho = c.getString(0);
                c.close();
            }
            if (caminho != null) {
                return ThumbnailUtils.createVideoThumbnail(caminho,
                        MediaStore.Video.Thumbnails.MINI_KIND);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void assistirVideo(Uri uri) {
        if (uri == null) return;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "video/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Não consegui abrir o vídeo, senhor.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void editarVideo(Uri uri) {
        if (uri == null) return;
        Intent editar = new Intent(Intent.ACTION_EDIT);
        editar.setDataAndType(uri, "video/*");
        editar.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            if (editar.resolveActivity(getPackageManager()) == null) {
                throw new Exception("sem editor");
            }
            startActivity(editar);
        } catch (Exception e) {
            Toast.makeText(this, "Este celular não mostrou editor de vídeo, "
                    + "senhor. Edição livre completa eu não faço aqui.",
                    Toast.LENGTH_LONG).show();
        }
    }


    private java.util.List<Integer> numerosDoTexto(String t) {
        java.util.List<Integer> lista = new ArrayList<>();
        Matcher m = Pattern.compile("\\d+").matcher(t);
        while (m.find()) {
            try { lista.add(Integer.parseInt(m.group())); }
            catch (Exception ignored) {}
        }
        return lista;
    }

    private void pedirCorteVideo(Uri uri) {
        if (uri == null) return;
        LinearLayout caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        EditText inicio = new EditText(this);
        inicio.setHint("Começar em quantos segundos? Ex.: 5");
        inicio.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText fim = new EditText(this);
        fim.setHint("Terminar em quantos segundos? Ex.: 20");
        fim.setInputType(InputType.TYPE_CLASS_NUMBER);
        caixa.addView(inicio);
        caixa.addView(fim);
        new AlertDialog.Builder(this).setTitle("Cortar vídeo")
                .setMessage("A cópia cortada vai para a galeria. "
                        + "O vídeo original fica intacto.")
                .setView(caixa)
                .setPositiveButton("Cortar", (d, w) -> {
                    try {
                        int a = Integer.parseInt(inicio.getText().toString().trim());
                        int b = Integer.parseInt(fim.getText().toString().trim());
                        cortarVideo(uri, a, b);
                    } catch (Exception e) {
                        Toast.makeText(this, "Escreva os segundos em "
                                + "números, senhor.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null).show();
    }

    private void salvarVideoTemp(File temp, String aviso) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues valores = new ContentValues();
                valores.put(MediaStore.Video.Media.DISPLAY_NAME,
                        "vivi-" + System.currentTimeMillis() + ".mp4");
                valores.put(MediaStore.Video.Media.MIME_TYPE, "video/mp4");
                valores.put(MediaStore.Video.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_MOVIES + "/Vivi");
                valores.put(MediaStore.Video.Media.IS_PENDING, 1);
                Uri destino = getContentResolver().insert(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI, valores);
                if (destino == null) throw new Exception("sem destino");
                OutputStream saida = getContentResolver().openOutputStream(destino);
                FileInputStream entrada = new FileInputStream(temp);
                byte[] buf = new byte[65536];
                int n;
                while ((n = entrada.read(buf)) > 0) saida.write(buf, 0, n);
                entrada.close();
                saida.close();
                valores.clear();
                valores.put(MediaStore.Video.Media.IS_PENDING, 0);
                getContentResolver().update(destino, valores, null, null);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, aviso, Toast.LENGTH_LONG).show();
                adicionarMensagem(false, aviso);
            });
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(this,
                    "Não consegui salvar o vídeo, senhor.",
                    Toast.LENGTH_LONG).show());
        } finally {
            try { temp.delete(); } catch (Exception ignored) {}
        }
    }

    private void cortarVideo(Uri uri, int inicioSeg, int fimSeg) {
        if (uri == null || fimSeg <= inicioSeg) {
            Toast.makeText(this, "O fim precisa ser maior que o começo, "
                    + "senhor.", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "Cortando o vídeo, senhor…",
                Toast.LENGTH_LONG).show();
        new Thread(() -> {
            File temp = new File(getCacheDir(),
                    "corte-" + System.currentTimeMillis() + ".mp4");
            MediaExtractor ext = new MediaExtractor();
            MediaMuxer mux = null;
            try {
                ext.setDataSource(this, uri, null);
                mux = new MediaMuxer(temp.getAbsolutePath(),
                        MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                int faixas = ext.getTrackCount();
                int[] mapa = new int[faixas];
                for (int i = 0; i < faixas; i++) {
                    MediaFormat f = ext.getTrackFormat(i);
                    String mime = f.getString(MediaFormat.KEY_MIME);
                    if (mime != null && (mime.startsWith("video/")
                            || mime.startsWith("audio/"))) {
                        mapa[i] = mux.addTrack(f);
                        ext.selectTrack(i);
                    } else {
                        mapa[i] = -1;
                    }
                }
                mux.start();
                long inicioUs = inicioSeg * 1000000L;
                long fimUs = fimSeg * 1000000L;
                ext.seekTo(inicioUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
                ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
                android.media.MediaCodec.BufferInfo info =
                        new android.media.MediaCodec.BufferInfo();
                while (true) {
                    int faixa = ext.getSampleTrackIndex();
                    if (faixa < 0) break;
                    long tempo = ext.getSampleTime();
                    if (tempo > fimUs) break;
                    info.offset = 0;
                    info.size = ext.readSampleData(buf, 0);
                    if (info.size < 0) break;
                    info.presentationTimeUs = Math.max(0, tempo - inicioUs);
                    info.flags = ext.getSampleFlags();
                    if (mapa[faixa] >= 0 && tempo >= inicioUs - 1000000L) {
                        mux.writeSampleData(mapa[faixa], buf, info);
                    }
                    ext.advance();
                }
                mux.stop();
                mux.release();
                mux = null;
                salvarVideoTemp(temp, "Pronto, senhor, salvei a cópia "
                        + "cortada do vídeo na galeria. O original ficou "
                        + "intacto.");
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Não consegui cortar esse vídeo aqui, senhor. "
                        + "O formato dele pode não permitir. Use Editar "
                        + "com editor do celular.", Toast.LENGTH_LONG).show());
                try { temp.delete(); } catch (Exception ignored) {}
            } finally {
                try { ext.release(); } catch (Exception ignored) {}
                if (mux != null) try { mux.release(); } catch (Exception ignored) {}
            }
        }).start();
    }

    private void juntarVideos(Uri primeiro, Uri segundo) {
        Toast.makeText(this, "Juntando os vídeos, senhor…",
                Toast.LENGTH_LONG).show();
        new Thread(() -> {
            File temp = new File(getCacheDir(),
                    "junto-" + System.currentTimeMillis() + ".mp4");
            MediaMuxer mux = null;
            try {
                Uri[] partes = {primeiro, segundo};
                int[] mapa = null;
                long deslocamento = 0;
                for (int parte = 0; parte < 2; parte++) {
                    MediaExtractor ext = new MediaExtractor();
                    ext.setDataSource(this, partes[parte], null);
                    if (parte == 0) {
                        mux = new MediaMuxer(temp.getAbsolutePath(),
                                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                        mapa = new int[ext.getTrackCount()];
                        for (int i = 0; i < ext.getTrackCount(); i++) {
                            MediaFormat f = ext.getTrackFormat(i);
                            String mime = f.getString(MediaFormat.KEY_MIME);
                            mapa[i] = (mime != null && (mime.startsWith("video/")
                                    || mime.startsWith("audio/")))
                                    ? mux.addTrack(f) : -1;
                        }
                        mux.start();
                    }
                    if (ext.getTrackCount() != mapa.length) {
                        ext.release();
                        throw new Exception("formatos diferentes");
                    }
                    for (int i = 0; i < ext.getTrackCount(); i++) {
                        if (mapa[i] >= 0) ext.selectTrack(i);
                    }
                    ByteBuffer buf = ByteBuffer.allocate(1024 * 1024);
                    android.media.MediaCodec.BufferInfo info =
                            new android.media.MediaCodec.BufferInfo();
                    long maiorTempo = 0;
                    while (true) {
                        int faixa = ext.getSampleTrackIndex();
                        if (faixa < 0) break;
                        info.offset = 0;
                        info.size = ext.readSampleData(buf, 0);
                        if (info.size < 0) break;
                        maiorTempo = Math.max(maiorTempo, ext.getSampleTime());
                        info.presentationTimeUs =
                                ext.getSampleTime() + deslocamento;
                        info.flags = ext.getSampleFlags();
                        if (mapa[faixa] >= 0) {
                            mux.writeSampleData(mapa[faixa], buf, info);
                        }
                        ext.advance();
                    }
                    deslocamento += maiorTempo + 40000;
                    ext.release();
                }
                mux.stop();
                mux.release();
                mux = null;
                salvarVideoTemp(temp, "Pronto, senhor, salvei os vídeos "
                        + "juntados na galeria. Os originais ficaram intactos.");
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Não consegui juntar esses vídeos aqui, senhor. "
                        + "Eles precisam ter o mesmo formato. Use Editar "
                        + "com editor do celular.", Toast.LENGTH_LONG).show());
                try { temp.delete(); } catch (Exception ignored) {}
            } finally {
                if (mux != null) try { mux.release(); } catch (Exception ignored) {}
            }
        }).start();
    }

    private void desenharBalaoFoto(Bitmap foto, String legenda) {
        LinearLayout balao = new LinearLayout(this);
        balao.setOrientation(LinearLayout.VERTICAL);
        balao.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? Color.rgb(35, 35, 35) : Color.WHITE);
        fundo.setCornerRadius(dp(20));
        balao.setBackground(fundo);
        ImageView imagem = new ImageView(this);
        imagem.setImageBitmap(foto);
        imagem.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagem.setAdjustViewBounds(true);
        imagem.setContentDescription("Foto enviada. Toque para editar.");
        final Bitmap fotoFinal = foto;
        imagem.setOnClickListener(v -> {
            prepararEditorFoto(fotoFinal);
            mostrarTela("editor_foto");
        });
        balao.addView(imagem, new LinearLayout.LayoutParams(dp(240), dp(240)));
        if (legenda != null && !legenda.isEmpty()) {
            TextView txt = texto(legenda, 16,
                    temaClaro() ? Color.WHITE : Color.BLACK, false);
            balao.addView(txt);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.END;
        p.setMargins(dp(56), dp(6), 0, dp(6));
        balao.setLayoutParams(p);
        areaConversa.addView(balao);
        rolarConversa();
    }

    private void pedirEdicaoIa(Bitmap foto) {
        if (foto == null) return;
        EditText campo = new EditText(this);
        campo.setHint("Ex.: troca o fundo por uma praia");
        new AlertDialog.Builder(this).setTitle("Editar com IA")
                .setMessage("O que o senhor quer mudar nesta foto?")
                .setView(campo)
                .setPositiveButton("Editar", (d, w) -> {
                    String pedido = campo.getText().toString().trim();
                    if (pedido.isEmpty()) return;
                    anexoFoto = null;
                    desenharAnexoPendente();
                    desenharBalaoFoto(foto, pedido);
                    guardarNoHistorico(true, "[Foto enviada] " + pedido);
                    editarFotoComIa(pedido, foto);
                })
                .setNegativeButton("Cancelar", null).show();
    }

    private void desenharBalaoFotoVivi(Bitmap foto) {
        LinearLayout balao = new LinearLayout(this);
        balao.setOrientation(LinearLayout.VERTICAL);
        balao.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? Color.WHITE : Color.rgb(35, 35, 35));
        fundo.setCornerRadius(dp(20));
        balao.setBackground(fundo);
        ImageView imagem = new ImageView(this);
        imagem.setImageBitmap(foto);
        imagem.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagem.setAdjustViewBounds(true);
        imagem.setContentDescription("Foto editada pela Vivi.");
        balao.addView(imagem, new LinearLayout.LayoutParams(dp(260), dp(260)));
        Button salvar = botao("💾  Salvar cópia na galeria", true);
        salvar.setOnClickListener(v -> {
            fotoEditando = foto;
            salvarFotoEditada();
        });
        balao.addView(salvar);
        Button mais = botao("✨  Editar mais esta foto", false);
        mais.setOnClickListener(v -> {
            anexoFoto = foto;
            anexoVideoUri = null;
            desenharAnexoPendente();
            rolarConversa();
        });
        balao.addView(mais);
        Button manual = botao("🎛️  Editor manual", false);
        manual.setOnClickListener(v -> {
            prepararEditorFoto(foto);
            mostrarTela("editor_foto");
        });
        balao.addView(manual);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.START;
        p.setMargins(0, dp(6), dp(40), dp(6));
        balao.setLayoutParams(p);
        areaConversa.addView(balao);
        rolarConversa();
    }

    private void desenharBalaoVideo(Uri uri, String legenda) {
        LinearLayout balao = new LinearLayout(this);
        balao.setOrientation(LinearLayout.VERTICAL);
        balao.setPadding(dp(10), dp(10), dp(10), dp(10));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? Color.rgb(35, 35, 35) : Color.WHITE);
        fundo.setCornerRadius(dp(20));
        balao.setBackground(fundo);
        Bitmap mini = miniaturaVideo(uri);
        if (mini != null) {
            ImageView imagem = new ImageView(this);
            imagem.setImageBitmap(mini);
            imagem.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imagem.setAdjustViewBounds(true);
            balao.addView(imagem, new LinearLayout.LayoutParams(dp(240), dp(180)));
        }
        if (legenda != null && !legenda.isEmpty()) {
            balao.addView(texto(legenda, 16,
                    temaClaro() ? Color.WHITE : Color.BLACK, false));
        }
        Button assistir = botao("▶️  Assistir vídeo", false);
        assistir.setOnClickListener(v -> assistirVideo(uri));
        balao.addView(assistir);
        Button editar = botao("✂️  Editar vídeo", false);
        editar.setOnClickListener(v -> editarVideo(uri));
        balao.addView(editar);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.END;
        p.setMargins(dp(56), dp(6), 0, dp(6));
        balao.setLayoutParams(p);
        areaConversa.addView(balao);
        rolarConversa();
    }

    private String acaoEdicaoDoTexto(String t, String original) {
        if (t.startsWith("escreve ") && t.contains("na foto")) {
            String meio = original.trim();
            int i = normalizar(meio).indexOf("escreve");
            String resto = meio.substring(Math.min(meio.length(), i + 7)).trim();
            resto = resto.replaceAll("(?i)\\s+na foto\\s*$", "").trim();
            if (!resto.isEmpty()) return "texto:" + resto;
        }
        if (t.contains("mais clara") || t.contains("clareia")) return "clara";
        if (t.contains("mais escura") || t.contains("escurece")) return "escura";
        if (t.contains("mais contraste")) return "contraste_mais";
        if (t.contains("menos contraste")) return "contraste_menos";
        if (t.contains("cor mais forte") || t.contains("cores fortes")) return "cor_mais";
        if (t.contains("cor mais fraca") || t.contains("cores fracas")) return "cor_menos";
        if (t.contains("nitidez") || t.contains("mais nitida")) return "nitidez";
        if (t.contains("fundo desfocado")) return "fundo_desfocado";
        if (t.contains("desfoca") || t.contains("desfocar")) return "desfocar";
        if (t.contains("preto e branco")) return "pb";
        if (t.contains("sepia")) return "sepia";
        if (t.contains("inverte") || t.contains("inverter")) return "inverter";
        if (t.contains("espelha") || t.contains("espelhar")) return "espelhar";
        if (t.contains("gira") || t.contains("girar")) return "girar";
        if (t.contains("16 9") || t.contains("dezesseis por nove")) return "corte169";
        if (t.contains("4 5") || t.contains("quatro por cinco")) return "corte45";
        if (t.contains("quadrado") || t.contains("corta")
                || t.contains("cortar")) return "quadrado";
        if (t.contains("borda preta") || t.contains("fundo preto")) return "fundo_preto";
        if (t.contains("borda branca") || t.contains("fundo branco")) return "fundo_branco";
        if (t.contains("melhora") && (t.contains("qualidade")
                || t.contains("foto"))) return "melhorar";
        if (t.contains("restaura") || t.contains("restaurar")) return "restaurar";
        return null;
    }

    private void responderComAnexo(String txt, boolean porVoz) {
        String t = normalizar(txt);
        if (anexoFoto != null) {
            // Pedido de edição local na foto anexada: ela faz na hora.
            String acao = acaoEdicaoDoTexto(t, txt);
            if (acao != null) {
                Bitmap nova = aplicarEdicao(anexoFoto, acao);
                if (nova != null) anexoFoto = nova;
                desenharAnexoPendente();
                String msg = "Pronto, senhor, editei a foto aqui. "
                        + "Quando quiser, toque em enviar que eu olho ela.";
                adicionarMensagem(true, txt);
                adicionarMensagem(false, msg);
                falarResposta(msg);
                return;
            }
            if (t.contains("salva") || t.contains("salvar")) {
                fotoEditando = anexoFoto;
                salvarFotoEditada();
                return;
            }
            Bitmap foto = anexoFoto;
            boolean pergunta = txt.isEmpty() || txt.contains("?")
                    || t.startsWith("o que") || t.startsWith("quem")
                    || t.startsWith("onde") || t.startsWith("quando")
                    || t.startsWith("como") || t.startsWith("por que")
                    || t.startsWith("descreve") || t.startsWith("olha")
                    || t.startsWith("analisa") || t.startsWith("quantos")
                    || t.startsWith("quantas") || t.contains("o que voce ve")
                    || t.contains("o que tem nessa foto")
                    || t.contains("o que tem nesta foto");
            if (!pergunta && !cerebroLigado()) {
                String msg = "Para editar com IA igual à Android, senhor, "
                        + "precisa do cérebro inteligente ligado, com a sua "
                        + "chave do Gemini (toque longo na foto, Cérebro "
                        + "inteligente). A foto continua aqui: dá para usar o "
                        + "Editor manual nos deslizadores, sem limite.";
                adicionarMensagem(true, txt);
                adicionarMensagem(false, msg);
                falarResposta(msg);
                return;
            }
            anexoFoto = null;
            desenharAnexoPendente();
            String pedido = txt.isEmpty()
                    ? "Olha esta foto e me diz o que você vê, senhor." : txt;
            desenharBalaoFoto(foto, txt);
            guardarNoHistorico(true, "[Foto enviada] " + pedido);
            reagirExpressaoAoTexto(pedido);
            if (!pergunta) {
                editarFotoComIa(pedido, foto);
            } else if (cerebroLigado()) {
                perguntarGeminiFoto(pedido, foto, porVoz);
            } else {
                String msg = "Recebi a foto, senhor. Com o cérebro inteligente "
                        + "ligado (toque longo na foto, Cérebro inteligente) eu olho "
                        + "e respondo sobre ela, e também edito com IA do jeito "
                        + "que o senhor pedir. Toque na foto para o editor manual.";
                adicionarMensagem(false, msg);
                falarResposta(msg);
            }
            return;
        }
        // Vídeo anexado
        Uri video = anexoVideoUri;
        anexoVideoUri = null;
        desenharAnexoPendente();
        desenharBalaoVideo(video, txt);
        guardarNoHistorico(true, "[Vídeo enviado] " + txt);
        String msg;
        java.util.List<Integer> nums = numerosDoTexto(t);
        if ((t.contains("corta") || t.contains("cortar"))
                && nums.size() >= 2) {
            cortarVideo(video, nums.get(0), nums.get(1));
            msg = "Cortando o vídeo dos " + nums.get(0) + " aos "
                    + nums.get(1) + " segundos, senhor. A cópia cortada "
                    + "vai para a galeria; o original fica intacto.";
        } else if (t.contains("assistir") || t.contains("abre") || t.contains("toca")) {
            assistirVideo(video);
            msg = "Pronto, senhor, abri o vídeo para assistir.";
        } else if (t.contains("edita") || t.contains("editar")
                || t.contains("corta") || t.contains("cortar")) {
            editarVideo(video);
            msg = "Abri o editor de vídeo do celular, senhor. Edição livre "
                    + "completa aqui dentro eu não faço.";
        } else {
            msg = "Recebi o vídeo, senhor. Toque em Assistir para ver, ou em "
                    + "Editar vídeo para abrir o editor do celular. "
                    + "Eu não consigo assistir nem editar livre aqui dentro.";
        }
        adicionarMensagem(false, msg);
        falarResposta(msg);
    }

    private void guardarNoHistorico(boolean meu, String txt) {
        JSONArray h = lerArray(chaveHistorico());
        JSONObject o = new JSONObject();
        try { o.put("meu", meu); o.put("texto", txt); } catch (Exception ignored) {}
        h.put(o);
        while (h.length() > 200) h.remove(0);
        prefs().edit().putString(chaveHistorico(), h.toString()).apply();
    }

    private Button itemMenu(String rotulo, View.OnClickListener acao) {
        Button b = botao(rotulo, false);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setPadding(dp(20), 0, dp(12), 0);
        b.setOnClickListener(acao);
        return b;
    }

    private void montarMenu() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Opções");
        raiz.addView(itemMenu("⚡  O que ela sabe fazer", v -> mostrarTela("comandos")));
        raiz.addView(itemMenu("📱  Meus aplicativos", v -> mostrarTela("meus_apps")));
        raiz.addView(itemMenu("🎨  Aparência", v -> mostrarTela("aparencia")));
        raiz.addView(itemMenu("🔐  Permissões", v -> mostrarTela("permissoes")));
        raiz.addView(itemMenu("🧠  Cérebro inteligente (Gemini)"
                + (cerebroLigado() ? ": ligado" : ": desligado"),
                v -> mostrarTela("cerebro")));
        raiz.addView(itemMenu("🏭  Fábrica de IAs (" + nomeAtiva() + ")",
                v -> mostrarTela("fabrica")));
        raiz.addView(itemMenu("🛠️  Criar ferramentas", v -> mostrarTela("ferramentas")));
        raiz.addView(itemMenu("🔁  Conversa contínua: "
                + (prefs().getBoolean(KEY_CONTINUA, false) ? "ligada" : "desligada"),
                v -> {
                    boolean novo = !prefs().getBoolean(KEY_CONTINUA, false);
                    prefs().edit().putBoolean(KEY_CONTINUA, novo).apply();
                    Toast.makeText(this, novo
                            ? "Conversa contínua ligada: depois de responder, ela ouve de novo."
                            : "Conversa contínua desligada.", Toast.LENGTH_LONG).show();
                    mostrarTela("menu");
                }));
        raiz.addView(itemMenu("👤  Conta e PIN (só neste celular)",
                v -> mostrarTela("conta")));
        raiz.addView(itemMenu("🔒  Privacidade", v -> mostrarTela("privacidade")));
        raiz.addView(itemMenu("💡  Propostas de melhoria", v -> mostrarTela("melhorias")));
        raiz.addView(itemMenu("🧬  Pedir mudança de código", v -> mostrarTela("mudanca_codigo")));
        raiz.addView(itemMenu("🔊  Ouvir resposta", v -> falar(ultimaResposta.isEmpty()
                ? "Ainda não respondi nada, senhor." : ultimaResposta)));
        raiz.addView(itemMenu("🧹  Limpar conversa", v -> {
            mostrarTela("chat");
            confirmarLimparConversa();
        }));
        raiz.addView(itemMenu("📝  Memória", v -> mostrarTela("memoria")));
        raiz.addView(itemMenu("📌  Instruções permanentes",
                v -> mostrarTela("instrucoes")));
        raiz.addView(itemMenu("🎙️  Ativo direto: "
                + (Config.ligado(this) ? "ligado" : "desligado"),
                v -> mostrarTela("escuta")));
        raiz.addView(itemMenu("🔋  Exceção de bateria", v -> mostrarTela("bateria")));
        itemMenuAtualizar = itemMenu(rotuloMenuAtualizar(),
                v -> mostrarTela("atualizacao"));
        raiz.addView(itemMenuAtualizar);
        raiz.addView(itemMenu("🤖  Falar com a Android de verdade", v -> {
            if (!Config.abrirAssistente(this)) {
                Toast.makeText(this, "Não consegui abrir o assistente padrão.",
                        Toast.LENGTH_LONG).show();
            }
        }));
        raiz.addView(itemMenu("⚠️  Avisos e limitações", v -> mostrarTela("avisos")));
        setContentView(moldura);
    }



    // ---------- Aparência por comando (15.0): ela muda sozinha, na hora ----------
    private String executarAparencia(String original, String t) {
        // Conversa sobre aparência (pergunta) não é comando: vai para o Gemini.
        if (t.startsWith("por que") || t.startsWith("porque") || t.startsWith("como ")
                || t.startsWith("o que") || t.startsWith("qual ")) return null;
        boolean fundo = t.contains("fundo");
        if (fundo && (t.contains("mais claro") || t.contains("clareia")
                || t.contains("clarear") || t.contains("deixa claro"))) {
            int n = nivelFundo();
            if (n >= 3) return "O fundo já está no mais claro, senhor.";
            prefs().edit().putInt(KEY_AP_FUNDO, n + 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei o fundo mais claro.";
        }
        if (fundo && (t.contains("mais escuro") || t.contains("escurece")
                || t.contains("escurecer") || t.contains("deixa escuro"))) {
            int n = nivelFundo();
            if (n <= -3) return "O fundo já está no mais escuro, senhor.";
            prefs().edit().putInt(KEY_AP_FUNDO, n - 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei o fundo mais escuro.";
        }
        if (fundo && (t.contains("normal") || t.contains("padrao"))) {
            prefs().edit().putInt(KEY_AP_FUNDO, 0).apply();
            aplicarAparencia();
            return "Pronto, senhor, fundo de volta ao normal.";
        }
        if (t.contains("tema escuro") || t.contains("modo escuro")) {
            if (!temaClaro()) return "O tema já está escuro, senhor.";
            prefs().edit().putBoolean(KEY_AP_TEMA_CLARO, false).apply();
            aplicarAparencia();
            return "Pronto, senhor, tema escuro ligado.";
        }
        if (t.contains("tema claro") || t.contains("modo claro")) {
            if (temaClaro()) return "O tema já está claro, senhor.";
            prefs().edit().putBoolean(KEY_AP_TEMA_CLARO, true).apply();
            aplicarAparencia();
            return "Pronto, senhor, tema claro ligado.";
        }
        if (t.contains("botoes menores") || t.contains("botao menor")
                || t.contains("botoes menor")) {
            int n = nivelBotoes();
            if (n <= -2) return "Os botões já estão no menor tamanho, senhor.";
            prefs().edit().putInt(KEY_AP_BOTOES, n - 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei os botões menores.";
        }
        if (t.contains("botoes maiores") || t.contains("botao maior")
                || t.contains("botoes maior")) {
            int n = nivelBotoes();
            if (n >= 2) return "Os botões já estão no maior tamanho, senhor.";
            prefs().edit().putInt(KEY_AP_BOTOES, n + 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei os botões maiores.";
        }
        if (t.contains("letra maior") || t.contains("fonte maior")
                || t.contains("letra grande")) {
            int n = nivelLetra();
            if (n >= 3) return "A letra já está no maior tamanho, senhor.";
            prefs().edit().putInt(KEY_AP_LETRA, n + 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei a letra maior.";
        }
        if (t.contains("letra menor") || t.contains("fonte menor")
                || t.contains("letra pequena")) {
            int n = nivelLetra();
            if (n <= -2) return "A letra já está no menor tamanho, senhor.";
            prefs().edit().putInt(KEY_AP_LETRA, n - 1).apply();
            aplicarAparencia();
            return "Pronto, senhor, deixei a letra menor.";
        }
        return null;
    }

    private SeekBar deslizador(int maximo, int posicao) {
        SeekBar sb = new SeekBar(this);
        sb.setMax(maximo);
        sb.setProgress(posicao);
        sb.setPadding(dp(8), dp(14), dp(8), dp(14));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(4), 0, dp(10));
        sb.setLayoutParams(p);
        return sb;
    }

    private void montarAparencia() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Aparência");
        LinearLayout cartao = cartao();
        cartao.addView(texto("Ela muda a própria aparência sozinha, senhor: "
                + "também dá para mandar na conversa, falando ou escrevendo — "
                + "“fundo mais claro”, “tema escuro”, “botões menores”, "
                + "“letra maior”. Fica guardado neste celular.",
                16, Color.LTGRAY, false));
        cartao.addView(texto("Foto do fundo", 18, Color.WHITE, true));
        SeekBar fundo = deslizador(6, nivelFundo() + 3);
        fundo.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int v, boolean doUsuario) {}
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {
                prefs().edit().putInt(KEY_AP_FUNDO, sb.getProgress() - 3).apply();
                aplicarAparencia();
            }
        });
        cartao.addView(fundo);
        cartao.addView(texto("Tema", 18, Color.WHITE, true));
        Button temaEscuro = botao(temaClaro() ? "Tema escuro" : "✅ Tema escuro", !temaClaro());
        temaEscuro.setOnClickListener(v -> {
            prefs().edit().putBoolean(KEY_AP_TEMA_CLARO, false).apply();
            aplicarAparencia();
        });
        cartao.addView(temaEscuro);
        Button temaClaro = botao(temaClaro() ? "✅ Tema claro" : "Tema claro", temaClaro());
        temaClaro.setOnClickListener(v -> {
            prefs().edit().putBoolean(KEY_AP_TEMA_CLARO, true).apply();
            aplicarAparencia();
        });
        cartao.addView(temaClaro);
        cartao.addView(texto("Tamanho dos botões", 18, Color.WHITE, true));
        SeekBar botoes = deslizador(4, nivelBotoes() + 2);
        botoes.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int v, boolean doUsuario) {}
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {
                prefs().edit().putInt(KEY_AP_BOTOES, sb.getProgress() - 2).apply();
                aplicarAparencia();
            }
        });
        cartao.addView(botoes);
        cartao.addView(texto("Tamanho da letra da conversa", 18, Color.WHITE, true));
        SeekBar letra = deslizador(5, nivelLetra() + 2);
        letra.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int v, boolean doUsuario) {}
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {
                prefs().edit().putInt(KEY_AP_LETRA, sb.getProgress() - 2).apply();
                aplicarAparencia();
            }
        });
        cartao.addView(letra);
        Button normal = botao("Voltar ao normal", false);
        normal.setOnClickListener(v -> {
            prefs().edit().putInt(KEY_AP_FUNDO, 0)
                    .putBoolean(KEY_AP_TEMA_CLARO, false)
                    .putInt(KEY_AP_BOTOES, 0)
                    .putInt(KEY_AP_LETRA, 0).apply();
            aplicarAparencia();
            Toast.makeText(this, "Aparência de volta ao normal, senhor.",
                    Toast.LENGTH_SHORT).show();
        });
        cartao.addView(normal);
        raiz.addView(cartao);
        setContentView(moldura);
    }


    // ---------- Permissões (16.0): todas no aplicativo, cada uma com uso real ----------
    private void abrirAjusteDoAplicativo() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            Toast.makeText(this, "Não consegui abrir o ajuste, senhor.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private boolean temPermissao(String permissao) {
        return checkSelfPermission(permissao) == PackageManager.PERMISSION_GRANTED;
    }

    private String permissaoMidia(boolean video) {
        if (Build.VERSION.SDK_INT >= 33) {
            return video ? Manifest.permission.READ_MEDIA_VIDEO
                    : Manifest.permission.READ_MEDIA_IMAGES;
        }
        return Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    /** Todas as permissões de pedir na tela que ainda faltam, na ordem. */
    private List<String> permissoesQueFaltam() {
        List<String> faltam = new ArrayList<>();
        String[] todas = {
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CAMERA,
                permissaoMidia(false),
                permissaoMidia(true),
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.WRITE_CALENDAR,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.READ_CALL_LOG,
        };
        for (String perm : todas) {
            if (!temPermissao(perm) && !faltam.contains(perm)) faltam.add(perm);
        }
        if (Build.VERSION.SDK_INT >= 33
                && !temPermissao(Manifest.permission.POST_NOTIFICATIONS)) {
            faltam.add(1, Manifest.permission.POST_NOTIFICATIONS);
        }
        return faltam;
    }

    private void pedirProximaPermissao() {
        if (filaPermissoes.isEmpty()) {
            if ("permissoes".equals(telaAtual)) montarPermissoes();
            return;
        }
        requestPermissions(new String[]{filaPermissoes.remove(0)}, 21);
    }

    private void linhaPermissao(LinearLayout pai, String nome, String paraQue,
                                String estado, String botao,
                                View.OnClickListener acao) {
        LinearLayout c = cartao();
        c.addView(texto(nome, 19, Color.WHITE, true));
        c.addView(texto(paraQue, 16, Color.LTGRAY, false));
        c.addView(texto("Estado: " + estado, 16, Color.WHITE, true));
        if (botao != null) {
            Button b = botao(botao, false);
            b.setOnClickListener(acao);
            c.addView(b);
        }
        pai.addView(c);
    }

    /** Linha de permissão normal: Permitir pede na hora; permitida abre o ajuste. */
    private void linhaPermissaoSimples(LinearLayout raiz, String nome,
                                       String paraQue, String permissao) {
        boolean ok = temPermissao(permissao);
        linhaPermissao(raiz, nome, paraQue,
                ok ? "✅ permitida" : "❌ falta",
                ok ? "Abrir ajuste" : "Permitir",
                v -> { if (ok) abrirAjusteDoAplicativo();
                       else requestPermissions(new String[]{permissao}, 21); });
    }

    private void montarPermissoes() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Permissões");
        LinearLayout intro = cartao();
        intro.addView(texto("Senhor, aqui estão todas as permissões dela, "
                + "no aplicativo mesmo. O Android pede uma por uma. "
                + "O senhor pode negar qualquer uma: só aquela função "
                + "não funciona, o resto continua funcionando. "
                + "Ela nunca liga nem manda mensagem sozinha: abre pronto "
                + "para o senhor confirmar.", 16, Color.LTGRAY, false));
        Button pedir = botao("Pedir as que faltam", true);
        pedir.setOnClickListener(v -> {
            filaPermissoes.clear();
            filaPermissoes.addAll(permissoesQueFaltam());
            if (filaPermissoes.isEmpty()) {
                Toast.makeText(this, "Não falta nenhuma permissão de pedir "
                        + "na tela, senhor. Alarme exato, instalar atualização "
                        + "e bateria são só nas configurações, nos botões abaixo.",
                        Toast.LENGTH_LONG).show();
            } else {
                pedirProximaPermissao();
            }
        });
        intro.addView(pedir);
        raiz.addView(intro);

        linhaPermissaoSimples(raiz, "🎤  Microfone",
                "Para ouvir o senhor falar “Vivi” e os comandos de voz.",
                Manifest.permission.RECORD_AUDIO);
        boolean notif = Build.VERSION.SDK_INT < 33
                || temPermissao(Manifest.permission.POST_NOTIFICATIONS);
        linhaPermissao(raiz, "🔔  Notificações",
                "Para avisar lembrete, escuta ativa e mudança de Wi-Fi.",
                notif ? "✅ permitida" : "❌ falta",
                notif ? "Abrir ajuste" : "Permitir",
                v -> { if (notif) abrirAjusteDoAplicativo();
                       else requestPermissions(new String[]{
                               Manifest.permission.POST_NOTIFICATIONS}, 21); });
        linhaPermissaoSimples(raiz, "📷  Câmera",
                "Para “tira uma foto” e selfie, e para a lanterna.",
                Manifest.permission.CAMERA);
        linhaPermissaoSimples(raiz, "🖼️  Fotos",
                "Para editar foto da galeria e mostrar sua última foto.",
                permissaoMidia(false));
        linhaPermissaoSimples(raiz, "🎞️  Vídeos",
                "Para editar vídeo da galeria.",
                permissaoMidia(true));
        linhaPermissaoSimples(raiz, "👥  Contatos",
                "Para “liga para [nome]” e mensagem por nome: ela acha o "
                        + "número e abre pronto para o senhor confirmar.",
                Manifest.permission.READ_CONTACTS);
        linhaPermissaoSimples(raiz, "📅  Calendário (ler)",
                "Para responder “o que eu tenho hoje”.",
                Manifest.permission.READ_CALENDAR);
        linhaPermissaoSimples(raiz, "📅  Calendário (criar)",
                "Para “marca compromisso amanhã às 9 …” guardar no calendário.",
                Manifest.permission.WRITE_CALENDAR);
        boolean loc = temPermissao(Manifest.permission.ACCESS_FINE_LOCATION)
                || temPermissao(Manifest.permission.ACCESS_COARSE_LOCATION);
        linhaPermissao(raiz, "📍  Localização",
                "Para responder “onde estou” e abrir o mapa no seu lugar.",
                loc ? "✅ permitida" : "❌ falta",
                loc ? "Abrir ajuste" : "Permitir",
                v -> { if (loc) abrirAjusteDoAplicativo();
                       else requestPermissions(new String[]{
                               Manifest.permission.ACCESS_FINE_LOCATION,
                               Manifest.permission.ACCESS_COARSE_LOCATION}, 21); });
        linhaPermissaoSimples(raiz, "📞  Registro de chamadas",
                "Para responder “quem me ligou”. Ligar mesmo ela não liga "
                        + "sozinha: abre o discador para o senhor confirmar, "
                        + "por isso não pede permissão de telefonar nem de SMS.",
                Manifest.permission.READ_CALL_LOG);
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        boolean alarmeExato = Build.VERSION.SDK_INT < 31
                || (am != null && am.canScheduleExactAlarms());
        linhaPermissao(raiz, "⏰  Alarmes exatos e lembretes",
                "Para o lembrete avisar na hora certa e criar alarme no relógio.",
                alarmeExato ? "✅ permitida" : "❌ falta (só nas configurações)",
                "Abrir ajuste",
                v -> {
                    try {
                        if (Build.VERSION.SDK_INT >= 31) {
                            startActivity(new Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:" + getPackageName())));
                        } else abrirAjusteDoAplicativo();
                    } catch (Exception e) { abrirAjusteDoAplicativo(); }
                });
        boolean instalar = Build.VERSION.SDK_INT < 26
                || getPackageManager().canRequestPackageInstalls();
        linhaPermissao(raiz, "⬆️  Instalar atualização",
                "Para abrir o instalador quando baixar uma versão nova dela. "
                        + "A confirmação final de instalar é sempre do senhor.",
                instalar ? "✅ permitida" : "❌ falta (só nas configurações)",
                "Abrir ajuste",
                v -> {
                    try {
                        startActivity(new Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.parse("package:" + getPackageName())));
                    } catch (Exception e) { abrirAjusteDoAplicativo(); }
                });
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        boolean bateria = pm != null
                && pm.isIgnoringBatteryOptimizations(getPackageName());
        linhaPermissao(raiz, "🔋  Exceção de bateria",
                "Para o Samsung não dormir ela e a escuta continuar ativa.",
                bateria ? "✅ permitida" : "❌ falta (só nas configurações)",
                "Abrir ajuste", v -> pedirExcecaoBateria());
        linhaPermissao(raiz, "🌐  Internet, vibrar e começar ao ligar",
                "Internet para o cérebro Gemini e conferir atualização; "
                        + "vibrar para confirmar comando; começar ao ligar o "
                        + "celular para a escuta voltar sozinha. São automáticas.",
                "✅ permitidas", "Abrir ajuste",
                v -> abrirAjusteDoAplicativo());
        setContentView(moldura);
    }

    // ---------- Meus aplicativos (11.0): Wi-Fi e IP dentro dos toque longo na foto ----------
    private void montarMeusAplicativos() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Meus aplicativos");
        LinearLayout cartao = cartao();
        cartao.addView(texto("Os aplicativos que criamos juntos, senhor. "
                + "Toque para abrir. Se algum não estiver instalado neste "
                + "celular, eu mostro o botão para baixar do seu Drive.",
                16, Color.LTGRAY, false));
        raiz.addView(cartao);
        raiz.addView(itemMenu("📶  Wi-Fi", v -> abrirMeuAplicativo(
                "Wi-Fi", "com.eduardo.androidapp",
                "https://drive.google.com/file/d/1pZG9YdKmp4MwNMEHOhG05UFXf9jSMDm_/view?usp=drivesdk")));
        raiz.addView(itemMenu("🌐  IP", v -> abrirMeuAplicativo(
                "IP", "com.eduardo.trocarip",
                "https://drive.google.com/file/d/1Jv4mkw8QZ-AJyiC28Gf83-seZxkHBmq1/view")));
        setContentView(moldura);
    }

    private void abrirMeuAplicativo(String nome, String pacote, String linkDrive) {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(pacote);
            if (i != null) {
                startActivity(i);
                return;
            }
        } catch (Exception ignored) {
        }
        new android.app.AlertDialog.Builder(this)
                .setTitle(nome + " não está instalado")
                .setMessage("Senhor, o aplicativo " + nome + " não está instalado "
                        + "neste celular. Quer baixar do seu Drive?")
                .setPositiveButton("Baixar do Drive", (d, w) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse(linkDrive)));
                    } catch (Exception e) {
                        Toast.makeText(this, "Não consegui abrir o Drive.",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Agora não", null)
                .show();
    }

    private void montarComandos() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "O que ela sabe fazer");
        LinearLayout cartao = cartao();
        cartao.addView(texto("O senhor manda por voz ou escrevendo, e ela executa "
                + "o que o Android permite. Toque num exemplo para testar. "
                + "Ela nunca liga, manda mensagem ou compra sozinha: abre pronto "
                + "para o senhor confirmar.", 16, Color.LTGRAY, false));
        raiz.addView(cartao);
        String[][] exemplos = {
                {"🕐  Que horas são", "Que horas são?"},
                {"🔋  Como está a bateria", "Como está a bateria?"},
                {"🔦  Liga a lanterna", "Liga a lanterna"},
                {"🔦  Desliga a lanterna", "Desliga a lanterna"},
                {"⏰  Alarme às 7 da manhã", "Alarme às 7 da manhã"},
                {"⏰  Me acorda às 6 e meia", "Me acorda às 6 e meia"},
                {"📌  Me lembra daqui a 10 minutos de beber água",
                        "Me lembra daqui a 10 minutos de beber água"},
                {"📱  Abre o WhatsApp", "Abre o WhatsApp"},
                {"📷  Abre a câmera", "Abre a câmera"},
                {"🔎  Pesquisa previsão do tempo", "Pesquisa previsão do tempo"},
                {"▶️  Procura no YouTube música relaxante",
                        "Procura no YouTube música relaxante"},
                {"📶  Abre as configurações de Wi-Fi",
                        "Abre as configurações de Wi-Fi"},
                {"🧠  Lembra que eu gosto de café", "Lembra que eu gosto de café"},
                {"🧮  Quanto é 25 + 17", "Quanto é 25 + 17?"},
                {"🎨  Fundo mais claro", "Fundo mais claro"},
                {"🎨  Fundo mais escuro", "Fundo mais escuro"},
                {"🎨  Tema escuro", "Tema escuro"},
                {"🎨  Tema claro", "Tema claro"},
                {"🎨  Botões menores", "Botões menores"},
                {"🎨  Botões maiores", "Botões maiores"},
                {"🎨  Letra maior", "Letra maior"},
                {"🎨  Letra menor", "Letra menor"},
                {"📷  Tira uma foto", "Tira uma foto"},
                {"🤳  Selfie", "Selfie"},
                {"🖼️  Edita uma foto", "Edita uma foto"},
                {"🎬  Pesquisa vídeo de música", "Pesquisa vídeo de música"},
                {"🎞️  Edita um vídeo", "Edita um vídeo"},
                {"📅  O que eu tenho hoje", "O que eu tenho hoje?"},
                {"📍  Onde estou", "Onde estou?"},
                {"📞  Quem me ligou", "Quem me ligou?"},
                {"🖼️  Mostra minha última foto", "Mostra minha última foto"},
                {"🖼️  Quantas fotos eu tenho", "Quantas fotos eu tenho?"},
        };
        for (String[] e : exemplos) {
            final String comando = e[1];
            raiz.addView(itemMenu(e[0], v -> {
                mostrarTela("chat");
                responder(comando, true);
            }));
        }
        LinearLayout limites = cartao();
        limites.addView(texto("Também entende: abrir site falado (abre o google.com), "
                + "ligar para um número (abre o discador para o senhor confirmar), "
                + "mandar mensagem no WhatsApp ou SMS (abre com o texto pronto, "
                + "quem envia é o senhor), configurações de Bluetooth, som e brilho, "
                + "data de hoje, conta simples e mudar a própria aparência "
                + "(fundo mais claro/escuro/normal, tema escuro/claro, botões "
                + "menores/maiores, letra maior/menor), tirar foto/selfie, "
                + "editar foto no editor dela (clara/escura, contraste, cor, "
                + "nitidez, desfocar, preto e branco, sépia, inverter, girar, "
                + "espelhar, cortes quadrado/16:9/4:5, fundo desfocado, bordas, "
                + "escrever texto, melhorar qualidade, restaurar e desfocar a "
                + "parte tocada, salvando cópia sem apagar o original; e "
                + "editar com IA igual à Android — manda a foto pelo + e "
                + "fala/escreve o que quer mudar, usando a chave Gemini dele "
                + "(depende do modelo de imagem aceitar a chave grátis; se "
                + "recusar, ela avisa e oferece o manual)), cortar vídeo "
                + "por segundos e juntar dois vídeos do mesmo formato "
                + "(legenda queimada e fundo de vídeo ela não faz), pesquisar "
                + "vídeo no YouTube e abrir editor de vídeo do celular se "
                + "houver. Com as permissões no toque longo na foto, também: "
                + "ligar e mandar mensagem pelo nome do contato (abre pronto "
                + "para confirmar), “o que eu tenho hoje” e “marca compromisso "
                + "amanhã às 9 …” no calendário, “onde estou” no mapa, "
                + "“quem me ligou” e última foto/quantas fotos. No botão + "
                + "ao lado do microfone ele manda foto ou vídeo na conversa: "
                + "a foto vai para o Gemini olhar, responder e editar com IA "
                + "pelo pedido falado/escrito (cérebro ligado), além do "
                + "editor manual com deslizadores; o vídeo abre para assistir e editar no "
                + "editor do celular. Comando claro "
                + "por voz executa na hora, sem esperar "
                + "o cérebro. O que ela não consegue, ela diz "
                + "em palavras simples.", 16, Color.LTGRAY, false));
        raiz.addView(limites);
        setContentView(moldura);
    }

    private void montarMemoria() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Memória");
        LinearLayout memoria = cartao();
        memoria.addView(texto("Diga ou escreva na conversa: “lembra que …” "
                + "e eu guardo aqui neste celular.", 16, Color.LTGRAY, false));
        areaMemoria = new LinearLayout(this);
        areaMemoria.setOrientation(LinearLayout.VERTICAL);
        memoria.addView(areaMemoria);
        raiz.addView(memoria);
        setContentView(moldura);
    }

    private void montarInstrucoes() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Instruções");
        LinearLayout instrucoes = cartao();
        instrucoes.addView(texto("Escreva como você quer que ela se comporte e toque "
                + "em salvar. Fica guardado neste celular.", 16, Color.LTGRAY, false));
        campoInstrucoes = new EditText(this);
        campoInstrucoes.setHint("Exemplo: me chama de senhor e responde curto.");
        campoInstrucoes.setHintTextColor(corAdaptada(Color.GRAY));
        campoInstrucoes.setTextColor(corAdaptada(Color.WHITE));
        campoInstrucoes.setTextSize(17);
        campoInstrucoes.setMinLines(2);
        campoInstrucoes.setGravity(Gravity.TOP);
        GradientDrawable fundoInst = new GradientDrawable();
        fundoInst.setColor(corCampo());
        fundoInst.setCornerRadius(dp(14));
        fundoInst.setStroke(dp(1), Color.rgb(90, 90, 90));
        campoInstrucoes.setBackground(fundoInst);
        campoInstrucoes.setPadding(dp(14), dp(12), dp(14), dp(12));
        campoInstrucoes.setText(instrucoesAtiva());
        instrucoes.addView(campoInstrucoes, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        Button salvarInst = botao("Salvar instruções", true);
        salvarInst.setOnClickListener(v -> {
            salvarInstrucoesAtiva(campoInstrucoes.getText().toString().trim());
            Toast.makeText(this, "Instruções salvas, senhor.", Toast.LENGTH_SHORT).show();
            mostrarTela("chat");
            adicionarMensagem(false, "Instruções salvas, senhor.");
        });
        instrucoes.addView(salvarInst);
        raiz.addView(instrucoes);
        setContentView(moldura);
    }

    private void montarAvatar() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Avatar");
        LinearLayout avatar = cartao();
        avatar.addView(texto("Toque na cabeça, no rosto, nos braços ou nas mãos dela. "
                + "Ela reage com expressão, movimento leve e voz. Também muda de "
                + "expressão quando o senhor fala com ela na conversa.",
                16, Color.LTGRAY, false));
        avatarExpressao = texto("😌 Calma", 20, Color.WHITE, true);
        avatarExpressao.setGravity(Gravity.CENTER);
        avatar.addView(avatarExpressao);
        avatarFoto = new ImageView(this);
        avatarFoto.setImageResource(R.drawable.fundo_android);
        avatarFoto.setScaleType(ImageView.ScaleType.FIT_CENTER);
        avatarFoto.setAdjustViewBounds(true);
        avatarFoto.setContentDescription("Avatar da Vivi. Toque na cabeça, "
                + "no rosto, nos braços ou nas mãos.");
        LinearLayout.LayoutParams fotoParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(460));
        fotoParams.setMargins(0, dp(8), 0, dp(8));
        avatar.addView(avatarFoto, fotoParams);
        avatarFoto.setOnTouchListener((v, evento) -> {
            if (evento.getAction() == MotionEvent.ACTION_UP
                    && v.getWidth() > 0 && v.getHeight() > 0) {
                reagirAoToque(evento.getX() / v.getWidth(),
                        evento.getY() / v.getHeight());
                v.performClick();
            }
            return true;
        });
        avatarFala = texto("À disposição, senhor. Pode tocar em mim para testar.",
                18, Color.WHITE, false);
        avatarFala.setGravity(Gravity.CENTER);
        avatar.addView(avatarFala);
        LinearLayout linhaExpressoes = new LinearLayout(this);
        linhaExpressoes.setOrientation(LinearLayout.HORIZONTAL);
        String[][] expressoes = {
                {"😊 Feliz", "Feliz", "😊", "Fico feliz em ajudar, senhor."},
                {"😮 Surpresa", "Surpresa", "😮", "Oh! O senhor me surpreendeu."},
                {"😌 Calma", "Calma", "😌", "Estou calma, senhor. À disposição."},
                {"🤔 Pensando", "Pensando", "🤔", "Deixa eu pensar um pouquinho, senhor."},
        };
        for (String[] e : expressoes) {
            Button b = botao(e[0], false);
            b.setTextSize(15);
            b.setOnClickListener(v -> mostrarExpressao(e[1], e[2], e[3], true));
            LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, dp(56), 1f);
            ep.setMargins(dp(3), dp(6), dp(3), dp(6));
            linhaExpressoes.addView(b, ep);
        }
        avatar.addView(linhaExpressoes);
        avatar.addView(texto("É uma animação simples sobre a foto, não uma pessoa 3D "
                + "de verdade. Ela não se altera sozinha: mudança nova chega em nova "
                + "versão do aplicativo, com a sua autorização.",
                15, Color.GRAY, false));
        raiz.addView(avatar);
        setContentView(moldura);
        iniciarRespiracaoAvatar();
    }

    private void montarEscuta() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Ativo direto");
        LinearLayout cartao = cartao();
        cartao.addView(texto("Fale “Vivi”. Ela tenta responder "
                + "em cerca de 1 segundo, sem garantia. “Android 18”, “Sexta-Feira” e “Olá Android” "
                + "também funcionam, de reserva.", 16, Color.LTGRAY, false));
        interruptor = new Switch(this);
        interruptor.setText("Ativo direto: escutar “Vivi”");
        interruptor.setTextSize(21);
        interruptor.setTextColor(corAdaptada(Color.WHITE));
        interruptor.setPadding(0, dp(8), 0, dp(8));
        interruptor.setOnCheckedChangeListener((v, ligado) -> {
            if (ajustandoInterruptor) return;
            if (ligado) pedirPermissoesELigar();
            else desligar();
        });
        cartao.addView(interruptor);
        estado = texto("", 19, Color.WHITE, true);
        cartao.addView(estado);
        detalhe = texto("", 16, Color.LTGRAY, false);
        cartao.addView(detalhe);
        raiz.addView(cartao);
        setContentView(moldura);
    }

    private void montarBateria() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Bateria");
        LinearLayout bateria = cartao();
        bateriaEstado = texto("", 16, Color.LTGRAY, false);
        bateria.addView(bateriaEstado);
        bateria.addView(texto("Sem liberar a bateria, o Samsung pode dormir o aplicativo "
                + "e ele para de escutar. Toque no botão e permita ficar sempre ativo.",
                16, Color.LTGRAY, false));
        Button botaoBateria = botao("Permitir ficar sempre ativo", true);
        botaoBateria.setOnClickListener(v -> pedirExcecaoBateria());
        bateria.addView(botaoBateria);
        raiz.addView(bateria);
        setContentView(moldura);
    }

    private void montarAvisos() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Avisos");
        LinearLayout avisos = cartao();
        avisos.addView(texto("A verdade, sem enrolar", 20, Color.WHITE, true));
        avisos.addView(texto(
                "• Esta tela é parecida com um aplicativo de conversa, mas não é cópia "
                        + "do aplicativo da empresa e não tem o cérebro dela. O cérebro "
                        + "inteligente opcional é o Gemini do Google, com a chave grátis "
                        + "do senhor, no toque longo na foto.\n\n"
                        + "• Conversa, memória e instruções ficam neste celular. "
                        + "Com o cérebro Gemini ligado, a pergunta e o resumo da "
                        + "conversa vão para o Google para ela responder; desligado, "
                        + "nada sai do celular. A chave fica só aqui.\n\n"
                        + "• Não é igual ao “Ok Google”: escuta com microfone comum, ativo "
                        + "direto até você parar. Celular bloqueado no bolso pode não ouvir "
                        + "e ativo direto gasta bateria.\n\n"
                        + "• As permissões ficam no toque longo na foto, em Permissões: "
                        + "microfone, notificações, câmera, fotos, vídeos, contatos, "
                        + "calendário, localização, registro de chamadas, alarmes "
                        + "exatos, instalar atualização e bateria — cada uma com uso "
                        + "de verdade aqui dentro. O senhor pode negar qualquer uma: "
                        + "só aquela função não funciona, o resto continua.\n\n"
                        + "• O avatar é animação simples sobre a foto: respira de leve, "
                        + "reage ao toque e muda a expressão escrita. Não é pessoa 3D de "
                        + "verdade e não se altera sozinha; mudança chega em nova versão, "
                        + "com a sua autorização.\n\n"
                        + "• Comandos: ela executa o que o Android permite (abrir aplicativo, "
                        + "alarme, lembrete, lanterna, pesquisa, configurações). Nunca liga, "
                        + "manda mensagem ou compra sozinha: abre pronto para o senhor "
                        + "confirmar. Lembrete avisa por notificação; se a notificação "
                        + "estiver desligada, o aviso pode não aparecer.\n\n"
                        + "• Fábrica de IAs cria assistentes com nome, jeito de falar, "
                        + "instruções, memória e comandos próprios guardados neste celular. "
                        + "O cérebro inteligente é o Gemini do Google, com a chave "
                        + "grátis do senhor e limite grátis por dia; sem chave ou sem "
                        + "internet, as respostas continuam simples e locais.\n\n"
                        + "• Conta e PIN são só deste celular, sem cadastro na internet. "
                        + "Se esquecer o PIN, não tem recuperação por e-mail.\n\n"
                        + "• Ela não se reescreve sozinha: propostas de melhoria só viram "
                        + "mudança em nova versão do aplicativo, com a sua autorização.\n\n"
                        + "• Quem transforma fala em texto é o reconhecimento do Android, "
                        + "que pode usar o serviço do Google.",
                16, Color.LTGRAY, false));
        raiz.addView(avisos);
        setContentView(moldura);
    }

    private void montarAtualizacao() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Atualização");
        LinearLayout atualizacao = cartao();
        textoVersao = texto("Versão atual: " + Config.VERSION_NAME, 16, Color.LTGRAY, false);
        atualizacao.addView(textoVersao);
        botaoAtualizar = botao("Atualizar aplicativo", true);
        botaoAtualizar.setVisibility(View.GONE);
        botaoAtualizar.setOnClickListener(v -> baixarEInstalarAtualizacao());
        atualizacao.addView(botaoAtualizar);
        progressoAtualizacao = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        progressoAtualizacao.setMax(100);
        progressoAtualizacao.setVisibility(View.GONE);
        atualizacao.addView(progressoAtualizacao, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(18)));
        statusAtualizacao = texto("", 16, Color.WHITE, true);
        statusAtualizacao.setGravity(Gravity.CENTER);
        statusAtualizacao.setVisibility(View.GONE);
        atualizacao.addView(statusAtualizacao);
        Button procurar = botao("Procurar atualização", false);
        procurar.setOnClickListener(v -> verificarAtualizacao(true));
        atualizacao.addView(procurar);
        atualizacao.addView(texto("Se tiver versão nova, o item “Atualizar "
                + "aplicativo” no toque longo na foto avisa “versão nova!” e o botão aparece aqui. Um toque só: baixa "
                + "uma vez, mostra o progresso e abre o instalador sozinho. Se já "
                + "baixou, reaproveita o arquivo, sem baixar de novo. O Android ainda "
                + "pede a confirmação final de instalar, por segurança — fora da Play "
                + "Store isso não dá para pular.", 15, Color.GRAY, false));
        raiz.addView(atualizacao);
        setContentView(moldura);
    }

    private String rotuloMenuAtualizar() {
        return versaoRemota > Config.VERSION_CODE
                ? "⬆️  Atualizar aplicativo — versão nova!"
                : "⬆️  Atualizar aplicativo";
    }

    private void refletirAtualizacaoDisponivel() {
        if (itemMenuAtualizar != null) {
            itemMenuAtualizar.setText(rotuloMenuAtualizar());
        }
        if (botaoAtualizar == null) return;
        boolean jaBaixou = arquivoAtualizacaoBaixado() != null;
        botaoAtualizar.setText(jaBaixou
                ? "Instalar atualização já baixada"
                : (nomeVersaoRemota == null
                ? "Atualizar aplicativo"
                : "Atualizar aplicativo (versão " + nomeVersaoRemota + ")"));
        botaoAtualizar.setVisibility(View.VISIBLE);
        if (textoVersao != null) {
            textoVersao.setText("Versão atual: " + Config.VERSION_NAME
                    + ". Tem versão nova: um toque em “Atualizar aplicativo” "
                    + "baixa uma vez e abre o instalador.");
        }
    }

    // ---------- Conversa ----------
    private SharedPreferences prefs() { return Config.prefs(this); }

    private JSONArray lerArray(String chave) {
        try {
            String s = prefs().getString(chave, "[]");
            return new JSONArray(s == null ? "[]" : s);
        } catch (Exception e) { return new JSONArray(); }
    }

    private void carregarConversa() {
        JSONArray h = lerArray(chaveHistorico());
        if (h.length() == 0) {
            adicionarMensagem(false, "À disposição, senhor. Pode escrever ou tocar "
                    + "no microfone e falar comigo.", false);
            return;
        }
        for (int i = Math.max(0, h.length() - 30); i < h.length(); i++) {
            JSONObject o = h.optJSONObject(i);
            if (o == null) continue;
            boolean meu = o.optBoolean("meu");
            String txt = o.optString("texto");
            desenharBalao(meu, txt);
            if (!meu) ultimaResposta = txt;
        }
        rolarConversa();
    }

    private void adicionarMensagem(boolean meu, String txt) {
        adicionarMensagem(meu, txt, true);
    }

    private void adicionarMensagem(boolean meu, String txt, boolean salvar) {
        desenharBalao(meu, txt);
        if (!meu) ultimaResposta = txt;
        if (salvar) {
            JSONArray h = lerArray(chaveHistorico());
            JSONObject o = new JSONObject();
            try { o.put("meu", meu); o.put("texto", txt); } catch (Exception ignored) {}
            h.put(o);
            // guarda no máximo as últimas 200 mensagens
            while (h.length() > 200) h.remove(0);
            prefs().edit().putString(chaveHistorico(), h.toString()).apply();
        }
        rolarConversa();
    }

    private void desenharBalao(boolean meu, String txt) {
        TextView balao = new TextView(this);
        balao.setText(txt);
        balao.setTextSize(tamanhoLetraConversa());
        balao.setTextColor(temaClaro()
                ? (meu ? Color.WHITE : Color.rgb(20, 20, 20))
                : (meu ? Color.BLACK : Color.WHITE));
        balao.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? (meu ? Color.rgb(35, 35, 35) : Color.rgb(238, 238, 238))
                : (meu ? Color.WHITE : Color.rgb(45, 45, 45)));
        fundo.setCornerRadius(dp(20));
        balao.setBackground(fundo);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = meu ? Gravity.END : Gravity.START;
        p.setMargins(meu ? dp(56) : 0, dp(6), meu ? 0 : dp(56), dp(6));
        balao.setLayoutParams(p);
        areaConversa.addView(balao);
    }

    private void rolarConversa() {
        scrollConversa.post(() -> scrollConversa.fullScroll(View.FOCUS_DOWN));
    }

    private void confirmarLimparConversa() {
        new AlertDialog.Builder(this)
                .setTitle("Limpar conversa?")
                .setMessage("Apaga o histórico desta conversa neste celular. "
                        + "A memória e as instruções ficam.")
                .setPositiveButton("Limpar", (d, w) -> {
                    prefs().edit().remove(chaveHistorico()).apply();
                    areaConversa.removeAllViews();
                    ultimaResposta = "";
                    adicionarMensagem(false, "Conversa limpa, senhor.", false);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void enviarTexto() {
        String txt = campoTexto.getText().toString().trim();
        if (txt.isEmpty() && anexoFoto == null && anexoVideoUri == null) return;
        campoTexto.setText("");
        responder(txt, false);
    }

    private void responder(String txt, boolean porVoz) {
        ultimaPorVoz = porVoz;
        if (anexoFoto != null || anexoVideoUri != null) {
            responderComAnexo(txt, porVoz);
            return;
        }
        adicionarMensagem(true, txt);
        reagirExpressaoAoTexto(txt);
        String resposta = pensar(txt);
        if (resposta != null) {
            adicionarMensagem(false, resposta);
            vibrarLeve(); falarResposta(resposta);
            return;
        }
        // Não é comando local: cérebro Gemini, se ligado e com chave.
        if (cerebroLigado()) {
            perguntarGemini(txt, porVoz);
        } else {
            String simples = respostaSimples();
            adicionarMensagem(false, simples);
            falarResposta(simples);
        }
    }

    private String respostaSimples() {
        // Só aparece SEM cérebro ligado (ou desligado): com o Gemini ligado,
        // conversa vai para ele e, se ele falhar, aparece o erro claro.
        return "Senhor, isso eu (" + nomeAtiva() + ") não consigo responder neste "
                + "aplicativo com o cérebro desligado. O que eu executo: abrir "
                + "aplicativo, alarme, lembrete, lanterna, câmera, pesquisa, "
                + "configurações, hora, bateria, conta, memória e mudar a "
                + "própria aparência (fundo mais claro, tema escuro, botões "
                + "menores, letra maior) — a lista está "
                + "no toque longo na foto, em “O que ela sabe fazer”. Para conversar "
                + "de verdade, ligue o “Cérebro inteligente (Gemini)” nos três "
                + "pontinhos, ou toque em “Falar com a Android de verdade”.";
    }

    /** Ela conectada em tudo das Opções: abre/mexe por voz ou texto (19.0). */
    private String executarOpcao(String t) {
        boolean querAbrir = t.startsWith("abre") || t.startsWith("abrir")
                || t.startsWith("mostra") || t.startsWith("mostrar")
                || t.startsWith("vai para") || t.startsWith("vai pra")
                || t.startsWith("entra") || t.startsWith("quero ver")
                || t.startsWith("me mostra") || t.contains("abre as")
                || t.contains("abre a tela") || t.contains("abre o menu");
        if (t.contains("ouvir resposta") || t.contains("repete a resposta")
                || t.contains("repete o que voce disse")) {
            return ultimaResposta.isEmpty()
                    ? "Ainda não respondi nada, senhor." : ultimaResposta;
        }
        if (t.contains("limpar conversa") || t.contains("limpa a conversa")
                || t.contains("apaga a conversa")) {
            confirmarLimparConversa();
            return "Confirme na tela, senhor, que eu limpo a conversa.";
        }
        if (t.contains("conversa continua")) {
            if (t.contains("liga") || t.contains("ativa")) {
                prefs().edit().putBoolean(KEY_CONTINUA, true).apply();
                return "Conversa contínua ligada, senhor: depois de responder, eu ouço de novo.";
            }
            if (t.contains("desliga") || t.contains("para")) {
                prefs().edit().putBoolean(KEY_CONTINUA, false).apply();
                return "Conversa contínua desligada, senhor.";
            }
            mostrarTela("menu");
            return "Abri as Opções, senhor. A conversa contínua está "
                    + (prefs().getBoolean(KEY_CONTINUA, false)
                    ? "ligada." : "desligada.");
        }
        if (t.contains("atualizar aplicativo") || t.contains("atualiza o aplicativo")
                || t.contains("atualizacao do aplicativo")
                || (querAbrir && t.contains("atualiza"))) {
            mostrarTela("atualizacao");
            return "Abri a atualização, senhor. Se tiver versão nova, é um toque.";
        }
        if (t.contains("falar com a android") || t.contains("chama a android")) {
            return Config.abrirAssistente(this)
                    ? "Chamando a Android de verdade, senhor."
                    : "Não consegui abrir o assistente padrão, senhor.";
        }
        if (!querAbrir && t.length() > 34) return null;
        String[][] telas = {
                {"opcoes", "menu", "as Opções"},
                {"menu", "menu", "as Opções"},
                {"permissoes", "permissoes", "as Permissões"},
                {"aparencia", "aparencia", "a Aparência"},
                {"cerebro", "cerebro", "o Cérebro inteligente"},
                {"gemini", "cerebro", "o Cérebro inteligente"},
                {"fabrica", "fabrica", "a Fábrica de IAs"},
                {"ferramentas", "ferramentas", "as Ferramentas"},
                {"conta e pin", "conta", "a Conta e PIN"},
                {"privacidade", "privacidade", "a Privacidade"},
                {"propostas", "melhorias", "as Propostas de melhoria"},
                {"melhorias", "melhorias", "as Propostas de melhoria"},
                {"meus aplicativos", "meus_apps", "os Meus aplicativos"},
                {"o que ela sabe fazer", "comandos", "o que eu sei fazer"},
                {"comandos", "comandos", "o que eu sei fazer"},
                {"memoria", "memoria", "a Memória"},
                {"instrucoes", "instrucoes", "as Instruções permanentes"},
                {"ativo direto", "escuta", "o Ativo direto"},
                {"excecao de bateria", "bateria", "a Exceção de bateria"},
                {"avisos", "avisos", "os Avisos e limitações"},
        };
        for (String[] tela : telas) {
            if (t.contains(tela[0]) && (querAbrir || t.equals(tela[0])
                    || t.equals("abre " + tela[0]))) {
                mostrarTela(tela[1]);
                return "Pronto, senhor, abri " + tela[2] + ".";
            }
        }
        return null;
    }

    private String pensar(String original) {
        String t = normalizar(original);
        if (aguardandoConfirmacao != null) {
            String pendente = aguardandoConfirmacao;
            aguardandoConfirmacao = null;
            if (t.equals("sim") || t.contains("confirmo") || t.contains("pode apagar")) {
                if ("apagar_memoria".equals(pendente)) {
                    salvarMemoriaAtiva(new JSONArray());
                    carregarMemoria();
                    return "Memória apagada, senhor.";
                }
            }
            return "Cancelado, senhor. Nada foi apagado.";
        }
        if (t.contains("para de falar") || t.contains("pare de falar")
                || t.contains("fica quieta") || t.equals("silencio")
                || t.contains("nao fala mais")) {
            prefs().edit().putBoolean(KEY_FALA_AUTO, false).apply();
            if (tts != null) tts.stop();
            pararAnimacaoBoca();
            return "Tá bom, senhor. Paro de falar. Para voltar, diga: volta a falar.";
        }
        if (t.contains("volta a falar") || t.contains("pode falar")
                || t.contains("fala de novo") || t.contains("responde falando")) {
            prefs().edit().putBoolean(KEY_FALA_AUTO, true).apply();
            return "Voltei a falar, senhor. À disposição.";
        }
        // Regra dele: confirmar antes de aplicar mudança.
        if (comandoAguardandoSim != null) {
            String pendenteCmd = comandoAguardandoSim;
            comandoAguardandoSim = null;
            if (t.equals("sim") || t.contains("confirmo") || t.contains("pode fazer")) {
                String r = executarAparencia(pendenteCmd, normalizar(pendenteCmd));
                return r == null ? "Pronto, senhor." : r;
            }
            return "Cancelado, senhor. Não mudei nada.";
        }
        if (t.contains("troca sua foto") || t.contains("trocar sua foto")
                || t.contains("muda sua foto") || t.contains("troca a sua foto")
                || t.contains("troca seu avatar") || t.contains("muda seu avatar")) {
            escolherFotoAvatar();
            return "Escolha a foto, senhor. Depois eu pergunto se é essa mesma antes de trocar.";
        }
        if (t.contains("volta sua foto") || t.contains("volta a sua foto")
                || t.contains("foto original") && t.contains("volta")) {
            confirmar("Voltar à foto original?",
                    "Sua foto volta a ser a original, senhor. Posso fazer?",
                    () -> {
                        new File(getFilesDir(), "avatar_vivi.jpg").delete();
                        mostrarTela("chat");
                        adicionarMensagem(false, "Pronto, senhor, voltei à minha foto original.");
                        falarResposta("Pronto, senhor, voltei à minha foto original.");
                    });
            return "Confirme na tela, senhor, que eu volto à foto original.";
        }
        if (t.contains("pedir mudanca de codigo") || t.contains("muda seu codigo")
                || t.contains("mudar seu codigo") || t.contains("se atualiza")
                || t.contains("atualiza seu codigo")) {
            mostrarTela("mudanca_codigo");
            return "Abri Pedir mudança de código, senhor. Escreva o que quer mudar; eu confirmo com o senhor antes de enviar.";
        }
        if ((t.contains("fundo mais") || t.contains("tema escuro") || t.contains("tema claro")
                || t.contains("botoes menores") || t.contains("botoes maiores")
                || t.contains("letra maior") || t.contains("letra menor"))
                && !t.contains("?")) {
            comandoAguardandoSim = original;
            return "Posso fazer isso, senhor: " + original + "? Responda sim para eu aplicar, ou não para cancelar.";
        }
        String aparencia = executarAparencia(original, t);
        if (aparencia != null) return aparencia;
        String opcao = executarOpcao(t);
        if (opcao != null) return opcao;
        String ferramenta = executarFerramentaPropria(t);
        if (ferramenta != null) return ferramenta;
        String criada = criarFerramentaPorFrase(original, t);
        if (criada != null) return criada;
        // Memória: guardar
        String[] gatilhos = {"lembra que ", "lembre que ", "guarda que ", "guarde que ",
                "anota que ", "anote que ", "memoriza que "};
        for (String g : gatilhos) {
            int i = t.indexOf(g);
            if (i >= 0) {
                String fato = original.substring(Math.min(original.length(), i + g.length())).trim();
                if (!fato.isEmpty()) {
                    JSONArray m = memoriaAtiva();
                    m.put(fato);
                    salvarMemoriaAtiva(m);
                    carregarMemoria();
                    return "Guardei na memória, senhor: " + fato;
                }
            }
        }
        if (t.contains("apaga a memoria") || t.contains("apagar a memoria")
                || t.contains("limpa a memoria")) {
            aguardandoConfirmacao = "apagar_memoria";
            return "Tem certeza, senhor? Apagar toda a memória da " + nomeAtiva()
                    + "? Responda sim para confirmar, ou não para cancelar.";
        }
        if (t.contains("o que voce lembra") || t.contains("sua memoria")
                || t.contains("o que esta na memoria") || t.equals("memoria")) {
            JSONArray m = memoriaAtiva();
            if (m.length() == 0) return "Minha memória está vazia, senhor. "
                    + "Diga “lembra que …” que eu guardo.";
            StringBuilder sb = new StringBuilder("Eu lembro disto, senhor:");
            for (int i = 0; i < m.length(); i++) sb.append("\n• ").append(m.optString(i));
            return sb.toString();
        }
        // Comandos que executam de verdade
        String comando = executarComando(original, t);
        if (comando != null) return comando;
        // Abrir aplicativo
        if (t.startsWith("abre ") || t.startsWith("abrir ") || t.startsWith("abra ")
                || t.startsWith("abri ") || t.startsWith("inicia ")
                || t.startsWith("entra no ") || t.startsWith("entra na ")
                || t.contains("abre o ") || t.contains("abre a ")) {
            String r = tentarAbrirApp(t);
            if (r != null) return r;
            return "Não achei esse aplicativo aqui, senhor. Veja em Opções, "
                    + "no toque longo na foto, em “O que ela sabe fazer”.";
        }
        if (t.contains("bateria") && (t.length() < 40 || t.contains("quanto")
                || t.contains("nivel") || t.contains("porcentagem")
                || t.contains("como esta"))) return nivelBateria();
        if (t.contains("que horas") || t.equals("hora") || t.contains("horas sao")) {
            String hora = new SimpleDateFormat("HH:mm", Locale.forLanguageTag("pt-BR"))
                    .format(new Date());
            return "Agora são " + hora + ", senhor.";
        }
        if (t.contains("que dia") || t.contains("data de hoje") || t.contains("dia e hoje")) {
            String data = new SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy",
                    Locale.forLanguageTag("pt-BR")).format(new Date());
            return "Hoje é " + data + ", senhor.";
        }
        // Conta simples: 2 + 3, 10 x 5, 8 / 2, 9 - 4
        Matcher conta = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*([+\\-x*/])\\s*(\\d+(?:[.,]\\d+)?)")
                .matcher(t);
        if (conta.find()) {
            try {
                double a = Double.parseDouble(conta.group(1).replace(',', '.'));
                double b = Double.parseDouble(conta.group(3).replace(',', '.'));
                String op = conta.group(2);
                double r;
                switch (op) {
                    case "+": r = a + b; break;
                    case "-": r = a - b; break;
                    case "x": case "*": r = a * b; break;
                    default:
                        if (b == 0) return "Dividir por zero não dá, senhor.";
                        r = a / b;
                }
                String rs = (r == Math.rint(r)) ? String.valueOf((long) r)
                        : String.valueOf(r).replace('.', ',');
                return "Dá " + rs + ", senhor.";
            } catch (Exception ignored) {}
        }
        if (t.contains("instrucoes") || t.contains("instrucao")) {
            String inst = instrucoesAtiva();
            return (inst == null || inst.isEmpty())
                    ? "Ainda não tem instrução permanente salva, senhor. "
                    + "Escreva em Opções, no toque longo na foto, em “Instruções permanentes”."
                    : "Suas instruções permanentes são: " + inst;
        }
        // Cérebro ligado: só comando local claro fica no celular (acima).
        // Qualquer outra conversa/pergunta vai para o Gemini.
        if (cerebroLigado()) return null;
        if (t.matches(".*\\b(oi|ola|eae|bom dia|boa tarde|boa noite)\\b.*")
                && t.length() < 40) {
            String pers = normalizar(personalidadeAtiva());
            if (pers.contains("engracad")) return "Oi, senhor! Pronta e sem travar (quase sempre).";
            if (pers.contains("carinhos") || pers.contains("fofa")) return "Oi, senhor. Que bom falar com você.";
            if (pers.contains("formal")) return "Saudações, senhor. À sua disposição.";
            return "À disposição, senhor.";
        }
        if (t.contains("tudo bem") || t.contains("como voce esta")) {
            return "Estou bem, senhor. E o senhor?";
        }
        if (t.contains("quem e voce") || t.contains("seu nome")) {
            return "Sou a " + nomeAtiva() + " deste aplicativo, senhor"
                    + (personalidadeAtiva().isEmpty() ? ". "
                    : ", do jeito que o senhor me criou: " + personalidadeAtiva() + ". ")
                    + "A Android de verdade "
                    + "fica no outro aplicativo, pelos toque longo na foto, em “Falar com a Android de verdade”.";
        }
        if (t.contains("obrigado") || t.contains("valeu")) {
            return "Por nada, senhor.";
        }
        if (t.contains("tchau") || t.contains("ate mais")) {
            return "Até mais, senhor.";
        }
        if (t.contains("piada")) {
            return "Por que o celular foi ao médico? Porque estava sem sinal de melhora, senhor.";
        }
        return null; // conversa: Gemini (ligado) ou resposta simples (desligado)
    }

    // ---------- Comandos que executam ----------
    private String executarComando(String original, String t) {
        // Foto / selfie / editar foto / vídeo (15.0): ação local, na hora.
        if (t.contains("selfie") || t.contains("foto minha")
                || (t.contains("camera") && t.contains("frontal"))) {
            return abrirCamera(true);
        }
        if ((t.contains("edita") || t.contains("editar") || t.contains("edite"))
                && (t.contains("foto") || t.contains("imagem"))) {
            return escolherFotoParaEditar();
        }
        if ((t.contains("edita") || t.contains("editar") || t.contains("edite"))
                && t.contains("video")) {
            return escolherVideoParaEditar();
        }
        if (t.contains("video") && (t.contains("pesquisa") || t.contains("procura")
                || t.contains("busca") || t.contains("quero ver")
                || t.contains("coloca"))) {
            String q = t.replace("pesquisa video de", " ").replace("pesquisa video", " ")
                    .replace("procura video de", " ").replace("procura video", " ")
                    .replace("busca video de", " ").replace("busca video", " ")
                    .replace("quero ver video de", " ").replace("coloca video de", " ")
                    .replace("video", " ").trim().replaceAll("\\s+", " ");
            if (q.isEmpty()) q = "música";
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/results?search_query="
                                + codificar(q))));
                return "Pronto, senhor, procurei vídeo no YouTube: " + q + ".";
            } catch (Exception e) {
                return "Não consegui abrir o YouTube, senhor.";
            }
        }
        if ((t.contains("tira") || t.contains("tirar") || t.contains("bate"))
                && t.contains("foto")
                || t.equals("foto") || t.contains("abre a camera")
                || t.contains("abrir a camera") || t.contains("abre camera")) {
            return abrirCamera(false);
        }
        // Lanterna
        if (t.contains("lanterna") && (t.contains("liga") || t.contains("desliga")
                || t.contains("acende") || t.contains("apaga")
                || t.startsWith("lanterna"))) {
            if (t.contains("desliga") || t.contains("apaga")) return lanterna(false);
            if (t.contains("liga") || t.contains("acende")) return lanterna(true);
            return lanterna(!prefs().getBoolean("lanterna_ligada", false));
        }
        // Lembrete (antes de alarme: "me lembra" não é alarme)
        if (t.contains("me lembra") || t.contains("me lembre")
                || t.startsWith("lembrete") || t.contains("me avisa daqui")
                || t.contains("me avise daqui")) {
            return criarLembrete(original, t);
        }
        // Alarme
        if ((t.contains("alarme") || t.contains("despertador"))
                && (t.contains("cria") || t.contains("coloca") || t.contains("marca")
                || t.contains("poe") || t.contains(" as ") || t.contains("para as")
                || t.startsWith("alarme"))
                || t.contains("me acorda") || t.contains("me acorde")) {
            return criarAlarme(t);
        }
        // Configurações específicas
        if (t.contains("configurac") || t.startsWith("abre") || t.startsWith("abrir")) {
            if (t.contains("wi-fi") || t.contains("wifi")) {
                return abrirAjuste(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi");
            }
            if (t.contains("bluetooth")) {
                return abrirAjuste(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth");
            }
            if (t.contains("som") || t.contains("volume")) {
                return abrirAjuste(Settings.ACTION_SOUND_SETTINGS, "som");
            }
            if (t.contains("brilho") || t.contains("tela")) {
                return abrirAjuste(Settings.ACTION_DISPLAY_SETTINGS, "brilho da tela");
            }
        }
        // Calendário, localização, chamadas, fotos (16.0): usam as permissões novas
        if (t.contains("o que eu tenho hoje") || t.contains("o que tenho hoje")
                || t.contains("agenda de hoje") || t.contains("compromissos de hoje")
                || t.contains("meus compromissos") || t.equals("agenda")) {
            return agendaHoje();
        }
        if ((t.startsWith("marca ") || t.startsWith("marcar ")
                || t.startsWith("cria evento") || t.startsWith("criar evento")
                || t.contains("compromisso")) && lerHora(t) != null
                && !t.contains("o que")) {
            return criarEvento(original, t);
        }
        if (t.contains("onde estou") || t.contains("minha localizacao")
                || t.contains("onde eu estou")) {
            return ondeEstou();
        }
        if (t.contains("quem me ligou") || t.contains("ultimas chamadas")
                || t.contains("ultima chamada") || t.contains("quem ligou")) {
            return quemMeLigou();
        }
        if (t.contains("ultima foto") || t.contains("mostra minha foto")) {
            return ultimaFoto();
        }
        if (t.contains("quantas fotos") || t.contains("quantos videos")) {
            return contarMidia(t.contains("videos"));
        }
        // Mensagem pronta (quem envia é ele)
        if ((t.contains("manda mensagem") || t.contains("mandar mensagem")
                || t.contains("envia mensagem") || t.contains("enviar mensagem")
                || t.contains("manda um whatsapp") || t.contains("manda sms"))) {
            return prepararMensagem(original, t);
        }
        // Ligar: só abre o discador para ele confirmar
        if (t.startsWith("liga para") || t.startsWith("ligar para")
                || t.startsWith("liga pro") || t.startsWith("liga pra")
                || t.contains("telefona para")) {
            return prepararLigacao(original, t);
        }
        // Pesquisa no YouTube
        if (t.contains("youtube") && (t.contains("procura") || t.contains("pesquisa")
                || t.contains("busca") || t.contains("toca") || t.contains("coloca"))) {
            String q = limparBusca(t, "youtube");
            if (q.isEmpty()) q = "música";
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.youtube.com/results?search_query="
                                + codificar(q))));
                return "Pronto, senhor, procurei no YouTube: " + q + ".";
            } catch (Exception e) {
                return "Não consegui abrir o YouTube, senhor.";
            }
        }
        // Pesquisa no Google
        if (t.startsWith("pesquisa ") || t.startsWith("pesquisar ")
                || t.startsWith("procura ") || t.startsWith("procurar ")
                || t.startsWith("busca ") || t.startsWith("buscar ")
                || t.contains("pesquisa no google") || t.contains("procura no google")) {
            String q = limparBusca(t, "google");
            if (q.isEmpty()) return "Pesquisar o quê, senhor?";
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/search?q=" + codificar(q))));
                return "Pronto, senhor, pesquisei: " + q + ".";
            } catch (Exception e) {
                return "Não consegui abrir a pesquisa, senhor.";
            }
        }
        // Site falado
        Matcher site = Pattern.compile(
                "([a-z0-9-]+(?:\\.[a-z0-9-]+)+)").matcher(t.replace(" ", ""));
        if ((t.startsWith("abre") || t.startsWith("abrir") || t.contains("site"))
                && site.find() && (site.group(1).contains(".com")
                || site.group(1).contains(".br") || site.group(1).contains(".net")
                || site.group(1).contains(".org"))) {
            String endereco = site.group(1);
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://" + endereco)));
                return "Pronto, senhor, abri o site " + endereco + ".";
            } catch (Exception e) {
                return "Não consegui abrir esse site, senhor.";
            }
        }
        return null;
    }


    private String abrirCamera(boolean frontal) {
        try {
            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (frontal) {
                i.putExtra("android.intent.extras.CAMERA_FACING", 1);
                i.putExtra("android.intent.extra.USE_FRONT_CAMERA", true);
            }
            startActivity(i);
            return frontal ? "Pronto, senhor, abri a câmera da selfie."
                    : "Pronto, senhor, abri a câmera. É só tirar a foto.";
        } catch (Exception e) {
            return "Não consegui abrir a câmera, senhor.";
        }
    }

    private String escolherFotoParaEditar() {
        try {
            Intent i = new Intent(Intent.ACTION_PICK,
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            i.setType("image/*");
            startActivityForResult(i, 41);
            return "Escolha a foto, senhor, que eu abro o editor simples.";
        } catch (Exception e) {
            return "Não consegui abrir a galeria, senhor.";
        }
    }

    private String escolherVideoParaEditar() {
        try {
            Intent i = new Intent(Intent.ACTION_PICK,
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
            i.setType("video/*");
            startActivityForResult(i, 42);
            return "Escolha o vídeo, senhor. Se houver editor no celular, "
                    + "eu abro ele; editor completo aqui eu não tenho.";
        } catch (Exception e) {
            return "Não consegui abrir a galeria de vídeos, senhor.";
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) return;
        if (requestCode == 61 || requestCode == 62) {
            Uri uriAvatar = requestCode == 62 ? anexoCameraUri
                    : (data == null ? null : data.getData());
            if (requestCode == 62) concluirMidiaPendente(uriAvatar);
            Bitmap fotoAvatar = uriAvatar == null ? null : lerFotoReduzida(uriAvatar);
            if (fotoAvatar == null) {
                Toast.makeText(this, "Não consegui abrir essa foto, senhor.", Toast.LENGTH_LONG).show();
                return;
            }
            final Bitmap escolhida = fotoAvatar;
            confirmar("Usar esta foto?",
                    "Esta vira minha foto de perfil, senhor. Posso trocar?",
                    () -> {
                        salvarFotoAvatar(escolhida);
                        mostrarTela("chat");
                        adicionarMensagem(false, "Pronto, senhor, troquei minha foto.");
                        falarResposta("Pronto, senhor, troquei minha foto.");
                    });
            return;
        }
        if (requestCode == 51 || requestCode == 53) {
            Uri uriFoto = requestCode == 53 ? anexoCameraUri
                    : (data == null ? null : data.getData());
            if (requestCode == 53) concluirMidiaPendente(uriFoto);
            Bitmap foto = uriFoto == null ? null : lerFotoReduzida(uriFoto);
            if (foto == null && data != null && data.getExtras() != null) {
                Object mini = data.getExtras().get("data");
                if (mini instanceof Bitmap) foto = (Bitmap) mini;
            }
            if (foto == null) {
                Toast.makeText(this, "Não consegui abrir essa foto, senhor.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            anexoFoto = foto;
            anexoVideoUri = null;
            mostrarTela("chat");
            desenharAnexoPendente();
            Toast.makeText(this, "Foto pronta, senhor. Escreva ou fale o que "
                    + "quer e toque em enviar.", Toast.LENGTH_LONG).show();
            return;
        }
        if (requestCode == 52 || requestCode == 54) {
            Uri uriVideo = requestCode == 54 ? anexoCameraUri
                    : (data == null ? null : data.getData());
            if (requestCode == 54) concluirMidiaPendente(uriVideo);
            if (uriVideo == null) {
                Toast.makeText(this, "Não consegui abrir esse vídeo, senhor.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            anexoVideoUri = uriVideo;
            anexoFoto = null;
            mostrarTela("chat");
            desenharAnexoPendente();
            Toast.makeText(this, "Vídeo pronto, senhor. Escreva ou fale o que "
                    + "quer e toque em enviar.", Toast.LENGTH_LONG).show();
            return;
        }
        if (requestCode == 55) {
            Uri segundo = data == null ? null : data.getData();
            if (videoParaJuntar != null && segundo != null) {
                juntarVideos(videoParaJuntar, segundo);
            }
            videoParaJuntar = null;
            return;
        }
        if (data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == 41) {
            prepararEditorFoto(lerFotoReduzida(uri));
            if (fotoEditando == null) {
                Toast.makeText(this, "Não consegui abrir essa foto, senhor.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            mostrarTela("editor_foto");
        } else if (requestCode == 42) {
            Intent editar = new Intent(Intent.ACTION_EDIT);
            editar.setDataAndType(uri, "video/*");
            editar.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            try {
                if (editar.resolveActivity(getPackageManager()) == null) {
                    throw new Exception("sem editor");
                }
                startActivity(editar);
            } catch (Exception e) {
                mostrarTela("chat");
                adicionarMensagem(false, "Senhor, este celular não mostrou um "
                        + "editor de vídeo para abrir. Editor completo eu não "
                        + "tenho aqui. Posso abrir a Play Store para o senhor "
                        + "procurar um editor de vídeo grátis.");
                new AlertDialog.Builder(this)
                        .setTitle("Sem editor de vídeo")
                        .setMessage("Quer procurar um editor de vídeo grátis "
                                + "na Play Store?")
                        .setPositiveButton("Abrir Play Store", (d, w) -> {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("market://search?q=editor+de+video&c=apps")));
                            } catch (Exception ex) {
                                startActivity(new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/search?q=editor%20de%20video&c=apps")));
                            }
                        })
                        .setNegativeButton("Agora não", null)
                        .show();
            }
        }
    }

    private Bitmap lerFotoReduzida(Uri uri) {
        try {
            BitmapFactory.Options limites = new BitmapFactory.Options();
            limites.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(getContentResolver().openInputStream(uri),
                    null, limites);
            int amostra = 1;
            while (Math.max(limites.outWidth, limites.outHeight) / amostra > 1600) {
                amostra *= 2;
            }
            BitmapFactory.Options op = new BitmapFactory.Options();
            op.inSampleSize = amostra;
            return BitmapFactory.decodeStream(
                    getContentResolver().openInputStream(uri), null, op);
        } catch (Exception e) {
            return null;
        }
    }

    private void prepararEditorFoto(Bitmap foto) {
        fotoEditando = foto;
        fotoOriginalEditor = foto;
        fotoBaseAjustes = foto;
        pilhaDesfazerEditor.clear();
        ajusteBrilho = ajusteContraste = ajusteCor = ajusteNitidez = 0;
    }

    private void guardarDesfazer() {
        if (fotoEditando == null) return;
        pilhaDesfazerEditor.push(fotoEditando);
        while (pilhaDesfazerEditor.size() > 10) pilhaDesfazerEditor.removeLast();
    }

    private void zerarDeslizadores() {
        ajusteBrilho = ajusteContraste = ajusteCor = ajusteNitidez = 0;
        ajustandoDeslizadores = true;
        if (deslBrilho != null) deslBrilho.setProgress(50);
        if (deslContraste != null) deslContraste.setProgress(50);
        if (deslCor != null) deslCor.setProgress(50);
        if (deslNitidez != null) deslNitidez.setProgress(50);
        ajustandoDeslizadores = false;
    }

    private Bitmap misturar(Bitmap base, Bitmap cima, float alpha) {
        Bitmap nova = base.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(nova);
        Paint pincel = new Paint();
        pincel.setAlpha(Math.max(0, Math.min(255, Math.round(alpha * 255))));
        canvas.drawBitmap(cima, 0, 0, pincel);
        return nova;
    }

    /** Ajustes suaves a partir da base: sem estourar cor nem brilho. */
    private Bitmap aplicarAjustesSuaves() {
        if (fotoBaseAjustes == null) return fotoEditando;
        ColorMatrix sat = new ColorMatrix();
        sat.setSaturation(1f + ajusteCor / 50f * 0.4f);
        float contraste = 1f + ajusteContraste / 50f * 0.25f;
        float brilho = ajusteBrilho / 50f * 40f;
        float t = (1 - contraste) * 127.5f + brilho;
        ColorMatrix bc = new ColorMatrix(new float[]{
                contraste, 0, 0, 0, t, 0, contraste, 0, 0, t,
                0, 0, contraste, 0, t, 0, 0, 0, 1, 0});
        sat.postConcat(bc);
        Bitmap resultado = comMatriz(fotoBaseAjustes, sat);
        if (ajusteNitidez > 0) {
            resultado = misturar(resultado, nitidezBitmap(resultado),
                    ajusteNitidez / 50f * 0.7f);
        } else if (ajusteNitidez < 0) {
            resultado = misturar(resultado, desfocarBitmap(resultado, 8),
                    -ajusteNitidez / 50f * 0.7f);
        }
        return resultado;
    }

    private void linhaDeslizador(LinearLayout cartao, String rotulo,
            final int qual) {
        final TextView titulo = texto(rotulo, 17, Color.WHITE, true);
        cartao.addView(titulo);
        SeekBar sb = deslizador(100, 50);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int v,
                    boolean doUsuario) {
                if (ajustandoDeslizadores || !doUsuario) return;
                int valor = v - 50;
                if (qual == 0) ajusteBrilho = valor;
                else if (qual == 1) ajusteContraste = valor;
                else if (qual == 2) ajusteCor = valor;
                else ajusteNitidez = valor;
                titulo.setText(rotulo + (valor == 0 ? ""
                        : " (" + (valor > 0 ? "+" : "") + valor + ")"));
                fotoEditando = aplicarAjustesSuaves();
                if (fotoEditorPreview != null && fotoEditando != null) {
                    fotoEditorPreview.setImageBitmap(fotoEditando);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar b) {
                guardarDesfazer();
            }
            @Override public void onStopTrackingTouch(SeekBar b) {
                fotoBaseAjustes = fotoEditando;
                zerarDeslizadores();
                titulo.setText(rotulo);
            }
        });
        if (qual == 0) deslBrilho = sb;
        else if (qual == 1) deslContraste = sb;
        else if (qual == 2) deslCor = sb;
        else deslNitidez = sb;
        cartao.addView(sb);
    }

    private void montarEditorFoto() {
        if (fotoOriginalEditor == null) prepararEditorFoto(fotoEditando);
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Editar foto");
        LinearLayout cartao = cartao();
        cartao.addView(texto("Editor da Vivi, senhor. Para editar igual à "
                + "Android, toque em “Editar com IA” e fale ou escreva o que "
                + "quer mudar. No manual, arraste os deslizadores devagar; "
                + "dá para desfazer e voltar ao original. A foto original "
                + "não é apagada: ao salvar, vai uma cópia nova para a "
                + "galeria. Toque numa parte da foto para desfocar só ali.",
                16, Color.LTGRAY, false));
        fotoEditorPreview = new ImageView(this);
        fotoEditorPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        fotoEditorPreview.setAdjustViewBounds(true);
        if (fotoEditando != null) fotoEditorPreview.setImageBitmap(fotoEditando);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(380));
        pp.setMargins(0, dp(8), 0, dp(8));
        cartao.addView(fotoEditorPreview, pp);
        fotoEditorPreview.setOnTouchListener((v, ev) -> {
            if (ev.getAction() == MotionEvent.ACTION_DOWN && fotoEditando != null
                    && v.getWidth() > 0 && v.getHeight() > 0) {
                float rx = ev.getX() / v.getWidth();
                float ry = ev.getY() / v.getHeight();
                Bitmap nova = desfocarParte(fotoEditando, rx, ry);
                if (nova != null) {
                    guardarDesfazer();
                    fotoEditando = nova;
                    fotoBaseAjustes = nova;
                    zerarDeslizadores();
                    fotoEditorPreview.setImageBitmap(nova);
                    Toast.makeText(this, "Desfoquei essa parte, senhor.",
                            Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        });
        Button editarIa = botao("✨  Editar com IA (falar ou escrever o pedido)", true);
        editarIa.setOnClickListener(v -> {
            Bitmap foto = fotoEditando;
            mostrarTela("chat");
            pedirEdicaoIa(foto);
        });
        cartao.addView(editarIa);
        linhaDeslizador(cartao, "☀️  Brilho", 0);
        linhaDeslizador(cartao, "◐  Contraste", 1);
        linhaDeslizador(cartao, "🎨  Cor", 2);
        linhaDeslizador(cartao, "🔍  Nitidez", 3);
        Button desfazer = botao("↩️  Desfazer", false);
        desfazer.setOnClickListener(v -> {
            if (pilhaDesfazerEditor.isEmpty()) {
                Toast.makeText(this, "Nada para desfazer, senhor.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            fotoEditando = pilhaDesfazerEditor.pop();
            fotoBaseAjustes = fotoEditando;
            zerarDeslizadores();
            if (fotoEditorPreview != null) {
                fotoEditorPreview.setImageBitmap(fotoEditando);
            }
        });
        cartao.addView(desfazer);
        Button original = botao("🔁  Voltar ao original", false);
        original.setOnClickListener(v -> {
            if (fotoOriginalEditor == null) return;
            guardarDesfazer();
            fotoEditando = fotoOriginalEditor;
            fotoBaseAjustes = fotoOriginalEditor;
            zerarDeslizadores();
            if (fotoEditorPreview != null) {
                fotoEditorPreview.setImageBitmap(fotoEditando);
            }
        });
        cartao.addView(original);
        Button escrever = botao("✍️  Escrever texto na foto", false);
        escrever.setOnClickListener(v -> {
            EditText campo = new EditText(this);
            campo.setHint("Texto para escrever na foto");
            new AlertDialog.Builder(this).setTitle("Escrever na foto")
                    .setView(campo)
                    .setPositiveButton("Escrever", (d, w) -> {
                        String txt = campo.getText().toString().trim();
                        if (!txt.isEmpty()) aplicarEdicaoFoto("texto:" + txt);
                    })
                    .setNegativeButton("Cancelar", null).show();
        });
        cartao.addView(escrever);
        for (String[] a : ACOES_FOTO) {
            // Brilho/contraste/cor/nitidez agora são os deslizadores.
            if (a[1].equals("clara") || a[1].equals("escura")
                    || a[1].startsWith("contraste") || a[1].startsWith("cor_")
                    || a[1].equals("nitidez")) continue;
            Button b = botao(a[0], false);
            final String acao = a[1];
            b.setOnClickListener(v -> aplicarEdicaoFoto(acao));
            cartao.addView(b);
        }
        Button salvar = botao("💾  Salvar cópia na galeria", true);
        salvar.setOnClickListener(v -> salvarFotoEditada());
        cartao.addView(salvar);
        raiz.addView(cartao);
        setContentView(moldura);
    }

    private Bitmap comMatriz(Bitmap origem, ColorMatrix matriz) {
        Bitmap nova = Bitmap.createBitmap(origem.getWidth(),
                origem.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(nova);
        Paint paint = new Paint();
        paint.setColorFilter(new ColorMatrixColorFilter(matriz));
        canvas.drawBitmap(origem, 0, 0, paint);
        return nova;
    }

    private Bitmap desfocarBitmap(Bitmap origem, int fator) {
        int w = Math.max(1, origem.getWidth() / fator);
        int h = Math.max(1, origem.getHeight() / fator);
        Bitmap pequena = Bitmap.createScaledBitmap(origem, w, h, true);
        return Bitmap.createScaledBitmap(pequena,
                origem.getWidth(), origem.getHeight(), true);
    }

    private Bitmap desfocarParte(Bitmap origem, float rx, float ry) {
        try {
            Bitmap nova = origem.copy(Bitmap.Config.ARGB_8888, true);
            Bitmap borrada = desfocarBitmap(origem, 24);
            Canvas canvas = new Canvas(nova);
            float raio = Math.min(origem.getWidth(), origem.getHeight()) * 0.18f;
            android.graphics.Path circulo = new android.graphics.Path();
            circulo.addCircle(rx * origem.getWidth(), ry * origem.getHeight(),
                    raio, android.graphics.Path.Direction.CW);
            canvas.clipPath(circulo);
            canvas.drawBitmap(borrada, 0, 0, null);
            return nova;
        } catch (Exception e) {
            return null;
        }
    }

    private Bitmap nitidezBitmap(Bitmap origem) {
        try {
            int w = origem.getWidth(), h = origem.getHeight();
            int[] px = new int[w * h];
            origem.getPixels(px, 0, w, 0, 0, w, h);
            int[] saida = px.clone();
            float[] k = {0, -1, 0, -1, 5, -1, 0, -1, 0};
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    int r = 0, g = 0, b = 0, i = 0;
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++, i++) {
                            int c = px[(y + dy) * w + (x + dx)];
                            r += (int) (Color.red(c) * k[i]);
                            g += (int) (Color.green(c) * k[i]);
                            b += (int) (Color.blue(c) * k[i]);
                        }
                    }
                    saida[y * w + x] = Color.rgb(
                            Math.max(0, Math.min(255, r)),
                            Math.max(0, Math.min(255, g)),
                            Math.max(0, Math.min(255, b)));
                }
            }
            return Bitmap.createBitmap(saida, w, h, Bitmap.Config.ARGB_8888);
        } catch (Exception e) {
            return origem;
        }
    }

    private Bitmap cortarProporcao(Bitmap origem, float proporcao) {
        int w = origem.getWidth(), h = origem.getHeight();
        int nw = w, nh = (int) (w / proporcao);
        if (nh > h) { nh = h; nw = (int) (h * proporcao); }
        return Bitmap.createBitmap(origem, (w - nw) / 2, (h - nh) / 2, nw, nh);
    }

    private Bitmap aplicarEdicao(Bitmap origem, String acao) {
        if (origem == null || acao == null) return null;
        try {
            if (acao.startsWith("texto:")) {
                String txt = acao.substring(6).trim();
                if (txt.isEmpty()) return origem;
                Bitmap nova = origem.copy(Bitmap.Config.ARGB_8888, true);
                Canvas canvas = new Canvas(nova);
                float faixa = Math.max(48f, origem.getHeight() * 0.12f);
                Paint fundo = new Paint();
                fundo.setColor(Color.argb(170, 0, 0, 0));
                canvas.drawRect(0, origem.getHeight() - faixa,
                        origem.getWidth(), origem.getHeight(), fundo);
                Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
                pincel.setColor(Color.WHITE);
                pincel.setTextAlign(Paint.Align.CENTER);
                pincel.setTypeface(Typeface.DEFAULT_BOLD);
                float tam = faixa * 0.5f;
                pincel.setTextSize(tam);
                while (pincel.measureText(txt) > origem.getWidth() * 0.92f
                        && tam > 12f) {
                    tam *= 0.9f;
                    pincel.setTextSize(tam);
                }
                canvas.drawText(txt, origem.getWidth() / 2f,
                        origem.getHeight() - faixa * 0.32f, pincel);
                return nova;
            }
            switch (acao) {
                case "girar": {
                    Matrix m = new Matrix();
                    m.postRotate(90);
                    return Bitmap.createBitmap(origem, 0, 0,
                            origem.getWidth(), origem.getHeight(), m, true);
                }
                case "espelhar": {
                    Matrix m = new Matrix();
                    m.postScale(-1, 1);
                    return Bitmap.createBitmap(origem, 0, 0,
                            origem.getWidth(), origem.getHeight(), m, true);
                }
                case "quadrado": return cortarProporcao(origem, 1f);
                case "corte169": return cortarProporcao(origem, 16f / 9f);
                case "corte45": return cortarProporcao(origem, 4f / 5f);
                case "desfocar": return desfocarBitmap(origem, 12);
                case "nitidez": return misturar(origem, nitidezBitmap(origem), 0.5f);
                case "fundo_desfocado": {
                    Bitmap nova = Bitmap.createBitmap(origem.getWidth(),
                            origem.getHeight(), Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(nova);
                    canvas.drawBitmap(desfocarBitmap(origem, 20), 0, 0, null);
                    int mx = (int) (origem.getWidth() * 0.07f);
                    int my = (int) (origem.getHeight() * 0.07f);
                    canvas.drawBitmap(origem, null,
                            new RectF(mx, my, origem.getWidth() - mx,
                                    origem.getHeight() - my), null);
                    return nova;
                }
                case "fundo_preto":
                case "fundo_branco": {
                    int bx = (int) (origem.getWidth() * 0.08f);
                    int by = (int) (origem.getHeight() * 0.08f);
                    Bitmap nova = Bitmap.createBitmap(
                            origem.getWidth() + bx * 2,
                            origem.getHeight() + by * 2,
                            Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(nova);
                    canvas.drawColor("fundo_preto".equals(acao)
                            ? Color.BLACK : Color.WHITE);
                    canvas.drawBitmap(origem, bx, by, null);
                    return nova;
                }
                case "melhorar": {
                    int nw = Math.min(2400, (int) (origem.getWidth() * 1.5f));
                    int nh = (int) (origem.getHeight()
                            * (nw / (float) origem.getWidth()));
                    Bitmap maior = Bitmap.createScaledBitmap(origem, nw, nh, true);
                    return misturar(maior, nitidezBitmap(maior), 0.5f);
                }
                case "restaurar": {
                    ColorMatrix m = new ColorMatrix();
                    m.setSaturation(1.08f);
                    ColorMatrix c = new ColorMatrix(new float[]{
                            1.06f, 0, 0, 0, 6, 0, 1.06f, 0, 0, 6,
                            0, 0, 1.06f, 0, 6, 0, 0, 0, 1, 0});
                    m.postConcat(c);
                    Bitmap base = comMatriz(origem, m);
                    return misturar(base, nitidezBitmap(base), 0.5f);
                }
                default: {
                    ColorMatrix matriz = new ColorMatrix();
                    if ("pb".equals(acao)) {
                        matriz.setSaturation(0);
                    } else if ("cor_mais".equals(acao)) {
                        matriz.setSaturation(1.2f);
                    } else if ("cor_menos".equals(acao)) {
                        matriz.setSaturation(0.75f);
                    } else if ("sepia".equals(acao)) {
                        matriz.set(new float[]{
                                0.393f, 0.769f, 0.189f, 0, 0,
                                0.349f, 0.686f, 0.168f, 0, 0,
                                0.272f, 0.534f, 0.131f, 0, 0,
                                0, 0, 0, 1, 0});
                    } else if ("inverter".equals(acao)) {
                        matriz.set(new float[]{
                                -1, 0, 0, 0, 255, 0, -1, 0, 0, 255,
                                0, 0, -1, 0, 255, 0, 0, 0, 1, 0});
                    } else if ("contraste_mais".equals(acao)
                            || "contraste_menos".equals(acao)) {
                        float f = "contraste_mais".equals(acao) ? 1.12f : 0.9f;
                        float t = (1 - f) * 127.5f;
                        matriz.set(new float[]{
                                f, 0, 0, 0, t, 0, f, 0, 0, t,
                                0, 0, f, 0, t, 0, 0, 0, 1, 0});
                    } else {
                        float desloc = "clara".equals(acao) ? 18f : -18f;
                        matriz.set(new float[]{
                                1, 0, 0, 0, desloc, 0, 1, 0, 0, desloc,
                                0, 0, 1, 0, desloc, 0, 0, 0, 1, 0});
                    }
                    return comMatriz(origem, matriz);
                }
            }
        } catch (Exception e) {
            return null;
        }
    }

    private void aplicarEdicaoFoto(String acao) {
        Bitmap nova = aplicarEdicao(fotoEditando, acao);
        if (nova != null) {
            guardarDesfazer();
            fotoEditando = nova;
            fotoBaseAjustes = nova;
            zerarDeslizadores();
            if (fotoEditorPreview != null) fotoEditorPreview.setImageBitmap(nova);
            Toast.makeText(this, "Pronto, senhor.", Toast.LENGTH_SHORT).show();
        }
    }

    private void salvarFotoEditada() {
        if (fotoEditando == null) return;
        String nome = "vivi-" + System.currentTimeMillis() + ".jpg";
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues valores = new ContentValues();
                valores.put(MediaStore.Images.Media.DISPLAY_NAME, nome);
                valores.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                valores.put(MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/Vivi");
                valores.put(MediaStore.Images.Media.IS_PENDING, 1);
                Uri destino = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores);
                if (destino == null) throw new Exception("sem destino");
                OutputStream saida = getContentResolver().openOutputStream(destino);
                fotoEditando.compress(Bitmap.CompressFormat.JPEG, 92, saida);
                saida.close();
                valores.clear();
                valores.put(MediaStore.Images.Media.IS_PENDING, 0);
                getContentResolver().update(destino, valores, null, null);
            } else {
                java.io.File pasta = new java.io.File(
                        getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Vivi");
                pasta.mkdirs();
                java.io.File arquivo = new java.io.File(pasta, nome);
                OutputStream saida = new java.io.FileOutputStream(arquivo);
                fotoEditando.compress(Bitmap.CompressFormat.JPEG, 92, saida);
                saida.close();
            }
            Toast.makeText(this, "Cópia salva na galeria, senhor. "
                    + "A original ficou intacta.", Toast.LENGTH_LONG).show();
            mostrarTela("chat");
            adicionarMensagem(false, "Pronto, senhor, salvei a cópia editada "
                    + "na galeria. A foto original não foi apagada.");
        } catch (Exception e) {
            Toast.makeText(this, "Não consegui salvar a cópia, senhor.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String codificar(String q) {
        try { return URLEncoder.encode(q, "UTF-8"); }
        catch (UnsupportedEncodingException e) { return q.replace(" ", "+"); }
    }

    private String limparBusca(String t, String onde) {
        String q = t.replace("procura no " + onde, " ")
                .replace("pesquisa no " + onde, " ")
                .replace("busca no " + onde, " ")
                .replace("no " + onde, " ")
                .replace(onde, " ");
        q = q.replaceFirst("^(pesquisa|pesquisar|procura|procurar|busca|buscar|toca|coloca)\\s+", "");
        q = q.replaceFirst("^(por|pra mim|para mim)\\s+", "");
        return q.trim().replaceAll("\\s+", " ");
    }

    private String abrirAjuste(String acao, String nome) {
        try {
            startActivity(new Intent(acao));
            return "Pronto, senhor, abri as configurações de " + nome + ".";
        } catch (Exception e) {
            return "Não consegui abrir as configurações de " + nome + ", senhor.";
        }
    }

    private String lanterna(boolean ligar) {
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            if (cm == null) return "Não achei a lanterna deste celular, senhor.";
            for (String id : cm.getCameraIdList()) {
                Boolean temFlash = cm.getCameraCharacteristics(id)
                        .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (temFlash != null && temFlash) {
                    cm.setTorchMode(id, ligar);
                    prefs().edit().putBoolean("lanterna_ligada", ligar).apply();
                    return ligar ? "Pronto, senhor, liguei a lanterna."
                            : "Pronto, senhor, desliguei a lanterna.";
                }
            }
            return "Este celular não mostrou lanterna para o aplicativo, senhor.";
        } catch (Exception e) {
            return "Não consegui mexer na lanterna, senhor. "
                    + "Ela pode estar em uso pela câmera.";
        }
    }

    private String nivelBateria() {
        try {
            Intent b = registerReceiver(null,
                    new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (b != null) {
                int nivel = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int escala = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int estado = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                if (nivel >= 0 && escala > 0) {
                    int pct = Math.round(nivel * 100f / escala);
                    boolean carregando = estado == BatteryManager.BATTERY_STATUS_CHARGING
                            || estado == BatteryManager.BATTERY_STATUS_FULL;
                    return "A bateria está em " + pct + "%"
                            + (carregando ? " e carregando" : "") + ", senhor.";
                }
            }
        } catch (Exception ignored) {}
        return "Não consegui ler a bateria agora, senhor.";
    }

    private int numeroPalavra(String w) {
        switch (w) {
            case "um": case "uma": return 1;
            case "dois": case "duas": return 2;
            case "tres": return 3;
            case "quatro": return 4;
            case "cinco": return 5;
            case "seis": return 6;
            case "sete": return 7;
            case "oito": return 8;
            case "nove": return 9;
            case "dez": return 10;
            case "onze": return 11;
            case "doze": return 12;
            case "quinze": return 15;
            case "vinte": return 20;
            case "trinta": return 30;
            case "quarenta": return 40;
            case "cinquenta": return 50;
            case "sessenta": return 60;
            default:
                try { return Integer.parseInt(w); } catch (Exception e) { return -1; }
        }
    }

    /** Lê a hora falada: "7", "6 e meia", "6:30", "sete da noite". */
    private int[] lerHora(String t) {
        if (t.contains("meio dia") || t.contains("meio-dia")) return new int[]{12, 0};
        if (t.contains("meia noite") || t.contains("meia-noite")) return new int[]{0, 0};
        Matcher hm = Pattern.compile("(\\d{1,2})\\s*[:h]\\s*(\\d{2})").matcher(t);
        int hora = -1, minuto = 0;
        if (hm.find()) {
            hora = Integer.parseInt(hm.group(1));
            minuto = Integer.parseInt(hm.group(2));
        } else {
            Matcher m = Pattern.compile(
                    "(?:as|às|para as|pra as)\\s+(\\d{1,2}|um|uma|dois|duas|tres|quatro|cinco|seis|sete|oito|nove|dez|onze|doze)"
                            + "(?:\\s*(?:horas|hora))?(?:\\s+e\\s+(meia|quinze|trinta|quarenta e cinco|\\d{1,2}))?")
                    .matcher(t);
            if (m.find()) {
                hora = numeroPalavra(m.group(1));
                String min = m.group(2);
                if (min != null) {
                    if (min.equals("meia")) minuto = 30;
                    else if (min.equals("quarenta e cinco")) minuto = 45;
                    else minuto = Math.max(0, numeroPalavra(min));
                }
            }
        }
        if (hora < 0 || hora > 23 || minuto > 59) return null;
        if ((t.contains("da noite") || t.contains("da tarde")) && hora < 12) hora += 12;
        if (t.contains("da manha") && hora == 12) hora = 0;
        return new int[]{hora, minuto};
    }

    private String horaTexto(int h, int m) {
        return String.format(Locale.ROOT, "%d:%02d", h, m);
    }

    private String criarAlarme(String t) {
        int[] hora = lerHora(t);
        if (hora == null) {
            return "Para que horas, senhor? Fale por exemplo: alarme às 7 da manhã.";
        }
        try {
            Intent i = new Intent(AlarmClock.ACTION_SET_ALARM);
            i.putExtra(AlarmClock.EXTRA_HOUR, hora[0]);
            i.putExtra(AlarmClock.EXTRA_MINUTES, hora[1]);
            i.putExtra(AlarmClock.EXTRA_MESSAGE, "Vivi");
            i.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
            startActivity(i);
            return "Pronto, senhor, criei o alarme para as "
                    + horaTexto(hora[0], hora[1]) + ".";
        } catch (Exception e) {
            return "Não consegui criar o alarme, senhor. "
                    + "O relógio do celular não aceitou o pedido.";
        }
    }

    private String criarLembrete(String original, String t) {
        long quando = -1;
        String quandoTexto = "";
        Matcher rel = Pattern.compile(
                "daqui a\\s+(\\d+|um|uma|dois|duas|tres|quatro|cinco|seis|sete|oito|nove|dez|quinze|vinte|trinta|quarenta|cinquenta|sessenta)"
                        + "\\s*(minutos|minuto|horas|hora)").matcher(t);
        if (rel.find()) {
            int n = numeroPalavra(rel.group(1));
            if (n <= 0) n = 1;
            boolean horas = rel.group(2).startsWith("hora");
            quando = System.currentTimeMillis()
                    + n * (horas ? 3600000L : 60000L);
            quandoTexto = "daqui a " + n + (horas ? " hora(s)" : " minuto(s)");
        } else {
            int[] hora = lerHora(t);
            if (hora == null) {
                return "Para quando, senhor? Fale por exemplo: me lembra daqui "
                        + "a 10 minutos de beber água, ou amanhã às 9.";
            }
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hora[0]);
            cal.set(Calendar.MINUTE, hora[1]);
            cal.set(Calendar.SECOND, 0);
            if (t.contains("amanha") || cal.getTimeInMillis() <= System.currentTimeMillis()) {
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
            quando = cal.getTimeInMillis();
            quandoTexto = new SimpleDateFormat("dd/MM 'às' HH:mm",
                    Locale.forLanguageTag("pt-BR")).format(new Date(quando));
        }
        String texto = extrairTextoLembrete(original, t);
        try {
            Intent i = new Intent(this, LembreteReceiver.class);
            i.putExtra("texto", texto);
            int codigo = (int) (quando & 0x7fffffff);
            PendingIntent pi = PendingIntent.getBroadcast(this, codigo, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am == null) throw new Exception("sem AlarmManager");
            Intent abrir = new Intent(this, MainActivity.class);
            PendingIntent mostrar = PendingIntent.getActivity(this, codigo, abrir,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            try {
                if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP, quando, pi);
                } else {
                    am.setAlarmClock(
                            new AlarmManager.AlarmClockInfo(quando, mostrar), pi);
                }
            } catch (Exception e) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi);
            }
            JSONArray lista = lerArray("lembretes_v8");
            JSONObject o = new JSONObject();
            o.put("quando", quando);
            o.put("texto", texto);
            lista.put(o);
            prefs().edit().putString("lembretes_v8", lista.toString()).apply();
            return "Pronto, senhor, vou lembrar " + quandoTexto + ": " + texto
                    + ". O aviso chega por notificação.";
        } catch (Exception e) {
            return "Não consegui guardar o lembrete, senhor.";
        }
    }

    private String extrairTextoLembrete(String original, String t) {
        // Texto depois de "de " que vem após o tempo, ou depois de dois pontos.
        String[] marcas = {"minutos de ", "minuto de ", "horas de ", "hora de ",
                "lembra de ", "lembre de ", ": "};
        String baixo = original.toLowerCase(Locale.ROOT);
        for (String marca : marcas) {
            int i = baixo.indexOf(marca);
            if (i >= 0) {
                String resto = original.substring(i + marca.length()).trim();
                if (!resto.isEmpty()) return resto;
            }
        }
        return "Lembrete que o senhor pediu";
    }

    private String semPermissao(String nome, String permissao) {
        requestPermissions(new String[]{permissao}, 21);
        return "Para isso eu preciso da permissão de " + nome + ", senhor. "
                + "Toque em Permitir na tela que abriu, ou no toque longo na foto, "
                + "em Permissões. Se negar, o resto continua funcionando.";
    }

    /** Acha contato pelo nome falado. Retorna {nome, número} ou null. */
    private String[] buscarContato(String nomeFalado) {
        String alvo = normalizar(nomeFalado).trim();
        if (alvo.isEmpty()) return null;
        Cursor c = null;
        try {
            c = getContentResolver().query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                            ContactsContract.CommonDataKinds.Phone.NUMBER},
                    null, null, null);
            if (c == null) return null;
            String[] parcial = null;
            while (c.moveToNext()) {
                String nome = c.getString(0);
                String numero = c.getString(1);
                if (nome == null || numero == null) continue;
                String n = normalizar(nome);
                if (n.equals(alvo)) return new String[]{nome, numero};
                if (parcial == null && (n.contains(alvo) || alvo.contains(n)
                        || n.startsWith(alvo.split(" ")[0]))) {
                    parcial = new String[]{nome, numero};
                }
            }
            return parcial;
        } catch (Exception e) {
            return null;
        } finally {
            if (c != null) c.close();
        }
    }

    private String nomeDepoisDePara(String original, String t) {
        String[] marcas = {"liga para ", "ligar para ", "liga pro ", "liga pra ",
                "telefona para ", "mensagem para ", "mensagem pro ",
                "mensagem pra ", "whatsapp para ", "sms para "};
        String baixo = original.toLowerCase(Locale.ROOT);
        for (String marca : marcas) {
            int i = baixo.indexOf(marca);
            if (i >= 0) {
                String resto = original.substring(i + marca.length()).trim();
                for (String corte : new String[]{" dizendo", " falando",
                        " escrevendo", ":", " no whatsapp", " por sms"}) {
                    int j = resto.toLowerCase(Locale.ROOT).indexOf(corte);
                    if (j > 0) resto = resto.substring(0, j).trim();
                }
                return resto;
            }
        }
        return "";
    }

    private String prepararLigacao(String original, String t) {
        String digitos = t.replaceAll("\\D", "");
        try {
            if (digitos.length() >= 8) {
                startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + digitos)));
                return "Pronto, senhor, abri o discador com o número. "
                        + "Quem aperta para ligar é o senhor.";
            }
            String nome = nomeDepoisDePara(original, t);
            if (!nome.isEmpty()) {
                if (!temPermissao(Manifest.permission.READ_CONTACTS)) {
                    return semPermissao("contatos",
                            Manifest.permission.READ_CONTACTS);
                }
                String[] contato = buscarContato(nome);
                if (contato != null) {
                    startActivity(new Intent(Intent.ACTION_DIAL,
                            Uri.parse("tel:" + contato[1].replaceAll("[^0-9+]", ""))));
                    return "Pronto, senhor, achei " + contato[0]
                            + " nos contatos e abri o discador com o número. "
                            + "Quem aperta para ligar é o senhor.";
                }
                startActivity(new Intent(Intent.ACTION_DIAL));
                return "Não achei “" + nome + "” nos contatos, senhor. "
                        + "Abri o discador para o senhor escolher.";
            }
            startActivity(new Intent(Intent.ACTION_DIAL));
            return "Abri o discador, senhor. Escolha o contato e confirme a ligação.";
        } catch (Exception e) {
            return "Não consegui abrir o discador, senhor.";
        }
    }

    private String prepararMensagem(String original, String t) {
        String texto = "";
        String baixo = original.toLowerCase(Locale.ROOT);
        for (String marca : new String[]{"dizendo ", "falando ", "escrevendo ", ": "}) {
            int i = baixo.indexOf(marca);
            if (i >= 0) { texto = original.substring(i + marca.length()).trim(); break; }
        }
        String nome = nomeDepoisDePara(original, t);
        String[] contato = null;
        if (!nome.isEmpty() && temPermissao(Manifest.permission.READ_CONTACTS)) {
            contato = buscarContato(nome);
        }
        try {
            if (t.contains("sms")) {
                String destino = contato != null
                        ? "smsto:" + contato[1].replaceAll("[^0-9+]", "") : "smsto:";
                Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse(destino));
                if (!texto.isEmpty()) i.putExtra("sms_body", texto);
                startActivity(i);
                return contato != null
                        ? "Pronto, senhor, abri o SMS para " + contato[0]
                                + " com o texto pronto. Quem envia é o senhor."
                        : "Pronto, senhor, abri o SMS com o texto pronto. "
                                + "Escolha quem recebe e envie.";
            }
            if (contato != null) {
                String numero = contato[1].replaceAll("\\D", "");
                if (numero.length() <= 11) numero = "55" + numero;
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
                        "https://wa.me/" + numero + "?text="
                                + codificar(texto.isEmpty() ? "Oi" : texto))));
                return "Pronto, senhor, abri o WhatsApp de " + contato[0]
                        + " com a mensagem pronta. Quem envia é o senhor.";
            }
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.setPackage("com.whatsapp");
            i.putExtra(Intent.EXTRA_TEXT, texto.isEmpty() ? "Oi" : texto);
            startActivity(i);
            return "Pronto, senhor, abri o WhatsApp com a mensagem pronta. "
                    + "Escolha quem recebe e envie — eu não envio sozinha."
                    + (!nome.isEmpty()
                            && !temPermissao(Manifest.permission.READ_CONTACTS)
                            ? " Com a permissão de contatos, no toque longo na foto, "
                                    + "eu acho a pessoa pelo nome." : "");
        } catch (Exception e) {
            return "Não consegui abrir para preparar a mensagem, senhor.";
        }
    }

    private String agendaHoje() {
        if (!temPermissao(Manifest.permission.READ_CALENDAR)) {
            return semPermissao("calendário (ler)",
                    Manifest.permission.READ_CALENDAR);
        }
        Calendar inicio = Calendar.getInstance();
        inicio.set(Calendar.HOUR_OF_DAY, 0);
        inicio.set(Calendar.MINUTE, 0);
        inicio.set(Calendar.SECOND, 0);
        long de = inicio.getTimeInMillis();
        long ate = de + 24 * 3600000L;
        Cursor c = null;
        try {
            Uri uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                    .appendPath(String.valueOf(de))
                    .appendPath(String.valueOf(ate)).build();
            c = getContentResolver().query(uri,
                    new String[]{CalendarContract.Instances.TITLE,
                            CalendarContract.Instances.BEGIN,
                            CalendarContract.Instances.ALL_DAY},
                    null, null, CalendarContract.Instances.BEGIN + " ASC");
            if (c == null || c.getCount() == 0) {
                return "Hoje o senhor não tem compromisso no calendário, senhor.";
            }
            StringBuilder sb = new StringBuilder("Hoje o senhor tem:");
            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm",
                    Locale.forLanguageTag("pt-BR"));
            int n = 0;
            while (c.moveToNext() && n < 10) {
                String titulo = c.getString(0);
                long comeco = c.getLong(1);
                boolean diaTodo = c.getInt(2) == 1;
                sb.append("\n• ");
                if (!diaTodo) sb.append(fmt.format(new Date(comeco))).append(" — ");
                sb.append(titulo == null ? "compromisso sem nome" : titulo);
                n++;
            }
            return sb.toString();
        } catch (Exception e) {
            return "Não consegui ler o calendário, senhor.";
        } finally {
            if (c != null) c.close();
        }
    }

    private String criarEvento(String original, String t) {
        int[] hora = lerHora(t);
        if (hora == null) {
            return "Para que horas, senhor? Fale por exemplo: marca "
                    + "compromisso amanhã às 9 dentista.";
        }
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hora[0]);
        cal.set(Calendar.MINUTE, hora[1]);
        cal.set(Calendar.SECOND, 0);
        if (t.contains("amanha") || cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        String titulo = original;
        for (String marca : new String[]{"compromisso", "evento", "reuniao"}) {
            int i = normalizar(original).indexOf(marca);
            if (i >= 0) {
                String resto = original.substring(
                        Math.min(original.length(), i + marca.length())).trim();
                resto = resto.replaceAll("(?i)^(amanhã|amanha|hoje)\\s+", "")
                        .replaceAll("(?i)^(às|as|para as)\\s+\\d{1,2}(:\\d{2})?\\s*", "")
                        .trim();
                if (!resto.isEmpty()) titulo = resto;
                break;
            }
        }
        String quando = new SimpleDateFormat("dd/MM 'às' HH:mm",
                Locale.forLanguageTag("pt-BR")).format(cal.getTime());
        if (temPermissao(Manifest.permission.WRITE_CALENDAR)) {
            Cursor calCursor = null;
            try {
                calCursor = getContentResolver().query(
                        CalendarContract.Calendars.CONTENT_URI,
                        new String[]{CalendarContract.Calendars._ID},
                        CalendarContract.Calendars.VISIBLE + " = 1", null, null);
                if (calCursor != null && calCursor.moveToFirst()) {
                    ContentValues valores = new ContentValues();
                    valores.put(CalendarContract.Events.CALENDAR_ID,
                            calCursor.getLong(0));
                    valores.put(CalendarContract.Events.TITLE, titulo);
                    valores.put(CalendarContract.Events.DTSTART,
                            cal.getTimeInMillis());
                    valores.put(CalendarContract.Events.DTEND,
                            cal.getTimeInMillis() + 3600000L);
                    valores.put(CalendarContract.Events.EVENT_TIMEZONE,
                            java.util.TimeZone.getDefault().getID());
                    Uri feito = getContentResolver().insert(
                            CalendarContract.Events.CONTENT_URI, valores);
                    if (feito != null) {
                        return "Pronto, senhor, guardei no calendário: "
                                + titulo + ", " + quando + ".";
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (calCursor != null) calCursor.close();
            }
        }
        try {
            Intent i = new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.Events.TITLE, titulo)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME,
                            cal.getTimeInMillis())
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME,
                            cal.getTimeInMillis() + 3600000L);
            startActivity(i);
            return "Abri o calendário com o compromisso pronto, senhor: "
                    + titulo + ", " + quando + ". Toque em salvar."
                    + (!temPermissao(Manifest.permission.WRITE_CALENDAR)
                            ? " Com a permissão de calendário (criar), nos três "
                                    + "pontinhos, eu guardo direto." : "");
        } catch (Exception e) {
            return "Não consegui abrir o calendário, senhor.";
        }
    }

    private String ondeEstou() {
        if (!temPermissao(Manifest.permission.ACCESS_FINE_LOCATION)
                && !temPermissao(Manifest.permission.ACCESS_COARSE_LOCATION)) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, 21);
            return "Para isso eu preciso da permissão de localização, senhor. "
                    + "Toque em Permitir na tela que abriu, ou nos três "
                    + "pontinhos, em Permissões. Se negar, o resto continua "
                    + "funcionando.";
        }
        try {
            LocationManager lm = (LocationManager)
                    getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return "Não consegui pegar a localização, senhor.";
            Location melhor = null;
            for (String provedor : new String[]{
                    LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                try {
                    Location loc = lm.getLastKnownLocation(provedor);
                    if (loc != null && (melhor == null
                            || loc.getTime() > melhor.getTime())) melhor = loc;
                } catch (Exception ignored) {}
            }
            if (melhor != null
                    && System.currentTimeMillis() - melhor.getTime() < 10 * 60000L) {
                mostrarLocalizacao(melhor);
                return "Achei, senhor. Abri o mapa no seu lugar.";
            }
            String provedor = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? LocationManager.GPS_PROVIDER
                    : LocationManager.NETWORK_PROVIDER;
            lm.requestSingleUpdate(provedor, new LocationListener() {
                @Override public void onLocationChanged(Location loc) {
                    mostrarLocalizacao(loc);
                    String msg = "Achei o senhor no mapa, senhor.";
                    adicionarMensagem(false, msg);
                    falarResposta(msg);
                }
                @Override public void onProviderDisabled(String p) {}
                @Override public void onProviderEnabled(String p) {}
                @Override public void onStatusChanged(String p, int st, Bundle e) {}
            }, Looper.getMainLooper());
            return "Procurando onde o senhor está, senhor. Um instante…";
        } catch (Exception e) {
            return "Não consegui pegar a localização, senhor. "
                    + "Veja se a localização do celular está ligada.";
        }
    }

    private void mostrarLocalizacao(Location loc) {
        try {
            String geo = "geo:" + loc.getLatitude() + "," + loc.getLongitude()
                    + "?q=" + loc.getLatitude() + "," + loc.getLongitude()
                    + "(O senhor está aqui)";
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(geo)));
        } catch (Exception ignored) {}
    }

    private String quemMeLigou() {
        if (!temPermissao(Manifest.permission.READ_CALL_LOG)) {
            return semPermissao("registro de chamadas",
                    Manifest.permission.READ_CALL_LOG);
        }
        Cursor c = null;
        try {
            c = getContentResolver().query(CallLog.Calls.CONTENT_URI,
                    new String[]{CallLog.Calls.CACHED_NAME, CallLog.Calls.NUMBER,
                            CallLog.Calls.TYPE, CallLog.Calls.DATE},
                    null, null, CallLog.Calls.DATE + " DESC");
            if (c == null || c.getCount() == 0) {
                return "Não tem chamada no registro, senhor.";
            }
            StringBuilder sb = new StringBuilder("Últimas chamadas, senhor:");
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm",
                    Locale.forLanguageTag("pt-BR"));
            int n = 0;
            while (c.moveToNext() && n < 5) {
                String nome = c.getString(0);
                String numero = c.getString(1);
                int tipo = c.getInt(2);
                long quando = c.getLong(3);
                String tipoTexto = tipo == CallLog.Calls.INCOMING_TYPE ? "recebida"
                        : tipo == CallLog.Calls.OUTGOING_TYPE ? "feita"
                        : tipo == CallLog.Calls.MISSED_TYPE ? "perdida" : "chamada";
                sb.append("\n• ").append(fmt.format(new Date(quando)))
                        .append(" — ").append(tipoTexto).append(": ")
                        .append(nome != null && !nome.isEmpty() ? nome : numero);
                n++;
            }
            return sb.toString();
        } catch (Exception e) {
            return "Não consegui ler o registro de chamadas, senhor.";
        } finally {
            if (c != null) c.close();
        }
    }

    private String ultimaFoto() {
        if (!temPermissao(permissaoMidia(false))) {
            return semPermissao("fotos", permissaoMidia(false));
        }
        Cursor c = null;
        try {
            c = getContentResolver().query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Images.Media._ID},
                    null, null, MediaStore.Images.Media.DATE_ADDED + " DESC");
            if (c == null || !c.moveToFirst()) {
                return "Não achei foto na galeria, senhor.";
            }
            Uri foto = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI, c.getLong(0));
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(foto, "image/*");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(i);
            return "Pronto, senhor, abri sua última foto.";
        } catch (Exception e) {
            return "Não consegui abrir a última foto, senhor.";
        } finally {
            if (c != null) c.close();
        }
    }

    private String contarMidia(boolean video) {
        if (!temPermissao(permissaoMidia(video))) {
            return semPermissao(video ? "vídeos" : "fotos", permissaoMidia(video));
        }
        Cursor c = null;
        try {
            c = getContentResolver().query(video
                            ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                            : MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    new String[]{"_id"}, null, null, null);
            int n = c == null ? 0 : c.getCount();
            return "O senhor tem " + n + (video ? " vídeos" : " fotos")
                    + " na galeria, senhor.";
        } catch (Exception e) {
            return "Não consegui contar, senhor.";
        } finally {
            if (c != null) c.close();
        }
    }

    private String tentarAbrirApp(String t) {
        String[][] apps = {
                {"whatsapp", "com.whatsapp", "WhatsApp"},
                {"youtube", "com.google.android.youtube", "YouTube"},
                {"drive", "com.google.android.apps.docs", "Drive"},
                {"wi-fi", "com.eduardo.androidapp", "Wi-Fi"},
                {"wifi", "com.eduardo.androidapp", "Wi-Fi"},
                {" ip", "com.eduardo.trocarip", "IP"},
                {"chrome", "com.android.chrome", "Chrome"},
                {"facebook", "com.facebook.katana", "Facebook"},
                {"instagram", "com.instagram.android", "Instagram"},
                {"telegram", "org.telegram.messenger", "Telegram"},
                {"play store", "com.android.vending", "Play Store"},
                {"gmail", "com.google.android.gm", "Gmail"},
                {"tiktok", "com.zhiliaoapp.musically", "TikTok"},
                {"mapas", "com.google.android.apps.maps", "Mapas"},
                {"spotify", "com.spotify.music", "Spotify"},
                {"netflix", "com.netflix.mediaclient", "Netflix"},
                {"fotos", "com.google.android.apps.photos", "Fotos"},
                {"galeria", "com.sec.android.gallery3d", "Galeria"},
                {"calendario", "com.google.android.calendar", "Calendário"},
                {"relogio", "com.sec.android.app.clockpackage", "Relógio"},
                {"mensagens", "com.google.android.apps.messaging", "Mensagens"},
                {"contatos", "com.samsung.android.contacts", "Contatos"},
                {"telefone", "com.samsung.android.dialer", "Telefone"},
                {"arquivos", "com.sec.android.app.myfiles", "Arquivos"},
                {"mercado livre", "com.mercadolibre", "Mercado Livre"},
                {"shopee", "com.shopee.br", "Shopee"},
                {"ifood", "br.com.ifood", "iFood"},
                {"uber", "com.ubercab", "Uber"},
                {"calculadora", "com.sec.android.app.popupcalculator", "Calculadora"},
                {"tradutor", "com.google.android.apps.translate", "Tradutor"},
        };
        if (t.contains("camera")) {
            try {
                startActivity(new Intent(MediaStore.ACTION_IMAGE_CAPTURE));
                return "Pronto, senhor, abri a câmera.";
            } catch (Exception e) { return "Não consegui abrir a câmera, senhor."; }
        }
        if (t.contains("configurac")) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
                return "Pronto, senhor, abri as configurações.";
            } catch (Exception e) { return "Não consegui abrir as configurações, senhor."; }
        }
        for (String[] app : apps) {
            if (t.contains(app[0])) {
                Intent i = getPackageManager().getLaunchIntentForPackage(app[1]);
                if (i != null) {
                    startActivity(i);
                    return "Pronto, senhor, abri o " + app[2] + ".";
                }
                return "Não achei o " + app[2] + " instalado neste celular, senhor.";
            }
        }
        return null;
    }

    private String normalizar(String s) {
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").trim();
    }

    // ---------- Avatar interativo ----------
    private void iniciarRespiracaoAvatar() {
        if (avatarFoto == null) return;
        // Respiração/balanço leve da foto inteira, sem deformar o rosto.
        avatarRespiracao = ObjectAnimator.ofPropertyValuesHolder(avatarFoto,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1.0f, 1.008f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1.0f, 1.008f),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, -dp(2)),
                PropertyValuesHolder.ofFloat(View.ROTATION, -0.25f, 0.25f));
        avatarRespiracao.setDuration(3200);
        avatarRespiracao.setRepeatMode(ObjectAnimator.REVERSE);
        avatarRespiracao.setRepeatCount(ObjectAnimator.INFINITE);
        avatarRespiracao.start();
        agendarPiscada();
    }

    private void agendarPiscada() {
        avatarHandler.removeCallbacks(piscadaAvatar);
        avatarHandler.postDelayed(piscadaAvatar, 4200);
    }

    private void mostrarExpressao(String nome, String emoji, String frase, boolean falar) {
        if (avatarExpressao != null) avatarExpressao.setText(emoji + " " + nome);
        if (avatarFala != null) avatarFala.setText(frase);
        pulsarAvatar(nome.equals("Surpresa") ? -2.2f : 1.4f);
        if (falar) falarResposta(frase);
    }

    private void pulsarAvatar(float inclinacao) {
        if (avatarFoto == null || avatarReagindo) return;
        avatarReagindo = true;
        if (avatarRespiracao != null) avatarRespiracao.pause();
        avatarFoto.animate()
                .rotation(inclinacao)
                .scaleX(1.04f).scaleY(1.04f)
                .setDuration(220)
                .withEndAction(() -> avatarFoto.animate()
                        .rotation(0f).scaleX(1.0f).scaleY(1.0f)
                        .setDuration(320)
                        .withEndAction(() -> {
                            avatarReagindo = false;
                            if (avatarRespiracao != null) avatarRespiracao.resume();
                        }).start())
                .start();
    }

    private void vibrarLeve() {
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null) return;
            if (Build.VERSION.SDK_INT >= 26) {
                v.vibrate(VibrationEffect.createOneShot(35,
                        VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                v.vibrate(35);
            }
        } catch (Exception ignored) {}
    }

    private String proximaFrase(String regiao, String[] frases) {
        int n = toquesPorRegiao.containsKey(regiao) ? toquesPorRegiao.get(regiao) : 0;
        toquesPorRegiao.put(regiao, n + 1);
        return frases[n % frases.length];
    }

    private void reagirAoToque(float x, float y) {
        // Regiões aproximadas da foto (x/y de 0 a 1). Lado é o lado da tela.
        String regiao;
        String expressao;
        String emoji;
        String[] frases;
        if (y < 0.17f) {
            regiao = "cabeca"; expressao = "Feliz"; emoji = "😊";
            frases = new String[]{
                    "Carinho na cabeça, senhor. Gostei.",
                    "Meu cabelo agradece, senhor.",
                    "Assim eu fico calma, senhor."};
        } else if (y < 0.33f && x > 0.28f && x < 0.72f) {
            regiao = "rosto"; expressao = "Surpresa"; emoji = "😮";
            frases = new String[]{
                    "Oh! Tocou no meu rosto, senhor.",
                    "Estou olhando para o senhor.",
                    "Com carinho, senhor. Estou aqui."};
        } else if (y > 0.40f && y < 0.60f && (x < 0.38f || x > 0.62f)) {
            regiao = x < 0.5f ? "mao_esquerda_tela" : "mao_direita_tela";
            expressao = "Feliz"; emoji = "😊";
            frases = new String[]{
                    "Segurou minha mão, senhor. Estou aqui.",
                    "Mão dada, senhor. Vamos juntos.",
                    "Senti seu toque na mão, senhor."};
        } else if (x < 0.24f || x > 0.76f) {
            regiao = x < 0.5f ? "braco_esquerdo_tela" : "braco_direito_tela";
            expressao = "Calma"; emoji = "😌";
            frases = new String[]{
                    "Tocou no meu braço, senhor. À disposição.",
                    "Estou firme aqui, senhor.",
                    "Pode chamar, senhor. Eu respondo."};
        } else {
            regiao = "geral"; expressao = "Calma"; emoji = "😌";
            frases = new String[]{
                    "Estou aqui, senhor. Com respeito e carinho.",
                    "À disposição, senhor.",
                    "Pode falar comigo, senhor."};
        }
        vibrarLeve();
        mostrarExpressao(expressao, emoji, proximaFrase(regiao, frases), true);
    }

    private void reagirExpressaoAoTexto(String original) {
        String t = normalizar(original);
        if (t.contains("triste") || t.contains("chorando") || t.contains("mal hoje")) {
            mostrarExpressao("Calma", "😌",
                    "Fica calmo, senhor. Estou aqui com o senhor.", false);
        } else if (t.contains("feliz") || t.contains("alegre") || t.contains("perfeito")
                || t.contains("gostei")) {
            mostrarExpressao("Feliz", "😊", "Que bom, senhor. Fico feliz também.", false);
        } else if (t.contains("obrigado") || t.contains("valeu")) {
            mostrarExpressao("Feliz", "😊", "Por nada, senhor.", false);
        } else if (t.contains("tchau") || t.contains("ate mais")) {
            mostrarExpressao("Calma", "😌", "Até mais, senhor.", false);
        } else if (t.matches(".*\\b(oi|ola|bom dia|boa tarde|boa noite)\\b.*")) {
            mostrarExpressao("Feliz", "😊", "À disposição, senhor.", false);
        } else if (t.contains("?") || t.startsWith("como") || t.startsWith("por que")
                || t.startsWith("porque") || t.startsWith("o que")) {
            mostrarExpressao("Pensando", "🤔", "Deixa eu pensar, senhor.", false);
        }
    }

    // ---------- Memória (tela) ----------
    private void carregarMemoria() {
        if (areaMemoria == null) return;
        areaMemoria.removeAllViews();
        JSONArray m = memoriaAtiva();
        if (m.length() == 0) {
            areaMemoria.addView(texto("Nada guardado ainda na memória da "
                    + nomeAtiva() + ".", 16, Color.GRAY, false));
            return;
        }
        for (int i = 0; i < m.length(); i++) {
            final int idx = i;
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            TextView item = texto("• " + m.optString(i), 17, Color.WHITE, false);
            linha.addView(item, new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button apagar = botaoPequeno("Apagar");
            apagar.setTextSize(15);
            apagar.setOnClickListener(v -> confirmar("Apagar da memória?",
                    "Apagar este item da memória da " + nomeAtiva() + "?",
                    () -> {
                        JSONArray atual = memoriaAtiva();
                        if (idx < atual.length()) atual.remove(idx);
                        salvarMemoriaAtiva(atual);
                        carregarMemoria();
                    }));
            linha.addView(apagar, new LinearLayout.LayoutParams(dp(96), dp(52)));
            areaMemoria.addView(linha);
        }
    }

    // ---------- Voz do chat ----------
    private void iniciarTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(Locale.forLanguageTag("pt-BR"));
                ttsPronto = r != TextToSpeech.LANG_MISSING_DATA
                        && r != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void falarResposta(String txt) {
        if (prefs().getBoolean(KEY_FALA_AUTO, true)) falar(txt);
    }

    private void pararAnimacaoBoca() {
        falandoAgora = false;
        avatarHandler.removeCallbacks(animarBoca);
        if (avatarBoca != null) {
            avatarBoca.animate().cancel();
            avatarBoca.setScaleY(1f);
            avatarBoca.setVisibility(View.INVISIBLE);
        }
    }

    private void falar(String txt) {
        if (tts != null && ttsPronto) {
            falandoAgora = true;
            if (avatarBoca != null) {
                avatarBoca.setVisibility(View.VISIBLE);
                avatarHandler.removeCallbacks(animarBoca);
                avatarHandler.post(animarBoca);
            }
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onError(String id) {
                    runOnUiThread(() -> pararAnimacaoBoca());
                }
                @Override public void onDone(String id) {
                    runOnUiThread(() -> pararAnimacaoBoca());
                    if (prefs().getBoolean(KEY_CONTINUA, false) && ultimaPorVoz
                            && "chat".equals(telaAtual) && !ouvindoChat) {
                        runOnUiThread(() -> ouvirChat());
                    }
                }
            });
            tts.speak(txt, TextToSpeech.QUEUE_FLUSH, null, "chat");
        } else {
            pararAnimacaoBoca();
            Toast.makeText(this, "Voz ainda não pronta neste celular.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void ouvirChat() {
        if (ouvindoChat) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            pedirPermissoesELigar();
            return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Reconhecimento de voz não disponível.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        // Pausa a escuta ativa para o microfone ficar livre para o chat.
        ouvindoChat = true;
        comandoRapidoExecutado = false;
        if (botaoMicrofone != null) botaoMicrofone.setText("…");
        stopService(new Intent(this, EscutaService.class));
        if (reconhecedor == null) reconhecedor = SpeechRecognizer.createSpeechRecognizer(this);
        reconhecedor.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle p) {
                if (botaoMicrofone != null) botaoMicrofone.setText("🔴");
            }
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float v) {}
            @Override public void onBufferReceived(byte[] b) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onError(int erro) { fimOuvirChat(null); }
            @Override public void onResults(Bundle resultados) {
                ArrayList<String> lista = resultados.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                fimOuvirChat(lista == null || lista.isEmpty() ? null : lista.get(0));
            }
            @Override public void onPartialResults(Bundle p) {
                if (comandoRapidoExecutado) return;
                ArrayList<String> lista = p.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                if (lista == null || lista.isEmpty()) return;
                String parcial = lista.get(0).trim();
                if (comandoClaroRapido(normalizar(parcial))) {
                    comandoRapidoExecutado = true;
                    try { reconhecedor.stopListening(); } catch (Exception ignored) {}
                    fimOuvirChat(parcial);
                }
            }
            @Override public void onEvent(int tipo, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        try {
            reconhecedor.startListening(i);
        } catch (Exception e) {
            fimOuvirChat(null);
        }
    }

    /** Comando claro reconhecido: executa já no resultado parcial, sem esperar. */
    private boolean comandoClaroRapido(String t) {
        return t.contains("fundo mais claro") || t.contains("fundo mais escuro")
                || t.contains("fundo normal") || t.contains("tema escuro")
                || t.contains("tema claro") || t.contains("botoes menores")
                || t.contains("botoes maiores") || t.contains("letra maior")
                || t.contains("letra menor") || t.contains("tira uma foto")
                || t.contains("tirar uma foto") || t.equals("selfie")
                || t.contains("edita uma foto") || t.contains("edita um video")
                || t.contains("liga a lanterna") || t.contains("desliga a lanterna")
                || t.contains("abre o whatsapp") || t.contains("abre o youtube")
                || t.contains("abre a camera") || t.contains("que horas sao");
    }

    private void fimOuvirChat(String ouvido) {
        if (!ouvindoChat) return;
        ouvindoChat = false;
        if (botaoMicrofone != null) botaoMicrofone.setText("🎤");
        if (Config.ligado(this)) ligar(); // volta a escuta ativa direto
        if (ouvido != null && !ouvido.trim().isEmpty()) {
            responder(ouvido.trim(), true);
        } else {
            Toast.makeText(this, "Não ouvi direito, senhor. Tente de novo.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Escuta ativa / permissões ----------
    private void pedirPermissoesELigar() {
        List<String> faltando = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            faltando.add(Manifest.permission.RECORD_AUDIO);
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            faltando.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (faltando.isEmpty()) ligar();
        else {
            if (estado != null) estado.setText("Preciso da permissão do microfone para escutar.");
            requestPermissions(faltando.toArray(new String[0]), 10);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 21) {
            // Pedir as que faltam: uma por vez, na ordem da fila.
            if (!filaPermissoes.isEmpty()) {
                String proxima = filaPermissoes.remove(0);
                requestPermissions(new String[]{proxima}, 21);
            } else if ("permissoes".equals(telaAtual)) {
                montarPermissoes();
            }
            return;
        }
        if (requestCode != 10) return;
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            ligar();
        } else {
            if (interruptor != null) ajustarInterruptor(true);
            if (estado != null) estado.setText("Sem permissão de microfone, não dá para escutar.");
            if (detalhe != null) detalhe.setText("Feche e abra o aplicativo e permita o microfone.");
        }
    }

    private void ligar() {
        Config.setLigado(this, true);
        Config.agendarVigia(this, Config.VIGIA_INTERVALO_MS);
        try {
            startForegroundService(new Intent(this, EscutaService.class));
        } catch (Exception e) {
            if (estado != null) estado.setText(
                    "O Android não deixou iniciar a escuta agora. Vou tentar de novo.");
            Config.agendarVigia(this, 5000);
            return;
        }
        atualizarEstado();
    }

    private void pedirExcecaoBateria() {
        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (pm != null && pm.isIgnoringBatteryOptimizations(getPackageName())) {
            atualizarEstado();
            return;
        }
        try {
            startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            } catch (Exception ignored) {
                if (bateriaEstado != null) bateriaEstado.setText("Não consegui abrir o ajuste de bateria.");
            }
        }
    }

    private void desligar() {
        Config.setLigado(this, false);
        Config.cancelarVigia(this);
        stopService(new Intent(this, EscutaService.class));
        atualizarEstado();
    }

    private void ajustarInterruptor(boolean ligado) {
        ajustandoInterruptor = true;
        interruptor.setChecked(ligado);
        ajustandoInterruptor = false;
    }

    private void atualizarEstado() {
        boolean ligado = Config.ligado(this);
        if (interruptor != null) ajustarInterruptor(ligado);
        if (estado != null) estado.setText(ligado
                ? "Ativo direto, escutando. Fale: “Vivi”."
                : "Parado por você. Ligue o interruptor para voltar a escutar direto.");
        if (bateriaEstado != null) {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            boolean livre = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
            bateriaEstado.setText(livre
                    ? "Bateria liberada: o Android não deve dormir este aplicativo."
                    : "Bateria ainda não liberada: o Samsung pode dormir este aplicativo.");
        }
        String ouvido = Config.prefs(this).getString(Config.KEY_ULTIMO_OUVIDO, "");
        String disparo = Config.prefs(this).getString(Config.KEY_ULTIMO_DISPARO, "");
        StringBuilder sb = new StringBuilder();
        if (disparo != null && !disparo.isEmpty()) {
            sb.append("Última vez que ouvi a frase: ").append(disparo).append(".");
        }
        if (ouvido != null && !ouvido.isEmpty()) {
            if (sb.length() > 0) sb.append("\n");
            sb.append("Última fala entendida: “").append(ouvido).append("”.");
        }
        if (getIntent() != null
                && getIntent().getBooleanExtra("mostrar_botao_assistente", false)) {
            if (sb.length() > 0) sb.append("\n");
            sb.append("Ouvi você, senhor. Toque no toque longo na foto e em “Falar com a Android de verdade”.");
        }
        if (detalhe != null) detalhe.setText(sb.toString());
    }

    // ---------- Atualização ----------
    private void verificarAtualizacao(boolean avisar) {
        if (avisar && textoVersao != null) textoVersao.setText("Procurando atualização…");
        new Thread(() -> {
            Integer remota = null;
            String nome = null;
            String urlApk = null;
            try {
                HttpURLConnection gh = (HttpURLConnection) new URL(
                        "https://api.github.com/repos/eduardoferr27-design/Vivi-Updates/releases/latest")
                        .openConnection();
                gh.setConnectTimeout(8000);
                gh.setReadTimeout(8000);
                gh.setRequestProperty("Accept", "application/vnd.github+json");
                StringBuilder corpoGh = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        gh.getInputStream(), StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = br.readLine()) != null) corpoGh.append(linha);
                }
                JSONObject rel = new JSONObject(corpoGh.toString());
                String tag = rel.optString("tag_name", "").replace("v", "").trim();
                if (!tag.isEmpty()) {
                    remota = Integer.parseInt(tag.split("\\.")[0]);
                    nome = tag.contains(".") ? tag : tag + ".0";
                }
                JSONArray assets = rel.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.optJSONObject(i);
                        if (a != null && a.optString("name", "").endsWith(".apk")) {
                            urlApk = a.optString("browser_download_url", null);
                        }
                    }
                }
            } catch (Exception ignored) {}
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(Config.URL_VERSAO)
                        .openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                conn.setInstanceFollowRedirects(true);
                StringBuilder corpo = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = br.readLine()) != null) corpo.append(linha);
                }
                Matcher m = Pattern.compile("\"versionCode\"\\s*:\\s*(\\d+)")
                        .matcher(corpo.toString());
                if (m.find()) remota = Integer.parseInt(m.group(1));
                Matcher mn = Pattern.compile("\"versionName\"\\s*:\\s*\"([^\"]+)\"")
                        .matcher(corpo.toString());
                if (mn.find()) nome = mn.group(1);
            } catch (Exception ignored) {}
            Integer finalRemota = remota;
            String finalNome = nome;
            final String finalUrlApk = urlApk;
            runOnUiThread(() -> {
                if (finalRemota != null && finalRemota > Config.VERSION_CODE) {
                    versaoRemota = finalRemota;
                    nomeVersaoRemota = finalNome;
                    urlApkRemota = finalUrlApk;
                    refletirAtualizacaoDisponivel();
                } else {
                    if (itemMenuAtualizar != null) {
                        itemMenuAtualizar.setText(rotuloMenuAtualizar());
                    }
                    if (botaoAtualizar != null) botaoAtualizar.setVisibility(View.GONE);
                    if (textoVersao != null) textoVersao.setText("Versão atual: " + Config.VERSION_NAME
                            + (avisar ? (finalRemota == null
                            ? ". Não deu para conferir agora (sem internet?)."
                            : ". Você já está na versão mais nova.") : ""));
                }
            });
        }).start();
    }

    private File arquivoAtualizacao() {
        File pasta = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (pasta == null) pasta = getFilesDir();
        return new File(pasta, "OlaAndroid-v" + versaoRemota + ".apk");
    }

    /** APK de verdade? Cabeçalho ZIP e arquivos internos do aplicativo.
     *  Se o Drive devolver página HTML em vez do APK, isso reprova. */
    private boolean apkValido(File f) {
        if (f == null || !f.exists() || f.length() < 100000) return false;
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] cab = new byte[4];
            if (in.read(cab) != 4) return false;
            // Assinatura ZIP: PK\x03\x04
            if (cab[0] != 'P' || cab[1] != 'K' || cab[2] != 3 || cab[3] != 4) {
                return false;
            }
        } catch (Exception e) { return false; }
        try (ZipFile zip = new ZipFile(f)) {
            return zip.getEntry("AndroidManifest.xml") != null
                    && zip.getEntry("classes.dex") != null;
        } catch (Exception e) { return false; }
    }

    /** Arquivo já baixado desta versão nova, para não baixar duas vezes.
     *  Arquivo inválido (ex.: HTML do Drive) é apagado e baixa de novo. */
    private File arquivoAtualizacaoBaixado() {
        if (versaoRemota <= Config.VERSION_CODE) return null;
        if (prefs().getInt("atualizacao_baixada_versao", 0) != versaoRemota) return null;
        File f = arquivoAtualizacao();
        if (apkValido(f)) return f;
        if (f.exists()) f.delete();
        prefs().edit().remove("atualizacao_baixada_versao").apply();
        return null;
    }

    private void mostrarStatusAtualizacao(String txt, int progresso) {
        if (statusAtualizacao == null) return;
        statusAtualizacao.setText(txt);
        statusAtualizacao.setVisibility(View.VISIBLE);
        if (progresso >= 0 && progressoAtualizacao != null) {
            progressoAtualizacao.setVisibility(View.VISIBLE);
            progressoAtualizacao.setProgress(progresso);
        }
    }

    /** Um toque só: baixa uma vez (ou reaproveita válido) e abre o instalador. */
    private void baixarEInstalarAtualizacao() {
        if (baixandoAtualizacao) return; // já baixando: não baixa de novo
        File pronto = arquivoAtualizacaoBaixado();
        if (pronto != null) {
            mostrarStatusAtualizacao("Já estava baixado. Abrindo o instalador…", 100);
            abrirInstalador(pronto);
            return;
        }
        if (versaoRemota <= Config.VERSION_CODE) {
            verificarAtualizacao(true);
            return;
        }
        tentativasDownloadAtualizacao = 0;
        iniciarDownloadAtualizacao();
    }

    private void iniciarDownloadAtualizacao() {
        tentativasDownloadAtualizacao++;
        File destino = arquivoAtualizacao();
        if (destino.exists()) destino.delete(); // resto de download que falhou
        try {
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            if (dm == null) throw new Exception("sem DownloadManager");
            DownloadManager.Request pedido = new DownloadManager.Request(
                    Uri.parse(urlApkRemota != null ? urlApkRemota : Config.URL_APK_DOWNLOAD));
            pedido.setTitle("Vivi — atualização");
            pedido.setDescription("Baixando a versão nova uma vez só");
            pedido.setMimeType("application/vnd.android.package-archive");
            pedido.setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE);
            pedido.setDestinationUri(Uri.fromFile(destino));
            downloadAtualizacaoId = dm.enqueue(pedido);
            baixandoAtualizacao = true;
            if (botaoAtualizar != null) {
                botaoAtualizar.setEnabled(false);
                botaoAtualizar.setText("Baixando atualização…");
            }
            mostrarStatusAtualizacao("Baixando atualização… 0%", 0);
            acompanharDownload();
        } catch (Exception e) {
            mostrarStatusAtualizacao("Não consegui começar o download. "
                    + "Confira a internet e toque de novo.", -1);
        }
    }

    private void acompanharDownload() {
        avatarHandler.postDelayed(() -> {
            if (!baixandoAtualizacao) return;
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            if (dm == null) { fimDownload(false); return; }
            Cursor c = null;
            try {
                c = dm.query(new DownloadManager.Query()
                        .setFilterById(downloadAtualizacaoId));
                if (c == null || !c.moveToFirst()) { acompanharDownload(); return; }
                int estadoDl = c.getInt(c.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_STATUS));
                long baixado = c.getLong(c.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                long total = c.getLong(c.getColumnIndexOrThrow(
                        DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                if (estadoDl == DownloadManager.STATUS_SUCCESSFUL) {
                    fimDownload(true);
                } else if (estadoDl == DownloadManager.STATUS_FAILED) {
                    fimDownload(false);
                } else {
                    int pct = total > 0 ? (int) (baixado * 100 / total) : 0;
                    mostrarStatusAtualizacao("Baixando atualização… " + pct + "%", pct);
                    acompanharDownload();
                }
            } catch (Exception e) {
                acompanharDownload();
            } finally {
                if (c != null) c.close();
            }
        }, 500);
    }

    private void fimDownload(boolean ok) {
        baixandoAtualizacao = false;
        if (botaoAtualizar != null) botaoAtualizar.setEnabled(true);
        File f = arquivoAtualizacao();
        if (ok && !apkValido(f)) {
            // Veio página/arquivo errado em vez do APK: apaga e baixa de novo uma vez.
            if (f.exists()) f.delete();
            prefs().edit().remove("atualizacao_baixada_versao").apply();
            if (tentativasDownloadAtualizacao < 2) {
                mostrarStatusAtualizacao("O arquivo veio errado. "
                        + "Apaguei e estou baixando de novo…", 0);
                iniciarDownloadAtualizacao();
                return;
            }
            if (botaoAtualizar != null) botaoAtualizar.setText("Atualizar aplicativo");
            mostrarStatusAtualizacao("A atualização não baixou direito, senhor: "
                    + "veio arquivo errado duas vezes. Confira a internet e toque "
                    + "em Atualizar de novo daqui a pouco.", -1);
            if (progressoAtualizacao != null) progressoAtualizacao.setVisibility(View.GONE);
            return;
        }
        if (ok && apkValido(f)) {
            prefs().edit().putInt("atualizacao_baixada_versao", versaoRemota).apply();
            if (botaoAtualizar != null) botaoAtualizar.setText("Instalar atualização já baixada");
            mostrarStatusAtualizacao("Download pronto. Abrindo o instalador…", 100);
            abrirInstalador(f);
        } else {
            if (f.exists()) f.delete();
            if (tentativasDownloadAtualizacao < 2) {
                mostrarStatusAtualizacao("O download falhou. Tentando de novo…", 0);
                iniciarDownloadAtualizacao();
                return;
            }
            if (botaoAtualizar != null) botaoAtualizar.setText("Atualizar aplicativo");
            mostrarStatusAtualizacao("O download falhou duas vezes, senhor. "
                    + "Confira a internet e toque de novo para tentar outra vez.", -1);
            if (progressoAtualizacao != null) progressoAtualizacao.setVisibility(View.GONE);
        }
    }

    private void abrirInstalador(File apk) {
        if (!apkValido(apk)) {
            if (apk.exists()) apk.delete();
            prefs().edit().remove("atualizacao_baixada_versao").apply();
            mostrarStatusAtualizacao("O arquivo baixado estava errado e foi apagado, "
                    + "senhor. Toque em Atualizar aplicativo para baixar de novo.", -1);
            if (botaoAtualizar != null) {
                botaoAtualizar.setText("Atualizar aplicativo");
                botaoAtualizar.setEnabled(true);
            }
            return;
        }
        // Fora da Play Store, o Android pede permissão para este app instalar.
        if (Build.VERSION.SDK_INT >= 26
                && !getPackageManager().canRequestPackageInstalls()) {
            mostrarStatusAtualizacao("Falta permitir este aplicativo instalar. "
                    + "Vou abrir o ajuste: permita e volte, o arquivo já está baixado, "
                    + "não baixa de novo.", 100);
            try {
                startActivity(new Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception ignored) {}
            return;
        }
        try {
            // Mesmo arquivo já baixado, também ao reabrir o app: nada baixa de novo.
            Uri uri = Uri.parse("content://com.eduardo.olaandroid.apkprovider/"
                    + apk.getName());
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            mostrarStatusAtualizacao("Instalador aberto. Toque em Instalar/Atualizar "
                    + "para confirmar — essa confirmação final o Android pede por "
                    + "segurança e não dá para pular fora da Play Store.", 100);
        } catch (Exception e) {
            mostrarStatusAtualizacao("Não consegui abrir o instalador. "
                    + "O arquivo já está baixado; toque no botão de novo.", 100);
        }
    }

    // ---------- Fábrica de IAs, ferramentas, conta local, privacidade (9.0) ----------
    private void confirmar(String titulo, String msg, Runnable acao) {
        new AlertDialog.Builder(this).setTitle(titulo).setMessage(msg)
                .setPositiveButton("Sim", (d, w) -> acao.run())
                .setNegativeButton("Cancelar", null).show();
    }

    private JSONArray assistentes() { return lerArray(KEY_ASSISTENTES); }

    private JSONObject assistentePorId(String id) {
        JSONArray a = assistentes();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && id.equals(o.optString("id"))) return o;
        }
        return null;
    }

    private String idAtiva() {
        String id = prefs().getString(KEY_ASSISTENTE_ATIVA, ID_PADRAO);
        if (id == null || (!ID_PADRAO.equals(id) && assistentePorId(id) == null)) {
            return ID_PADRAO;
        }
        return id;
    }

    private String nomeAtiva() {
        if (ID_PADRAO.equals(idAtiva())) return "Vivi";
        JSONObject o = assistentePorId(idAtiva());
        String n = o == null ? "" : o.optString("nome").trim();
        return n.isEmpty() ? "Vivi" : n;
    }

    private String personalidadeAtiva() {
        if (ID_PADRAO.equals(idAtiva())) return "";
        JSONObject o = assistentePorId(idAtiva());
        return o == null ? "" : o.optString("personalidade").trim();
    }

    private String chaveHistorico() {
        return ID_PADRAO.equals(idAtiva()) ? KEY_HISTORICO
                : KEY_HISTORICO + "_" + idAtiva();
    }

    private JSONArray memoriaAtiva() {
        if (ID_PADRAO.equals(idAtiva())) return lerArray(KEY_MEMORIA);
        JSONObject o = assistentePorId(idAtiva());
        JSONArray m = o == null ? null : o.optJSONArray("memoria");
        return m == null ? new JSONArray() : m;
    }

    private void salvarMemoriaAtiva(JSONArray m) {
        if (ID_PADRAO.equals(idAtiva())) {
            prefs().edit().putString(KEY_MEMORIA, m.toString()).apply();
            return;
        }
        JSONArray a = assistentes();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && idAtiva().equals(o.optString("id"))) {
                try { o.put("memoria", m); } catch (Exception ignored) {}
            }
        }
        prefs().edit().putString(KEY_ASSISTENTES, a.toString()).apply();
    }

    private String instrucoesAtiva() {
        if (ID_PADRAO.equals(idAtiva())) {
            String s = prefs().getString(KEY_INSTRUCOES, "");
            return s == null ? "" : s;
        }
        JSONObject o = assistentePorId(idAtiva());
        return o == null ? "" : o.optString("instrucoes");
    }

    private void salvarInstrucoesAtiva(String txt) {
        if (ID_PADRAO.equals(idAtiva())) {
            prefs().edit().putString(KEY_INSTRUCOES, txt).apply();
            return;
        }
        JSONArray a = assistentes();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && idAtiva().equals(o.optString("id"))) {
                try { o.put("instrucoes", txt); } catch (Exception ignored) {}
            }
        }
        prefs().edit().putString(KEY_ASSISTENTES, a.toString()).apply();
    }

    private EditText campo(String dica, String valor, boolean multilinha) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setHintTextColor(corAdaptada(Color.GRAY));
        e.setTextColor(corAdaptada(Color.WHITE));
        e.setTextSize(17);
        if (multilinha) { e.setMinLines(2); e.setGravity(Gravity.TOP); }
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(corCampo());
        fundo.setCornerRadius(dp(14));
        fundo.setStroke(dp(1), Color.rgb(90, 90, 90));
        e.setBackground(fundo);
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
        e.setText(valor == null ? "" : valor);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(6), 0, dp(6));
        e.setLayoutParams(p);
        return e;
    }



    // ---------- Foto do avatar (20.0): ela troca a própria foto ----------
    private File arquivoAvatar() { return new File(getFilesDir(), "avatar_vivi.jpg"); }

    private Bitmap fotoAvatarSalva() {
        try {
            File f = arquivoAvatar();
            if (!f.exists()) return null;
            return BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Exception e) { return null; }
    }

    private void salvarFotoAvatar(Bitmap foto) {
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(arquivoAvatar())) {
            int corte = Math.min(foto.getWidth(), foto.getHeight());
            Bitmap quadrada = Bitmap.createBitmap(foto,
                    (foto.getWidth() - corte) / 2, (foto.getHeight() - corte) / 2,
                    corte, corte);
            quadrada.compress(Bitmap.CompressFormat.JPEG, 90, out);
        } catch (Exception ignored) {}
    }

    private void escolherFotoAvatar() {
        String[] opcoes = {"📷  Tirar foto", "🖼️  Foto da galeria"};
        new AlertDialog.Builder(this)
                .setTitle("Trocar minha foto")
                .setItems(opcoes, (d, qual) -> {
                    try {
                        if (qual == 0) {
                            anexoCameraUri = criarMidiaPendente(false);
                            Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                            if (anexoCameraUri != null) {
                                i.putExtra(MediaStore.EXTRA_OUTPUT, anexoCameraUri);
                                i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            }
                            startActivityForResult(i, 62);
                        } else {
                            Intent i = new Intent(Intent.ACTION_PICK,
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            i.setType("image/*");
                            startActivityForResult(i, 61);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Não consegui abrir, senhor.", Toast.LENGTH_LONG).show();
                    }
                }).show();
    }

    // ---------- Pedir mudança de código (20.0): ela se atualiza sem a Android ----------
    private String tokenGithub() {
        String t = prefs().getString(KEY_GITHUB_TOKEN, "");
        return t == null ? "" : t.trim();
    }

    private void montarMudancaCodigo() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Pedir mudança de código");
        LinearLayout c = cartao();
        c.addView(texto("Aqui eu peço mudança no meu próprio código, senhor, "
                + "mesmo sem a Android. O senhor escreve o que quer, eu preparo "
                + "o pedido com o meu cérebro, confirmo com o senhor e envio "
                + "para o sistema montar a versão nova. Quando ficar pronta, "
                + "ela aparece em Atualizar aplicativo para o senhor aprovar "
                + "instalar — nada instala sozinho.\n\n"
                + "Para funcionar, uma vez só:\n"
                + "1. Toque em “Criar minha chave do GitHub”, entre na sua conta, "
                + "crie a chave só para o repositório Vivi-Updates (permissões: "
                + "Contents, Issues e Actions, leitura e escrita) e copie.\n"
                + "2. Cole a chave aqui embaixo e salve. Ela fica só neste celular.\n"
                + "3. No GitHub, em Vivi-Updates → Settings → Secrets, cadastre "
                + "GEMINI_API_KEY (a mesma chave do meu cérebro) e "
                + "VIVI_KEYSTORE_B64 (o arquivo que a Android deixou no seu Drive). "
                + "Sem esses dois, o sistema não consegue montar nem assinar.",
                17, Color.WHITE, false));
        String tok = tokenGithub();
        c.addView(texto(tok.isEmpty() ? "Chave do GitHub: nenhuma salva ainda."
                : "Chave do GitHub salva, terminada em …"
                + tok.substring(Math.max(0, tok.length() - 4)),
                17, Color.LTGRAY, true));
        Button criar = botao("Criar minha chave do GitHub", false);
        criar.setOnClickListener(v -> abrirSite(
                "https://github.com/settings/personal-access-tokens/new"));
        c.addView(criar);
        Button segredos = botao("Abrir os segredos do Vivi-Updates", false);
        segredos.setOnClickListener(v -> abrirSite(
                "https://github.com/eduardoferr27-design/Vivi-Updates/settings/secrets/actions"));
        c.addView(segredos);
        EditText campoToken = campo("Cole aqui a chave do GitHub", "", false);
        campoToken.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        c.addView(campoToken);
        TextView resultado = texto("", 17, Color.WHITE, true);
        Button salvarToken = botao("Salvar chave neste celular", false);
        salvarToken.setOnClickListener(v -> {
            String novo = campoToken.getText().toString().trim();
            if (novo.isEmpty()) { resultado.setText("Cole a chave primeiro, senhor."); return; }
            prefs().edit().putString(KEY_GITHUB_TOKEN, novo).apply();
            campoToken.setText("");
            resultado.setText("Chave salva só neste celular, senhor.");
        });
        c.addView(salvarToken);
        EditText pedido = campo("O que o senhor quer mudar em mim? Ex.: botão maior na conversa", "", false);
        pedido.setMinLines(3);
        c.addView(pedido);
        Button enviar = botao("🧬  Pedir esta mudança", true);
        enviar.setOnClickListener(v -> {
            String textoPedido = pedido.getText().toString().trim();
            if (textoPedido.isEmpty()) { resultado.setText("Escreva o que quer mudar, senhor."); return; }
            if (tokenGithub().isEmpty()) {
                resultado.setText("Primeiro cole e salve sua chave do GitHub aqui em cima, senhor.");
                return;
            }
            confirmar("Enviar o pedido?",
                    "Vou pedir esta mudança no meu código, senhor: " + textoPedido
                            + "\n\nPosso enviar?",
                    () -> enviarPedidoCodigo(textoPedido, resultado));
        });
        c.addView(enviar);
        c.addView(resultado);
        raiz.addView(c);
        setContentView(moldura);
    }

    private void abrirSite(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Não consegui abrir o navegador.", Toast.LENGTH_LONG).show();
        }
    }

    private void enviarPedidoCodigo(String pedido, TextView resultado) {
        resultado.setText("Preparando o pedido, senhor…");
        new Thread(() -> {
            String msg;
            try {
                String especificacao = pedido;
                if (cerebroLigado()) {
                    try {
                        String r = chamarGemini("Transforme este pedido do Eduardo "
                                + "numa especificação curta e clara de mudança no "
                                + "aplicativo Android Vivi (Java, tela de conversa), "
                                + "sem inventar o que ele não pediu: " + pedido, null);
                        if (r != null && !r.trim().isEmpty()) especificacao = r.trim();
                    } catch (Exception ignored) {}
                }
                JSONObject corpo = new JSONObject();
                corpo.put("title", "[Vivi] " + (pedido.length() > 70
                        ? pedido.substring(0, 70) : pedido));
                corpo.put("body", "Pedido do Eduardo:\n" + pedido
                        + "\n\nEspecificação preparada pela Vivi:\n" + especificacao);
                HttpURLConnection con = (HttpURLConnection) new URL(
                        "https://api.github.com/repos/eduardoferr27-design/Vivi-Updates/issues")
                        .openConnection();
                con.setRequestMethod("POST");
                con.setConnectTimeout(15000);
                con.setReadTimeout(30000);
                con.setRequestProperty("Authorization", "Bearer " + tokenGithub());
                con.setRequestProperty("Accept", "application/vnd.github+json");
                con.setRequestProperty("Content-Type", "application/json");
                con.setDoOutput(true);
                try (OutputStream os = con.getOutputStream()) {
                    os.write(corpo.toString().getBytes(StandardCharsets.UTF_8));
                }
                int codigo = con.getResponseCode();
                if (codigo == 201) {
                    msg = "Pedido enviado, senhor. O sistema vai montar a versão "
                            + "nova; quando ficar pronta, aparece em Atualizar "
                            + "aplicativo para o senhor aprovar instalar.";
                } else if (codigo == 401 || codigo == 403) {
                    msg = "O GitHub recusou a chave, senhor. Confira se ela é só "
                            + "do Vivi-Updates, com Contents, Issues e Actions.";
                } else {
                    msg = "Não consegui enviar agora, senhor (erro " + codigo
                            + "). Tente de novo daqui a pouco.";
                }
                con.disconnect();
            } catch (Exception e) {
                msg = "Sem internet agora, senhor. Tente de novo quando voltar.";
            }
            final String fMsg = msg;
            runOnUiThread(() -> {
                resultado.setText(fMsg);
                falarResposta(fMsg);
            });
        }).start();
    }

    // ---------- Cérebro inteligente Gemini (10.0) ----------
    private String chaveGemini() {
        String c = prefs().getString(KEY_GEMINI_CHAVE, "");
        return c == null ? "" : c.trim();
    }

    private boolean cerebroLigado() {
        return prefs().getBoolean(KEY_GEMINI_LIGADO, false) && !chaveGemini().isEmpty();
    }

    private String chaveMascarada() {
        String c = chaveGemini();
        if (c.isEmpty()) return "nenhuma chave salva";
        String fim = c.length() >= 4 ? c.substring(c.length() - 4) : c;
        return "chave salva, terminada em …" + fim;
    }

    private void montarCerebro() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Cérebro inteligente");
        LinearLayout c = cartao();
        c.addView(texto("Aqui ela ganha um cérebro de verdade: o Gemini, do Google, "
                + "com a chave grátis do senhor.\n\n"
                + "1. Toque em “Pegar chave grátis” e entre com seu e-mail do Google.\n"
                + "2. Crie a chave e copie.\n"
                + "3. Volte aqui, cole a chave e toque em “Salvar e testar”.\n\n"
                + "A chave fica guardada só neste celular, nunca vai para nós nem para "
                + "o Drive, e aqui só aparecem os últimos 4 números dela. "
                + "Com o cérebro ligado, a conversa vai para o Google para ela responder. "
                + "Precisa de internet e tem limite grátis por dia: se o limite acabar, "
                + "ela volta às respostas simples e avisa. Comandos (abrir aplicativo, "
                + "alarme, lanterna…) continuam sendo feitos aqui no celular.",
                17, Color.WHITE, false));
        c.addView(texto("Estado: " + chaveMascarada(), 17, Color.LTGRAY, true));

        Button pegar = botao("Pegar chave grátis", true);
        pegar.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://aistudio.google.com/apikey")));
            } catch (Exception e) {
                Toast.makeText(this, "Não consegui abrir o navegador.",
                        Toast.LENGTH_LONG).show();
            }
        });
        c.addView(pegar);

        EditText campoChave = campo("Cole aqui a chave do Gemini", "", false);
        campoChave.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        c.addView(campoChave);

        TextView resultado = texto("", 17, Color.WHITE, true);
        Button salvarTestar = botao("Salvar e testar chave", true);
        salvarTestar.setOnClickListener(v -> {
            String nova = campoChave.getText().toString().trim();
            if (!nova.isEmpty()) {
                prefs().edit().putString(KEY_GEMINI_CHAVE, nova).apply();
                campoChave.setText("");
            }
            if (chaveGemini().isEmpty()) {
                resultado.setText("Cole a chave primeiro, senhor.");
                return;
            }
            resultado.setText("Testando a chave, senhor…");
            testarChaveGemini(resultado);
        });
        c.addView(salvarTestar);
        c.addView(resultado);

        Switch usar = new Switch(this);
        usar.setText("Usar o cérebro inteligente");
        usar.setTextColor(corAdaptada(Color.WHITE));
        usar.setTextSize(19);
        usar.setChecked(prefs().getBoolean(KEY_GEMINI_LIGADO, false));
        usar.setOnCheckedChangeListener((b, ligado) -> {
            if (ligado && chaveGemini().isEmpty()) {
                b.setChecked(false);
                resultado.setText("Primeiro cole e teste a chave, senhor.");
                return;
            }
            prefs().edit().putBoolean(KEY_GEMINI_LIGADO, ligado).apply();
            resultado.setText(ligado
                    ? "Cérebro ligado, senhor. Pergunte qualquer coisa na conversa."
                    : "Cérebro desligado. Voltei às respostas simples.");
        });
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52 + nivelBotoes() * 8));
        up.setMargins(0, dp(5), 0, dp(5));
        usar.setLayoutParams(up);
        c.addView(usar);

        Button apagar = botao("Apagar chave deste celular", false);
        apagar.setOnClickListener(v -> confirmar("Apagar a chave?",
                "A chave sai deste celular e o cérebro desliga. "
                        + "Dá para colar de novo depois.",
                () -> {
                    prefs().edit().remove(KEY_GEMINI_CHAVE)
                            .putBoolean(KEY_GEMINI_LIGADO, false).apply();
                    mostrarTela("cerebro");
                }));
        c.addView(apagar);
        raiz.addView(c);
        setContentView(moldura);
    }

    private void testarChaveGemini(TextView resultado) {
        new Thread(() -> {
            String erro = null;
            try {
                String r = chamarGemini("Responda só: pronto", null);
                if (r == null || r.trim().isEmpty()) erro = "resposta vazia";
            } catch (Exception e) {
                erro = e.getMessage();
            }
            final String fErro = erro;
            runOnUiThread(() -> {
                if (fErro == null) {
                    prefs().edit().putBoolean(KEY_GEMINI_LIGADO, true).apply();
                    resultado.setText("Chave funcionando, senhor! Cérebro ligado. "
                            + "Volte à conversa e pergunte qualquer coisa.");
                } else {
                    resultado.setText(fErro);
                }
            });
        }).start();
    }

    private void perguntarGeminiFoto(String pergunta, Bitmap foto, boolean porVoz) {
        desenharBalao(false, "Olhando a foto, senhor…");
        rolarConversa();
        new Thread(() -> {
            String resposta;
            try {
                resposta = chamarGemini(pergunta, foto);
                if (resposta == null || resposta.trim().isEmpty()) {
                    resposta = "O cérebro respondeu vazio, senhor. Tente de novo.";
                }
            } catch (Exception e) {
                resposta = e.getMessage();
            }
            final String fResposta = resposta.trim();
            runOnUiThread(() -> {
                if (areaConversa != null && areaConversa.getChildCount() > 0) {
                    areaConversa.removeViewAt(areaConversa.getChildCount() - 1);
                }
                adicionarMensagem(false, fResposta);
                falarResposta(fResposta);
            });
        }).start();
    }

    /** Edição de foto com IA (19.0), igual à Android: pedido livre + foto. */
    private void editarFotoComIa(String pedido, Bitmap foto) {
        if (!cerebroLigado()) {
            String msg = "Para editar com IA, senhor, ligue o cérebro "
                    + "inteligente com a sua chave do Gemini (toque longo na "
                    + "foto, Cérebro inteligente). A foto voltou aqui para o "
                    + "editor manual.";
            anexoFoto = foto;
            desenharAnexoPendente();
            adicionarMensagem(false, msg);
            falarResposta(msg);
            return;
        }
        desenharBalao(false, "Editando a foto com IA, senhor… "
                + "pode demorar um pouco.");
        rolarConversa();
        new Thread(() -> {
            Bitmap editada = null;
            String textoIa = "";
            String erro = null;
            try {
                Object[] r = chamarGeminiEditarFoto(pedido, foto);
                editada = (Bitmap) r[0];
                textoIa = (String) r[1];
            } catch (Exception e) {
                erro = e.getMessage();
            }
            final Bitmap fEditada = editada;
            final String fTexto = textoIa == null ? "" : textoIa.trim();
            final String fErro = erro;
            runOnUiThread(() -> {
                if (areaConversa != null && areaConversa.getChildCount() > 0) {
                    areaConversa.removeViewAt(areaConversa.getChildCount() - 1);
                }
                if (fEditada != null) {
                    desenharBalaoFotoVivi(fEditada);
                    String msg = "Pronto, senhor, editei a foto. "
                            + "Toque em Salvar cópia para guardar na galeria, "
                            + "ou peça outra mudança."
                            + (fTexto.isEmpty() ? "" : " " + fTexto);
                    adicionarMensagem(false, msg);
                    falarResposta("Pronto, senhor, editei a foto.");
                } else {
                    anexoFoto = foto;
                    desenharAnexoPendente();
                    String msg = (fErro == null || fErro.isEmpty()
                            ? "A IA não devolveu a foto editada, senhor."
                            : fErro)
                            + " A foto voltou aqui: dá para usar o Editor "
                            + "manual nos deslizadores, sem limite.";
                    adicionarMensagem(false, msg);
                    falarResposta(msg);
                }
            });
        }).start();
    }

    /** Modelo de imagem do Gemini. Retorna {Bitmap editada, texto}. */
    private Object[] chamarGeminiEditarFoto(String pedido, Bitmap foto)
            throws Exception {
        String chave = chaveGemini();
        if (chave.isEmpty()) throw new Exception("Sem chave do Gemini, senhor.");
        Bitmap menor = foto;
        int maior = Math.max(foto.getWidth(), foto.getHeight());
        if (maior > 1536) {
            float escala = 1536f / maior;
            menor = Bitmap.createScaledBitmap(foto,
                    Math.max(1, Math.round(foto.getWidth() * escala)),
                    Math.max(1, Math.round(foto.getHeight() * escala)), true);
        }
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        menor.compress(Bitmap.CompressFormat.JPEG, 90, baos);
        JSONObject inline = new JSONObject();
        inline.put("mime_type", "image/jpeg");
        inline.put("data", Base64.encodeToString(
                baos.toByteArray(), Base64.NO_WRAP));
        JSONArray partes = new JSONArray();
        partes.put(new JSONObject().put("text",
                "Edite esta foto conforme o pedido do Eduardo, mantendo o "
                + "resto da foto igual sempre que possível. Responda com a "
                + "foto editada. Pedido: " + pedido));
        partes.put(new JSONObject().put("inline_data", inline));
        JSONObject atual = new JSONObject();
        atual.put("role", "user");
        atual.put("parts", partes);
        JSONObject corpo = new JSONObject();
        corpo.put("contents", new JSONArray().put(atual));
        JSONObject geracao = new JSONObject();
        geracao.put("responseModalities",
                new JSONArray().put("IMAGE").put("TEXT"));
        corpo.put("generationConfig", geracao);

        Exception ultimoErro = null;
        for (String modelo : GEMINI_MODELOS_IMAGEM) {
            try {
                JSONObject raiz = enviarGeminiBruto(modelo, chave,
                        corpo.toString());
                JSONArray candidatos = raiz.optJSONArray("candidates");
                JSONObject conteudo = candidatos == null
                        || candidatos.length() == 0
                        || candidatos.optJSONObject(0) == null ? null
                        : candidatos.optJSONObject(0).optJSONObject("content");
                JSONArray ps = conteudo == null ? null
                        : conteudo.optJSONArray("parts");
                if (ps == null) continue;
                Bitmap editada = null;
                StringBuilder texto = new StringBuilder();
                for (int i = 0; i < ps.length(); i++) {
                    JSONObject parte = ps.optJSONObject(i);
                    if (parte == null) continue;
                    if (parte.has("text")) texto.append(parte.optString("text"));
                    JSONObject dados = parte.optJSONObject("inline_data");
                    if (dados == null) dados = parte.optJSONObject("inlineData");
                    if (dados != null && dados.has("data")) {
                        byte[] bytes = Base64.decode(
                                dados.optString("data"), Base64.DEFAULT);
                        editada = BitmapFactory.decodeByteArray(
                                bytes, 0, bytes.length);
                    }
                }
                if (editada != null) {
                    return new Object[]{editada, texto.toString()};
                }
                String t = texto.toString().trim();
                throw new Exception(t.isEmpty()
                        ? "A IA respondeu sem a foto editada, senhor. "
                          + "Tente pedir de outro jeito."
                        : "A IA não editou, senhor. Ela respondeu: " + t);
            } catch (Exception e) {
                ultimoErro = e;
                String m = String.valueOf(e.getMessage());
                if (!m.startsWith("MODELO:")) throw e;
            }
        }
        throw new Exception("O modelo de edição de foto do Gemini não está "
                + "liberado para a sua chave grátis, senhor"
                + (ultimoErro == null ? "" : "")
                + ". A conversa com o cérebro continua funcionando.");
    }

    /** POST generateContent devolvendo o JSON inteiro, erro simples. */
    private JSONObject enviarGeminiBruto(String modelo, String chave,
            String json) throws Exception {
        HttpURLConnection con = null;
        try {
            URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/"
                    + modelo + ":generateContent");
            con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(20000);
            con.setReadTimeout(120000);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("x-goog-api-key", chave);
            con.setDoOutput(true);
            try (OutputStream os = con.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            int codigo = con.getResponseCode();
            java.io.InputStream entrada = codigo >= 200 && codigo < 300
                    ? con.getInputStream() : con.getErrorStream();
            StringBuilder sb = new StringBuilder();
            if (entrada != null) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = br.readLine()) != null) sb.append(linha);
                }
            }
            String resposta = sb.toString();
            String baixo = resposta.toLowerCase(Locale.ROOT);
            if (codigo == 404 || baixo.contains("not found")
                    || baixo.contains("not supported")) {
                throw new Exception("MODELO:" + modelo);
            }
            if (codigo == 429) {
                throw new Exception("O limite grátis do dia acabou, senhor. "
                        + "Amanhã volta.");
            }
            if (codigo == 400 || codigo == 401 || codigo == 403) {
                if (baixo.contains("api key") || baixo.contains("api_key")) {
                    throw new Exception("A chave parece errada ou sem "
                            + "permissão, senhor. Confira no toque longo na "
                            + "foto, em “Cérebro inteligente”.");
                }
                if (baixo.contains("billing") || baixo.contains("quota")
                        || baixo.contains("permission")) {
                    throw new Exception("O Google não liberou a edição de "
                            + "foto com IA para a sua chave grátis, senhor.");
                }
                throw new Exception("O Google recusou a edição, senhor "
                        + "(erro " + codigo + "). Tente pedir de outro jeito.");
            }
            if (codigo < 200 || codigo >= 300) {
                throw new Exception("A edição com IA falhou agora, senhor "
                        + "(erro " + codigo + "). Tente de novo daqui a pouco.");
            }
            return new JSONObject(resposta);
        } catch (java.net.UnknownHostException | java.net.ConnectException
                 | java.net.SocketTimeoutException e) {
            throw new Exception("Sem internet agora, senhor. A edição com IA "
                    + "precisa de internet; o editor manual continua "
                    + "funcionando sem limite.");
        } finally {
            if (con != null) con.disconnect();
        }
    }

    private void perguntarGemini(String pergunta, boolean porVoz) {
        desenharBalao(false, "Pensando, senhor…");
        rolarConversa();
        new Thread(() -> {
            String resposta;
            try {
                resposta = chamarGemini(pergunta, null);
                if (resposta == null || resposta.trim().isEmpty()) {
                    resposta = "O cérebro respondeu vazio, senhor. Tente de novo.";
                }
            } catch (Exception e) {
                resposta = e.getMessage();
            }
            final String fResposta = resposta.trim();
            runOnUiThread(() -> {
                if (areaConversa != null && areaConversa.getChildCount() > 0) {
                    areaConversa.removeViewAt(areaConversa.getChildCount() - 1);
                }
                adicionarMensagem(false, fResposta);
                falarResposta(fResposta);
            });
        }).start();
    }

    /** Chamada REST ao Gemini. Lança Exception com mensagem simples em português. */
    private String chamarGemini(String pergunta, Bitmap foto) throws Exception {
        String chave = chaveGemini();
        if (chave.isEmpty()) throw new Exception("Sem chave do Gemini, senhor.");
        JSONObject corpo = new JSONObject();
        JSONObject sistema = new JSONObject();
        sistema.put("parts", new JSONArray().put(new JSONObject()
                .put("text", instrucaoSistemaGemini())));
        corpo.put("systemInstruction", sistema);
        JSONArray contents = new JSONArray();
        JSONArray h = lerArray(chaveHistorico());
        int inicio = Math.max(0, h.length() - 12);
        for (int i = inicio; i < h.length(); i++) {
            JSONObject o = h.optJSONObject(i);
            if (o == null) continue;
            String txt = o.optString("texto").trim();
            if (txt.isEmpty() || txt.equals(pergunta)) continue;
            JSONObject turno = new JSONObject();
            turno.put("role", o.optBoolean("meu") ? "user" : "model");
            turno.put("parts", new JSONArray().put(new JSONObject().put("text", txt)));
            contents.put(turno);
        }
        JSONObject atual = new JSONObject();
        atual.put("role", "user");
        JSONArray partesAtual = new JSONArray();
        partesAtual.put(new JSONObject().put("text", pergunta));
        if (foto != null) {
            // Visão do Gemini: foto em JPEG base64 dentro do pedido.
            Bitmap menor = foto;
            int maior = Math.max(foto.getWidth(), foto.getHeight());
            if (maior > 1024) {
                float escala = 1024f / maior;
                menor = Bitmap.createScaledBitmap(foto,
                        Math.max(1, Math.round(foto.getWidth() * escala)),
                        Math.max(1, Math.round(foto.getHeight() * escala)), true);
            }
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            menor.compress(Bitmap.CompressFormat.JPEG, 82, baos);
            JSONObject inline = new JSONObject();
            inline.put("mime_type", "image/jpeg");
            inline.put("data", Base64.encodeToString(
                    baos.toByteArray(), Base64.NO_WRAP));
            partesAtual.put(new JSONObject().put("inline_data", inline));
        }
        atual.put("parts", partesAtual);
        contents.put(atual);
        corpo.put("contents", contents);
        JSONObject geracao = new JSONObject();
        geracao.put("temperature", 0.7);
        geracao.put("maxOutputTokens", 600);
        corpo.put("generationConfig", geracao);

        Exception ultimoErro = null;
        for (String modelo : GEMINI_MODELOS) {
            try {
                return enviarGemini(modelo, chave, corpo.toString());
            } catch (Exception e) {
                ultimoErro = e;
                String m = String.valueOf(e.getMessage());
                // Só tenta outro modelo se este não existir para a conta.
                if (!m.startsWith("MODELO:")) throw e;
            }
        }
        throw new Exception("O Google não liberou um modelo grátis para esta chave, "
                + "senhor. Confira a chave no Google AI Studio.");
    }

    private String enviarGemini(String modelo, String chave, String json) throws Exception {
        HttpURLConnection con = null;
        try {
            URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/"
                    + modelo + ":generateContent");
            con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setConnectTimeout(20000);
            con.setReadTimeout(60000);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("x-goog-api-key", chave);
            con.setDoOutput(true);
            try (OutputStream os = con.getOutputStream()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
            int codigo = con.getResponseCode();
            java.io.InputStream entrada = codigo >= 200 && codigo < 300
                    ? con.getInputStream() : con.getErrorStream();
            StringBuilder sb = new StringBuilder();
            if (entrada != null) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
                    String linha;
                    while ((linha = br.readLine()) != null) sb.append(linha);
                }
            }
            String resposta = sb.toString();
            if (codigo == 429) {
                throw new Exception("O limite grátis do dia acabou, senhor. "
                        + "Amanhã volta. Enquanto isso, uso as respostas simples.");
            }
            if (codigo == 400 || codigo == 401 || codigo == 403) {
                String baixo = resposta.toLowerCase(Locale.ROOT);
                if (baixo.contains("api key") || baixo.contains("api_key")
                        || codigo == 401 || codigo == 403) {
                    throw new Exception("A chave parece errada ou sem permissão, senhor. "
                            + "Confira no toque longo na foto, em “Cérebro inteligente”.");
                }
                throw new Exception("O Google recusou o pedido, senhor (erro " + codigo + ").");
            }
            if (codigo == 404) throw new Exception("MODELO:" + modelo);
            if (codigo < 200 || codigo >= 300) {
                throw new Exception("O cérebro falhou agora, senhor (erro " + codigo
                        + "). Tente de novo daqui a pouco.");
            }
            JSONObject raiz = new JSONObject(resposta);
            JSONArray candidatos = raiz.optJSONArray("candidates");
            if (candidatos == null || candidatos.length() == 0) return "";
            JSONObject conteudo = candidatos.optJSONObject(0) == null ? null
                    : candidatos.optJSONObject(0).optJSONObject("content");
            JSONArray partes = conteudo == null ? null : conteudo.optJSONArray("parts");
            if (partes == null) return "";
            StringBuilder texto = new StringBuilder();
            for (int i = 0; i < partes.length(); i++) {
                JSONObject parte = partes.optJSONObject(i);
                if (parte != null) texto.append(parte.optString("text"));
            }
            return texto.toString();
        } catch (java.net.UnknownHostException | java.net.ConnectException
                 | java.net.SocketTimeoutException e) {
            throw new Exception("Sem internet agora, senhor. O cérebro precisa de "
                    + "internet; os comandos do celular continuam funcionando.");
        } finally {
            if (con != null) con.disconnect();
        }
    }

    private String instrucaoSistemaGemini() {
        StringBuilder sb = new StringBuilder();
        sb.append("Você é ").append(nomeAtiva())
          .append(", assistente pessoal do Eduardo neste aplicativo. ")
          .append("Chame-o de senhor. Responda em português brasileiro simples, ")
          .append("direto e curto (no máximo umas 4 frases, salvo se ele pedir mais). ")
          .append("Seja calma e prestativa, sem tom romântico ou sexualizado. ")
          .append("Você não executa ações no celular por aqui: abrir aplicativo, ")
          .append("alarme, lembrete e lanterna são comandos locais do aplicativo; ")
          .append("se ele pedir isso, diga para ele repetir o comando simples. ");
        String pers = personalidadeAtiva();
        if (!pers.isEmpty()) sb.append("Jeito de falar definido por ele: ").append(pers).append(". ");
        String inst = instrucoesAtiva();
        if (inst != null && !inst.trim().isEmpty()) {
            sb.append("Instruções permanentes dele: ").append(inst.trim()).append(". ");
        }
        JSONArray m = memoriaAtiva();
        if (m.length() > 0) {
            sb.append("Coisas que ele pediu para lembrar: ");
            for (int i = 0; i < m.length(); i++) {
                if (i > 0) sb.append("; ");
                sb.append(m.optString(i));
            }
            sb.append(".");
        }
        return sb.toString();
    }

    private void montarFabrica() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Fábrica de IAs");
        LinearLayout intro = cartao();
        intro.addView(texto("Aqui o senhor cria novas assistentes: nome, jeito de "
                + "falar, instruções, memória própria e comandos próprios "
                + "(em “Criar ferramentas”). Tudo fica só neste celular. "
                + "Não é cérebro de inteligência de verdade nem servidor próprio: "
                + "as respostas continuam simples e locais, sem pagar IA na internet.",
                16, Color.LTGRAY, false));
        raiz.addView(intro);
        // Padrão
        raiz.addView(linhaAssistente(ID_PADRAO, "Vivi",
                "A padrão, direta e calma."));
        JSONArray a = assistentes();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            raiz.addView(linhaAssistente(o.optString("id"), o.optString("nome"),
                    o.optString("personalidade")));
        }
        Button nova = botao("➕ Criar nova assistente", true);
        nova.setOnClickListener(v -> { editandoAssistenteId = null;
                mostrarTela("assistente_form"); });
        raiz.addView(nova);
        setContentView(moldura);
    }

    private LinearLayout linhaAssistente(String id, String nome, String jeito) {
        LinearLayout c = cartao();
        boolean ativa = id.equals(idAtiva());
        c.addView(texto((ativa ? "✅ " : "") + nome, 20, Color.WHITE, true));
        if (jeito != null && !jeito.trim().isEmpty()) {
            c.addView(texto(jeito, 15, Color.LTGRAY, false));
        }
        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        Button usar = botao(ativa ? "Usando agora" : "Usar esta", ativa);
        usar.setTextSize(16);
        usar.setOnClickListener(v -> {
            prefs().edit().putString(KEY_ASSISTENTE_ATIVA, id).apply();
            mostrarTela("chat");
            adicionarMensagem(false, "À disposição, senhor. Agora quem fala é a "
                    + nomeAtiva() + ".", false);
        });
        linha.addView(usar, new LinearLayout.LayoutParams(0, dp(56), 1f));
        if (!ID_PADRAO.equals(id)) {
            Button editar = botao("Editar", false);
            editar.setTextSize(16);
            editar.setOnClickListener(v -> { editandoAssistenteId = id;
                    mostrarTela("assistente_form"); });
            linha.addView(editar, new LinearLayout.LayoutParams(0, dp(56), 1f));
            Button apagar = botao("Apagar", false);
            apagar.setTextSize(16);
            apagar.setOnClickListener(v -> confirmar("Apagar assistente?",
                    "Apagar a " + nome + ", com a memória e os comandos dela? "
                            + "Não tem como voltar atrás.", () -> {
                        JSONArray arr = assistentes();
                        JSONArray novo = new JSONArray();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o != null && !id.equals(o.optString("id"))) novo.put(o);
                        }
                        prefs().edit().putString(KEY_ASSISTENTES, novo.toString()).apply();
                        if (id.equals(idAtiva())) {
                            prefs().edit().putString(KEY_ASSISTENTE_ATIVA, ID_PADRAO).apply();
                        }
                        mostrarTela("fabrica");
                    }));
            linha.addView(apagar, new LinearLayout.LayoutParams(0, dp(56), 1f));
        }
        c.addView(linha);
        return c;
    }

    private void montarFormularioAssistente() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        JSONObject editando = editandoAssistenteId == null ? null
                : assistentePorId(editandoAssistenteId);
        cabecalhoSecao(raiz, editando == null ? "Nova assistente" : "Editar assistente");
        LinearLayout c = cartao();
        c.addView(texto("Nome dela", 16, Color.WHITE, true));
        EditText nome = campo("Exemplo: Vivi", editando == null ? ""
                : editando.optString("nome"), false);
        c.addView(nome);
        c.addView(texto("Jeito de falar (personalidade)", 16, Color.WHITE, true));
        EditText jeito = campo("Exemplo: carinhosa, engraçada, formal ou direta",
                editando == null ? "" : editando.optString("personalidade"), false);
        c.addView(jeito);
        c.addView(texto("Instruções permanentes dela", 16, Color.WHITE, true));
        EditText inst = campo("Exemplo: me chama de senhor e responde curto.",
                editando == null ? "" : editando.optString("instrucoes"), true);
        c.addView(inst);
        Button salvar = botao("Salvar assistente", true);
        salvar.setOnClickListener(v -> {
            String n = nome.getText().toString().trim();
            if (n.isEmpty()) {
                Toast.makeText(this, "Dê um nome para ela, senhor.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            JSONArray a = assistentes();
            try {
                if (editando == null) {
                    JSONObject o = new JSONObject();
                    o.put("id", "ia" + System.currentTimeMillis());
                    o.put("nome", n);
                    o.put("personalidade", jeito.getText().toString().trim());
                    o.put("instrucoes", inst.getText().toString().trim());
                    o.put("memoria", new JSONArray());
                    a.put(o);
                    prefs().edit().putString(KEY_ASSISTENTE_ATIVA,
                            o.optString("id")).apply();
                } else {
                    for (int i = 0; i < a.length(); i++) {
                        JSONObject o = a.optJSONObject(i);
                        if (o != null && editandoAssistenteId.equals(o.optString("id"))) {
                            o.put("nome", n);
                            o.put("personalidade", jeito.getText().toString().trim());
                            o.put("instrucoes", inst.getText().toString().trim());
                        }
                    }
                }
            } catch (Exception ignored) {}
            prefs().edit().putString(KEY_ASSISTENTES, a.toString()).apply();
            editandoAssistenteId = null;
            mostrarTela("chat");
            adicionarMensagem(false, "Pronto, senhor. A " + nomeAtiva()
                    + " está criada e já está falando com o senhor.", false);
        });
        c.addView(salvar);
        raiz.addView(c);
        setContentView(moldura);
    }

    // ----- Ferramentas (comandos próprios) -----
    private JSONArray ferramentas() { return lerArray(KEY_FERRAMENTAS); }

    private void montarFerramentas() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Criar ferramentas");
        LinearLayout c = cartao();
        c.addView(texto("Crie um comando próprio para a " + nomeAtiva()
                + ": quando o senhor falar a frase, ela faz a ação. "
                + "Também dá para criar falando na conversa: “quando eu falar "
                + "modo estudo, abra o YouTube”.", 16, Color.LTGRAY, false));
        c.addView(texto("Quando eu falar…", 16, Color.WHITE, true));
        EditText gatilho = campo("Exemplo: modo estudo", "", false);
        c.addView(gatilho);
        c.addView(texto("Ela faz…", 16, Color.WHITE, true));
        String[][] tipos = {{"app", "📱 Abrir aplicativo"}, {"site", "🌐 Abrir site"},
                {"pesquisa", "🔎 Pesquisar"}, {"frase", "🗣️ Falar frase"}};
        LinearLayout linhaTipos = new LinearLayout(this);
        linhaTipos.setOrientation(LinearLayout.VERTICAL);
        final Button[] botoesTipo = new Button[tipos.length];
        for (int i = 0; i < tipos.length; i++) {
            final String tipo = tipos[i][0];
            Button b = botao(tipos[i][1], tipo.equals(tipoFerramenta));
            b.setTextSize(16);
            botoesTipo[i] = b;
            b.setOnClickListener(v -> {
                tipoFerramenta = tipo;
                for (int j = 0; j < tipos.length; j++) {
                    GradientDrawable fundo = new GradientDrawable();
                    fundo.setColor(tipos[j][0].equals(tipoFerramenta)
                            ? (temaClaro() ? Color.rgb(35, 35, 35) : Color.WHITE)
                            : (temaClaro() ? Color.rgb(228, 228, 228) : Color.rgb(45, 45, 45)));
                    fundo.setCornerRadius(dp(14));
                    botoesTipo[j].setBackground(fundo);
                    botoesTipo[j].setTextColor(tipos[j][0].equals(tipoFerramenta)
                            ? (temaClaro() ? Color.WHITE : Color.BLACK)
                            : corAdaptada(Color.WHITE));
                }
            });
            linhaTipos.addView(b);
        }
        c.addView(linhaTipos);
        EditText valor = campo("Aplicativo, site, pesquisa ou frase", "", false);
        c.addView(valor);
        Button criar = botao("Criar ferramenta", true);
        criar.setOnClickListener(v -> {
            String g = gatilho.getText().toString().trim();
            String val = valor.getText().toString().trim();
            if (g.isEmpty() || val.isEmpty()) {
                Toast.makeText(this, "Preencha a frase e a ação, senhor.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            salvarFerramenta(g, tipoFerramenta, val);
            Toast.makeText(this, "Ferramenta criada, senhor.", Toast.LENGTH_SHORT).show();
            mostrarTela("ferramentas");
        });
        c.addView(criar);
        raiz.addView(c);

        LinearLayout lista = cartao();
        lista.addView(texto("Ferramentas da " + nomeAtiva(), 18, Color.WHITE, true));
        JSONArray f = ferramentas();
        boolean alguma = false;
        for (int i = 0; i < f.length(); i++) {
            JSONObject o = f.optJSONObject(i);
            if (o == null || !idAtiva().equals(o.optString("assistente"))) continue;
            alguma = true;
            final int idx = i;
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.addView(texto("“" + o.optString("gatilho") + "” → "
                            + o.optString("tipo") + ": " + o.optString("valor"),
                            16, Color.WHITE, false),
                    new LinearLayout.LayoutParams(0,
                            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button apagar = botaoPequeno("Apagar");
            apagar.setTextSize(15);
            apagar.setOnClickListener(v -> confirmar("Apagar ferramenta?",
                    "Apagar o comando “" + o.optString("gatilho") + "”?", () -> {
                        JSONArray atual = ferramentas();
                        if (idx < atual.length()) atual.remove(idx);
                        prefs().edit().putString(KEY_FERRAMENTAS,
                                atual.toString()).apply();
                        mostrarTela("ferramentas");
                    }));
            linha.addView(apagar, new LinearLayout.LayoutParams(dp(96), dp(52)));
            lista.addView(linha);
        }
        if (!alguma) lista.addView(texto("Nenhuma ainda.", 16, Color.GRAY, false));
        raiz.addView(lista);
        setContentView(moldura);
    }

    private void salvarFerramenta(String gatilho, String tipo, String valor) {
        JSONArray f = ferramentas();
        JSONObject o = new JSONObject();
        try {
            o.put("assistente", idAtiva());
            o.put("gatilho", gatilho);
            o.put("tipo", tipo);
            o.put("valor", valor);
        } catch (Exception ignored) {}
        f.put(o);
        prefs().edit().putString(KEY_FERRAMENTAS, f.toString()).apply();
    }

    private String executarFerramentaPropria(String t) {
        JSONArray f = ferramentas();
        for (int i = 0; i < f.length(); i++) {
            JSONObject o = f.optJSONObject(i);
            if (o == null || !idAtiva().equals(o.optString("assistente"))) continue;
            String g = normalizar(o.optString("gatilho"));
            if (g.isEmpty() || !t.contains(g)) continue;
            String tipo = o.optString("tipo");
            String valor = o.optString("valor");
            try {
                switch (tipo) {
                    case "app": {
                        String r = tentarAbrirApp("abre " + normalizar(valor));
                        return r != null ? r : "Não achei o aplicativo " + valor
                                + " aqui, senhor.";
                    }
                    case "site": {
                        String endereco = valor.replace("https://", "")
                                .replace("http://", "").trim();
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://" + endereco)));
                        return "Pronto, senhor, abri " + endereco + ".";
                    }
                    case "pesquisa":
                        startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://www.google.com/search?q="
                                        + codificar(valor))));
                        return "Pronto, senhor, pesquisei: " + valor + ".";
                    default:
                        return valor;
                }
            } catch (Exception e) {
                return "Não consegui fazer isso agora, senhor.";
            }
        }
        return null;
    }

    private String criarFerramentaPorFrase(String original, String t) {
        Matcher m = Pattern.compile(
                "quando eu falar (.+?),? (abra|abre|abrir|pesquise|pesquisa|fale|fala|diga) (.+)")
                .matcher(t);
        if (!m.find()) return null;
        String gatilho = m.group(1).trim();
        String acao = m.group(2);
        String valor = m.group(3).trim();
        String tipo = acao.startsWith("pesquis") ? "pesquisa"
                : (acao.equals("fale") || acao.equals("fala") || acao.equals("diga"))
                ? "frase" : (valor.contains(".") ? "site" : "app");
        salvarFerramenta(gatilho, tipo, valor);
        return "Ferramenta criada, senhor. Quando o senhor falar “" + gatilho
                + "”, eu faço: " + tipo + " " + valor + ".";
    }

    // ----- Conta local com PIN -----
    private String hashPin(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(("android18:" + pin)
                    .getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }

    private boolean pinValido(String pin) {
        return pin != null && pin.matches("\\d{4,6}");
    }

    private void montarBloqueio() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        LinearLayout c = cartao();
        String nome = prefs().getString(KEY_LOGIN_NOME, "");
        c.addView(texto("🔒 Vivi", 26, Color.WHITE, true));
        c.addView(texto("Olá" + (nome == null || nome.isEmpty() ? "" : ", " + nome)
                + ". Digite seu PIN para entrar. É só neste celular, "
                + "sem conta na internet.", 16, Color.LTGRAY, false));
        EditText pin = campo("PIN de 4 a 6 números", "", false);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        c.addView(pin);
        Button entrar = botao("Entrar", true);
        entrar.setOnClickListener(v -> {
            if (hashPin(pin.getText().toString())
                    .equals(prefs().getString(KEY_LOGIN_HASH, ""))) {
                sessaoDesbloqueada = true;
                mostrarTela("chat");
            } else {
                Toast.makeText(this, "PIN errado, senhor.", Toast.LENGTH_SHORT).show();
            }
        });
        c.addView(entrar);
        raiz.addView(c);
        setContentView(moldura);
    }

    private void montarConta() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Conta e PIN");
        LinearLayout c = cartao();
        boolean ativo = prefs().getBoolean(KEY_LOGIN_ATIVO, false);
        c.addView(texto("Cadastro só neste celular: nome e PIN guardados aqui, "
                + "sem conta na internet e sem servidor. Se esquecer o PIN, "
                + "não tem recuperação por e-mail. Bloqueio agora: "
                + (ativo ? "ligado" : "desligado") + ".", 16, Color.LTGRAY, false));
        c.addView(texto("Seu nome", 16, Color.WHITE, true));
        EditText nome = campo("Seu nome", prefs().getString(KEY_LOGIN_NOME, ""), false);
        c.addView(nome);
        c.addView(texto(ativo ? "PIN atual" : "Criar PIN (4 a 6 números)",
                16, Color.WHITE, true));
        EditText pin = campo("PIN", "", false);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        c.addView(pin);
        c.addView(texto("Novo PIN (só para trocar)", 16, Color.WHITE, true));
        EditText novoPin = campo("Novo PIN", "", false);
        novoPin.setInputType(InputType.TYPE_CLASS_NUMBER
                | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        c.addView(novoPin);
        Button salvar = botao(ativo ? "Salvar / trocar PIN" : "Cadastrar e ligar bloqueio",
                true);
        salvar.setOnClickListener(v -> {
            String p = pin.getText().toString();
            String np = novoPin.getText().toString();
            if (ativo && !hashPin(p).equals(prefs().getString(KEY_LOGIN_HASH, ""))) {
                Toast.makeText(this, "PIN atual errado, senhor.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String usar = np.isEmpty() ? p : np;
            if (!pinValido(usar)) {
                Toast.makeText(this, "PIN precisa ter de 4 a 6 números.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            prefs().edit().putString(KEY_LOGIN_NOME, nome.getText().toString().trim())
                    .putString(KEY_LOGIN_HASH, hashPin(usar))
                    .putBoolean(KEY_LOGIN_ATIVO, true).apply();
            sessaoDesbloqueada = true;
            Toast.makeText(this, "Conta local salva, senhor.", Toast.LENGTH_SHORT).show();
            mostrarTela("conta");
        });
        c.addView(salvar);
        if (ativo) {
            Button sair = botao("Sair agora (bloquear)", false);
            sair.setOnClickListener(v -> {
                sessaoDesbloqueada = false;
                mostrarTela("bloqueio");
            });
            c.addView(sair);
            Button desligar = botao("Desligar bloqueio (pede o PIN)", false);
            desligar.setOnClickListener(v -> {
                if (hashPin(pin.getText().toString())
                        .equals(prefs().getString(KEY_LOGIN_HASH, ""))) {
                    prefs().edit().putBoolean(KEY_LOGIN_ATIVO, false).apply();
                    Toast.makeText(this, "Bloqueio desligado, senhor.",
                            Toast.LENGTH_SHORT).show();
                    mostrarTela("conta");
                } else {
                    Toast.makeText(this, "Digite o PIN atual acima, senhor.",
                            Toast.LENGTH_SHORT).show();
                }
            });
            c.addView(desligar);
        }
        raiz.addView(c);
        setContentView(moldura);
    }

    // ----- Privacidade e propostas -----
    private void montarPrivacidade() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Privacidade");
        LinearLayout c = cartao();
        c.addView(texto("O que fica só neste celular", 20, Color.WHITE, true));
        c.addView(texto("• Conversa, memória de cada assistente, instruções, "
                + "ferramentas, nome e PIN (guardado embaralhado, não em texto puro).\n\n"
                + "• A chave do Gemini fica só neste celular e nunca aparece inteira. "
                + "Com o cérebro ligado, a pergunta, o resumo da conversa, a memória "
                + "e as instruções da assistente vão para o Google (Gemini) para ela "
                + "responder; desligado, nada sai do celular. Quem transforma fala "
                + "em texto é o reconhecimento do Android, que pode usar o serviço "
                + "do Google.\n\n"
                + "• Antes de apagar memória, histórico, assistente ou ferramenta, "
                + "ela pede confirmação.\n\n"
                + "• Ela nunca liga, manda mensagem ou compra sozinha: abre pronto "
                + "para o senhor confirmar e enviar.", 16, Color.LTGRAY, false));
        raiz.addView(c);
        Button apagarMemoria = botao("Apagar memória da " + nomeAtiva(), false);
        apagarMemoria.setOnClickListener(v -> confirmar("Apagar memória?",
                "Apagar toda a memória da " + nomeAtiva() + "?", () -> {
                    salvarMemoriaAtiva(new JSONArray());
                    Toast.makeText(this, "Memória apagada, senhor.",
                            Toast.LENGTH_SHORT).show();
                }));
        raiz.addView(apagarMemoria);
        Button limpar = botao("Limpar histórico da conversa", false);
        limpar.setOnClickListener(v -> {
            mostrarTela("chat");
            confirmarLimparConversa();
        });
        raiz.addView(limpar);
        setContentView(moldura);
    }

    private void montarMelhorias() {
        FrameLayout moldura = molduraBase();
        LinearLayout raiz = new LinearLayout(this);
        rolagem(moldura, raiz);
        cabecalhoSecao(raiz, "Propostas de melhoria");
        LinearLayout intro = cartao();
        intro.addView(texto("Ela sugere, o senhor aprova ou recusa. A verdade: "
                + "o aplicativo não se reescreve sozinho. O que o senhor aprovar "
                + "fica guardado aqui como pedido para a próxima versão, feita "
                + "com a sua autorização.", 16, Color.LTGRAY, false));
        raiz.addView(intro);
        String[] propostas = {
                "Conversa contínua por voz, sem tocar no microfone toda vez",
                "Mais comandos: abrir qualquer aplicativo pelo nome falado",
                "Avatar com mais expressões e reações ao toque",
                "Lembretes com voz na hora marcada",
                "Foto diferente para cada assistente da Fábrica de IAs",
                "Respostas mais inteligentes com IA na internet (pode custar)",
        };
        JSONObject decisoes;
        try {
            decisoes = new JSONObject(prefs().getString(KEY_MELHORIAS, "{}"));
        } catch (Exception e) { decisoes = new JSONObject(); }
        for (String proposta : propostas) {
            LinearLayout c = cartao();
            String decisao = decisoes.optString(proposta, "");
            c.addView(texto(proposta, 17, Color.WHITE, false));
            if (!decisao.isEmpty()) {
                c.addView(texto("Sua decisão: " + decisao, 15, Color.LTGRAY, false));
            }
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            Button aprovar = botao("Aprovar", "aprovado".equals(decisao));
            aprovar.setTextSize(16);
            aprovar.setOnClickListener(v -> decidirMelhoria(proposta, "aprovado"));
            linha.addView(aprovar, new LinearLayout.LayoutParams(0, dp(56), 1f));
            Button recusar = botao("Recusar", false);
            recusar.setTextSize(16);
            recusar.setOnClickListener(v -> decidirMelhoria(proposta, "recusado"));
            linha.addView(recusar, new LinearLayout.LayoutParams(0, dp(56), 1f));
            c.addView(linha);
            raiz.addView(c);
        }
        setContentView(moldura);
    }

    private void decidirMelhoria(String proposta, String decisao) {
        try {
            JSONObject d = new JSONObject(prefs().getString(KEY_MELHORIAS, "{}"));
            d.put(proposta, decisao);
            prefs().edit().putString(KEY_MELHORIAS, d.toString()).apply();
        } catch (Exception ignored) {}
        Toast.makeText(this, "aprovado".equals(decisao)
                ? "Aprovado, senhor. Fica como pedido para a próxima versão."
                : "Recusado, senhor.", Toast.LENGTH_SHORT).show();
        mostrarTela("melhorias");
    }

    // ---------- Peças visuais ----------
    private int dp(int valor) {
        return Math.round(valor * getResources().getDisplayMetrics().density);
    }

    private TextView texto(String valor, int tamanho, int cor, boolean negrito) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(corAdaptada(cor));
        if (negrito) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    private LinearLayout cartao() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? Color.argb(228, 248, 248, 248) : Color.argb(218, 15, 15, 15));
        fundo.setCornerRadius(dp(16));
        fundo.setStroke(dp(1), temaClaro() ? Color.rgb(190, 190, 190) : Color.rgb(70, 70, 70));
        l.setBackground(fundo);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(10), 0, dp(10));
        l.setLayoutParams(p);
        return l;
    }

    private Button botao(String valor, boolean principal) {
        Button b = new Button(this);
        b.setText(valor);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(4), dp(12), dp(4));
        b.setTextColor(temaClaro()
                ? (principal ? Color.WHITE : Color.rgb(20, 20, 20))
                : (principal ? Color.BLACK : Color.WHITE));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro()
                ? (principal ? Color.rgb(35, 35, 35) : Color.rgb(228, 228, 228))
                : (principal ? Color.WHITE : Color.rgb(45, 45, 45)));
        fundo.setCornerRadius(dp(12));
        b.setBackground(fundo);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        p.setMargins(0, dp(5), 0, dp(5));
        b.setLayoutParams(p);
        return b;
    }

    private Button botaoPequeno(String valor) {
        Button b = new Button(this);
        b.setText(valor);
        b.setTextSize(19);
        b.setPadding(0, 0, 0, 0);
        b.setAllCaps(false);
        b.setGravity(Gravity.CENTER);
        b.setTextColor(corAdaptada(Color.WHITE));
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(temaClaro() ? Color.rgb(228, 228, 228) : Color.rgb(55, 55, 55));
        fundo.setCornerRadius(dp(24));
        b.setBackground(fundo);
        return b;
    }
}
