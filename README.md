# Vivi

Aplicativo Android da Vivi (pacote `com.eduardo.olaandroid`), Java puro, sem Gradle.

## Como ela se atualiza sem a Android

1. No aplicativo, toque longo na foto → **🧬 Pedir mudança de código**.
2. Eduardo escreve o que quer; a Vivi prepara o pedido com o Gemini dele,
   confirma com ele e envia um pedido (issue `[Vivi] ...`) para este repositório.
3. O GitHub Actions (`.github/workflows/vivi-auto.yml`) pede a mudança ao
   Gemini, aplica, sobe a versão, monta e assina o APK com a mesma chave e
   publica em **Releases**.
4. No celular, a Vivi avisa em **Atualizar aplicativo** e Eduardo aprova instalar.
   Nada instala sozinho.

## Segredos necessários (Settings → Secrets and variables → Actions)

- `GEMINI_API_KEY` — a mesma chave do cérebro da Vivi.
- `VIVI_KEYSTORE_B64` — a chave de assinatura em base64 (arquivo deixado pela
  Android no Drive do Eduardo). Sem ela, a versão nova não instala por cima.

A chave do GitHub que a Vivi usa para enviar o pedido fica só no celular dele,
colada dentro do aplicativo — nunca neste repositório.

## Montar na mão

Requer JDK 17 e Android SDK (platform 34, build-tools 34.0.0): `./build.sh`
