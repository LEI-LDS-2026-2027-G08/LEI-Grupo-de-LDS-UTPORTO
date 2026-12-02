# Relatório de Resultados dos Testes de Sistema do Frontend Web — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Relatório de resultados dos testes de sistema do frontend web (I133; QG-06 do Plano de Testes do Frontend Web) |
| Ficheiro | `m4-resultados-testes-sistema-frontend-web-v01.pdf` (fonte: `m4-resultados-testes-sistema-frontend-web-v01.md`) |
| Versão | v01 |
| Milestone | m4 |
| Issue | I133 — Executar os testes de sistema do frontend web e produzir o relatório de resultados |
| Sprint | S08 |
| Executor | Gonçalo Magalhães Ribeiro |
| Revisor | André Filipe Moreira Mesquita |
| Auditor | Gonçalo Dinis Magalhães Teixeira |
| Versão testada | Aplicação: frontend web e backend de `develop` em `340da71` (2026-11-27 23:42:17 UTC). Testes e pipeline: commit `e9ce554` (ramo `40-i142-pipeline-web`, PR #303) |
| Pasta | `/projeto/03-artefactos-de-qualidade-de-produto/03.02-frontend-web/03.02.02-testes-de-sistema` |

## Histórico de versões

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| v01 | 2026-11-30 | Gonçalo Magalhães Ribeiro | Execução da suite completa de testes de sistema do frontend web (73 cenários da I128 v02) na pipeline da I142 e em duas execuções locais seguidas, análise das falhas e verificação dos critérios de saída do Plano de Testes do Frontend Web. |

## Resumo

Suite completa de testes de sistema do frontend web — os **73 cenários** da Especificação dos Testes de Sistema do Frontend Web v02 (I128), automatizados pelas I129, I130, I131 e I132 — executada sobre a aplicação de `develop` em `340da71`. **Pipeline (execução oficial): 73 cenários, 73 aprovados, 0 falhados e 0 ignorados.** Duas execuções locais completas e seguidas, sem reposição da base entre elas: **73 aprovados, 0 falhados e 0 ignorados em cada uma**. Durante a preparação houve uma falha intermitente de um teste (ST-WEB-TRV-02), causada pelo próprio teste e não pela aplicação; foi corrigida na I131 e não voltou a ocorrer (secção 6). Não foi encontrado nenhum defeito do produto. Os critérios de saída 1 a 5 do Plano de Testes estão cumpridos na versão testada; os critérios 6 e 7 dependem de outras tarefas (I135 e I046) e estão indicados na secção 8.

---

## 1. Objetivo

Documentar de forma verificável o resultado dos testes de sistema do frontend web que sustentam a entrega da m4: a versão testada do frontend e do backend, o ambiente, o navegador, o comando, o número de cenários executados, aprovados, falhados e ignorados, a correspondência com a execução automática da pipeline, a análise de cada falha e o cumprimento dos critérios de saída do Plano de Testes do Frontend Web (QG-06: 100 % dos testes definidos a passar).

Segue a definição da I133 no Backlog de Projeto v06 (aprovada como Ready no Backlog Refinement do Sprint 08) e o Sprint Backlog do Sprint 08.

## 2. Documentos de referência

| Documento | Versão | Utilização neste relatório |
|---|---|---|
| Backlog de Projeto (I133) | v06 | Critérios de aceitação, evidências e verificações |
| Sprint Backlog do Sprint 08 | v01 | Papéis, pontos e prazo |
| Plano de Testes do Frontend Web (I043) | `m4-plano-testes-frontend-web-v01.md` | Ambiente (secção 6), comandos (secção 7), critérios de saída (secção 8.2), quality gates (secção 9) e defeitos (secção 12) |
| Especificação dos Testes de Sistema do Frontend Web (I128) | `m4-especificacao-testes-sistema-frontend-web-v02.md` | 73 cenários, regras de execução (secção 5) e rastreabilidade (secção 13) |
| Testes automáticos | `src/frontend/tests/sistema` (I129 a I132) e o seu `README.md` | Correspondência cenário ↔ teste e notas sobre a I128 |
| Pipeline do frontend web (I142) | `.github/workflows/frontend-ci.yml` e `.github/scripts/preparar-sistema-web.py` (PR #303) | Comando e ambiente da execução oficial |
| Dados de demonstração (I061) | `04.13-scripts-de-base-de-dados/m3-v02/dados-demonstracao` | Dados de base dos cenários |
| Regulamento de Funcionamento da UC | v19, secção 19 | Pasta 03.02.02 e nome do ficheiro |

## 3. Versão testada e âmbito

- **Aplicação testada:** frontend web (`src/frontend`) e backend (`src/backend`) de `develop` no commit `340da71cb862b14c7d7073160c9f307ef7451eda`, de 2026-11-27 23:42:17 UTC. Inclui as funcionalidades web F001, F002, F003, F004 e F006 (I107 a I118, I125 e I126).
- **Testes:** os 73 testes de `src/frontend/tests/sistema` — os da I129, I130 e I132, já em `develop`, e os 4 da I131 (PR #302, commit `23756fc`), que só acrescenta testes e não altera a aplicação.
- **Execução oficial:** a pipeline da I142 no commit `e9ce554` (PR #303), que é `340da71` com o commit da I131 e o commit da I142 (workflow, script de preparação do ambiente e documentação). Nenhum destes dois commits altera `src/frontend/src` nem `src/backend`: a aplicação testada é a de `340da71`.
- **Cenários:** os 73 cenários da I128 v02 — F001 (21), F002 (10), F003 (17), F004 (8), F006 (5) e transversais TRV (12) —, um teste por cenário, com o identificador do cenário no nome do teste. A lista completa está no anexo A.
- **Fora do âmbito:** F005 e F007 (Declaração de Âmbito); a alteração de administrações de vacinação (RF056, sem requisito aprovado — decisão E-07 da I128); testes unitários do frontend (facultativos, D-04 do Plano); análise estática (I046) e simulação de aceitação (I135), com relatórios próprios.

## 4. Ambiente e comando

### 4.1. Execução oficial — pipeline

| Elemento | Valor |
|---|---|
| Workflow | «Frontend web — CI» (`.github/workflows/frontend-ci.yml`), evento `pull_request` do PR #303 |
| Execução | Frontend web — CI, execução #1 (id 46498649574) — https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46498649574 |
| Commit | Ramo `40-i142-pipeline-web` em `e9ce55424360d74149b1946b07778a1d56cbf5f5`. Num Pull Request, o GitHub testa o commit de junção com a `develop` (`7d4653137a90a36bb71ef26a8a08e9cbb10652f4`, indicado no resumo da execução); como a `develop` estava em `340da71`, o conteúdo testado é o de `e9ce554` |
| Início e fim | 2026-11-30 19:45:11 — 19:49:05; duração total 3 min 54 s (UTC) |
| Job dos testes | «3 · Testes de sistema (Playwright)» — success (19:45:15 — 19:48:58, 3 min 43 s, incluindo a preparação do backend e da base) |
| Outras etapas | «1 · Compilação (npm run build)» — success (1 min 11 s); «2 · Análise estática e formatação (ESLint e Prettier)» — success (1 min 7 s); «Resultado da pipeline web» — success (3 s) |
| Runner | GitHub Actions `ubuntu-latest` |
| Node.js / Playwright | Node v24.22.3 / Playwright 1.64.1 |
| Navegador | Chromium sem interface (perfil «Desktop Chrome» do Playwright), `locale` pt-PT e fuso Europe/Lisbon |
| Backend e base de dados | Criados na execução pelo `preparar-sistema-web.py`: SQL Server 2025 (`mcr.microsoft.com/mssql/server:2025-latest`) em Docker no runner; API com `dotnet run` (.NET 10, ambiente Development) em `http://localhost:5159`, ligada à base `ClinicaVeterinaria_E2E` com as migrações aplicadas no arranque; dados de demonstração da I061 carregados e verificados; palavras-passe das contas de demonstração geradas na execução |
| Frontend | `npm run dev` (Vite) em `http://localhost:5173`, arrancado pelo `executar.mjs` |
| Resultados | Artefacto `i142-testes-sistema-web` (consola, relatórios HTML do Playwright das duas fases, registo da API e dos dados), arquivado em parte no anexo B |

Comando executado pela pipeline, na pasta `src/frontend` (o mesmo das execuções locais):

```
npm run test:sistema
```

O `npm run test:sistema` (`tests/sistema/executar.mjs`) corre o Playwright com `playwright.sistema.config.ts` em duas fases: `sistema` (os cenários que podem correr em paralelo; 2 workers na pipeline) e `sistema-exclusivo` (os 5 cenários que alteram a configuração ou o horário da clínica, sozinhos e no fim). Sem repetições (`retries: 0`) e com captura de ecrã e _trace_ só nas falhas.

### 4.2. Execuções locais

| Elemento | Valor |
|---|---|
| Datas | 1.ª: 2026-11-30 19:16:36 — 19:19:10; 2.ª: 2026-11-30 19:19:10 — 19:21:17 (+00:00) |
| Versão | `340da71` com os 5 ficheiros da I131, iguais aos do commit `23756fc` (as execuções foram feitas antes do commit) |
| Sistema operativo | Microsoft Windows 11 Home (versão 10.0.26300) |
| Node.js / Playwright | Node v24.22.2 / Playwright 1.64.1 |
| SDK do .NET / Docker | 10.0.402 / 28.5.2 |
| Backend e base de dados | SQL Server 2025 (`mcr.microsoft.com/mssql/server:2025-latest`) em Docker, base `ClinicaVeterinaria_E2E` criada pelas migrações no arranque da API, dados de demonstração da I061 carregados e verificados; sem reposição entre as duas execuções |
| Frontend | `npm run dev` em `http://localhost:5173` |
| Navegador | Chromium sem interface do Playwright; workers por omissão (paralelismo total da máquina) |
| Registos | `i131-execucao-1.txt` e `i131-execucao-2.txt`, anexos ao PR #302 e arquivados no anexo B |

O comando é o mesmo da pipeline (`npm run test:sistema`), com as palavras-passe das contas de demonstração lidas de variáveis de ambiente e nunca escritas nos registos.

## 5. Resultados

### 5.1. Resumo das execuções

| Execução | Ambiente | Cenários | Aprovados | Falhados | Ignorados | Fase `sistema` | Fase `sistema-exclusivo` |
|---|---|---|---|---|---|---|---|
| Pipeline (oficial) | GitHub Actions | 73 | 73 | 0 | 0 | 68 passed (1,5 min) | 5 passed (7,4 s) |
| Local, 1.ª | Windows + Docker Desktop | 73 | 73 | 0 | 0 | 68 passed (2,2 min) | 5 passed (14,3 s) |
| Local, 2.ª (seguida) | Windows + Docker Desktop | 73 | 73 | 0 | 0 | 68 passed (1,8 min) | 5 passed (15,6 s) |

### 5.2. Resultados por funcionalidade (execução oficial)

| Funcionalidade | Automação | Ficheiros de teste | Cenários | Aprovados | Falhados | Ignorados |
|---|---|---|---|---|---|---|
| F001 — Autenticação, contas e clínica | I129, I132 | `clinica.exclusivo.spec.ts`, `f001-clientes.spec.ts`, `f001-funcionarios.spec.ts`, `f001-sessao.spec.ts`, `trv-sessao.spec.ts` | 21 | 21 | 0 | 0 |
| F002 — Pacientes | I129, I132 | `f002-pacientes.spec.ts`, `trv-perfis.spec.ts` | 10 | 10 | 0 | 0 |
| F003 — Agendamento e consultas | I129, I130 | `clinica.exclusivo.spec.ts`, `f003-agenda.spec.ts`, `f003-preparacao.spec.ts` | 17 | 17 | 0 | 0 |
| F004 — Registo clínico | I130, I132 | `f004-registo-clinico.spec.ts`, `trv-perfis.spec.ts` | 8 | 8 | 0 | 0 |
| F006 — Boletim de vacinas e desparasitações | I131, I132 | `f006-vacinacao.spec.ts`, `trv-perfis.spec.ts` | 5 | 5 | 0 | 0 |
| Transversais — perfis, sessão, rede e erros | I132 | `trv-perfis.spec.ts`, `trv-rede-erros.spec.ts`, `trv-sessao.spec.ts` | 12 | 12 | 0 | 0 |
| **Total** | I129 a I132 | 12 ficheiros | **73** | **73** | **0** | **0** |

### 5.3. Requisitos

Com todos os cenários aprovados, os 37 requisitos funcionais web têm pelo menos um cenário positivo aprovado e todos, exceto o RF001 (cujo caso negativo é o RF002), têm pelo menos um cenário negativo aprovado (I128 v02, secção 13.1). Os requisitos não funcionais com verificação na interface — RNF001, RNF003, RNF004, RNF005 e RNF006 — têm todos os seus cenários aprovados (secção 13.2).

## 6. Falhas e defeitos

Cada falha observada nas execuções da suite completa, segundo a secção 12 do Plano de Testes:

| Campo | F-01 |
|---|---|
| N.º | F-01 |
| Execução | Primeira tentativa local da I131, 2026-11-30 (preparação às 19:06:44), nas 2 execuções |
| Cenário | ST-WEB-TRV-02 — Recusar o acesso por endereço direto a rotas de outro perfil (passo `vet.ana@` → `/clientes`) |
| Descrição | O teste esperava que, ao abrir a rota recusada, só fosse pedido `GET /auth/me`, e registou também um `GET /consultas` (200). Os outros 72 cenários passaram |
| Causa | **Falha do teste, não defeito do produto.** O `GET /consultas` era da agenda que abre depois do início de sessão do Veterinário. O teste esperava pelo fim dos pedidos anteriores com `waitForLoadState("networkidle")`, que volta logo porque o documento já tinha atingido esse estado na página de início de sessão; a resposta da agenda chegava depois de a lista de respostas ser limpa. Com mais testes em paralelo (os 4 da I131), a corrida passou a perder-se |
| Ação | Correção do teste na I131 (PR #302): antes de cada rota, o teste sai para `about:blank`, o que cancela os pedidos da página anterior; o que o teste verifica não muda |
| Estado | **Corrigida.** Verificada nas duas execuções locais seguintes e na execução oficial da pipeline (aprovado em 10,3 s) |

Não foi encontrado nenhum defeito do produto (MQ-04 = 100 %): não foi aberta nenhuma Issue com a etiqueta `bug`.

A captura de ecrã da F-01 não foi conservada: o Playwright apaga a pasta `test-results` no início de cada execução e as execuções seguintes substituíram-na. O excerto do registo com o erro está no anexo B.2.

Para demonstrar o bloqueio da pipeline (critério 3 da I142), foi feita depois uma execução com falhas provocadas de propósito ([execução #2](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46500560923), commit `3149595`, revertida no commit `44db1ad`, cuja [execução #3](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46502213880) voltou a passar). Essa execução não é uma execução da versão testada e não conta para os resultados deste relatório; está descrita no PR #303 e a sua captura de ecrã está no anexo C.

## 7. Notas sobre a especificação (I128)

Correspondências entre a I128 v02 e os testes, já registadas no `README.md` dos testes e nos PR das tarefas de automação:

- **`{D}` (secção 5.4).** Os testes da I130 usam o N.º dia útil a seguir a hoje em vez de «o primeiro dia útil a pelo menos N dias», para que cenários diferentes nunca disputem a mesma vaga do mesmo Veterinário (perto do fim de semana a regra da I128 juntava desvios diferentes no mesmo dia).
- **ST-WEB-F004-07.** Segue a v02 da I128 (deliberação 5 do Sprint Review do Sprint 07): o Auxiliar Veterinário não vê as notas clínicas nem o diagnóstico, nem no ecrã nem nas respostas de EP-033 e EP-034.
- **Datas do boletim do Bobi (ST-WEB-F006-04).** A I128 indica datas fixas (antirrábica 14/10/2025; polivalente e desparasitante 14/10/2026); os dados de demonstração da I061 gravam-nas relativas ao dia da carga (400, 30 e 30 dias antes). O teste confirma as relações que as datas fixas exprimem (produto, lote, intervalo, Veterinário, próxima = data + intervalo, antirrábica fora das próximas) e não as datas absolutas.
- **ST-WEB-F006-01.** A próxima administração do cenário (29/01/2027) só aparece nas próximas enquanto não tiver passado: a partir de 30/01/2027 a data do cenário tem de ser revista.
- **Rótulos de F004 e F006 (secção 6).** Os testes usam os rótulos da implementação: o registo clínico cria-se a partir da consulta, na Agenda; o boletim abre-se na «Área clínica» da ficha do paciente.
- **Comando e palavras-passe (Plano de Testes, secções 6.2, 7 e 9).** O Plano indica `npm run test:e2e` e _secrets_ do GitHub. A suite usa `npm run test:sistema` (duas fases, I129) e, na pipeline, palavras-passe geradas em cada execução (I142), sem segredos no repositório. O critério do QG-06 (100 % dos testes a passar) não muda.

## 8. Critérios de saída do Plano de Testes

| N.º | Critério (Plano de Testes, secção 8.2) | Evidência | Estado |
|---|---|---|---|
| 1 | Todos os testes de sistema automáticos passam na pipeline (MQ-03 = 100 %, QG-06) | Secção 5: 73 de 73 aprovados na execução oficial (e 73 de 73 nas duas execuções locais) | Cumprido |
| 2 | Cada requisito web tem pelo menos um cenário de sistema positivo a passar e, quando aplicável, um negativo | Secção 5.3 e I128 v02, secção 13.1 | Cumprido |
| 3 | Os cenários de controlo de acesso por perfil, incluindo o acesso por endereço direto, passam para os quatro perfis internos e para o Cliente | ST-WEB-TRV-01 a TRV-04, F002-10, F004-08 e F006-05 aprovados | Cumprido |
| 4 | QG-01, QG-04 e QG-08 cumpridos na versão entregue | Jobs «1 · Compilação» (success (1 min 11 s)) e «2 · Análise estática e formatação» (success (1 min 7 s)) da mesma execução | Cumprido |
| 5 | Nenhum defeito válido por corrigir (MQ-04 = 100 %) | Secção 6: a única falha foi do próprio teste e está corrigida; sem defeitos do produto | Cumprido |
| 6 | Simulação de aceitação concluída, com decisão registada para cada desvio (I135) | Fora do âmbito da I133; depende da I135 | Pendente (I135) |
| 7 | Relatórios de resultados (I133), de aceitação (I135) e de análise estática (I046) arquivados | Este relatório (I133); I135 e I046 com Pull Request próprio | I133 cumprido; I046 e I135 pendentes |

## 9. Conclusão

A suite completa de testes de sistema do frontend web — os 73 cenários da I128 v02 — passou a 100 % na execução automática da pipeline ([execução #1 do «Frontend web — CI»](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46498649574), commit `e9ce554`) e nas duas execuções locais seguidas, sobre a aplicação de `develop` em `340da71`. O QG-06 (100 % dos testes definidos a passar) está cumprido, tal como o QG-01, o QG-04 e o QG-08 na mesma execução. A única falha observada na preparação (F-01) era do próprio teste, foi corrigida e não voltou a ocorrer; não há defeitos do produto por corrigir. Os critérios de saída 1 a 5 do Plano de Testes do Frontend Web estão cumpridos na versão testada; o critério 6 depende da simulação de aceitação (I135) e o critério 7 fica completo quando os relatórios da I046 e da I135 forem arquivados. Os números deste relatório referem-se ao commit indicado: os PR #302 (I131) e #303 (I142) ainda aguardam revisão e auditoria, e qualquer alteração à aplicação depois de `340da71` exige nova execução da pipeline.

---

## Anexo A — Cenários e resultado na execução oficial

| Cenário | Título | Ficheiro de teste | Automação | Resultado |
|---|---|---|---|---|
| ST-WEB-F001-01 | Iniciar sessão com cada perfil interno | `f001-sessao.spec.ts` | I129 | Aprovado (3,3 s) |
| ST-WEB-F001-02 | Recusar credenciais inválidas | `f001-sessao.spec.ts` | I129 | Aprovado (1,7 s) |
| ST-WEB-F001-03 | Recusar o início de sessão de uma conta bloqueada | `f001-sessao.spec.ts` | I129 | Aprovado (1,1 s) |
| ST-WEB-F001-04 | Terminar sessão e não voltar a páginas protegidas | `trv-sessao.spec.ts` | I132 | Aprovado (1,6 s) |
| ST-WEB-F001-05 | Manter a sessão ao navegar e ao recarregar | `trv-sessao.spec.ts` | I132 | Aprovado (1,4 s) |
| ST-WEB-F001-06 | Listar e pesquisar funcionários | `f001-funcionarios.spec.ts` | I129 | Aprovado (1,6 s) |
| ST-WEB-F001-07 | Criar uma conta de funcionário e atribuir-lhe um perfil | `f001-funcionarios.spec.ts` | I129 | Aprovado (2,1 s) |
| ST-WEB-F001-08 | Recusar a criação de funcionário com dados inválidos | `f001-funcionarios.spec.ts` | I129 | Aprovado (2,1 s) |
| ST-WEB-F001-09 | Atualizar uma conta de funcionário e a autorização de apoio | `f001-funcionarios.spec.ts` | I129 | Aprovado (3,2 s) |
| ST-WEB-F001-10 | Mostrar a autorização de apoio só ao Auxiliar Veterinário | `f001-funcionarios.spec.ts` | I129 | Aprovado (1,5 s) |
| ST-WEB-F001-11 | Bloquear uma conta de funcionário | `f001-funcionarios.spec.ts` | I129 | Aprovado (2,1 s) |
| ST-WEB-F001-12 | Recusar o bloqueio da própria conta do Administrador | `f001-funcionarios.spec.ts` | I129 | Aprovado (1,9 s) |
| ST-WEB-F001-13 | Registar um Cliente com conta de acesso (Rececionista) | `f001-clientes.spec.ts` | I129 | Aprovado (1,9 s) |
| ST-WEB-F001-14 | Registar um Cliente com NIF e morada (Administrador) | `f001-clientes.spec.ts` | I129 | Aprovado (1,8 s) |
| ST-WEB-F001-15 | Recusar o registo de um Cliente com dados inválidos | `f001-clientes.spec.ts` | I129 | Aprovado (2,2 s) |
| ST-WEB-F001-16 | Atualizar os dados de um Cliente | `f001-clientes.spec.ts` | I129 | Aprovado (2,2 s) |
| ST-WEB-F001-17 | Recusar a atualização de um Cliente com dados inválidos | `f001-clientes.spec.ts` | I129 | Aprovado (3,0 s) |
| ST-WEB-F001-18 | Pesquisar Clientes | `f001-clientes.spec.ts` | I129 | Aprovado (1,3 s) |
| ST-WEB-F001-19 | Consultar os dados gerais e as configurações da clínica | `clinica.exclusivo.spec.ts` | I129 | Aprovado (898 ms) |
| ST-WEB-F001-20 | Atualizar os dados gerais e as configurações da clínica (fase exclusiva) | `clinica.exclusivo.spec.ts` | I129 | Aprovado (1,3 s) |
| ST-WEB-F001-21 | Recusar dados gerais inválidos da clínica (fase exclusiva) | `clinica.exclusivo.spec.ts` | I129 | Aprovado (1,2 s) |
| ST-WEB-F002-01 | Registar um paciente associado a um Cliente (Rececionista) | `f002-pacientes.spec.ts` | I129 | Aprovado (3,0 s) |
| ST-WEB-F002-02 | Registar um paciente a partir da pesquisa por proprietário (Veterinário) | `f002-pacientes.spec.ts` | I129 | Aprovado (3,4 s) |
| ST-WEB-F002-03 | Recusar o registo de um paciente com dados inválidos | `f002-pacientes.spec.ts` | I129 | Aprovado (2,8 s) |
| ST-WEB-F002-04 | Consultar a ficha administrativa do paciente | `f002-pacientes.spec.ts` | I129 | Aprovado (2,7 s) |
| ST-WEB-F002-05 | Abrir a ficha de um paciente inexistente | `f002-pacientes.spec.ts` | I129 | Aprovado (1,5 s) |
| ST-WEB-F002-06 | Atualizar os dados administrativos do paciente | `f002-pacientes.spec.ts` | I129 | Aprovado (3,6 s) |
| ST-WEB-F002-07 | Recusar a atualização do paciente com dados inválidos | `f002-pacientes.spec.ts` | I129 | Aprovado (2,2 s) |
| ST-WEB-F002-08 | Pesquisar os pacientes de um proprietário | `f002-pacientes.spec.ts` | I129 | Aprovado (1,3 s) |
| ST-WEB-F002-09 | Pesquisa por proprietário sem resultados | `f002-pacientes.spec.ts` | I129 | Aprovado (2,0 s) |
| ST-WEB-F002-10 | Ficha do paciente só em leitura para o Auxiliar Veterinário | `trv-perfis.spec.ts` | I132 | Aprovado (1,8 s) |
| ST-WEB-F003-01 | Gerir o horário de funcionamento (fase exclusiva) | `clinica.exclusivo.spec.ts` | I129 | Aprovado (2,0 s) |
| ST-WEB-F003-02 | Recusar períodos sobrepostos ou com fecho não posterior à abertura (fase exclusiva) | `clinica.exclusivo.spec.ts` | I129 | Aprovado (1,3 s) |
| ST-WEB-F003-03 | Consultar a disponibilidade de um Veterinário | `f003-agenda.spec.ts` | I130 | Aprovado (2,1 s) |
| ST-WEB-F003-04 | A disponibilidade exclui as marcações não canceladas | `f003-agenda.spec.ts` | I130 | Aprovado (3,8 s) |
| ST-WEB-F003-05 | Criar uma marcação | `f003-agenda.spec.ts` | I130 | Aprovado (2,5 s) |
| ST-WEB-F003-06 | Recusar uma marcação incompleta ou numa vaga ocupada | `f003-agenda.spec.ts` | I130 | Aprovado (4,0 s) |
| ST-WEB-F003-07 | Alterar uma marcação | `f003-agenda.spec.ts` | I130 | Aprovado (3,5 s) |
| ST-WEB-F003-08 | Recusar a alteração concorrente ou de uma marcação final | `f003-agenda.spec.ts` | I130 | Aprovado (4,8 s) |
| ST-WEB-F003-09 | Atualizar o estado da marcação segundo as transições permitidas | `f003-agenda.spec.ts` | I130 | Aprovado (3,0 s) |
| ST-WEB-F003-10 | Não oferecer transições de estado não previstas | `f003-agenda.spec.ts` | I130 | Aprovado (3,1 s) |
| ST-WEB-F003-11 | Consultar a agenda da clínica (Rececionista) | `f003-agenda.spec.ts` | I130 | Aprovado (3,9 s) |
| ST-WEB-F003-12 | O Veterinário vê só as consultas que lhe estão atribuídas | `f003-agenda.spec.ts` | I130 | Aprovado (4,3 s) |
| ST-WEB-F003-13 | Registar a chegada à consulta | `f003-agenda.spec.ts` | I130 | Aprovado (3,3 s) |
| ST-WEB-F003-14 | Não registar a chegada fora de uma marcação Confirmada nem duas vezes | `f003-agenda.spec.ts` | I130 | Aprovado (4,5 s) |
| ST-WEB-F003-15 | Consultar a informação de preparação da consulta | `f003-preparacao.spec.ts` | I130 | Aprovado (3,3 s) |
| ST-WEB-F003-16 | Registar informação não clínica de apoio com autorização | `f003-preparacao.spec.ts` | I130 | Aprovado (4,2 s) |
| ST-WEB-F003-17 | Recusar a nota de apoio sem autorização ou numa marcação cancelada | `f003-preparacao.spec.ts` | I130 | Aprovado (4,9 s) |
| ST-WEB-F004-01 | Registar notas clínicas, diagnóstico, tratamento e prescrição numa consulta | `f004-registo-clinico.spec.ts` | I130 | Aprovado (5,0 s) |
| ST-WEB-F004-02 | Recusar registos clínicos inválidos | `f004-registo-clinico.spec.ts` | I130 | Aprovado (5,8 s) |
| ST-WEB-F004-03 | Atualizar um registo clínico | `f004-registo-clinico.spec.ts` | I130 | Aprovado (4,8 s) |
| ST-WEB-F004-04 | Não permitir alterar o registo clínico de outro Veterinário | `f004-registo-clinico.spec.ts` | I130 | Aprovado (1,7 s) |
| ST-WEB-F004-05 | Consultar o histórico clínico do paciente | `f004-registo-clinico.spec.ts` | I130 | Aprovado (1,6 s) |
| ST-WEB-F004-06 | Recusar um intervalo de datas inválido no histórico | `f004-registo-clinico.spec.ts` | I130 | Aprovado (1,3 s) |
| ST-WEB-F004-07 | O Auxiliar Veterinário consulta só a informação clínica autorizada | `f004-registo-clinico.spec.ts` | I130 | Aprovado (1,4 s) |
| ST-WEB-F004-08 | Recusar o acesso ao registo clínico a quem não o pode ver | `trv-perfis.spec.ts` | I132 | Aprovado (2,1 s) |
| ST-WEB-F006-01 | Registar uma vacinação com intervalo | `f006-vacinacao.spec.ts` | I131 | Aprovado (3,3 s) |
| ST-WEB-F006-02 | Registar uma desparasitação sem próxima administração | `f006-vacinacao.spec.ts` | I131 | Aprovado (2,8 s) |
| ST-WEB-F006-03 | Recusar administrações inválidas | `f006-vacinacao.spec.ts` | I131 | Aprovado (3,3 s) |
| ST-WEB-F006-04 | Consultar o boletim completo do paciente | `f006-vacinacao.spec.ts` | I131 | Aprovado (1,4 s) |
| ST-WEB-F006-05 | Recusar o boletim web a quem não é Veterinário | `trv-perfis.spec.ts` | I132 | Aprovado (2,6 s) |
| ST-WEB-TRV-01 | Menu de cada perfil sem entradas de outros perfis | `trv-perfis.spec.ts` | I132 | Aprovado (2,4 s) |
| ST-WEB-TRV-02 | Recusar o acesso por endereço direto a rotas de outro perfil | `trv-perfis.spec.ts` | I132 | Aprovado (10,3 s) |
| ST-WEB-TRV-03 | Rotas protegidas sem sessão levam ao início de sessão | `trv-perfis.spec.ts` | I132 | Aprovado (1,4 s) |
| ST-WEB-TRV-04 | O Cliente não usa a aplicação web | `trv-perfis.spec.ts` | I132 | Aprovado (1,1 s) |
| ST-WEB-TRV-05 | Sessão revogada durante a utilização | `trv-sessao.spec.ts` | I132 | Aprovado (1,0 s) |
| ST-WEB-TRV-06 | Sessão inválida ao recarregar | `trv-sessao.spec.ts` | I132 | Aprovado (1,4 s) |
| ST-WEB-TRV-07 | Backend indisponível ao abrir uma página | `trv-rede-erros.spec.ts` | I132 | Aprovado (1,2 s) |
| ST-WEB-TRV-08 | Backend indisponível ao guardar um formulário | `trv-rede-erros.spec.ts` | I132 | Aprovado (1,2 s) |
| ST-WEB-TRV-09 | Mostrar os erros da API sem detalhes técnicos | `trv-rede-erros.spec.ts` | I132 | Aprovado (1,6 s) |
| ST-WEB-TRV-10 | Estados de carregamento e botões inativos durante os pedidos | `trv-rede-erros.spec.ts` | I132 | Aprovado (1,3 s) |
| ST-WEB-TRV-11 | Palavras-passe e tokens não ficam expostos | `trv-sessao.spec.ts` | I132 | Aprovado (982 ms) |
| ST-WEB-TRV-12 | Endereço inexistente | `trv-perfis.spec.ts` | I132 | Aprovado (1,2 s) |

## Anexo B — Registos

### B.1. Execução oficial (pipeline)

Ficheiros em `m4-s08-i133-20261130-evidencias-v01/` (cópia do artefacto `i142-testes-sistema-web` da execução #1 e capturas do resumo da execução):

| Ficheiro | Conteúdo |
|---|---|
| `pipeline-46498649574-consola.txt` | Saída completa do `npm run test:sistema`, com os 73 testes e os totais das duas fases |
| `pipeline-46498649574-dados-demonstracao.txt` | Carga e verificação dos dados de demonstração: 28 verificações, 28 OK, 0 falhadas |
| `pipeline-46498649574-resumo.png` | Resumo da execução: as quatro etapas em sucesso, 3 min 54 s, 3 artefactos |
| `pipeline-46498649574-totais.png` | Resumo dos testes de sistema: commit, Node.js e Playwright, totais por fase |
| `local-i131-execucao-1.txt`, `local-i131-execucao-2.txt` | Registos das duas execuções locais |

Totais da execução oficial (excerto de `pipeline-46498649574-consola.txt`):

```
=== Testes de sistema — projeto sistema ===
Running 68 tests using 2 workers
  68 passed (1.5m)

=== Testes de sistema — projeto sistema-exclusivo ===
Running 5 tests using 1 worker
  5 passed (7.4s)
```

![Resumo da execução #1 da pipeline](m4-s08-i133-20261130-evidencias-v01/pipeline-46498649574-resumo.png)

![Totais dos testes de sistema na execução #1](m4-s08-i133-20261130-evidencias-v01/pipeline-46498649574-totais.png)

### B.2. Falha F-01 (primeira tentativa local da I131)

```
  1) [sistema] › tests\sistema\trv-perfis.spec.ts:69:1 › ST-WEB-TRV-02 — Recusar o acesso por endereço direto a rotas de outro perfil › vet.ana@clinica-g08.test › /clientes

    Error: expect(received).toEqual(expected) // deep equality

    - Expected  - 1
    + Received  + 7

    - Array []
    + Array [
    +   Object {
    +     "caminho": "/consultas",
    +     "metodo": "GET",
    +     "status": 200,
    +   },
    + ]

  1 failed
    [sistema] › tests\sistema\trv-perfis.spec.ts:69:1 › ST-WEB-TRV-02 — Recusar o acesso por endereço direto a rotas de outro perfil
  67 passed (1.8m)
```

### B.3. Execuções locais

Os registos completos estão em `m4-s08-i133-20261130-evidencias-v01/` (`local-i131-execucao-1.txt` e `local-i131-execucao-2.txt`) e anexos ao PR #302 (I131). Totais: 1.ª — `68 passed (2.2m)` | `5 passed (14.3s)`, código de saída 0; 2.ª — `68 passed (1.8m)` | `5 passed (15.6s)`, código de saída 0.

## Anexo C — Demonstração do bloqueio (falha provocada, I142)

Execução de demonstração da I142, **não conta para os resultados**: [execução #2](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46500560923) no commit `3149595`, que acrescentou de propósito um ficheiro com um erro de tipo, uma variável sem uso e aspas fora do estilo, e mudou uma expectativa do ST-WEB-F006-01 para «121 dias». Resultado: as três etapas e o «Resultado da pipeline web» falharam (4 min 14 s). A reversão (`44db1ad`, [execução #3](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46502213880)) voltou a pôr tudo verde.

| Etapa | Falha registada |
|---|---|
| 1 · Compilação | Erro de tipos no `tsc -b` (ficheiro `src/falha-provocada-i142.ts`) |
| 2 · Análise estática e formatação | ESLint: `3:7 error 'falhaProvocadaI142' is assigned a value but never used @typescript-eslint/no-unused-vars` (1 erro); Prettier: `[warn] src/falha-provocada-i142.ts` |
| 3 · Testes de sistema | `ST-WEB-F006-01`: esperado «121 dias», obtido «120 dias» — 1 failed, 67 passed; fase exclusiva 5 passed |

A captura de ecrã tirada pelo Playwright no momento da falha mostra o boletim com o intervalo real («120 dias») e a próxima administração calculada pela API (29/01/2027), o que confirma que o teste deteta a diferença:

![Captura do ST-WEB-F006-01 na execução com falha provocada](m4-s08-i133-20261130-evidencias-v01/pipeline-46500560923-F006-01-test-failed-1.png)

![Resumo da execução #2 com as etapas a vermelho](m4-s08-i133-20261130-evidencias-v01/pipeline-46500560923-falha-provocada-resumo.png)

Registos em `m4-s08-i133-20261130-evidencias-v01/`: `pipeline-46500560923-consola.txt`, `pipeline-46500560923-eslint.txt` e `pipeline-46500560923-prettier.txt`.
