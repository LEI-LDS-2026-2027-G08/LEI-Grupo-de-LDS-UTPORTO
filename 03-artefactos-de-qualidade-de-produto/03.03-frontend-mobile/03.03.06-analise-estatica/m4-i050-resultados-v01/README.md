# I050 — Resultados da análise estática do frontend mobile (v01)

Evidências do relatório `m4-relatorio-analise-estatica-frontend-mobile-v01.pdf` (pasta acima).

| Pasta | Execução | Commit | ktlint | Android Lint | Saída |
|---|---|---|---|---|---|
| `antes/padrao` | A — gate anterior (regras por omissão, sem testes) | 340da71 (develop) | 0 | 0 | 0 |
| `antes/exaustivo` | B — regras da I050 sem `warningsAsErrors` (`scripts/i050-exaustivo.init.gradle`) | 340da71 (develop) | — | 7 | 0 |
| `depois/padrao` | C — gate da I050 (`ktlintCheck lintDebug`) | 1e8b720 | 0 | 0 | 0 |
| `pipeline` | Pull Request #296: job «Mobile — CI / Análise estática (QG-05)» (`mobile-ci.yml`), evento pull_request | 1e8b720 | 0 | 0 | sucesso |
| `falha-provocada` | Gate da I050 com `ApiClient.kt` reposto de 340da71 | 1e8b720 | — | 1 (SyntheticAccessor) | 1 |

Cada pasta tem `consola.txt` (saída do Gradle), os relatórios `lint-results-debug.{html,xml,sarif,txt}`, os relatórios do ktlint quando aplicável, e `commit.txt`/`resumo.txt` (commit, código de saída e duração). Ambiente: Windows 11, Gradle 9.6.0, JDK 21, AGP/Lint 9.4.1, ktlint 1.5.0.

Para repetir (PowerShell, Windows), na pasta onde estiverem os scripts:

```powershell
powershell -ExecutionPolicy Bypass -File .\i050-recolha-antes.ps1 -Raiz C:\caminho\do\repositorio -Pasta C:\pasta\de\trabalho   # no develop em 340da71 (precisa do init script na -Pasta)
powershell -ExecutionPolicy Bypass -File .\i050-recolha-depois.ps1 -Raiz C:\caminho\do\repositorio -Pasta C:\pasta\de\trabalho  # no ramo da I050
powershell -ExecutionPolicy Bypass -File .\i050-falha-provocada.ps1 -Raiz C:\caminho\do\repositorio -Pasta C:\pasta\de\trabalho # repõe o ficheiro no fim
```

Os scripts só leem o código e correm o Gradle; não alteram o repositório (o da falha provocada repõe o ficheiro alterado). Não há palavras-passe nem tokens nestes ficheiros.
