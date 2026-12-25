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
            String n = " " + normalizar(r) + " ";
            for (String frase : FRASES) {
                if (n.contains(" " + frase + " ") || n.contains(" " + frase)) return true;
            }
        }
        return false;
    }
}
