package com.eduardo.olaandroid;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Credencial individual da Vivi, cifrada com chave não exportável do Android Keystore. */
public final class AutenticacaoVivi {
    private static final String ALIAS = "vivi_device_token_aes_v1";
    private static final String PREFS = "vivi_auth_secure_v1";
    private static final String TOKEN = "token_ciphertext";
    private static final String IV = "token_iv";
    private AutenticacaoVivi() {}

    private static SecretKey chave() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        java.security.Key existente = ks.getKey(ALIAS, null);
        if (existente instanceof SecretKey) return (SecretKey) existente;
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setUserAuthenticationRequired(false)
                .build());
        return kg.generateKey();
    }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void guardarToken(Context c, String token) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, chave());
        byte[] iv = cipher.getIV();
        byte[] encrypted = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));
        boolean salvo;
        try {
            salvo = prefs(c).edit()
                    .putString(TOKEN, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                    .putString(IV, Base64.encodeToString(iv, Base64.NO_WRAP)).commit();
        } finally {
            Arrays.fill(encrypted, (byte) 0);
            Arrays.fill(iv, (byte) 0);
        }
        if (!salvo) {
            limpar(c);
            throw new Exception("Não foi possível salvar a credencial protegida neste celular.");
        }
        String conferido = lerToken(c);
        if (!token.equals(conferido)) {
            limpar(c);
            throw new Exception("A credencial salva não passou na verificação local.");
        }
    }

    public static String lerToken(Context c) throws Exception {
        SharedPreferences p = prefs(c);
        String ct = p.getString(TOKEN, null), ivs = p.getString(IV, null);
        if (ct == null || ivs == null) return null;
        byte[] encrypted = Base64.decode(ct, Base64.NO_WRAP);
        byte[] iv = Base64.decode(ivs, Base64.NO_WRAP);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, chave(), new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            p.edit().remove(TOKEN).remove(IV).commit();
            throw new Exception("A credencial local foi invalidada; ative este dispositivo novamente.", e);
        } finally {
            Arrays.fill(encrypted, (byte) 0);
            Arrays.fill(iv, (byte) 0);
        }
    }

    public static boolean ativo(Context c) {
        try { String t = lerToken(c); return t != null && !t.isEmpty(); }
        catch (Exception e) { return false; }
    }

    /** O código de enrolamento só transita por TLS e nunca é persistido. */
    public static void enrolar(Context context, String baseUrl, String code) throws Exception {
        if (code == null || code.trim().length() < 12)
            throw new Exception("Código de ativação inválido.");
        String base = baseUrl == null ? "" : baseUrl.trim().replaceAll("/+$", "");
        URL origem = new URL(base);
        if (!"https".equalsIgnoreCase(origem.getProtocol())
                || origem.getHost() == null || origem.getHost().isEmpty()
                || origem.getUserInfo() != null
                || (origem.getPath() != null && !origem.getPath().isEmpty()
                    && !"/".equals(origem.getPath()))
                || origem.getQuery() != null || origem.getRef() != null)
            throw new Exception("Informe somente a origem HTTPS do Worker, sem usuário, caminho, consulta ou fragmento.");
        URL url = new URL(base + "/v1/device/enroll");
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        try {
            // O código administrativo não pode acompanhar redirecionamentos.
            con.setInstanceFollowRedirects(false);
            con.setRequestMethod("POST");
            con.setConnectTimeout(8000);
            con.setReadTimeout(12000);
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);
            JSONObject body = new JSONObject().put("code", code.trim());
            try (OutputStream out = con.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            int status = con.getResponseCode();
            InputStream in = status >= 200 && status < 300 ? con.getInputStream() : con.getErrorStream();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            if (in != null) try (InputStream stream = in) {
                byte[] buf = new byte[2048]; int n;
                while ((n = stream.read(buf)) != -1) bytes.write(buf, 0, n);
            }
            JSONObject result = new JSONObject(bytes.toString("UTF-8"));
            if (status < 200 || status >= 300 || !result.optBoolean("ok"))
                throw new Exception("Ativação recusada pelo servidor (HTTP " + status + ").");
            String token = result.optString("token", "");
            if (!token.matches("[A-Za-z0-9_-]{40,60}"))
                throw new Exception("O servidor não devolveu uma credencial válida.");
            guardarToken(context, token);
            token = null;
        } finally { con.disconnect(); }
    }

    /** Só envia o Bearer à origem HTTPS exata configurada para o Worker. */
    public static void aplicar(HttpURLConnection con, Context context,
            String workerBaseUrl) throws Exception {
        if (con == null || workerBaseUrl == null || workerBaseUrl.trim().isEmpty())
            throw new Exception("Endereço do servidor inválido; credencial não enviada.");
        URL destino = con.getURL();
        URL worker = new URL(workerBaseUrl.trim());
        String caminhoWorker = worker.getPath();
        boolean workerEhOrigem = "https".equalsIgnoreCase(worker.getProtocol())
                && worker.getHost() != null && !worker.getHost().isEmpty()
                && worker.getUserInfo() == null
                && (caminhoWorker == null || caminhoWorker.isEmpty()
                    || "/".equals(caminhoWorker))
                && worker.getQuery() == null && worker.getRef() == null;
        int portaDestino = destino.getPort() == -1 ? destino.getDefaultPort() : destino.getPort();
        int portaWorker = worker.getPort() == -1 ? worker.getDefaultPort() : worker.getPort();
        boolean mesmaOrigem = workerEhOrigem
                && "https".equalsIgnoreCase(destino.getProtocol())
                && destino.getUserInfo() == null
                && destino.getHost() != null && worker.getHost() != null
                && destino.getHost().equalsIgnoreCase(worker.getHost())
                && portaDestino == portaWorker;
        if (!mesmaOrigem)
            throw new Exception("Por segurança, o token só pode ser enviado ao Worker HTTPS configurado.");
        // HttpURLConnection segue redirects por padrão em algumas configurações.
        // Bloqueá-los evita encaminhar o Authorization para outra origem.
        con.setInstanceFollowRedirects(false);
        String token = lerToken(context);
        // 131.0 compat: servidor atual ainda sem auth implantada;
        // sem token segue sem cabecalho em vez de quebrar o chat.
        // Com token, envia so para a origem exata acima.
        if (token == null || token.isEmpty()) return;
        con.setRequestProperty("Authorization", "Bearer " + token);
        token = null;
    }

    public static void limpar(Context c) {
        prefs(c).edit().remove(TOKEN).remove(IV).commit();
    }
}
