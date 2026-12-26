package com.eduardo.olaandroid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/**
 * 59.0: correcao de verdade — a foto inteira NAO balanca.
 * A malha tem suporte compacto: fora de cabeca/boca/maos o
 * deslocamento e EXATAMENTE zero (inclusive bordas, fundo, tronco
 * e pernas). Antes o peso gaussiano nunca chegava a zero, entao
 * todos os vertices mexiam um pouco e a foto toda parecia balancar.
 * Tambem nao ha camada mascarada por cima da foto (isso duplicava
 * a imagem); e uma camada so, com identidade fora das regioes.
 * Quieta: nada mexe. Falando: so cabeca/boca/maos, no chat e na
 * ligacao. Limite: regioes estimadas, sem Live2D.
 */
final class AvatarSkinVivi extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private Bitmap foto;
    private Bitmap personagem;
    private boolean recorteUtil;
    private int geracaoFoto;
    private boolean falando;
    // 111.0: avatar futurista — expressoes conforme a conversa.
    static final int CALMA=0, INTELIGENTE=1, DIVERTIDA=2, CONFIANTE=3;
    private int expressao=CALMA;
    private long reacaoAteMs;
    private boolean reacaoRosto=true;
    void setExpressao(int e){ expressao=Math.max(0,Math.min(3,e)); invalidate(); }
    int getExpressao(){ return expressao; }
    void reagirToque(boolean rosto){
        reacaoRosto=rosto;
        reacaoAteMs=SystemClock.uptimeMillis()+1400;
        if(rosto) expressao=DIVERTIDA; else expressao=CONFIANTE;
        removeCallbacks(quadro); if(isAttachedToWindow()) post(quadro);
        invalidate();
    }
    @Override public boolean onTouchEvent(MotionEvent ev){
        if(ev.getAction()==MotionEvent.ACTION_DOWN){
            float nx=getWidth()>0?ev.getX()/getWidth():0.5f;
            float ny=getHeight()>0?ev.getY()/getHeight():0.5f;
            boolean rosto=ny<0.48f && nx>0.22f && nx<0.78f;
            reagirToque(rosto);
            performClick();
            return true;
        }
        return super.onTouchEvent(ev);
    }
    @Override public boolean performClick(){ return super.performClick(); }

    // 58.0: modo ligação — personagem grande, mãos/cabeça mexendo.
    private boolean modoLigacao;
    private long inicioFalaMs;
    private final long inicioMs = SystemClock.uptimeMillis();
    private final Runnable quadro = new Runnable() {
        @Override public void run() {
            if (!isAttachedToWindow() || getVisibility() != VISIBLE) return;
            if (foto != null) invalidate();
            // 111.0: vida continua suave (piscada/respiracao/holograma).
            postDelayed(this, falando ? 33 : 66);
        }
    };

    AvatarSkinVivi(Context c) {
        super(c);
        setBackgroundColor(Color.BLACK);
        setContentDescription("Personagem da foto da Vivi mexendo");
    }

    void setFoto(Bitmap b) {
        foto = b;
        personagem = null;
        recorteUtil = false;
        final int geracao = ++geracaoFoto;
        invalidate();
        if (b == null || b.isRecycled()) return;
        // Recorte fora da tela para nao travar: toda foto nova que ele
        // troca vira a personagem animada, conectada naquela foto.
        new Thread(() -> {
            try {
                Bitmap base = reduzir(b, 640);
                Bitmap recorte = recortarPersonagem(base);
                boolean util = temTransparencia(recorte);
                Bitmap pronta = util ? recorte : null;
                post(() -> {
                    if (geracao != geracaoFoto) return;
                    personagem = pronta;
                    recorteUtil = util;
                    invalidate();
                });
            } catch (Throwable ignored) {
            }
        }, "vivi-recorte-avatar").start();
    }

    private static Bitmap reduzir(Bitmap b, int max) {
        int w = b.getWidth(), h = b.getHeight();
        int maior = Math.max(w, h);
        if (maior <= max) return b;
        float e = (float) max / maior;
        return Bitmap.createScaledBitmap(b, Math.max(1, Math.round(w * e)),
                Math.max(1, Math.round(h * e)), true);
    }

    private static boolean temTransparencia(Bitmap b) {
        if (b == null || b.isRecycled() || !b.hasAlpha()) return false;
        int w = b.getWidth(), h = b.getHeight();
        int passo = Math.max(1, Math.min(w, h) / 60);
        int total = 0, transparentes = 0, opacos = 0;
        for (int y = 0; y < h; y += passo) {
            for (int x = 0; x < w; x += passo) {
                int a = Color.alpha(b.getPixel(x, y));
                total++;
                if (a < 40) transparentes++;
                if (a > 200) opacos++;
            }
        }
        return total > 0 && transparentes > total / 25
                && opacos > total / 8;
    }

    void setModoLigacao(boolean ligacao) {
        modoLigacao = ligacao;
        removeCallbacks(quadro);
        if (isAttachedToWindow()) post(quadro);
        invalidate();
    }

    void setFalando(boolean fal) {
        falando = fal;
        if (fal) inicioFalaMs = SystemClock.uptimeMillis();
        removeCallbacks(quadro);
        if (isAttachedToWindow()) post(quadro);
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        removeCallbacks(quadro);
        post(quadro);
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(quadro);
        falando = false;
        super.onDetachedFromWindow();
    }

    /**
     * Remove o fundo ligado às bordas da foto (branco/claro ou cor
     * parecida com a das bordas), deixando só a personagem com
     * transparência. O que está cercado pela personagem (roupa clara
     * no meio, por exemplo) fica, porque a remoção só anda a partir
     * das bordas. No fim corta o excesso transparente ao redor.
     */
    static Bitmap recortarPersonagem(Bitmap origem) {
        try {
            int w = origem.getWidth(), h = origem.getHeight();
            if (w < 8 || h < 8) return origem;
            int[] px = new int[w * h];
            origem.getPixels(px, 0, w, 0, 0, w, h);

            // Cor típica das bordas (média aparada dos cantos/lados).
            long sr = 0, sg = 0, sb = 0;
            int amostras = 0;
            for (int x = 0; x < w; x += Math.max(1, w / 40)) {
                int[] idxs = {x, (h - 1) * w + x};
                for (int i : idxs) {
                    sr += Color.red(px[i]); sg += Color.green(px[i]);
                    sb += Color.blue(px[i]); amostras++;
                }
            }
            for (int y = 0; y < h; y += Math.max(1, h / 40)) {
                int[] idxs = {y * w, y * w + w - 1};
                for (int i : idxs) {
                    sr += Color.red(px[i]); sg += Color.green(px[i]);
                    sb += Color.blue(px[i]); amostras++;
                }
            }
            int br = (int) (sr / amostras), bg = (int) (sg / amostras),
                    bb = (int) (sb / amostras);
            boolean fundoClaro = (br + bg + bb) / 3 >= 150;

            // Preenchimento a partir das bordas: só remove pixel ligado
            // à borda e parecido com o fundo (ou bem claro, se o fundo
            // for claro). Tolerância maior para fundo claro/branco.
            boolean[] fundo = new boolean[w * h];
            int[] fila = new int[w * h];
            int ini = 0, fim = 0;
            for (int x = 0; x < w; x++) {
                if (ehFundo(px[x], br, bg, bb, fundoClaro)) { fundo[x] = true; fila[fim++] = x; }
                int i = (h - 1) * w + x;
                if (ehFundo(px[i], br, bg, bb, fundoClaro)) { fundo[i] = true; fila[fim++] = i; }
            }
            for (int y = 0; y < h; y++) {
                int i = y * w;
                if (ehFundo(px[i], br, bg, bb, fundoClaro)) { fundo[i] = true; fila[fim++] = i; }
                i = y * w + w - 1;
                if (ehFundo(px[i], br, bg, bb, fundoClaro)) { fundo[i] = true; fila[fim++] = i; }
            }
            while (ini < fim) {
                int i = fila[ini++];
                int x = i % w, y = i / w;
                if (x > 0) fim = tentar(px, fundo, fila, fim, i - 1, br, bg, bb, fundoClaro);
                if (x < w - 1) fim = tentar(px, fundo, fila, fim, i + 1, br, bg, bb, fundoClaro);
                if (y > 0) fim = tentar(px, fundo, fila, fim, i - w, br, bg, bb, fundoClaro);
                if (y < h - 1) fim = tentar(px, fundo, fila, fim, i + w, br, bg, bb, fundoClaro);
            }

            int removidos = 0;
            for (boolean f : fundo) if (f) removidos++;
            // Se quase nada ou quase tudo seria fundo, não mexe na foto.
            if (removidos < w * h / 50 || removidos > w * h * 9 / 10) return origem;

            int minX = w, minY = h, maxX = -1, maxY = -1;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int i = y * w + x;
                    if (fundo[i]) {
                        px[i] = Color.TRANSPARENT;
                    } else {
                        // Borda suave: pixel encostado no fundo fica
                        // meio transparente se for clarinho (franja).
                        boolean vizinhoFundo = (x > 0 && fundo[i - 1])
                                || (x < w - 1 && fundo[i + 1])
                                || (y > 0 && fundo[i - w])
                                || (y < h - 1 && fundo[i + w]);
                        if (vizinhoFundo && fundoClaro) {
                            int c = px[i];
                            int claro = Math.min(Color.red(c),
                                    Math.min(Color.green(c), Color.blue(c)));
                            if (claro > 170) {
                                int a = Math.max(0, 255 - (claro - 170) * 3);
                                px[i] = Color.argb(a, Color.red(c),
                                        Color.green(c), Color.blue(c));
                            }
                        }
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            if (maxX < minX || maxY < minY) return origem;
            Bitmap saida = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
            // Corta o excesso transparente: personagem maior no quadro.
            int cw = maxX - minX + 1, ch = maxY - minY + 1;
            if (cw < w || ch < h) {
                Bitmap cortada = Bitmap.createBitmap(saida, minX, minY, cw, ch);
                if (cortada != saida) saida.recycle();
                return cortada;
            }
            return saida;
        } catch (Throwable e) {
            return origem;
        }
    }

    private static int tentar(int[] px, boolean[] fundo, int[] fila, int fim,
                              int i, int br, int bg, int bb, boolean fundoClaro) {
        if (!fundo[i] && ehFundo(px[i], br, bg, bb, fundoClaro)) {
            fundo[i] = true;
            fila[fim++] = i;
        }
        return fim;
    }

    private static boolean ehFundo(int c, int br, int bg, int bb,
                                   boolean fundoClaro) {
        int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
        int dr = r - br, dg = g - bg, db = b - bb;
        int dist = dr * dr + dg * dg + db * db;
        if (fundoClaro) {
            int claro = Math.min(r, Math.min(g, b));
            int espalha = Math.max(r, Math.max(g, b)) - claro;
            // Branco/cinza claro ligado à borda, ou perto da cor da borda.
            return (claro >= 185 && espalha <= 45) || dist <= 70 * 70;
        }
        return dist <= 55 * 55;
    }

    /**
     * Peso de suporte compacto: 1 no centro, cai suave e chega a
     * EXATAMENTE 0 na borda da regiao. Fora da regiao, zero — o
     * vertice fica no lugar, sem balancar a foto.
     */
    private static float peso(float nx, float ny, float cx, float cy,
                              float rx, float ry) {
        float dx = (nx - cx) / rx;
        float dy = (ny - cy) / ry;
        float d2 = dx * dx + dy * dy;
        if (d2 >= 1f) return 0f;
        float v = 1f - d2;
        return v * v;
    }

    /**
     * Malha de uma camada so. Identidade (deslocamento zero) em
     * toda a borda, fundo, tronco e pernas. So tres regioes mexem,
     * e so enquanto ela fala: cabeca, boca/queixo e maos.
     */
    private void desenharPersonagem(Canvas cv, Bitmap bmp,
                                   float esquerda, float topo,
                                   float largura, float altura,
                                   boolean recortada) {
        int malhaX = 20, malhaY = 26;
        float[] vertices = new float[(malhaX + 1) * (malhaY + 1) * 2];
        double t = (SystemClock.uptimeMillis() - inicioFalaMs) / 1000.0;
        // Regioes estimadas: recorte de corpo inteiro tem cabeca mais
        // alta; foto sem recorte (bolinha/ligacao) enquadra o rosto.
        float cabecaY = recortada ? 0.13f : 0.20f;
        float bocaY = recortada ? 0.20f : 0.30f;
        float maoY = recortada ? 0.52f : 0.78f;
        int k = 0;
        for (int iy = 0; iy <= malhaY; iy++) {
            float ny = (float) iy / malhaY;
            for (int ix = 0; ix <= malhaX; ix++) {
                float nx = (float) ix / malhaX;
                double dx = 0, dy = 0;
                {
                    double tv=(SystemClock.uptimeMillis()-inicioMs)/1000.0;
                    boolean reagindo=SystemClock.uptimeMillis()<reacaoAteMs;
                    float cabecaV=peso(nx,ny,0.50f,cabecaY,0.24f,0.16f);
                    float maoEV=peso(nx,ny,0.10f,maoY,0.12f,0.20f);
                    float maoDV=peso(nx,ny,0.90f,maoY,0.12f,0.20f);
                    if(expressao==CALMA){
                        dy+=altura*cabecaV*Math.sin(tv*1.1)*0.003;
                    }else if(expressao==INTELIGENTE){
                        dx+=largura*cabecaV*Math.sin(tv*0.9)*0.006;
                        dy+=altura*cabecaV*0.004;
                    }else if(expressao==DIVERTIDA){
                        dy+=altura*cabecaV*Math.abs(Math.sin(tv*3.2))*-0.008;
                        dy+=altura*(maoEV+maoDV)*Math.abs(Math.sin(tv*3.2))*-0.012;
                    }else{
                        dy+=altura*cabecaV*-0.005;
                        dx+=largura*(maoDV-maoEV)*0.006;
                    }
                    if(reagindo){
                        double pulso=Math.sin((reacaoAteMs-SystemClock.uptimeMillis())/1400.0*Math.PI);
                        if(reacaoRosto){
                            dy+=altura*cabecaV*pulso*-0.012;
                            dx+=largura*cabecaV*Math.sin(tv*10)*0.006*pulso;
                        }else{
                            dy+=altura*(maoEV+maoDV)*pulso*-0.035;
                            dx+=largura*(maoEV*Math.sin(tv*9)+maoDV*Math.sin(tv*9+1.5))*0.018*pulso;
                        }
                    }
                }
                if (falando) {
                    float cabeca = peso(nx, ny, 0.50f, cabecaY, 0.24f, 0.16f);
                    float boca = peso(nx, ny, 0.50f, bocaY, 0.13f, 0.07f);
                    float maoEsq = peso(nx, ny, 0.10f, maoY, 0.12f, 0.20f);
                    float maoDir = peso(nx, ny, 0.90f, maoY, 0.12f, 0.20f);
                    // Cabeca: aceno curto, sem arrastar o corpo.
                    dx += largura * cabeca * Math.sin(t * 3.4) * 0.012;
                    dy += altura * cabeca * Math.sin(t * 6.8) * 0.006;
                    // Boca/queixo: abre e fecha em ritmo de silaba.
                    dy += altura * boca
                            * (Math.sin(t * 13.0) * 0.5 + 0.5) * 0.014;
                    // Maos: gesticulam alternadas, so nas laterais.
                    dx += largura * (maoEsq * Math.sin(t * 4.8) * 0.020
                            + maoDir * Math.sin(t * 4.8 + 1.7) * 0.020);
                    dy += altura * (maoEsq
                                    * (Math.sin(t * 4.8) * 0.5 + 0.5) * -0.022
                            + maoDir
                                    * (Math.sin(t * 4.8 + 1.7) * 0.5 + 0.5)
                                    * -0.022);
                }
                vertices[k++] = esquerda + nx * largura + (float) dx;
                vertices[k++] = topo + ny * altura + (float) dy;
            }
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        cv.drawBitmapMesh(bmp, malhaX, malhaY, vertices, 0,
                null, 0, p);
    }

    @Override protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float raio = Math.min(w, h) / 2f;
        cv.save();
        if (!modoLigacao) {
            Path circulo = new Path();
            circulo.addCircle(w / 2f, h / 2f, raio, Path.Direction.CW);
            cv.clipPath(circulo);
        }
        // Fundo atras quieto: so a personagem da foto mexe.
        cv.drawColor(Color.BLACK);

        if (foto != null && !foto.isRecycled()) {
            if (personagem != null && !personagem.isRecycled()
                    && recorteUtil) {
                // Personagem recortada, uma camada so: identidade
                // fora de cabeca/boca/maos, fundo preto parado.
                // 94.0: na bolinha do perfil ela PREENCHE o tamanho
                // combinando, sem deformar e sem ficar pequena no
                // meio (print dele), foco no rosto/personagem no
                // alto. Na ligacao continua cabendo inteira.
                float e = modoLigacao
                        ? Math.min(w * 1.06f / personagem.getWidth(),
                                h * 1.06f / personagem.getHeight())
                        : Math.max(w / personagem.getWidth(),
                                h / personagem.getHeight());
                float pw = personagem.getWidth() * e;
                float ph = personagem.getHeight() * e;
                float py = modoLigacao
                        ? (h - ph) / 2f - h * 0.02f
                        : (ph > h ? -ph * 0.02f : (h - ph) / 2f);
                desenharPersonagem(cv, personagem,
                        (w - pw) / 2f, py, pw, ph, true);
            } else {
                // Sem recorte limpo: a propria foto numa camada so,
                // malha identidade fora de cabeca/boca/maos. Nada de
                // foto parada + mascara mexendo por cima (duplicava).
                float escalaFoto = Math.max(w / foto.getWidth(),
                        h / foto.getHeight());
                float fotoW = foto.getWidth() * escalaFoto;
                float fotoH = foto.getHeight() * escalaFoto;
                float fotoX = (w - fotoW) / 2f;
                // 94.0: preenche a bolinha sem deformar, foco no
                // rosto no alto, fundo preto atras.
                float fotoY = fotoH > h ? -fotoH * 0.02f : (h - fotoH) / 2f;
                desenharPersonagem(cv, foto, fotoX, fotoY,
                        fotoW, fotoH, false);
            }
        }
        cv.restore();
        desenharFuturista111(cv,w,h,raio);
        if (falando) {
            // Aro fixo ao falar: sem pulsar, para nada parecer
            // balancar junto com a foto.
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(2f, raio * 0.05f));
            p.setColor(Color.argb(220, 167, 139, 250));
            if (modoLigacao) {
                float m = p.getStrokeWidth() / 2f + 2f;
                cv.drawRoundRect(new RectF(m, m, w - m, h - m),
                        36f, 36f, p);
            } else {
                cv.drawCircle(w / 2f, h / 2f, raio - p.getStrokeWidth() / 2f, p);
            }
            p.setStyle(Paint.Style.FILL);
        }
    }

    /** 111.0: holograma futurista sobre a foto (sem trocar a foto):
     * anel de luz, arcos orbitais, piscada e selo da expressao.
     * Calma=azul lento, Inteligente=violeta/ciano com circuito,
     * Divertida=rosa com sorriso/piscada, Confiante=verde firme. */
    private void desenharFuturista111(Canvas cv,float w,float h,float raio){
        long agora=SystemClock.uptimeMillis();
        double t=(agora-inicioMs)/1000.0;
        boolean reagindo=agora<reacaoAteMs;
        int cor;
        switch(expressao){
            case INTELIGENTE: cor=Color.rgb(167,139,250); break;
            case DIVERTIDA: cor=Color.rgb(244,114,182); break;
            case CONFIANTE: cor=Color.rgb(52,255,170); break;
            default: cor=Color.rgb(56,189,248);
        }
        float cx=w/2f, cy=h/2f;
        float rBase=modoLigacao?Math.min(w,h)/2f-6f:raio-3f;
        float pulso=reagindo?(float)Math.sin((reacaoAteMs-agora)/1400.0*Math.PI):0f;
        float respiro=expressao==CALMA?(float)Math.sin(t*1.1)*1.5f:0f;
        // anel principal
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(2.5f,rBase*0.045f)*(1f+pulso*0.8f));
        p.setColor(Color.argb(reagindo?255:210,Color.red(cor),Color.green(cor),Color.blue(cor)));
        if(modoLigacao){
            float m=p.getStrokeWidth()/2f+3f;
            cv.drawRoundRect(new RectF(m,m,w-m,h-m),36f,36f,p);
        }else{
            cv.drawCircle(cx,cy,rBase+respiro,p);
        }
        // arcos orbitais girando (velocidade por expressao)
        double vel=expressao==DIVERTIDA?90:expressao==INTELIGENTE?55:expressao==CONFIANTE?35:18;
        float ini=(float)((t*vel)%360);
        p.setStrokeWidth(Math.max(2f,rBase*0.03f));
        p.setColor(Color.argb(170,Color.red(cor),Color.green(cor),Color.blue(cor)));
        RectF arco=new RectF(cx-rBase*0.92f,cy-rBase*0.92f,cx+rBase*0.92f,cy+rBase*0.92f);
        cv.drawArc(arco,ini,70,false,p);
        cv.drawArc(arco,ini+180,45,false,p);
        if(expressao==INTELIGENTE){
            // circuito/holograma: pontinhos ligados no topo
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<4;i++){
                double a=Math.toRadians(ini+i*90);
                float px=cx+(float)Math.cos(a)*rBase*0.92f;
                float py=cy+(float)Math.sin(a)*rBase*0.92f;
                p.setColor(Color.argb(230,103,232,249));
                cv.drawCircle(px,py,Math.max(2f,rBase*0.035f),p);
            }
        }
        // piscada suave (e piscada divertida de um olho)
        long ciclo=agora%3400;
        boolean piscando=ciclo<130 || (expressao==DIVERTIDA && ciclo>1700 && ciclo<1850);
        if(foto!=null && !modoLigacao){
            float olhoY=cy-rBase*0.18f, olhoDX=rBase*0.30f, olhoW=rBase*0.16f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.8f,rBase*0.028f));
            p.setColor(Color.argb(piscando?220:90,255,255,255));
            if(piscando){
                cv.drawLine(cx-olhoDX-olhoW,olhoY,cx-olhoDX+olhoW,olhoY,p);
                if(expressao!=DIVERTIDA || ciclo<130)
                    cv.drawLine(cx+olhoDX-olhoW,olhoY,cx+olhoDX+olhoW,olhoY,p);
            }
        }
        // selo da expressao no canto inferior direito
        float sr=Math.max(9f,rBase*0.24f)*(1f+pulso*0.25f);
        float sx=cx+rBase*0.68f, sy=cy+rBase*0.68f;
        if(modoLigacao){ sx=w-sr-10f; sy=h-sr-10f; }
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.argb(225,10,12,20));
        cv.drawCircle(sx,sy,sr,p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f,sr*0.14f));
        p.setColor(cor);
        cv.drawCircle(sx,sy,sr-p.getStrokeWidth()/2f,p);
        p.setStrokeWidth(Math.max(2f,sr*0.16f));
        if(expressao==CALMA){
            // onda calma
            Path onda=new Path();
            onda.moveTo(sx-sr*0.5f,sy);
            onda.quadTo(sx-sr*0.25f,sy-sr*0.35f,sx,sy);
            onda.quadTo(sx+sr*0.25f,sy+sr*0.35f,sx+sr*0.5f,sy);
            cv.drawPath(onda,p);
        }else if(expressao==INTELIGENTE){
            // losango/circuito
            Path d=new Path();
            d.moveTo(sx,sy-sr*0.5f); d.lineTo(sx+sr*0.42f,sy);
            d.lineTo(sx,sy+sr*0.5f); d.lineTo(sx-sr*0.42f,sy); d.close();
            cv.drawPath(d,p);
            p.setStyle(Paint.Style.FILL); cv.drawCircle(sx,sy,sr*0.14f,p);
        }else if(expressao==DIVERTIDA){
            // sorriso + olhos
            cv.drawArc(new RectF(sx-sr*0.45f,sy-sr*0.35f,sx+sr*0.45f,sy+sr*0.55f),15,150,false,p);
            p.setStyle(Paint.Style.FILL);
            cv.drawCircle(sx-sr*0.28f,sy-sr*0.22f,sr*0.10f,p);
            cv.drawCircle(sx+sr*0.28f,sy-sr*0.22f,sr*0.10f,p);
        }else{
            // chevron confiante para cima
            Path c=new Path();
            c.moveTo(sx-sr*0.45f,sy+sr*0.25f);
            c.lineTo(sx,sy-sr*0.35f);
            c.lineTo(sx+sr*0.45f,sy+sr*0.25f);
            cv.drawPath(c,p);
        }
        p.setStyle(Paint.Style.FILL);
    }
}
