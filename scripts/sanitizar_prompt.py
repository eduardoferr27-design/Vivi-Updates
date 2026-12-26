"""Remove credenciais acidentais antes de enviar código a modelos externos."""
import re

_PATTERNS = (
    (re.compile(r"\beyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\b"), "[JWT_REMOVIDO]"),
    # Chaves conhecidas de provedores e tokens de serviços.
    (re.compile(r"\bAIza[0-9A-Za-z_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bgh[pousr]_[A-Za-z0-9]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bAKIA[0-9A-Z]{16}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bsk-[A-Za-z0-9_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bgithub_pat_[A-Za-z0-9_]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bya29\.[A-Za-z0-9_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bxox[baprs]-[A-Za-z0-9-]{10,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bAIza[0-9A-Za-z_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    # URL com usuario:senha@ e parametros sensiveis na query.
    (re.compile(r"(?i)(https?://)[^/\s:@]+:[^/\s@]+@"), r"\1[SEGREDO_REMOVIDO]@"),
    (re.compile(r"(?i)([?&](?:api[_-]?key|access[_-]?token|token|secret|password|key)=)[^&\s]+"), r"\1[SEGREDO_REMOVIDO]"),
    (re.compile(r"(?i)\b(?:authorization|cookie|x-goog-api-key|x-api-key)\s*[:=]\s*[^\s,;]+"), "[SEGREDO_REMOVIDO]"),
    # CPF e e-mail pessoal nao vao para provedor externo.
    (re.compile(r"\b\d{3}\.\d{3}\.\d{3}-\d{2}\b"), "[DADO_PRIVADO_REMOVIDO]"),
    (re.compile(r"\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b"), "[DADO_PRIVADO_REMOVIDO]"),
    # Cabeçalho de autenticação e JWTs.
    (re.compile(r"(?i)\bBearer\s+[A-Za-z0-9._~+/=-]{12,}"), "Bearer [SEGREDO_REMOVIDO]"),
    # Valores associados a nomes de campos sensíveis em código/configuração.
    (re.compile(
        r'''(?i)(\b(?:api[_-]?key|access[_-]?token|refresh[_-]?token|client[_-]?secret|secret|password|passwd|private[_-]?key|keystore[_-]?password|key[_-]?password|storepass|keypass|enrollment[_-]?code)\b\s*[:=]\s*)(["']?)([^\s,"'})]+)'''
    ), r"\1\2[SEGREDO_REMOVIDO]"),
    # Blocos PEM completos.
    (re.compile(r"-----BEGIN [A-Z ]*PRIVATE KEY-----.*?-----END [A-Z ]*PRIVATE KEY-----", re.S), "[CHAVE_PRIVADA_REMOVIDA]"),
)


def sanitizar_prompt(texto: str) -> str:
    """Redige padrões comuns de credenciais sem alterar o restante do pedido."""
    seguro = str(texto)
    for padrao, substituicao in _PATTERNS:
        seguro = padrao.sub(substituicao, seguro)
    return seguro
