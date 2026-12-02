# Pipeline de CI/CD do sistema completo — m4-v02

Cópia exata, no commit `f89cb32` de `develop` (2026-12-02, integração da I142), dos workflows, ações, scripts e configuração da pipeline do sistema completo. É a base da verificação da [Descrição da Pipeline de CI/CD v02](../m4-descricao-pipeline-ci-cd-v02.md) (I144), que descreve cada ficheiro.

| Ficheiro nesta pasta | Origem no repositório | Tarefa |
|---|---|---|
| `workflows/backend-ci.yml` | `.github/workflows/backend-ci.yml` | I102, I103, I104 |
| `workflows/frontend-ci.yml` | `.github/workflows/frontend-ci.yml` | I142 |
| `workflows/mobile-ci.yml` | `.github/workflows/mobile-ci.yml` | I050, I143 |
| `workflows/mobile-sistema.yml` | `.github/workflows/mobile-sistema.yml` | I137, I138, I143 |
| `workflows/integration-tests.yml` | `.github/workflows/integration-tests.yml` | I062 (complementar) |
| `workflows/frontend-estatica.yml` | `.github/workflows/frontend-estatica.yml` | I046 (complementar) |
| `actions/preparar-dotnet/action.yml` | `.github/actions/preparar-dotnet/action.yml` | I102 |
| `configuracao/quality-gates.json` | `.github/quality-gates.json` | I103 |
| `scripts/gate-analise-estatica.py`, `scripts/gate-cobertura.py`, `scripts/preparar-newman.py`, `scripts/resumo-testes.py` | `.github/scripts/` | I102, I103 |
| `scripts/preparar-sistema-web.py` | `.github/scripts/preparar-sistema-web.py` | I142 |
| `README-frontend-web.md` | — | I142 |
| `README-mobile.md` | — | I143 |

Os ficheiros em uso são os de `.github`. Se algum mudar, a cópia aqui e a descrição da pipeline passam a uma nova versão. As pastas `m3-v01` a `m3-v03` ficam como histórico da pipeline do backend.

Para confirmar que a cópia é igual ao original, na raiz do repositório (PowerShell):

```powershell
git diff --no-index --ignore-cr-at-eol --stat .github/workflows 04-artefactos-tecnicos/04.16-ci-cd/m4-v02/workflows
```

O comando não deve mostrar diferenças. O `--ignore-cr-at-eol` é preciso porque o `.github/workflows/frontend-estatica.yml` está guardado no repositório com fins de linha CRLF e a cópia com LF (o Git converteu-a no commit); o conteúdo é o mesmo.
