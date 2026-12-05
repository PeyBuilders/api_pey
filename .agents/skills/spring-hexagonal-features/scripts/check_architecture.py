#!/usr/bin/env python3
"""Audita un proyecto Spring Boot organizado en core/ + features/<f>/{domain,application,infrastructure}.

Uso: python3 check_architecture.py <ruta a src/main/java>
Sale con código 1 si encuentra violaciones.
"""
import os
import re
import sys
from collections import defaultdict

LAYERS = {"domain": 0, "application": 1, "infrastructure": 2}
IMPORT_RE = re.compile(r"^import (?:static )?([\w.]+)(?:\.\*)?;", re.M)
TOP_TYPE_RE = re.compile(
    r"^(?:public |final |abstract |sealed |non-sealed )*(?:class|interface|enum|record|@interface) (\w+)", re.M)
NESTED_TYPE_RE = re.compile(
    r"^\s{4,}(?:public |private |protected |static |final |abstract )*(?:class|interface|enum|record) (\w+)", re.M)


def strip_strings(src):
    out, i, n = [], 0, len(src)
    while i < n:
        if src.startswith('"""', i):
            j = src.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append('""'); i = j
        elif src[i] in "\"'":
            q, j = src[i], i + 1
            while j < n and src[j] != q:
                j += 2 if src[j] == "\\" else 1
            out.append(q + q); i = j + 1
        else:
            out.append(src[i]); i += 1
    return "".join(out)


def find_base(root):
    for dirpath, dirnames, _ in os.walk(root):
        if "features" in dirnames:
            return dirpath
    return None


def main():
    if len(sys.argv) != 2:
        print(__doc__)
        sys.exit(2)
    base = find_base(sys.argv[1])
    if not base:
        print("No se encontró una carpeta features/ bajo", sys.argv[1])
        sys.exit(2)
    pkg_base = os.path.relpath(base, sys.argv[1]).replace(os.sep, ".")
    feat_pkg = re.escape(pkg_base + ".features")
    core_pkg = pkg_base + ".core"

    v = defaultdict(list)
    cross = defaultdict(set)
    count = 0

    for dirpath, _, files in os.walk(base):
        for name in files:
            if not name.endswith(".java"):
                continue
            count += 1
            path = os.path.join(dirpath, name)
            rel = os.path.relpath(path, base)
            parts = rel.split(os.sep)
            src = open(path, encoding="utf-8").read()
            code = strip_strings(src)
            imports = IMPORT_RE.findall(src)

            tops = TOP_TYPE_RE.findall(code)
            if len(tops) != 1:
                v["Una clase por archivo"].append(f"{rel}: {tops or 'sin tipo'}")
            elif tops[0] != name[:-5]:
                v["Una clase por archivo"].append(f"{rel}: el tipo se llama {tops[0]}")
            nested = NESTED_TYPE_RE.findall(code)
            if nested:
                v["Sin clases anidadas"].append(f"{rel}: {nested}")
            if "//" in code or "/*" in code:
                v["Sin comentarios"].append(rel)

            if parts[0] == "core":
                for imp in imports:
                    if re.match(feat_pkg, imp):
                        v["core no importa features"].append(f"{rel} -> {imp}")
                continue
            if parts[0] != "features" or len(parts) < 4 or parts[2] not in LAYERS:
                continue

            feat, layer = parts[1], parts[2]
            for imp in imports:
                m = re.match(feat_pkg + r"\.(\w+)\.(\w+)", imp)
                if m:
                    f2, l2 = m.groups()
                    if l2 in LAYERS and LAYERS[l2] > LAYERS[layer]:
                        v["Regla de dependencia (capa externa)"].append(f"{rel} -> {imp}")
                    if f2 != feat:
                        cross[feat].add(f2)
                        if l2 != "domain":
                            v["Entre features solo se depende del domain"].append(f"{rel} -> {imp}")
                if layer == "domain" and (imp.startswith(("org.springframework", "jakarta"))
                                          or imp.startswith(core_pkg)):
                    v["domain sin Spring/Jakarta/core"].append(f"{rel} -> {imp}")
                if layer == "application" and imp.startswith("org.springframework"):
                    v["application sin Spring"].append(f"{rel} -> {imp}")

            forbidden = re.findall(
                r"@(?:[\w.]+\.)?(RestController|RequestMapping|GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping"
                r"|RequestBody|PathVariable|Valid|Service|Component|Repository|Transactional)\b", code)
            if forbidden:
                v["Sin anotaciones MVC/estereotipos en features (usar routes + dependencies)"].append(
                    f"{rel}: {sorted(set('@' + f for f in forbidden))}")
            if re.search(r"\b(double|float|Double|Float)\b", code):
                v["Dinero y decimales con BigDecimal (sin double/float)"].append(rel)
            if layer == "domain" and re.search(r"@(?:lombok\.)?Setter\b", code):
                v["domain sin @Setter"].append(rel)
            if layer == "application" and re.search(r"@(?:[\w.]+\.)?(Service|Component|Repository|Transactional)\b", code):
                v["application sin anotaciones de Spring"].append(rel)

            if layer == "application" and len(parts) > 3 and parts[3] == "dto":
                sub = parts[4] if len(parts) > 5 else None
                cls = name[:-5]
                if sub not in ("request", "response"):
                    v["DTOs en dto/request o dto/response"].append(rel)
                elif sub == "request" and not cls.endswith("Request"):
                    v["Nombres de DTOs"].append(f"{rel}: debe terminar en Request")
                elif sub == "response" and not cls.endswith(("Response", "Result")):
                    v["Nombres de DTOs"].append(f"{rel}: debe terminar en Response o Result")
            if layer == "application" and len(parts) > 3 and parts[3] == "usecases":
                if not re.search(r"public \S.* execute\(", code):
                    v["Casos de uso con execute()"].append(rel)

    if not os.path.isfile(os.path.join(base, "Main.java")):
        v["Clase principal Main"].append(f"no existe {os.path.join(os.path.relpath(base, sys.argv[1]), 'Main.java')}")
    if re.search(r"(^|\.)(ejemplo|example)(\.|$)", pkg_base):
        v["Paquete con el nombre real del proyecto"].append(pkg_base)

    def has_cycle(node, stack):
        for nxt in cross.get(node, ()):
            if nxt in stack or has_cycle(nxt, stack | {nxt}):
                return True
        return False

    if any(has_cycle(f, {f}) for f in cross):
        v["Sin ciclos entre features"].append(
            "; ".join(f"{k} -> {sorted(s)}" for k, s in sorted(cross.items())))

    print(f"Archivos analizados: {count}")
    print("Dependencias entre features:")
    for k, s in sorted(cross.items()):
        print(f"  {k} -> {sorted(s)}")
    if not v:
        print("OK: sin violaciones")
        sys.exit(0)
    for rule, items in v.items():
        print(f"\n[X] {rule} ({len(items)})")
        for it in items:
            print(f"    {it}")
    sys.exit(1)


if __name__ == "__main__":
    main()
