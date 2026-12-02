# Pipeline do frontend web — m4-v02

| Campo                        | Valor                                                                                                                                                                    |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Projeto                      | Gestão de Clínica Veterinária — Grupo G08 — LDS 2026/2027                                                                                                                |
| Issue                        | I142 — Integrar a compilação, a análise estática e os testes do frontend web na pipeline                                                                                 |
| Milestone / Sprint           | M4 / Sprint 08                                                                                                                                                           |
| Executor / Revisor / Auditor | Gonçalo Magalhães Ribeiro / André Filipe Moreira Mesquita / Ivan Cristiano Silva Mendes                                                                                  |
| Plataforma de CI/CD          | GitHub Actions, runner `ubuntu-latest`                                                                                                                                   |
| Ficheiros em uso             | `.github/workflows/frontend-ci.yml`, `.github/scripts/preparar-sistema-web.py` e `src/frontend/.gitattributes`                                                           |
| Dependências                 | I129 a I132 (testes de sistema web), I046 (análise estática web), I061 (dados de demonstração), I102 e I103 (ação `preparar-dotnet` e modelo do «Resultado da pipeline») |
| Ferramentas                  | Node.js 24 LTS (com o npm que o acompanha), TypeScript 6.0, Vite 8, ESLint 10, Prettier 3, Playwright 1.64 (Chromium sem interface), .NET 10, SQL Server 2025 em Docker  |

## 1. Conteúdo desta pasta

| Ficheiro nesta pasta              | Caminho no repositório                    | Origem         |
| --------------------------------- | ----------------------------------------- | -------------- |
| `workflows/frontend-ci.yml`       | `.github/workflows/frontend-ci.yml`       | Criado na I142 |
| `scripts/preparar-sistema-web.py` | `.github/scripts/preparar-sistema-web.py` | Criado na I142 |
| `README-frontend-web.md`          | —                                         | Este documento |

A pipeline do backend continua documentada na m3-v03 e a do frontend mobile no `README-mobile.md` desta pasta (I143).

## 2. Etapas

| Job          | Nome na verificação                                   | O que faz                                                                                                                               | Artefacto (30 dias)                                                                                              | Falha quando                                                                           |
| ------------ | ----------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- |
| `compilacao` | 1 · Compilação (npm run build)                        | `npm ci` e `npm run build` (`tsc -b` e `vite build`)                                                                                    | `i142-frontend-web-dist` (aplicação compilada)                                                                   | Erro de tipos ou de compilação                                                         |
| `analise`    | 2 · Análise estática e formatação (ESLint e Prettier) | `npm run lint` (`--max-warnings 0`) e `npm run format:check`. O Prettier corre mesmo que o ESLint falhe, para mostrar as duas listas    | `i142-analise-estatica-web` (saída do ESLint e do Prettier)                                                      | Qualquer erro ou aviso do ESLint; qualquer ficheiro por formatar                       |
| `sistema`    | 3 · Testes de sistema (Playwright)                    | Cria o backend e a base desta execução (secção 5) e corre `npm run test:sistema`: fase `sistema` (2 workers) e fase `sistema-exclusivo` | `i142-testes-sistema-web` (consola, relatórios HTML, registo da API e dos dados, capturas e _traces_ das falhas) | Qualquer teste falhado ou não executado (critério de saída: 100 % dos testes a passar) |
| `resultado`  | **Resultado da pipeline web**                         | Junta o resultado das três etapas numa só verificação                                                                                   | —                                                                                                                | Uma etapa falhou, foi cancelada ou não correu                                          |

As três etapas correm em paralelo. Cada execução mostra no resumo (_Summary_) as versões do Node.js, do npm e do Playwright, o commit e os totais de cada fase dos testes de sistema.

## 3. Quando corre

Em cada push, em qualquer ramo (incluindo o merge de um Pull Request em `develop` ou `main`), em cada Pull Request para `develop` ou `main` e à mão (_Run workflow_), como o `backend-ci.yml` (critério 1 da I142; D1 da revisão). Num ramo com Pull Request aberto, cada push dá duas execuções, a do push e a do Pull Request, também como no backend. Não há filtro de caminhos, pelo mesmo motivo do backend (descrição da pipeline m3, secção 3): uma verificação obrigatória que não corresse deixaria o Pull Request à espera. Um novo push no mesmo ramo ou Pull Request cancela a execução anterior; em `develop` e `main` não, para que cada merge tenha a sua execução completa.

O workflow `frontend-estatica.yml` da I046 continua a produzir as evidências da análise estática no formato do relatório da I046. A I142 põe a compilação, o ESLint e o Prettier também no «Resultado da pipeline web», junto dos testes de sistema.

## 4. Bloqueio do merge

Como no backend, uma só verificação junta todas as etapas: **«Resultado da pipeline web»**. Para bloquear o merge, tem de ser acrescentada às verificações obrigatórias do ruleset **«G08 - Proteger main e develop»** (descrição da pipeline m3, secção 9), ao lado do «Resultado da pipeline» do backend. Só um administrador do repositório pode alterar o ruleset.

| Regra                   | Valor a acrescentar         |
| ----------------------- | --------------------------- |
| Verificação obrigatória | `Resultado da pipeline web` |

Com essa regra, um Pull Request só pode ser integrado se a compilação, o ESLint, o Prettier e os testes de sistema do frontend web passarem.

## 5. Backend e base de dados criados na execução

O passo «Criar a base de dados e arrancar o backend desta execução» corre `.github/scripts/preparar-sistema-web.py`:

1. arranca um SQL Server 2025 (`mcr.microsoft.com/mssql/server:2025-latest`) em Docker, só acessível em `127.0.0.1` do runner, com uma palavra-passe de `sa` gerada nessa execução;
2. arranca a API com `dotnet run` em `http://localhost:5159`, ambiente Development, ligada à base `ClinicaVeterinaria_E2E`, com as migrações aplicadas no arranque e uma chave JWT gerada nessa execução;
3. carrega os dados de demonstração da I061 (`04.13-scripts-de-base-de-dados/m3-v02/dados-demonstracao/02-dados-demonstracao.sql`) e corre a sua verificação (`verificar-dados-demonstracao.sql`); falha se alguma verificação falhar;
4. gera palavras-passe novas para as 8 contas de demonstração usadas pelos testes, grava na base só o hash (formato do ASP.NET Core Identity) e confirma-o com um início de sessão real na API;
5. passa as palavras-passe aos passos seguintes nas variáveis `E2E_SENHA_*` (através do `GITHUB_ENV`), mascaradas nos registos.

No fim do job, também quando falha, os valores gerados são retirados de todos os ficheiros publicados como artefacto (secção 6), a API é parada e o contentor é apagado.

## 6. Credenciais

A configuração não tem credenciais: o workflow e o script não leem segredos do repositório e não se ligam ao Azure nem a outra instância partilhada. Todas as palavras-passe e a chave JWT são geradas em cada execução, só existem no runner e deixam de valer quando o job termina. As palavras-passe reais das contas de demonstração (ficheiro de credenciais da avaliação) nunca são usadas na pipeline.

Os valores gerados podem ficar escritos nos resultados dos testes: nos registos, nos traces do Playwright (`test-results/` e `playwright-report/*/data/`, ficheiros ZIP com os valores escritos nos campos e os pedidos de início de sessão) e no próprio relatório HTML (o passo «Fill» de cada teste, num ZIP em base64 dentro do `index.html`). Antes de publicar o artefacto, o passo «Retirar dos ficheiros publicados as palavras-passe geradas» (`preparar-sistema-web.py --limpar`) trata as três pastas publicadas: substitui por `[omitido]` cada valor (e a sua parte aleatória, que apanha formas codificadas), abre os ZIP, também os que estão dentro de outros ZIP, e o ZIP embutido no HTML, e no fim volta a procurar; um ficheiro em que ainda reste um valor é retirado do artefacto. O resumo da execução mostra a linha «Limpeza: … 0 ocorrências nos ficheiros publicados». O relatório e os traces continuam a abrir normalmente (o passo aparece como `Fill "[omitido]"`). Os tokens de sessão que ficam nos traces só valem para a API dessa execução, que é parada no fim do job (A1 da auditoria inicial).

## 7. Duração e limites

| Job                               | Limite (`timeout-minutes`) |
| --------------------------------- | -------------------------- |
| 1 · Compilação                    | 15 min                     |
| 2 · Análise estática e formatação | 15 min                     |
| 3 · Testes de sistema             | 30 min                     |
| Resultado da pipeline web         | 5 min                      |

Como os três primeiros jobs correm em paralelo, a duração total fica limitada a cerca de 35 minutos; a duração real de cada execução aparece no separador _Actions_ e é registada no Pull Request da I142.

## 8. Finais de linha

O `src/frontend/.gitattributes` («`* text=auto eol=lf`») faz com que os ficheiros de texto do frontend tenham finais de linha LF também no Windows. Assim, o `npm run format:check` dá o mesmo resultado no computador de cada elemento e na pipeline. O `.gitignore` do frontend já excluía `.env`, `dist/` e `node_modules/`.

## 9. Como repetir uma execução

No GitHub: **Actions → Frontend web — CI → Run workflow**, escolhendo o ramo. Localmente, os mesmos comandos na pasta `src/frontend`: `npm ci`, `npm run build`, `npm run lint`, `npm run format:check` e `npm run test:sistema` (este último com o backend e a base preparados como no `tests/sistema/README.md`).
