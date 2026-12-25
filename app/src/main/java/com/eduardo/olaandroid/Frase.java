package com.eduardo.olaandroid;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

final class Frase {
    // Principal: "Vivi". "Android 18", "Sexta-Feira" e "Olá Android" ficam como reserva.
    private static final String[] FRASES = {
            "vivi se ative",
            "vivi se ativa",
            "ola vivi",
            "ei vivi",
            "hey vivi",
            "vivi",
            "android 18 se ative",
            "android 18 se ativa",
            "android dezoito se ative",
            "android dezoito se ativa",
            "ola android 18",
            "ola android dezoito",
            "ei android 18",
            "ei android dezoito",
            "hey android 18",
            "hey android dezoito",
            "androide dezoito",
            "android dezoito",
            "android 18",
            "sexta feira se ative",
            "sexta feira se ativa",
            "ola sexta feira",
            "ei sexta feira",
            "hey sexta feira",
            "sexta feira",
            "cesta feira",
            "ola android",
            "ola androide",
            "o la android",
            "android se ative",
            "android se ativa",
            "android ative",
            "ei android",
            "hey android"
    };

    private Frase() {}

    static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return semAcento.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9 ]+", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    static boolean contemFrase(List<String> resultados) {
        if (resultados == null) return false;
        for (String r : resultados) {
            if (extrairComando(r) != null) return true;
        }
        return false;
    }

    /**
     * 23.0: separa o nome do comando falado junto.
     * Retorna null se não ouviu o nome, "" se ouviu só o nome e o resto
     * da frase (o comando) se ele mandou algo junto: "Vivi troca sua foto"
     * vira "troca sua foto". Comando antes do nome também vale.
     */
    static String extrairComando(String resultado) {
        if (resultado == null) return null;
        String n = " " + normalizar(resultado) + " ";
        for (String frase : FRASES) {
            String alvo = " " + frase + " ";
            int i = n.indexOf(alvo);
            if (i < 0) continue;
            String antes = n.substring(0, i).trim();
            String depois = n.substring(i + alvo.length()).trim();
            String comando = (antes + " " + depois).trim();
            // Tira enchimento comum do começo, sem apagar o pedido.
            comando = comando.replaceFirst(
                    "^(por favor|eu quero que voce|quero que voce|eu quero|quero) ", "");
            return comando.trim();
        }
        return null;
    }
}
