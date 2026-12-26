#!/usr/bin/env python3
"""Valida a configuração local do Cloudflare antes de qualquer deploy."""
from __future__ import annotations
import argparse
import re
import sys
import tomllib
from pathlib import Path

HEX_ID = re.compile(r"^[a-f0-9]{32}$", re.I)
DATE = re.compile(r"^\d{4}-\d{2}-\d{2}$")


def validate(config: dict) -> list[str]:
    errors: list[str] = []
    if config.get("name") != "vivi":
        errors.append("name deve ser 'vivi'")
    if config.get("main") != "worker.js":
        errors.append("main deve apontar para worker.js")
    if not DATE.fullmatch(str(config.get("compatibility_date", ""))):
        errors.append("compatibility_date ausente ou inválida")

    kv = config.get("kv_namespaces", [])
    matches = [item for item in kv if item.get("binding") == "VIVI_DEVICES"]
    if len(matches) != 1:
        errors.append("deve existir exatamente um binding KV VIVI_DEVICES")
    elif not HEX_ID.fullmatch(str(matches[0].get("id", ""))):
        errors.append("VIVI_DEVICES.id deve ser o ID real de 32 caracteres hexadecimais; placeholder não é aceito")

    do = config.get("durable_objects", {}).get("bindings", [])
    guards = [item for item in do if item.get("name") == "VIVI_ENROLLMENT_GUARD"]
    if len(guards) != 1 or guards[0].get("class_name") != "ViviEnrollmentGuard":
        errors.append("binding Durable Object VIVI_ENROLLMENT_GUARD inválido ou ausente")

    migrations = config.get("migrations", [])
    migration_classes = [name for migration in migrations for name in migration.get("new_sqlite_classes", [])]
    if migration_classes.count("ViviEnrollmentGuard") != 1:
        errors.append("deve haver exatamente uma migration SQLite para ViviEnrollmentGuard")
    tags = [migration.get("tag") for migration in migrations]
    if len(tags) != len(set(tags)):
        errors.append("tags de migration devem ser únicas")
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("config", nargs="?", default=str(Path(__file__).with_name("wrangler.toml")))
    args = parser.parse_args()
    try:
        with open(args.config, "rb") as handle:
            config = tomllib.load(handle)
    except (OSError, tomllib.TOMLDecodeError) as exc:
        print(f"ERRO: não foi possível ler TOML: {exc}", file=sys.stderr)
        return 2
    errors = validate(config)
    if errors:
        print("DEPLOY BLOQUEADO — configuração incompleta:")
        for error in errors:
            print(f"- {error}")
        print("Nenhuma publicação foi executada.")
        return 1
    print("Configuração estrutural aprovada.")
    print("ATENÇÃO: confirme separadamente o secret VIVI_ENROLLMENT_CODE no Cloudflare antes do deploy.")
    print("Este preflight não publica o Worker nem testa credenciais remotas.")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
