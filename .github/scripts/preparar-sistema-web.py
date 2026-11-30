#!/usr/bin/env python3
# =============================================================================
# Projeto    : Gestão de Clínica Veterinária — Grupo G08 — LDS 2026/2027
# Issue      : I142 — Integrar a compilação, a análise estática e os testes do
#              frontend web na pipeline
# Ficheiro   : .github/scripts/preparar-sistema-web.py
# Versão     : m4-v02 (cópia arquivada em
#              /projeto/04-artefactos-tecnicos/04.16-ci-cd/m4-v02/scripts)
# Finalidade : Cria, só para esta execução do job «3 · Testes de sistema», o
#              backend e a base de dados dos testes de sistema do frontend web
#              (I128, secção 5.1):
#                1. SQL Server 2025 em Docker, só em 127.0.0.1;
#                2. API em http://localhost:5159, em segundo plano até ao fim do
#                   job, com as migrações aplicadas no arranque na base
#                   ClinicaVeterinaria_E2E;
#                3. dados de demonstração da I061 carregados e verificados;
#                4. palavras-passe novas, geradas aqui, para as 8 contas de
#                   demonstração usadas pelos testes. Só o hash vai para a base;
#                   os valores passam aos passos seguintes pelo GITHUB_ENV
#                   (E2E_SENHA_*) e ficam mascarados nos registos.
#              Não usa segredos do repositório nem instâncias partilhadas.
# Utilização : python3 .github/scripts/preparar-sistema-web.py
#              python3 .github/scripts/preparar-sistema-web.py --limpar PASTA
#                (no fim do job: substitui por «[omitido]» os valores gerados
#                 que apareçam nos ficheiros de PASTA, antes de os publicar)
# =============================================================================
import base64
import hashlib
import json
import os
from pathlib import Path
import secrets
import struct
import subprocess
import sys
import time
import urllib.error
import urllib.request

RAIZ = Path(__file__).resolve().parents[2]
DADOS = RAIZ / "04-artefactos-tecnicos/04.13-scripts-de-base-de-dados/m3-v02/dados-demonstracao"
SAIDA = RAIZ / "src/frontend/resultados-sistema"
IMAGEM = os.environ.get("IMAGEM_SQL", "mcr.microsoft.com/mssql/server:2025-latest")
CONTENTOR = "sql-sistema-web"
BASE = "ClinicaVeterinaria_E2E"
API = "http://localhost:5159"
SEGREDOS = Path(os.environ.get("RUNNER_TEMP", "/tmp")) / "sistema-web-segredos.json"

# Variável de ambiente lida pelos testes (tests/sistema/apoio/contas.ts) → conta.
CONTAS = {
    "E2E_SENHA_ADMIN": "admin@clinica-g08.test",
    "E2E_SENHA_RECECAO": "rececao@clinica-g08.test",
    "E2E_SENHA_RECECAO_BLOQUEADA": "rececao.bloqueada@clinica-g08.test",
    "E2E_SENHA_VET_ANA": "vet.ana@clinica-g08.test",
    "E2E_SENHA_VET_BRUNO": "vet.bruno@clinica-g08.test",
    "E2E_SENHA_AUX_CARLA": "aux.carla@clinica-g08.test",
    "E2E_SENHA_AUX_DIOGO": "aux.diogo@clinica-g08.test",
    "E2E_SENHA_CLIENTE_JOAO": "cliente.joao@clinica-g08.test",
}


def novo_segredo(prefixo=""):
    valor = prefixo + secrets.token_hex(16)
    print(f"::add-mask::{valor}", flush=True)  # antes de qualquer uso
    return valor


def correr(comando, *, entrada=None, ambiente=None, verificar=True):
    resultado = subprocess.run(comando, input=entrada, text=True, encoding="utf-8", errors="replace",
                               capture_output=True, env=ambiente, cwd=RAIZ)
    if verificar and resultado.returncode:
        raise RuntimeError(f"{' '.join(comando[:3])}…: código {resultado.returncode}\n"
                           f"{resultado.stdout}{resultado.stderr}")
    return resultado


def esperar(condicao, segundos, descricao):
    limite = time.monotonic() + segundos
    while time.monotonic() < limite:
        try:
            if condicao():
                return
        except (OSError, RuntimeError, urllib.error.URLError):
            pass
        time.sleep(3)
    raise RuntimeError(f"Tempo esgotado ({segundos} s): {descricao}")


def estado_api():
    try:
        with urllib.request.urlopen(API + "/auth/me", timeout=10) as resposta:
            return resposta.status
    except urllib.error.HTTPError as erro:
        return erro.code


def hash_identity_v3(senha):
    """Formato do PasswordHasher do ASP.NET Core Identity (v3, HMAC-SHA512, 100 000 iterações).
    O formato é confirmado no fim com um início de sessão real na API."""
    sal = secrets.token_bytes(16)
    chave = hashlib.pbkdf2_hmac("sha512", senha.encode(), sal, 100_000, 32)
    return base64.b64encode(b"\x01" + struct.pack(">III", 2, 100_000, len(sal)) + sal + chave).decode()


def preparar():
    SAIDA.mkdir(parents=True, exist_ok=True)
    sa = novo_segredo("Aa1!")
    chave_jwt = novo_segredo() + secrets.token_hex(16)
    print(f"::add-mask::{chave_jwt}", flush=True)
    senhas = {variavel: novo_segredo("Aa1!") for variavel in CONTAS}
    SEGREDOS.write_text(json.dumps([sa, chave_jwt, *senhas.values()]), encoding="utf-8")

    ambiente_sql = {**os.environ, "MSSQL_SA_PASSWORD": sa, "SQLCMDPASSWORD": sa}

    def sql(texto, base="master"):
        return correr(["docker", "exec", "-i", "-e", "SQLCMDPASSWORD", CONTENTOR,
                       "/opt/mssql-tools18/bin/sqlcmd", "-S", "localhost", "-U", "sa",
                       "-C", "-b", "-I", "-f", "65001", "-d", base], entrada=texto, ambiente=ambiente_sql)

    # 1. SQL Server descartável, só acessível neste runner.
    print(f"SQL Server: {IMAGEM}", flush=True)
    correr(["docker", "run", "--detach", "--name", CONTENTOR, "--env", "ACCEPT_EULA=Y",
            "--env", "MSSQL_SA_PASSWORD", "--publish", "127.0.0.1:1433:1433", IMAGEM],
           ambiente=ambiente_sql)
    esperar(lambda: sql("SELECT 1;").returncode == 0, 180, "SQL Server pronto")

    # 2. API em segundo plano (continua a correr nos passos seguintes do job).
    ambiente_api = {
        **os.environ,
        "ConnectionStrings__ClinicaDb": (f"Server=127.0.0.1,1433;Database={BASE};User Id=sa;Password={sa};"
                                         "TrustServerCertificate=True;Encrypt=True"),
        "Jwt__Key": chave_jwt,
        "ASPNETCORE_ENVIRONMENT": "Development",
        "BaseDados__AplicarMigracoesNoArranque": "true",
    }
    registo_api = (SAIDA / "backend.log").open("w", encoding="utf-8")
    api = subprocess.Popen(["dotnet", "run", "--no-launch-profile", "--project",
                            "src/backend/ClinicaVeterinaria.Api", "--urls", API],
                           cwd=RAIZ, env=ambiente_api, stdout=registo_api, stderr=subprocess.STDOUT,
                           start_new_session=True)

    def api_pronta():
        if api.poll() is not None:
            raise SystemExit(f"A API terminou ao arrancar (código {api.returncode}): ver backend.log.")
        return estado_api() == 401

    esperar(api_pronta, 420, f"API em {API} com as migrações aplicadas")
    print(f"API em {API}, ligada a {BASE} (migrações aplicadas).", flush=True)

    # 3. Dados de demonstração da I061 e a sua verificação.
    with (SAIDA / "dados-demonstracao.txt").open("w", encoding="utf-8") as registo:
        for script in ("02-dados-demonstracao.sql", "verificar-dados-demonstracao.sql"):
            resultado = sql((DADOS / script).read_text(encoding="utf-8-sig"), BASE)
            registo.write(f"=== {script}\n{resultado.stdout}{resultado.stderr}\n")
            if script.startswith("verificar") and "FALHOU" in resultado.stdout:
                raise SystemExit("A verificação dos dados de demonstração falhou: ver dados-demonstracao.txt.")
    print("Dados de demonstração (I061) carregados e verificados.", flush=True)

    # 4. Palavras-passe novas para as contas de demonstração (só o hash vai para a base).
    for variavel, email in CONTAS.items():
        sql(f"UPDATE dbo.Utilizador SET PasswordHash = N'{hash_identity_v3(senhas[variavel])}' "
            f"WHERE Email = N'{email}';", BASE)
    pedido = urllib.request.Request(
        API + "/auth/login", headers={"Content-Type": "application/json"},
        data=json.dumps({"email": CONTAS["E2E_SENHA_ADMIN"], "password": senhas["E2E_SENHA_ADMIN"]}).encode())
    with urllib.request.urlopen(pedido, timeout=30) as resposta:
        if resposta.status != 200 or "token" not in json.loads(resposta.read()):
            raise SystemExit("O início de sessão de confirmação falhou.")
    with open(os.environ["GITHUB_ENV"], "a", encoding="utf-8") as env:
        for variavel, valor in senhas.items():
            env.write(f"{variavel}={valor}\n")
    print(f"Contas: {len(senhas)} palavras-passe geradas para esta execução (mascaradas).", flush=True)

    with open(os.environ.get("GITHUB_STEP_SUMMARY", os.devnull), "a", encoding="utf-8") as resumo:
        resumo.write("### Ambiente dos testes de sistema\n\n| Elemento | Valor |\n|---|---|\n"
                     f"| SQL Server | `{IMAGEM}` (contentor criado nesta execução) |\n"
                     f"| Base | `{BASE}`, migrações aplicadas pela API no arranque |\n"
                     "| Dados | Dados de demonstração da I061 carregados e verificados |\n"
                     f"| API | `{API}` (`dotnet run`, ambiente Development) |\n"
                     f"| Contas | {len(senhas)} palavras-passe geradas nesta execução; nenhum segredo do repositório |\n\n")


def limpar(pasta):
    if not SEGREDOS.exists():
        return
    valores = json.loads(SEGREDOS.read_text(encoding="utf-8"))
    for ficheiro in Path(pasta).rglob("*"):
        if ficheiro.is_file() and ficheiro.suffix in {".txt", ".log", ".md", ".json", ".xml", ".html"}:
            texto = ficheiro.read_text(encoding="utf-8", errors="replace")
            novo = texto
            for valor in valores:
                novo = novo.replace(valor, "[omitido]")
            if novo != texto:
                ficheiro.write_text(novo, encoding="utf-8")
    SEGREDOS.unlink()


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "--limpar":
        limpar(sys.argv[2])
    elif len(sys.argv) == 1:
        preparar()
    else:
        raise SystemExit(__doc__ or "Uso: preparar-sistema-web.py [--limpar PASTA]")
