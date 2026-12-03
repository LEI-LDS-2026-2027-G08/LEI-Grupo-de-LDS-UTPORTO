# Relatório de Evidências da Pipeline de CI/CD do Sistema Completo — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Relatório de evidências da pipeline de CI/CD do sistema completo (backend, frontend web e frontend mobile) |
| Ficheiro | `m4-relatorio-evidencias-pipeline-ci-cd-v02.md` |
| Versão | v02 |
| Milestone | m4 |
| Issue | I053 — Produzir as evidências finais da pipeline CI/CD (GitHub #77) |
| Sprint | S08 |
| Executor | André Filipe Moreira Mesquita |
| Revisor | Gonçalo Dinis Magalhães Teixeira |
| Auditor | Ivan Cristiano Silva Mendes |
| Pipeline | `backend-ci.yml`, `frontend-ci.yml`, `mobile-ci.yml` e `mobile-sistema.yml`, descritos na Descrição da Pipeline de CI/CD v02 (I144, `m4-descricao-pipeline-ci-cd-v02.md`), com cópia em `m4-v02/` |
| Versões de referência | Execução com sucesso: `main` em `b2a01e7` (2026-12-02 21:08 UTC, «Integracao final main (#313)»). Falhas provocadas: PR #317, commit `25590a1` sobre `develop` em `8e4ac0d` |
| Anexos | Pasta `m4-s08-i053-evidencias/`, nesta pasta (secção 9) |

## Histórico de versões

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| v01 | 2026-11-04 | Gonçalo Magalhães Ribeiro | Evidências da pipeline do backend (I037): uma execução com sucesso em `develop` e três falhas provocadas (teste, compilação e QG-03). Ficheiro `m3-relatorio-evidencias-pipeline-ci-cd-v01.md`, que se mantém nesta pasta |
| v02 | 2026-12-03 | André Filipe Moreira Mesquita | Sistema completo (I053): uma execução completa com sucesso dos três workflows no commit integrado em `main` (E1), com os resultados de todos os quality gates, e uma falha provocada por componente (E2 backend, E3 web e E4 mobile) com a demonstração do bloqueio do merge pelas três verificações obrigatórias |

---

## 1. Objetivo

Demonstrar, com execuções reais e identificadas por commit, que a pipeline final do sistema completo executa todas as verificações obrigatórias dos três componentes (compilação, testes, cobertura, análise estática, formatação, Collection Postman e testes de sistema web e mobile) e que **uma falha obrigatória em qualquer componente impede a integração**. Segue a definição da I053 no Backlog de Projeto v06 e o Sprint Backlog do Sprint 08.

## 2. Documentos de referência

| Documento | Utilização |
|---|---|
| Backlog de Projeto v06 (I053) | Critérios de aceitação, evidências e verificação do Revisor |
| Descrição da Pipeline de CI/CD v02 (I144) | Etapas, quality gates QG-01 a QG-08, artefactos e proteção dos ramos |
| `.github/quality-gates.json` e configuração dos frontends | Limites usados pela pipeline (secção 8 da I144) |
| Relatório de evidências v01 (I037) e evidências da I142 e da I143 | Falhas provocadas anteriores, por etapa (secção 8) |
| Registo do ensaio de deployment (I145) | Tentativas da execução Backend CI #555 |
| Regulamento de Funcionamento da UC v19, secção 19 (04.16-ci-cd) | Pasta e nome do relatório |

## 3. Método

1. **Execução completa com sucesso (E1).** As três execuções disparadas pelo push do commit `b2a01e7` para `main` (integração final de `develop`). Num push para `main` correm todas as etapas dos três workflows: no backend, também a etapa 8 (entrega no ambiente público); no mobile, também os testes de sistema no emulador, porque o job «Alterações ao mobile» comparou com o commit anterior de `main` (`bf68c70`) e encontrou alterações ao mobile e ao backend.
2. **Falhas provocadas (E2 a E4).** Um ramo temporário, `77-i053-falhas-provocadas`, criado a partir de `develop` em `8e4ac0d`, com **um commit** (`25590a1`) que acrescenta três ficheiros novos, um por componente, sem alterar nenhum ficheiro existente:

   | Componente | Ficheiro acrescentado | Falha esperada |
   |---|---|---|
   | Backend | `src/backend/ClinicaVeterinaria.UnitTests/FalhaProvocadaI053Tests.cs`: teste xUnit com `Assert.Fail("I053 — falha provocada de propósito (não integrar).")` | 2 · Testes unitários (QG-02) |
   | Web | `src/frontend/src/falha-provocada-i053.ts`: `export const falhaProvocadaI053: any = "I053";` | 2 · ESLint (QG-04, `@typescript-eslint/no-explicit-any`) |
   | Mobile | `src/frontend-mobile/app/src/main/java/pt/ipp/estg/g08/clinica/FalhaProvocadaI053.kt`: `fun falhaProvocadaI053( ) = "I053"` | Análise estática (QG-05, ktlint: espaço dentro dos parênteses) |

   O ramo foi aberto como Pull Request *draft* #317 para `develop`, com o título «I053 — FALHAS PROVOCADAS (não integrar)», e passado a «Ready for review» só para mostrar a caixa do merge. A PR foi fechada sem merge e o ramo apagado depois da recolha das evidências.
3. **Recolha.** Para cada execução: capturas da página da execução (jobs, durações e resultado) e das tabelas de resumo de cada job; no mobile, também o artefacto `i137-testes-sistema-mobile` (resultado e JUnit das duas execuções dos testes de sistema). Na PR #317: capturas da lista das verificações, com as etiquetas *Required*, e da caixa do merge. Os registos do GitHub Actions expiram, por isso as capturas e os ficheiros ficam na pasta de anexos (secção 9).
4. **Verificação dos anexos.** As capturas e os ficheiros não mostram palavras-passe, tokens nem cadeias de ligação; as credenciais dos testes são geradas em cada execução e escondidas ou substituídas por «[omitido]» (I144, secção 10). No artefacto dos testes de sistema do mobile foram procuradas palavras-passe da forma `Aa1!…`: 0 ocorrências.

Nas execuções de Pull Request, o GitHub testa o *merge commit* do ramo com `develop`. Como o ramo foi criado sobre o `develop` atual (`8e4ac0d`), o conteúdo testado é o de `25590a1`. As horas são em UTC.

## 4. Resumo das execuções

| ID | Workflow e execução | Evento | Commit | Duração total | Etapa que falha | Resultado | Merge |
|---|---|---|---|---|---|---|---|
| **E1** | Backend CI **#555** (`46971014119`) | push em `main` | `b2a01e7` | etapas na secção 5.1 (tentativa #6: 1 min 46 s) | — | ✅ Success | Commit já integrado |
| **E1** | Frontend web — CI **#23** (`46971014045`) | push em `main` | `b2a01e7` | 4 min 50 s | — | ✅ Success | Commit já integrado |
| **E1** | Mobile — CI **#51** (`46971014226`) | push em `main` | `b2a01e7` | 15 min 41 s | — | ✅ Success | Commit já integrado |
| **E2** | Backend CI **#579** (`47003856596`) | Pull Request #317 | `25590a1` | 6 min 9 s | 2 · Testes unitários (QG-02) | ❌ Failure | Bloqueado |
| **E3** | Frontend web — CI **#45** (`47003856704`) | Pull Request #317 | `25590a1` | 4 min 36 s | 2 · Análise estática e formatação (QG-04) | ❌ Failure | Bloqueado |
| **E4** | Mobile — CI **#73** (`47003856620`) | Pull Request #317 | `25590a1` | 16 min 6 s | Análise estática (QG-05) | ❌ Failure | Bloqueado |

O mesmo commit também disparou as execuções do evento `push` no ramo, com as mesmas falhas (secção 7), e o workflow complementar «Frontend Web — Análise estática (I046)» #15 (`47003856700`), que falhou pela mesma razão do E3 e não é verificação obrigatória.

## 5. E1 — execução completa com sucesso (`main` em `b2a01e7`)

### 5.1. Backend CI #555

| Etapa | Duração | Resultado |
|---|---|---|
| 1 · Restauro e compilação (QG-01) | 46 s | ✅ |
| 2 · Testes unitários (QG-02) | 1 min 0 s | ✅ |
| 3 · Testes de integração (QG-02) | 3 min 52 s | ✅ |
| 4 · Cobertura (QG-03) | 21 s | ✅ |
| 5 · Análise estática (QG-04) | 14 s | ✅ |
| 6 · Formatação (QG-08) | 1 min 14 s | ✅ |
| 7 · Collection Postman (Newman) | 4 min 34 s | ✅ |
| Resultado da pipeline | 6 s | ✅ «Todas as etapas terminaram com sucesso» |
| 8 · Entrega no ambiente público (I104) | 1 min 35 s | ✅ commit `b2a01e7` entregue |

**Tentativas.** A página mostra a tentativa mais recente (#6, relançada a 2026-12-02 por Gonçalo Dinis, 1 min 46 s, 7 artefactos). Segundo o registo do ensaio de deployment da I145, a primeira tentativa falhou por um incidente do GitHub nesse dia; depois do *re-run* por Ivan, passou e fez a entrega pela etapa 8. A última tentativa relançou só a etapa 8, no regresso à versão nova depois da reversão de ensaio da I145 (registo da I145, capturas 10, 11 e 15). Os resultados das etapas 1 a 7 e do «Resultado da pipeline» são os mostrados no resumo da execução.

### 5.2. Frontend web — CI #23

| Etapa | Duração | Resultado |
|---|---|---|
| 1 · Compilação (npm run build) | 55 s | ✅ |
| 2 · Análise estática e formatação (ESLint e Prettier) | 1 min 10 s | ✅ |
| 3 · Testes de sistema (Playwright) | 4 min 38 s | ✅ |
| Resultado da pipeline web | 5 s | ✅ |
| **Total** | **4 min 50 s** | ✅ Success, 3 artefactos |

### 5.3. Mobile — CI #51

| Etapa | Duração | Resultado |
|---|---|---|
| Alterações ao mobile | 8 s | ✅ mobile `true`, sistema `true` (comparado com `bf68c70`) |
| Análise estática (QG-05) | 2 min 50 s | ✅ |
| Testes unitários e de componentes | 2 min 52 s | ✅ |
| Compilação do APK | 3 min 11 s | ✅ |
| Testes de sistema / sistema | 15 min 17 s | ✅ |
| Resultado da pipeline mobile | 4 s | ✅ |
| **Total** | **15 min 41 s** | ✅ Success, 4 artefactos |

### 5.4. Resultados dos quality gates na execução com sucesso

| Gate | Componente | Limite | Valor medido em E1 | Resultado | Evidência |
|---|---|---|---|---|---|
| QG-01 | Backend | 0 erros; avisos como erros | Solução compilada em Release sem erros nem avisos | ✅ | `…-e1-backend-…-1-compilacao.png` |
| QG-01 | Web | 0 erros | `npm run build` com sucesso; 4 ficheiros em `dist/` (Node v24.22.3, npm 11.19.1) | ✅ | `…-e1-web-…-compilacao.png` |
| QG-01 | Mobile | 0 erros | `app-debug.apk` com 13 191 624 bytes, SHA-256 `7eb64c17…7457d`, commit `b2a01e7` | ✅ | `…-e1-mobile-…-apk.png` |
| QG-02 | Backend | 100% a passar | Unitários: 759 executados, 759 aprovados, 0 falhados. Integração: 470 executados, 470 aprovados, 0 falhados; 0 contentores SQL por destruir | ✅ | `…-2-unitarios.png`, `…-3-integracao.png` |
| QG-03 | Backend | ≥ 70% de linhas | **98,68%** (2400 de 2432 linhas, Application, Domain e Infrastructure); ramos 92,84% (referência 60%, informativa) | ✅ «QG-03 cumprido: 98.68% ≥ 70%» | `…-4-cobertura.png` |
| QG-04 | Backend | 0 ocorrências `error` ou `warning` | 6 relatórios SARIF; **0** que bloqueiam; 3224 de nível `note`; 0 suprimidas | ✅ «QG-04 cumprido» | `…-5-analise.png` |
| QG-04 e QG-08 | Web | 0 erros e avisos do ESLint; 0 ficheiros por formatar | Etapa 2 com sucesso | ✅ | `…-e1-web-…-resumo.png` |
| QG-05 | Mobile | 0 violações do ktlint e do Android Lint | Etapa «Análise estática (QG-05)» com sucesso | ✅ | `…-e1-mobile-…-resultado.png` |
| QG-06 | Web | 100% a passar | **73 de 73**: fase `sistema` 68 passed (2,0 min) e fase `sistema-exclusivo` 5 passed (10,6 s), Playwright 1.64.1, Chromium sem interface, commit `b2a01e7` | ✅ | `…-e1-web-…-testes-sistema.png` |
| QG-07 | Mobile | 100% a passar; 30 testes de sistema em cada uma de duas execuções | Unitários e de componentes: 166 testes, 0 falhas, 0 erros, 0 ignorados. Sistema: execução 1 com 30/0/0/0 e execução 2 com 30/0/0/0, `passou: true`, sem erros de limpeza (base `b2a01e7`, 2026-12-02 21:23 UTC) | ✅ | `…-e1-mobile-…-alteracoes-unitarios.png`; pasta `…-e1-mobile-…-testes-sistema/` |
| QG-08 | Backend | 0 ficheiros por formatar | 0 ficheiros, 0 alterações | ✅ «QG-08 cumprido» | `…-6-formatacao.png` |
| Collection Postman | Backend | 0 verificações falhadas | 270 pedidos, 865 verificações, **0** falhadas, código de saída 0 | ✅ | `…-7-newman.png` |
| Entrega | Backend | API a responder depois da publicação | `GET /swagger/v1/swagger.json` → 200; `GET /clinica` sem token → 401; commit entregue `b2a01e7` | ✅ | `…-8-entrega.png` |
| Credenciais | Web | 0 palavras-passe nos ficheiros publicados | Limpeza: 7 ficheiros verificados, 2 alterados, 103 ocorrências substituídas por «[omitido]», 0 ficheiros retirados, 0 ocorrências nos ficheiros publicados | ✅ | `…-e1-web-…-limpeza-resultado.png` |

## 6. E2 a E4 — falhas provocadas (Pull Request #317)

### 6.1. E2 — backend: teste unitário (Backend CI #579)

| Etapa | Duração | Resultado |
|---|---|---|
| 1 · Restauro e compilação (QG-01) | 39 s | ✅ |
| 2 · Testes unitários (QG-02) | 57 s | ❌ «Process completed with exit code 1» |
| 3 · Testes de integração (QG-02) | 4 min 56 s | ✅ |
| 4 · Cobertura (QG-03) | 16 s | ✅ (não avalia o limiar quando os testes falham) |
| 5 · Análise estática (QG-04) | 8 s | ✅ |
| 6 · Formatação (QG-08) | 31 s | ✅ |
| 7 · Collection Postman (Newman) | 1 min 31 s | ✅ |
| Resultado da pipeline | 4 s | ❌ «A etapa «2 · Testes unitários (QG-02)» não terminou com sucesso.» |
| 8 · Entrega no ambiente público | — | ⊘ *skipped* (não é push para `main`) |
| **Total** | **6 min 9 s** | ❌ Failure |

A falha é a do teste acrescentado: as restantes etapas, que não dependem dele, terminaram com sucesso, e nenhuma versão com falha chega à entrega.

### 6.2. E3 — frontend web: ESLint (Frontend web — CI #45)

| Etapa | Duração | Resultado |
|---|---|---|
| 1 · Compilação (npm run build) | 15 s | ✅ |
| 2 · Análise estática e formatação (ESLint e Prettier) | 18 s | ❌ `src/frontend/src/falha-provocada-i053.ts#L2`: «Unexpected any. Specify a different type» |
| 3 · Testes de sistema (Playwright) | 4 min 24 s | ✅ |
| Resultado da pipeline web | 4 s | ❌ «Pelo menos uma etapa obrigatória do frontend web não passou.» |
| **Total** | **4 min 36 s** | ❌ Failure |

O TypeScript aceita o `any` (a compilação passou); é o ESLint, com `--max-warnings 0` e a regra `@typescript-eslint/no-explicit-any`, que o recusa. O workflow complementar «Frontend Web — Análise estática (I046)» #15 também falhou (27 s), pela mesma razão.

### 6.3. E4 — frontend mobile: ktlint (Mobile — CI #73)

| Etapa | Duração | Resultado |
|---|---|---|
| Alterações ao mobile | 14 s | ✅ mobile e sistema `true` (o commit altera `src/frontend-mobile/` e `src/backend/`) |
| Análise estática (QG-05) | 1 min 55 s | ❌ «Process completed with exit code 1» (`ktlintCheck lintDebug`) |
| Testes unitários e de componentes | 1 min 26 s | ✅ |
| Compilação do APK | 56 s | ✅ |
| Testes de sistema / sistema | 15 min 36 s | ✅ |
| Resultado da pipeline mobile | 4 s | ❌ «A etapa «Análise estática (QG-05)» não terminou com sucesso (failure).» |
| **Total** | **16 min 6 s** | ❌ Failure |

O Kotlin compila com o espaço a mais (o APK foi gerado e os testes passaram); é o ktlint que o recusa. A captura dos jobs do E4 foi tirada com os testes de sistema ainda a correr; o resultado final está na página da execução (ligação na secção 10) e na lista das verificações da PR (anexo `…-e2e4-pr317-checks-2-bloqueado.png`).

## 7. Bloqueio da integração

O ruleset **«G08 - Proteger main e develop»** exige, para `develop` e `main`, Pull Request com aprovação de alguém que não fez o último push e as três verificações obrigatórias. Na PR #317:

| Verificação obrigatória | Evento `pull_request` | Evento `push` | Etiqueta |
|---|---|---|---|
| Backend CI / Resultado da pipeline | ❌ Failing after 4 s | ❌ Failing after 3 s | **Required** |
| Frontend web — CI / Resultado da pipeline web | ❌ Failing after 4 s | ❌ Failing after 3 s | **Required** |
| Mobile — CI / Resultado da pipeline mobile | ❌ Failing | ❌ Failing | **Required** |

Totais na PR: **14 verificações falhadas**, 3 ignoradas e 24 com sucesso (as falhas são, nos dois eventos, as etapas provocadas, os três «Resultado» e o workflow complementar da I046). A caixa do merge mostra **«Merging is blocked»**, com o botão «Squash and merge» inativo.

Confirma-se assim que a verificação «Resultado da pipeline web» passou a obrigatória (correção D2 da revisão da I142, lacuna L2 da I144), ao lado da do backend e da do mobile (I143). Uma falha em qualquer um dos três componentes impede a integração.

## 8. Falhas provocadas anteriores (complementares)

As falhas do E2 a E4 cobrem uma etapa por componente. As evidências anteriores, arquivadas no repositório, cobrem outras etapas e continuam válidas para os mesmos workflows:

| Componente | Tarefa | Execuções | Etapas que falham | Evidências |
|---|---|---|---|---|
| Backend | I037 (v01 deste relatório) | Backend CI #225, #226 e #227 (PR #247 a #249) | Teste unitário, compilação e QG-03 | `m3-s05-i037-evidencias/` |
| Web | I142 | Frontend web — CI #2 (`46500560923`, commit `3149595`) e PR #308 do Revisor | Compilação, ESLint, Prettier e um teste de sistema | `03.02.02-testes-de-sistema/m4-s08-i133-20261130-evidencias-v01/` e relatório de revisão da I142 |
| Mobile | I143 | PR #305, #306 e #307 | Análise estática, teste unitário e compilação, com o merge bloqueado | `m4-s08-i143-evidencias/` |

## 9. Anexos (pasta `m4-s08-i053-evidencias/`)

Todos os anexos estão no repositório, e portanto no ZIP da entrega; as ligações da secção 10 são informativas, porque os registos do GitHub Actions expiram. O ficheiro `SHA256-evidencias.txt` tem a soma de cada anexo. Todos os nomes começam por `m4-s08-i053-20261203-`.

| Ficheiro (sem o prefixo) | Conteúdo |
|---|---|
| `e1-backend-46971014119-resumo.png` | E1: Backend CI #555, jobs e tentativa #6 |
| `e1-backend-46971014119-1-compilacao.png` a `-8-entrega.png` | E1: resumo de cada etapa do backend (QG-01, QG-02, QG-03, QG-04, QG-08, Newman e entrega) |
| `e1-backend-46971014119-resultado.png` | E1: tabela «Resultado da pipeline» |
| `e1-web-46971014045-resumo.png` | E1: Frontend web — CI #23, jobs e duração |
| `e1-web-46971014045-compilacao.png` | E1: resumo da compilação e ambiente da etapa 3 |
| `e1-web-46971014045-testes-sistema.png` | E1: ambiente e totais dos testes de sistema (68 + 5) |
| `e1-web-46971014045-limpeza-resultado.png` | E1: limpeza das palavras-passe e «Resultado da pipeline web» |
| `e1-mobile-46971014226-resumo.png` | E1: Mobile — CI #51, jobs e duração |
| `e1-mobile-46971014226-alteracoes-unitarios.png` | E1: decisão das etapas e testes unitários (166) |
| `e1-mobile-46971014226-apk.png` | E1: APK de debug (tamanho, SHA-256 e commit) |
| `e1-mobile-46971014226-resultado.png` | E1: «Resultado da pipeline mobile» |
| `e1-mobile-46971014226-testes-sistema/` | E1: `resultado.json` e JUnit das duas execuções dos testes de sistema (artefacto `i137-testes-sistema-mobile`) |
| `e2-backend-47003856596-jobs-pr.png` | E2: jobs do Backend CI #579 (pull_request) |
| `e2-backend-jobs-push.png` | E2: jobs do Backend CI no evento push do mesmo commit |
| `e3-web-47003856704-jobs-pr.png` | E3: jobs do Frontend web — CI #45 (pull_request) |
| `e3-web-i046-47003856700-complementar.png` | E3: workflow complementar I046 #15 com falha |
| `e4-mobile-47003856620-jobs-pr-em-curso.png` | E4: jobs do Mobile — CI #73, com os testes de sistema ainda a correr |
| `e2e4-pr317-checks-1.png` | PR #317: verificações do backend e do web, com «Required» no «Resultado da pipeline» |
| `e2e4-pr317-checks-2-bloqueado.png` | PR #317: verificações do web e do mobile, com «Required», e «Merging is blocked» |
| `SHA256-evidencias.txt` (sem prefixo) | Somas SHA-256 dos anexos |

## 10. Ligações aos commits e às execuções

| ID | Commit | Execução |
|---|---|---|
| E1 | [`b2a01e7`](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/commit/b2a01e765705c49a01d29509fb3ab1bcf06abf52) | [Backend CI #555](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46971014119) · [Frontend web — CI #23](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46971014045) · [Mobile — CI #51](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46971014226) |
| E2 | [`25590a1`](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/commit/25590a15b7d5b85407bf98e9d2e1177ba81222a7) | [Backend CI #579](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/47003856596) — [PR #317](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/pull/317) |
| E3 | `25590a1` | [Frontend web — CI #45](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/47003856704) — PR #317 (complementar: [I046 #15](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/47003856700)) |
| E4 | `25590a1` | [Mobile — CI #73](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/47003856620) — PR #317 |

O commit `25590a1` continua acessível pela PR #317 fechada, mesmo depois de o ramo ser apagado.

## 11. Correspondência com os critérios de aceitação da I053

| Critério (Backlog v06) | Como é cumprido | Secções |
|---|---|---|
| 1. Pelo menos uma execução completa com sucesso do sistema e execuções com falha provocada por componente (backend, web e mobile) | E1: os três workflows com sucesso no commit integrado em `main`, incluindo a entrega e os testes de sistema web e mobile. E2 (backend), E3 (web) e E4 (mobile), uma falha provocada em cada | 3 a 6 |
| 2. Cada execução identificada por commit, etapas, duração e resultado, com ligação ao registo ou captura arquivados | Tabelas por etapa de cada execução, com o commit e a ligação; uma captura por execução e os resultados dos testes de sistema do mobile | 4 a 6, 9, 10 |
| 3. Resultados dos quality gates na execução com sucesso | QG-01 a QG-08, Collection Postman, entrega e limpeza de credenciais, com os valores medidos | 5.4 |
| 4. Todos os anexos dentro do ZIP | 25 capturas e 3 ficheiros dos testes de sistema do mobile na pasta `m4-s08-i053-evidencias/`, com somas SHA-256; nenhuma evidência depende só de uma ligação externa | 9 |
| Descrição: a pipeline bloqueia efetivamente os incumprimentos | Três verificações obrigatórias a falhar e «Merging is blocked» na PR #317 | 7 |

## 12. Observações

| Ref. | Observação |
|---|---|
| O1 | Em todas as execuções da E1, o runner (`ubuntu26`) usou o **SDK do .NET 11.0.100**: o `src/backend/global.json` pede `10.0.100` com `rollForward: latestFeature`, e a ação `preparar-dotnet` instala `10.0.x`, mas o SDK 11 já instalado no runner foi o escolhido. Todos os quality gates passaram; fica como sugestão fixar o SDK (por exemplo, `rollForward: latestPatch`) numa próxima versão da pipeline, para a versão do SDK não mudar com a imagem do runner. |
| O2 | A execução Backend CI #555 teve várias tentativas (secção 5.1). A primeira falhou por um incidente do GitHub, segundo o registo da I145; a tentativa que conta é a que passou, no mesmo commit. |
| O3 | No push do ramo `77-i053-falhas-provocadas`, o GitHub assinalou 3 vulnerabilidades do Dependabot no ramo predefinido (1 crítica e 2 moderadas). Não têm relação com esta tarefa; ficam registadas para o grupo decidir o tratamento. |
| O4 | Os workflows usam ações em Node.js 20 que o GitHub já força a correr em Node.js 24 (avisos em `actions/upload-artifact` do workflow da I046 e em `actions/cache` do mobile). Não afetam os resultados; ligado à lacuna L1 da I144. |
