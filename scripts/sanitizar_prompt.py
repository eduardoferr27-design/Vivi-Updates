"""Remove credenciais acidentais antes de enviar código a modelos externos."""
import re

_PATTERNS = (
    # Chaves conhecidas de provedores e tokens de serviços.
    (re.compile(r"\bAIza[0-9A-Za-z_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bgh[pousr]_[A-Za-z0-9]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bAKIA[0-9A-Z]{16}\b"), "[SEGREDO_REMOVIDO]"),
    (re.compile(r"\bsk-[A-Za-z0-9_-]{20,}\b"), "[SEGREDO_REMOVIDO]"),
    # Cabeçalho de autenticação e JWTs.
    (re.compile(r"(?i)\bBearer\s+[A-Za-z0-9._~+/=-]{12,}"), "Bearer [SEGREDO_REMOVIDO]"),
    (re.compile(r"\beyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{8,}\b"), "[JWT_REMOVIDO]"),
    # Valores associados a nomes de campos sensíveis em código/configuração.
    (re.compile(
        r'''(?i)(\b(?:api[_-]?key|access[_-]?token|refresh[_-]?token|client[_-]?secret|secret|password|passwd|private[_-]?key)\b\s*[:=]\s*)(["']?)([^\s,"'})]+)'''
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
