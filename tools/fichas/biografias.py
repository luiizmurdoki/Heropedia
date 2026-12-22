"""Baixa os resumos da Wikipédia em português para os artigos escolhidos em artigos.json.

Uso: python3 biografias.py biografias.json
Respeita o Retry-After da API e retoma de onde parou.
"""
import json
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

API = "https://pt.wikipedia.org/w/api.php?"
LIMITE = 700


def consultar(parametros):
    pedido = urllib.request.Request(API + urllib.parse.urlencode(parametros), headers={"User-Agent": "generic-research-client/1.0"})
    for tentativa in range(12):
        try:
            return json.load(urllib.request.urlopen(pedido, timeout=30))
        except urllib.error.HTTPError as erro:
            if erro.code not in (429, 503):
                raise
            time.sleep(int(erro.headers.get("Retry-After") or 15 * (tentativa + 1)) + 1)
    sys.exit("A Wikipédia continua recusando; rode de novo mais tarde.")


def baixar(titulos, textos, salvar):
    """textos: {título pedido: [título final, introdução]}. A resposta pode vir em partes ("continue")."""
    pendentes = [t for t in titulos if t not in textos]
    for i in range(0, len(pendentes), 20):
        lote = pendentes[i:i + 20]
        pedido = dict(action="query", format="json", formatversion=2, redirects=1, prop="extracts", exintro=1,
                      explaintext=1, exlimit=20, titles="|".join(lote))
        continua = {}
        while continua is not None:
            resposta = consultar({**pedido, **continua})
            destino = {r["from"]: r["to"] for r in resposta["query"].get("redirects", [])}
            paginas = {p["title"]: p.get("extract") for p in resposta["query"]["pages"]}
            for t in lote:
                if paginas.get(destino.get(t, t)):
                    textos[t] = [destino.get(t, t), paginas[destino.get(t, t)]]
            continua = resposta.get("continue")
            time.sleep(3)
        for t in lote:
            textos.setdefault(t, [t, ""])
        salvar()


def limpar(texto):
    """Primeiras frases inteiras, até LIMITE caracteres, sem restos de pronúncia e referência."""
    texto = re.sub(r"\[\d+\]|\u200b", "", texto)
    texto = re.sub(r"\s*\(\s*(?:/[^/()]+/|\[[^\]()]+\])\s*\)", "", texto)
    texto = re.sub(r"\(\s*(?:/[^/()]+/|\[[^\]()]+\])[^;()]*;\s*", "(", texto)
    texto = re.sub(r"\(\s*[;,]\s*", "(", texto)
    texto = re.sub(r"\s*\(\s*\)", "", texto)
    texto = re.sub(r"\s+([,.;])", r"\1", re.sub(r"\s+", " ", texto)).strip()
    if len(texto) <= LIMITE:
        return texto
    fins = [m.end() for m in re.finditer(r"(?<![A-Z])(?<!\b[Dd]r)(?<!\b[Ss]r)(?<!\bSt)(?<!\bJr)(?<!\bvol)[.!?][\"”»)]?(?=\s+[A-ZÀ-Ú\"“])", texto) if m.end() <= LIMITE]
    return texto[:fins[-1]] if fins and fins[-1] > 120 else texto[:LIMITE].rsplit(" ", 1)[0].rstrip(",;") + "…"


def serve(titulo, texto):
    """Artigos apagados viram redirecionamento para listas, que não falam do personagem."""
    return bool(texto) and not titulo.startswith(("Lista de", "Vilões de")) and "pode significar" not in texto[:200]


if __name__ == "__main__":
    destino = Path(sys.argv[1])
    cache = destino.with_suffix(".cache.json")
    artigos = json.loads((Path(__file__).parent / "artigos.json").read_text())
    textos = json.loads(cache.read_text()) if cache.exists() else {}
    baixar(sorted(set(artigos.values())), textos, lambda: cache.write_text(json.dumps(textos, ensure_ascii=False)))
    saida = {}
    for id_, titulo in artigos.items():
        final, texto = textos[titulo]
        if serve(final, texto):
            saida[id_] = {"text": limpar(texto), "url": "https://pt.wikipedia.org/wiki/" + urllib.parse.quote(final.replace(" ", "_"), safe="()_,'!")}
        else:
            print("sem resumo:", id_, titulo, "→", final)
    destino.write_text(json.dumps(saida, ensure_ascii=False, indent=1))
    print(len(saida), "resumos")
