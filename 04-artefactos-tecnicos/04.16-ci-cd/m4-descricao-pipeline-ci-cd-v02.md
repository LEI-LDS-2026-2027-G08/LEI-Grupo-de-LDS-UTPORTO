# Descrição da Pipeline de CI/CD do Sistema Completo — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Descrição da pipeline de CI/CD do sistema completo (backend, frontend web e frontend mobile) |
| Ficheiro | `m4-descricao-pipeline-ci-cd-v02.md` |
| Versão | v02 |
| Milestone | m4 |
| Issue | I144 — Atualizar a descrição da pipeline CI/CD para o sistema completo (GitHub #130) |
| Sprint | S08 |
| Executor | André Filipe Moreira Mesquita |
| Revisor | Gonçalo Dinis Magalhães Teixeira |
| Auditor | Gonçalo Magalhães Ribeiro |
| Pipeline descrita | Workflows de `.github/workflows` em `develop` no commit `f89cb32` (2026-12-02, integração da I142), com cópia em `04.16-ci-cd/m4-v02` (secção 15) |
| Pasta | `/projeto/04-artefactos-tecnicos/04.16-ci-cd` |

## Histórico de versões

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| v01 | 2026-11-04 | André Filipe Moreira Mesquita | Descrição da pipeline do backend (`backend-ci.yml`, m3-v03; I036): gatilhos, ambientes, etapas, quality gates, artefactos, bloqueio do merge, tratamento de falhas, credenciais, diagrama em Mermaid, execução num ramo novo e replicação. Ficheiro `m3-descricao-pipeline-ci-cd-v01.md`, que se mantém nesta pasta |
| v02 | 2026-12-02 | André Filipe Moreira Mesquita | Sistema completo (I144). Acrescenta o frontend web (`frontend-ci.yml`, I142) e o frontend mobile (`mobile-ci.yml` e `mobile-sistema.yml`, I050, I137, I138 e I143); atualiza o backend com as alterações feitas depois da v01; junta os quality gates QG-01 a QG-08 dos três componentes; descreve os workflows complementares (`integration-tests.yml` e `frontend-estatica.yml`); regista as lacunas conhecidas com responsável e data; arquiva em `m4-v02` a cópia de todos os workflows, scripts e configuração descritos. Alterações face à v01 em pormenor na secção 16 |

---

## 1. Objetivo e âmbito

Este documento explica a pipeline de CI/CD do sistema completo a qualquer elemento do grupo, para a compreender, manter e demonstrar na defesa: quando corre cada workflow, o que faz cada etapa, que limites aplica, que artefactos produz, quando bloqueia o merge, o que fazer quando falha e onde estão as credenciais.

A pipeline são três workflows independentes do GitHub Actions, um por componente. Cada um termina numa única verificação que junta as suas etapas:

| Componente | Workflow | Verificação final | Tarefas que o construíram |
|---|---|---|---|
| Backend (.NET 10) | `.github/workflows/backend-ci.yml` — «Backend CI» | **Resultado da pipeline** | I102, I103, I104 (m3); alterações posteriores na secção 16 |
| Frontend web (React, Vite, TypeScript) | `.github/workflows/frontend-ci.yml` — «Frontend web — CI» | **Resultado da pipeline web** | I142 |
| Frontend mobile (Android, Kotlin, Jetpack Compose) | `.github/workflows/mobile-ci.yml` — «Mobile — CI», com o workflow reutilizável `.github/workflows/mobile-sistema.yml` | **Resultado da pipeline mobile** | I050, I137, I138, I143 |

Há ainda dois workflows complementares, que **não fazem parte da pipeline**, não são verificações obrigatórias e não bloqueiam o merge: `integration-tests.yml` (I062) e `frontend-estatica.yml` (I046). Estão na secção 11.

Os workflows descritos são os de `develop` no commit `f89cb32`. A cópia exata de cada ficheiro está em `04.16-ci-cd/m4-v02` (secção 15). Se um workflow mudar, este documento passa a uma nova versão.

## 2. Visão geral e diagrama

```mermaid
flowchart LR
    G(["Gatilho<br/>push em qualquer ramo<br/>Pull Request para develop ou main<br/>execução manual"])

    subgraph BE["Backend CI (backend-ci.yml)"]
        B1["1 · Restauro e compilação<br/>QG-01 · SARIF"]
        B1 --> B2["2 · Testes unitários<br/>QG-02"]
        B1 --> B3["3 · Testes de integração<br/>QG-02 · SQL Server descartável"]
        B1 --> B5["5 · Análise estática<br/>QG-04"]
        B1 --> B6["6 · Formatação<br/>QG-08"]
        B1 --> B7["7 · Collection Postman<br/>Newman"]
        B2 --> B4["4 · Cobertura<br/>QG-03"]
        B3 --> B4
        B1 & B2 & B3 & B4 & B5 & B6 & B7 --> BR{{"Resultado da pipeline"}}
        BR -- "push em main e sucesso" --> B8["8 · Entrega no ambiente público<br/>Azure App Service"]
    end

    subgraph WE["Frontend web — CI (frontend-ci.yml)"]
        W1["1 · Compilação<br/>npm run build · QG-01"]
        W2["2 · ESLint e Prettier<br/>QG-04 · QG-08"]
        W3["3 · Testes de sistema<br/>Playwright · QG-06<br/>backend e SQL Server descartáveis"]
        W1 & W2 & W3 --> WR{{"Resultado da pipeline web"}}
    end

    subgraph MO["Mobile — CI (mobile-ci.yml)"]
        M0["Alterações ao mobile<br/>decide o que corre"]
        M0 --> M1["Análise estática<br/>ktlint e Android Lint · QG-05"]
        M0 --> M2["Testes unitários e de componentes<br/>QG-07"]
        M0 --> M3["Compilação do APK<br/>QG-01"]
        M0 --> M4["Testes de sistema<br/>mobile-sistema.yml · QG-07<br/>emulador, API e SQL Server descartáveis"]
        M0 & M1 & M2 & M3 & M4 --> MR{{"Resultado da pipeline mobile"}}
    end

    G --> B1
    G --> W1 & W2 & W3
    G --> M0
    BR & WR & MR --> P{"Ruleset<br/>G08 - Proteger main e develop"}
    P -- "alguma verificação obrigatória sem sucesso" --> X["Merge bloqueado"]
    P -- "todas com sucesso e 1 aprovação" --> OK["Merge permitido (squash)"]
```

Cada caixa retangular é um *job* do GitHub Actions, com runner próprio (`ubuntu-latest`) e resultado visível no separador *Actions* e na lista de verificações do Pull Request. Os três workflows correm em paralelo e não dependem uns dos outros. Dentro de cada um:

- **backend:** depois da etapa 1, as etapas 2, 3, 5, 6 e 7 correm em paralelo; a etapa 4 espera pelos dois tipos de testes;
- **web:** as três etapas correm em paralelo desde o início;
- **mobile:** o job «Alterações ao mobile» decide que etapas são precisas (secção 3.3) e as restantes correm em paralelo.

Tempos de referência e limites (`timeout-minutes`):

| Workflow | Etapa | Duração de referência | Limite |
|---|---|---|---|
| Backend CI | 1 · Restauro e compilação | 40 s | 10 min |
| | 2 · Testes unitários | 46 s | 10 min |
| | 3 · Testes de integração | 3 min 41 s | 15 min |
| | 4 · Cobertura | 16 s | 10 min |
| | 5 · Análise estática | 7 s | 5 min |
| | 6 · Formatação | 50 s | 10 min |
| | 7 · Collection Postman | 1 min 31 s | 20 min |
| | Resultado da pipeline | 3 s | 5 min |
| | 8 · Entrega | *skipped* fora de `main` | 20 min |
| Frontend web — CI | 1 · Compilação | 1 min 11 s | 15 min |
| | 2 · Análise estática e formatação | 1 min 7 s | 15 min |
| | 3 · Testes de sistema | 3 min 43 s | 30 min |
| | Resultado da pipeline web | 3 s | 5 min |
| Mobile — CI | Alterações ao mobile | 12 s | 5 min |
| | Análise estática (QG-05) | 3 min 4 s | 20 min |
| | Testes unitários e de componentes | 2 min 35 s | 25 min |
| | Compilação do APK | 2 min 34 s | 20 min |
| | Testes de sistema | 16 min 16 s | 60 min (no `mobile-sistema.yml`) |
| | Resultado da pipeline mobile | 4 s | 5 min |

Origem das durações: backend, execução #184 (commit `df5b5f2`, v01 deste documento); web, execução #1 da PR #303 (id 46498649574, commit `e9ce554`, relatório da I133); mobile, execução #21 em `develop` (id 46693719523, commit `1374ac0`, relatório da I139).

## 3. Gatilhos e concorrência

Os três workflows da pipeline têm os mesmos gatilhos:

| Gatilho | Configuração no workflow | Finalidade |
|---|---|---|
| Push para qualquer ramo | `push: branches: ["**"]` | Verificar cada commit, incluindo os ramos de trabalho |
| Pull Request para `develop` ou `main` | `pull_request: branches: [develop, main]` | Produzir as verificações obrigatórias que decidem o merge |
| Manual | `workflow_dispatch` (*Actions → workflow → Run workflow*) | Repetir uma verificação ou recolher evidências. O botão só aparece para os workflows que existem no ramo predefinido do repositório |

- **Sem filtro de caminhos no evento.** Os três workflows correm em todos os Pull Requests, mesmo nos que só alteram documentos. Com um filtro de caminhos, um Pull Request sem alterações num componente ficaria à espera de uma verificação obrigatória que nunca correria. No mobile, a decisão sobre o que correr é feita dentro do workflow (secção 3.3).
- **Duas execuções por push num Pull Request.** Um push num ramo com Pull Request aberto dispara o evento `push` e o evento `pull_request`. A proteção dos ramos usa o resultado do Pull Request.

### 3.1. Concorrência

| Workflow | Grupo de concorrência | Cancelamento |
|---|---|---|
| Backend CI | `${{ github.workflow }}-${{ github.event_name }}-${{ número do PR ou ref }}` | Uma execução nova cancela a anterior no mesmo Pull Request ou ramo de trabalho; em `develop` e `main` nada é cancelado. A etapa 8 tem um grupo próprio (`entrega-avaliacao`), uma entrega de cada vez e sem cancelamentos |
| Frontend web — CI | `frontend-ci-${{ github.ref }}` | Igual: cancela nos ramos de trabalho e nos Pull Requests, nunca em `develop` nem em `main` |
| Mobile — CI | `mobile-ci-${{ github.event_name }}-${{ github.ref }}` | Igual |

### 3.2. Backend e web: todas as etapas sempre

No backend e no web, todas as etapas correm em cada execução, qualquer que seja o ficheiro alterado.

### 3.3. Mobile: etapas conforme o que mudou

O job «Alterações ao mobile» compara o commit com a base (no Pull Request, o commit base do PR; no push, o commit anterior do ramo) e decide:

| Saída | É `true` quando mudou | Etapas que dependem dela |
|---|---|---|
| `mobile` | `src/frontend-mobile/`, `mobile-ci.yml` ou `mobile-sistema.yml` | Análise estática, testes unitários e compilação do APK |
| `sistema` | O mesmo que `mobile`, mais `src/backend/`, `04.13-scripts-de-base-de-dados/` e `.github/actions/preparar-dotnet/` | Testes de sistema |

Regras adicionais:

- numa execução manual ou num ramo novo, sem base de comparação, corre tudo;
- nos **pushes para ramos de trabalho** os testes de sistema não correm (demoram cerca de 15 minutos): correm no Pull Request, em `develop`, em `main` e à mão;
- uma etapa que não era precisa fica *skipped* e conta como sucesso no «Resultado da pipeline mobile»; uma etapa que era precisa e ficou *skipped*, falhou ou foi cancelada faz falhar a verificação.

A decisão fica escrita no resumo da execução (tabela «Alterações ao mobile»).

## 4. Ambientes

| Ambiente | Onde | Workflow e etapa | Duração |
|---|---|---|---|
| Runner GitHub | `ubuntu-latest`, um por etapa | Todos | Destruído no fim de cada etapa |
| .NET | SDK `10.0.x`, instalado pela ação local `preparar-dotnet` (com cache NuGet); o `src/backend/global.json` pede `10.0.100` com `rollForward: latestFeature` | Backend (etapas 1 a 3, 6 a 8); web (etapa 3); mobile (testes de sistema) | Por etapa |
| Node.js | 24 LTS (`actions/setup-node`, cache npm a partir do `src/frontend/package-lock.json`) | Web (etapas 1 a 3) | Por etapa |
| JDK e Gradle | JDK 21 Temurin (`actions/setup-java`, com cache do Gradle); Gradle 9.6.0 pelo wrapper; Android Gradle Plugin 9.4.1 | Mobile | Por etapa |
| SQL Server dos testes de integração | Um contentor SQL Server 2025 por classe de testes, criado pelo Testcontainers (I091) | Backend, etapa 3 | Destruído no fim de cada classe; a etapa confirma que não ficou nenhum |
| SQL Server e API da Collection Postman | Contentor `sql-newman-ci` (`mcr.microsoft.com/mssql/server:2025-CU9-ubuntu-22.04`, base `ClinicaVeterinaria_CI`); API compilada na etapa, em `http://localhost:5159` | Backend, etapa 7 | Destruídos no último passo da etapa, mesmo com falha |
| SQL Server e API dos testes de sistema web | Contentor `sql-sistema-web` (`mcr.microsoft.com/mssql/server:2025-latest`, só em `127.0.0.1`), base `ClinicaVeterinaria_E2E` com as migrações aplicadas no arranque da API; API com `dotnet run` (Development) em `http://localhost:5159`; frontend com `npm run dev` em `http://localhost:5173`; Chromium sem interface | Web, etapa 3 | Destruídos no último passo da etapa, mesmo com falha |
| Emulador, SQL Server e API dos testes de sistema mobile | Emulador Android 17 (API 37, `google_apis`, `x86_64`, perfil `pixel_8`, sem interface, fuso `Europe/Lisbon`, animações desligadas), pela ação `reactivecircus/android-emulator-runner` com aceleração KVM; contentor SQL Server 2025 exclusivo (`2025-latest`) e API real em `http://localhost:5159`, criados pelo `src/frontend-mobile/tests/sistema/executar.py`; túneis `adb reverse` para as portas 5159 e 5160 | Mobile, testes de sistema | Destruídos no fim da execução, mesmo com falha; a base é reposta antes de cada teste |
| Ambiente público de avaliação | Ambiente GitHub `avaliacao` → Azure App Service `clinica-g08-api` e Azure SQL `clinica-g08-avaliacao` | Backend, etapa 8 | Permanente (`04.16-ci-cd/m3-v03/README.md`, secção 2) |

Nenhuma etapa usa uma base de dados de um elemento do grupo nem a base pública, exceto a etapa 8 do backend, que só publica a API.

## 5. Etapas do backend — `backend-ci.yml`

As etapas do backend são as da v01, com duas alterações (secção 16): a forma como a etapa 6 uniformiza os fins de linha e a collection usada pela etapa 7. Todas começam por obter o código do commit (`actions/checkout`, sem guardar credenciais) e a maioria prepara o .NET com a ação local `.github/actions/preparar-dotnet`. Cada etapa escreve uma tabela no separador *Summary* da execução.

### 5.1. Etapa 1 · Restauro e compilação (QG-01) — job `compilacao`

| Elemento | Descrição |
|---|---|
| Finalidade | Garantir que a solução restaura e compila em `Release` sem erros nem avisos, e produzir os relatórios da análise estática |
| Depende de | — |
| Entradas | Código do commit; `src/backend/ClinicaVeterinaria.sln`; `Directory.Build.props` e `.editorconfig` (análise `Recommended`, `TreatWarningsAsErrors`, `EnforceCodeStyleInBuild`) |
| Comandos | `dotnet restore`; `dotnet build --configuration Release --no-restore -p:ContinuousIntegrationBuild=true -p:PastaRelatoriosAnalise=…` |
| Saídas | Artefacto `relatorio-analise-estatica-sarif` (um SARIF 2.1 por projeto), publicado mesmo com falha |
| Condição de falha | Erro de restauro, erro de compilação ou qualquer aviso do compilador ou dos analisadores (tratados como erros) |

### 5.2. Etapa 2 · Testes unitários (QG-02) — job `testes-unitarios`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar os testes unitários e recolher a cobertura |
| Depende de | Etapa 1 |
| Entradas | `ClinicaVeterinaria.UnitTests` |
| Comandos | `dotnet build` do projeto de testes; `dotnet test --configuration Release --no-build --logger trx --collect:"XPlat Code Coverage" --blame-hang-timeout 5m` |
| Saídas | Artefacto `resultados-testes-unitarios` (TRX e `coverage.cobertura.xml`); tabela no resumo (`resumo-testes.py`) |
| Condição de falha | Um teste falha ou fica bloqueado mais de 5 minutos |

### 5.3. Etapa 3 · Testes de integração (QG-02) — job `testes-integracao`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar os testes de integração da API contra um SQL Server 2025 real e descartável |
| Depende de | Etapa 1 |
| Entradas | `ClinicaVeterinaria.IntegrationTests`; Docker do runner; migrações (I062) e dados de demonstração (I061), aplicados pela `IntegracaoFixture` (I091) |
| Comandos | Confirmar o Docker; `dotnet build`; `dotnet test` com TRX, cobertura e `--blame-hang-timeout 10m`; contar os contentores SQL Server do Testcontainers que ainda existem |
| Saídas | Artefacto `resultados-testes-integracao` (TRX e cobertura); resultados e contentores por destruir no resumo |
| Condição de falha | Um teste falha, um teste fica bloqueado mais de 10 minutos, ou fica algum contentor SQL Server dos testes por destruir |

### 5.4. Etapa 4 · Cobertura (QG-03) — job `cobertura`

| Elemento | Descrição |
|---|---|
| Finalidade | Juntar a cobertura dos testes unitários e de integração, gerar os relatórios e aplicar o limiar de cobertura de linhas |
| Depende de | Etapas 2 e 3 (corre mesmo que falhem, exceto se a execução for cancelada) |
| Entradas | Artefactos `resultados-testes-*`; código; `.github/quality-gates.json` (`QG-03`); ReportGenerator 5.5.11 |
| Comandos | Relatório completo (informativo); `gate-cobertura.py filtros`; relatório do âmbito do QG-03; `gate-cobertura.py avaliar` |
| Saídas | Artefacto `relatorio-cobertura` (HTML, `Cobertura.xml`, `Summary.txt`, `SummaryGithub.md`, completo e em `qg-03/`); cobertura de linhas, de ramos (informativa) e as 10 classes com menor cobertura no resumo |
| Condição de falha | Cobertura de linhas no âmbito do QG-03 abaixo de 70%; ou testes com sucesso mas sem nenhum `coverage.cobertura.xml`. Se os testes falharem, a cobertura não é avaliada e a etapa termina com sucesso, porque o merge já fica bloqueado pelas etapas 2 ou 3 |

### 5.5. Etapa 5 · Análise estática (QG-04) — job `analise-estatica`

| Elemento | Descrição |
|---|---|
| Finalidade | Contar as ocorrências da análise estática Roslyn e publicar um relatório legível |
| Depende de | Etapa 1 (corre também quando a etapa 1 falha) |
| Entradas | Artefacto `relatorio-analise-estatica-sarif`; `.github/quality-gates.json` (`QG-04`) |
| Comandos | `gate-analise-estatica.py <config> <pasta SARIF> <relatório.md>` |
| Saídas | Artefacto `relatorio-analise-estatica` (SARIF e `relatorio-analise-estatica.md`) |
| Condição de falha | Mais de 0 ocorrências não suprimidas de nível `error` ou `warning`, ou nenhum SARIF encontrado |

### 5.6. Etapa 6 · Formatação (QG-08) — job `formatacao`

| Elemento | Descrição |
|---|---|
| Finalidade | Confirmar que o código C# respeita as regras de formatação do `.editorconfig` |
| Depende de | Etapa 1 |
| Entradas | Código; `.editorconfig` (`end_of_line = crlf`); `.github/quality-gates.json` (`QG-08`, `finalDeLinha: crlf`) |
| Comandos | Uniformização dos fins de linha dos ficheiros `src/backend/*.cs` da cópia de trabalho para CRLF, por um pequeno script Python, incluindo os ficheiros que misturam LF e CRLF; `dotnet format --verify-no-changes --report` |
| Saídas | Artefacto `relatorio-formatacao` (`format-report.json`); ficheiros por formatar no resumo |
| Condição de falha | Mais de 0 ficheiros por formatar, ou o `dotnet format` terminar com erro e sem relatório |

### 5.7. Etapa 7 · Collection Postman (Newman) — job `newman`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar a Collection Postman completa contra a API compilada nesse commit, com uma base de dados nova e os dados de demonstração |
| Depende de | Etapa 1 |
| Entradas | API; `dotnet-ef` 10.0.13; SQL Server 2025 CU9; dados da I061; collection `m4-collection-postman-v02.json` e ambiente `m3-ambiente-postman-v01.json` de `03.01.05-postman`; Newman 6.2.1; tudo indicado na secção `Newman` de `.github/quality-gates.json` |
| Comandos | Gerar as credenciais da execução; arrancar o SQL Server; `dotnet ef database update`; carregar os dados (28 verificações); aplicar uma palavra-passe descartável às contas de demonstração (`preparar-newman.py`); arrancar a API; `npx newman@6.2.1 run` com relatórios `cli` e `junit`; avaliar o JUnit; parar a API e destruir o contentor |
| Saídas | Artefacto `resultado-newman` (`resultado-newman.txt`, `newman-junit.xml`, `api.log`, `dados-execucao-*.log`); pedidos, verificações e falhas no resumo |
| Condição de falha | O SQL Server não arranca em 120 s; as migrações ou os dados falham; a API não responde; mais de 0 verificações falhadas; o Newman termina com erro; ou um ficheiro de resultados contém a palavra-passe descartável (os resultados não são publicados) |

### 5.8. Resultado da pipeline — job `resultado`

| Elemento | Descrição |
|---|---|
| Finalidade | Juntar o resultado das sete etapas numa única verificação, exigida pela proteção dos ramos |
| Depende de | Etapas 1 a 7 (`if: always()`) |
| Saídas | Tabela final no resumo, com o resultado de cada etapa |
| Condição de falha | Qualquer etapa com resultado diferente de `success` (`failure`, `cancelled` ou `skipped`) |

### 5.9. Etapa 8 · Entrega no ambiente público (I104) — job `entrega`

| Elemento | Descrição |
|---|---|
| Finalidade | Publicar no ambiente público de avaliação a versão de `main` que passou todos os quality gates |
| Quando corre | Só num push para `main` e com o «Resultado da pipeline» com sucesso; nos outros casos fica *skipped* |
| Entradas | Ambiente GitHub `avaliacao`: secret `AZURE_WEBAPP_PUBLISH_PROFILE`, variáveis `AZURE_WEBAPP_NAME` e `AZURE_WEBAPP_URL` |
| Comandos | Confirmar a configuração; `dotnet publish` (Release); `azure/webapps-deploy`; confirmar `GET /swagger/v1/swagger.json` → 200 e `GET /clinica` sem token → 401 (até 30 tentativas, 20 s entre elas) |
| Saídas | Commit entregue e endereço no resumo; ligação «avaliacao» em *Environments* |
| Condição de falha | Falta de configuração do ambiente, falha da publicação ou a API não responder como esperado |

A etapa vem depois do «Resultado da pipeline», por isso uma falha na entrega não altera a verificação obrigatória. Os frontends não têm entrega automática: a aplicação web compilada (`dist/`) e o APK de debug ficam como artefactos das respetivas execuções.

## 6. Etapas do frontend web — `frontend-ci.yml`

Todas as etapas trabalham em `src/frontend`, começam por obter o código (sem guardar credenciais), preparam o Node.js 24 com cache npm e instalam as dependências com `npm ci`.

### 6.1. Etapa 1 · Compilação (QG-01) — job `compilacao`

| Elemento | Descrição |
|---|---|
| Finalidade | Garantir que a aplicação web compila sem erros de tipos nem de empacotamento |
| Depende de | — |
| Entradas | `src/frontend` (`package.json`, `package-lock.json`, `tsconfig*.json`, `vite.config.ts`) |
| Comandos | `npm ci`; `npm run build` (`tsc -b && vite build`) |
| Saídas | Artefacto `i142-frontend-web-dist` (pasta `dist/`, 30 dias; a etapa falha se a pasta não existir); tabela no resumo |
| Condição de falha | Erro de instalação, erro do TypeScript ou erro do Vite |

### 6.2. Etapa 2 · Análise estática e formatação (QG-04 e QG-08) — job `analise`

| Elemento | Descrição |
|---|---|
| Finalidade | Aplicar as regras do ESLint e confirmar a formatação do Prettier |
| Depende de | — |
| Entradas | `eslint.config.js` e `.prettierrc` de `src/frontend` |
| Comandos | `npm run lint` (`eslint . --max-warnings 0`); `npm run format:check` (`prettier --check .`), que corre mesmo que o ESLint falhe |
| Saídas | Artefacto `i142-analise-estatica-web` (`eslint.txt` e `prettier.txt`, 30 dias) |
| Condição de falha | Qualquer erro ou aviso do ESLint (QG-04), ou qualquer ficheiro por formatar (QG-08) |

### 6.3. Etapa 3 · Testes de sistema (QG-06) — job `sistema`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar a suite de testes de sistema Playwright (73 cenários da I128 v02, I129 a I132) contra um backend e uma base criados na execução |
| Depende de | — |
| Entradas | `src/frontend/tests/sistema` e `playwright.sistema.config.ts`; backend (`src/backend`); dados de demonstração da I061; `.github/scripts/preparar-sistema-web.py` |
| Comandos | `npx playwright install --with-deps chromium` (com uma segunda tentativa depois de 20 s); `preparar-sistema-web.py` (SQL Server, API, dados verificados e palavras-passe geradas para as 8 contas de demonstração); `npm run test:sistema` (duas fases, `sistema` e `sistema-exclusivo`, sem repetições, com captura e *trace* só nas falhas); `preparar-sistema-web.py --limpar` sobre as três pastas publicadas; parar a API e apagar o contentor |
| Saídas | Artefacto `i142-testes-sistema-web` (`resultados-sistema/` com a consola, o registo da API e dos dados; `playwright-report/`; `test-results/` com as capturas e os *traces* das falhas; 30 dias); totais de cada fase e contagem da limpeza no resumo |
| Condição de falha | Falha na preparação do backend ou dos dados; qualquer teste falhado (100% a passar); a limpeza retira do artefacto qualquer ficheiro em que ainda reste um valor gerado |

### 6.4. Resultado da pipeline web — job `resultado`

| Elemento | Descrição |
|---|---|
| Finalidade | Juntar as três etapas numa única verificação |
| Depende de | Etapas 1 a 3 (`if: always()`) |
| Saídas | Tabela «Resultado da pipeline web» no resumo |
| Condição de falha | Qualquer etapa com resultado diferente de `success` |

## 7. Etapas do frontend mobile — `mobile-ci.yml` e `mobile-sistema.yml`

As etapas Gradle trabalham em `src/frontend-mobile`, preparam o JDK 21 com cache do Gradle e usam `--no-daemon`.

### 7.1. Alterações ao mobile — job `alteracoes`

| Elemento | Descrição |
|---|---|
| Finalidade | Decidir que etapas são precisas (secção 3.3) |
| Depende de | — |
| Entradas | Histórico Git (`fetch-depth: 0`), evento, ref e commits base |
| Comandos | `git diff --name-only <base> HEAD` e comparação com os caminhos da secção 3.3 |
| Saídas | `mobile` e `sistema` (`true`/`false`); tabela e motivo no resumo |
| Condição de falha | Erro do próprio script (o resultado deste job é sempre verificado) |

### 7.2. Análise estática (QG-05) — job `analise-estatica`

| Elemento | Descrição |
|---|---|
| Finalidade | Verificar a formatação Kotlin e a análise estática Android |
| Depende de | `alteracoes` (só com `mobile = true`) |
| Entradas | `app/build.gradle.kts` (bloco `lint` com `warningsAsErrors`, `abortOnError`, `checkAllWarnings`, `checkTestSources`; ktlint 1.5.0), `lint.xml` |
| Comandos | `./gradlew --no-daemon ktlintCheck lintDebug --continue` |
| Saídas | Artefacto `i050-analise-estatica-mobile` (relatórios do ktlint e do Android Lint em HTML, XML, SARIF e texto; 30 dias) |
| Condição de falha | Qualquer violação do ktlint ou qualquer aviso ou erro do Android Lint |

### 7.3. Testes unitários e de componentes (QG-07) — job `testes-unitarios`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar os testes JUnit, MockK, Robolectric e Compose UI Test na JVM |
| Depende de | `alteracoes` (só com `mobile = true`) |
| Entradas | `app/src/test`; cache das imagens Android do Robolectric (`~/.m2/repository/org/robolectric`) |
| Comandos | `./gradlew --no-daemon testDebugUnitTest` |
| Saídas | Artefacto `i143-testes-unitarios-mobile` (JUnit XML e relatório HTML; 30 dias); tabela de testes, falhas, erros e ignorados no resumo, com os testes falhados |
| Condição de falha | Qualquer teste falhado ou com erro |

### 7.4. Compilação do APK (QG-01) — job `compilacao`

| Elemento | Descrição |
|---|---|
| Finalidade | Compilar o APK de debug e disponibilizá-lo para instalação |
| Depende de | `alteracoes` (só com `mobile = true`) |
| Entradas | `src/frontend-mobile` (URL da API predefinida: `http://10.0.2.2:5159`) |
| Comandos | `./gradlew --no-daemon assembleDebug`; identificação do APK (tamanho, SHA-256 e commit) |
| Saídas | Artefacto `i143-apk-debug` (`app-debug.apk`, 30 dias; a etapa falha se o APK não existir); tabela no resumo |
| Condição de falha | Erro de compilação ou APK em falta |

### 7.5. Testes de sistema (QG-07) — job `sistema` → `mobile-sistema.yml`

| Elemento | Descrição |
|---|---|
| Finalidade | Executar os 30 cenários de sistema da I136 (18 da I137 e 12 da I138) num emulador, contra a API real e uma base criada na execução |
| Depende de | `alteracoes` (só com `sistema = true`); o job chama o workflow reutilizável `mobile-sistema.yml` (`workflow_call`), que também pode ser executado à mão |
| Entradas | `app/src/androidTest/.../sistema`; `tests/sistema/executar.py`; backend; dados de demonstração da I061 |
| Comandos | Preparar o .NET 10 e o JDK 21; permitir KVM; arrancar o emulador (secção 4); `python3 src/frontend-mobile/tests/sistema/executar.py --serial emulator-5554`, que cria a base e a API, prepara os dados e corre duas vezes seguidas `connectedDebugAndroidTest` filtrado pelo pacote `pt.ipp.estg.g08.clinica.sistema` |
| Saídas | Artefacto `i137-testes-sistema-mobile` (`resultado.json`, `backend.log` e, por execução, `gradle.log`, JUnit e capturas das falhas; 30 dias) |
| Condição de falha | Em cada uma das duas execuções, o Gradle não termina com sucesso ou o JUnit não tem exatamente 30 testes, 0 falhas, 0 erros e 0 ignorados; ou a limpeza dos recursos falha |

### 7.6. Resultado da pipeline mobile — job `resultado`

| Elemento | Descrição |
|---|---|
| Finalidade | Juntar todas as etapas numa única verificação |
| Depende de | Todas as etapas (`if: always()`) |
| Saídas | Tabela «Resultado da pipeline mobile» no resumo, com «não necessária» para as etapas que não tinham de correr |
| Condição de falha | O job «Alterações ao mobile» sem sucesso, ou uma etapa precisa (secção 3.3) com resultado diferente de `success` |

## 8. Quality gates e limites

Os quality gates QG-01 a QG-08 são os do Regulamento Interno do Grupo (secção 11.6) e dos planos de testes de cada componente. Os valores abaixo coincidem com os ficheiros de configuração em `develop` no commit `f89cb32`.

| Gate | O que mede | Componente | Limite | Onde está configurado | Etapa |
|---|---|---|---|---|---|
| QG-01 | Compilação | Backend | 0 erros; avisos tratados como erros | `Directory.Build.props` (`TreatWarningsAsErrors`, `AnalysisMode Recommended`, `EnforceCodeStyleInBuild`) | Backend 1 |
| | | Web | 0 erros de TypeScript e do Vite | `package.json` (`build`: `tsc -b && vite build`) | Web 1 |
| | | Mobile | 0 erros | `assembleDebug` | Mobile «Compilação do APK» |
| QG-02 | Testes unitários e de integração | Backend | 100% a passar | Código de saída do `dotnet test` | Backend 2 e 3 |
| QG-03 | Cobertura de linhas | Backend | **≥ 70%** (`limiarMinimoPercentagem`); ramos com referência 60%, informativa | `.github/quality-gates.json` → `QG-03` | Backend 4 |
| QG-04 | Análise estática | Backend | **0** ocorrências Roslyn `error` ou `warning` (`maximoOcorrencias`) | `.github/quality-gates.json` → `QG-04` | Backend 1 e 5 |
| | | Web | **0** erros e **0** avisos do ESLint | `package.json` (`lint`: `eslint . --max-warnings 0`) e `eslint.config.js` | Web 2 |
| QG-05 | Formatação e análise estática | Mobile | **0** violações do ktlint e do Android Lint | `app/build.gradle.kts` (`lint { warningsAsErrors = true; abortOnError = true … }`, ktlint 1.5.0) | Mobile «Análise estática» |
| QG-06 | Testes de sistema | Web | **100%** a passar (73 cenários) | `npm run test:sistema` (`retries: 0`) | Web 3 |
| QG-07 | Testes unitários, de componentes e de sistema | Mobile | **100%** a passar; nos testes de sistema, exatamente 30 aprovados em cada uma de duas execuções seguidas | `testDebugUnitTest`; `executar.py` (`TOTAL_CENARIOS = 30`) | Mobile «Testes unitários» e «Testes de sistema» |
| QG-08 | Formatação | Backend | **0** ficheiros por formatar (`maximoFicheirosPorFormatar`), final de linha `crlf` | `.github/quality-gates.json` → `QG-08` | Backend 6 |
| | | Web | **0** ficheiros por formatar | `package.json` (`format:check`: `prettier --check .`) | Web 2 |
| Collection Postman | Verificações `pm.test` falhadas | Backend | **0** (`maximoFalhas`), Newman 6.2.1 | `.github/quality-gates.json` → `Newman` | Backend 7 |

**Âmbito do QG-03:** os projetos `ClinicaVeterinaria.Domain`, `ClinicaVeterinaria.Application` e `ClinicaVeterinaria.Infrastructure`, sem `Application.DTOs.*`, `Infrastructure.Migrations.*`, `Infrastructure.ClinicaDbContext`, `*.DependencyInjection` e `**/obj/**`. A justificação de cada exclusão está no `quality-gates.json`.

**Sem limiar de cobertura nos frontends.** O frontend web não tem limiar de cobertura (Plano de Testes do Frontend Web, secção 9, decisão D-05). O mobile também não: a garantia vem dos testes de sistema contra o backend real e da cobertura de todos os requisitos do Cliente por cenários.

Alterar um limite é alterar o compromisso do grupo: exige uma nova versão do Regulamento Interno (secção 11.1), a alteração do ficheiro de configuração indicado e uma nova versão deste documento.

## 9. Artefactos e resumo da execução

Os artefactos são publicados mesmo quando a etapa falha (exceto se a execução for cancelada), para se ver a causa. Ficam na página da execução (*Artifacts*).

| Workflow | Artefacto | Etapa | Conteúdo | Retenção |
|---|---|---|---|---|
| Backend CI | `relatorio-analise-estatica-sarif` | 1 | SARIF 2.1 por projeto | 90 dias |
| | `resultados-testes-unitarios` | 2 | TRX e cobertura | 90 dias |
| | `resultados-testes-integracao` | 3 | TRX e cobertura | 90 dias |
| | `relatorio-cobertura` | 4 | Relatório completo e do QG-03 | 90 dias |
| | `relatorio-analise-estatica` | 5 | SARIF e relatório Markdown | 90 dias |
| | `relatorio-formatacao` | 6 | `format-report.json` | 90 dias |
| | `resultado-newman` | 7 | Resultado, JUnit, `api.log`, registo dos dados | 90 dias |
| Frontend web — CI | `i142-frontend-web-dist` | 1 | Aplicação compilada (`dist/`) | 30 dias |
| | `i142-analise-estatica-web` | 2 | `eslint.txt` e `prettier.txt` | 30 dias |
| | `i142-testes-sistema-web` | 3 | Consola, registos, relatórios HTML, capturas e *traces* das falhas, sem palavras-passe | 30 dias |
| Mobile — CI | `i050-analise-estatica-mobile` | Análise estática | Relatórios do ktlint e do Android Lint | 30 dias |
| | `i143-testes-unitarios-mobile` | Testes unitários | JUnit XML e relatório HTML | 30 dias |
| | `i143-apk-debug` | Compilação | `app-debug.apk` | 30 dias |
| | `i137-testes-sistema-mobile` | Testes de sistema | `resultado.json`, registos, JUnit e capturas das falhas, sem palavras-passe | 30 dias |

O separador *Summary* de cada execução junta as tabelas de todas as etapas desse workflow e a tabela final da verificação.

## 10. Gestão de credenciais

**Regra:** nenhuma credencial está no repositório, nos ficheiros dos workflows, na configuração dos quality gates ou nos artefactos. Só a etapa 8 do backend usa um secret do GitHub. Todas as outras credenciais são geradas em cada execução, só para bases de dados descartáveis.

| Credencial | Workflow e etapa | Onde existe | Quem a cria | Duração |
|---|---|---|---|---|
| Palavra-passe do SQL Server e chave JWT dos testes de integração | Backend 3 | Contentor do Testcontainers e memória do processo de testes | Testcontainers e `IntegracaoFixture` (I091) | Até ao fim dos testes |
| Palavra-passe `sa`, chave JWT e palavra-passe das contas de demonstração da Collection Postman | Backend 7 | Variáveis do runner, escondidas com `::add-mask::`; valor das contas só numa cópia do ambiente Postman em `RUNNER_TEMP` | `openssl rand` e `preparar-newman.py`, em cada execução | Até ao fim da etapa; a base é destruída com o contentor |
| Palavra-passe `sa`, chave JWT e palavras-passe das 8 contas de demonstração dos testes de sistema web | Web 3 | Variáveis do runner (`E2E_SENHA_*` pelo `GITHUB_ENV`), escondidas com `::add-mask::`; na base só fica o hash | `preparar-sistema-web.py` (`secrets.token_hex`), em cada execução | Até ao fim da etapa; a base é destruída com o contentor |
| Palavra-passe `sa`, chave JWT, token do serviço de preparação e palavras-passe das 7 contas usadas nos testes de sistema mobile | Mobile, testes de sistema | Memória do `executar.py`; passadas ao emulador como argumentos de instrumentação | `executar.py` (`secrets.token_hex`), em cada execução | Até ao fim da execução; a base é destruída com o contentor |
| Perfil de publicação do Azure | Backend 8 | Secret `AZURE_WEBAPP_PUBLISH_PROFILE` do ambiente GitHub `avaliacao`, limitado a `main` | Administrador do repositório | Até ser rodado (`m3-v03/README.md`, secção 5) |
| Cadeia de ligação e chave JWT do ambiente público | — | Definições do App Service | Administrador do Azure | Até serem rodadas |
| Palavras-passe reais das contas de demonstração | — | Ficheiro de credenciais da submissão, fora do repositório | Grupo | — |

Medidas de proteção:

- `permissions: contents: read` em todos os workflows: o token da execução só lê o repositório.
- `persist-credentials: false` em todos os *checkouts* dos três workflows da pipeline.
- **Limpeza dos ficheiros publicados:**
  - **backend (etapa 7):** procura a palavra-passe descartável nos resultados e, se a encontrar, não os publica e falha;
  - **web (etapa 3):** `preparar-sistema-web.py --limpar` substitui por «[omitido]» os valores gerados em todos os ficheiros das três pastas publicadas, incluindo os ZIP dos *traces* e o ZIP embutido no relatório HTML do Playwright, e retira do artefacto qualquer ficheiro em que ainda reste um valor (correção D3 da revisão da I142);
  - **mobile (testes de sistema):** o `executar.py` substitui por «[omitido]» os valores gerados nos registos, JUnit e relatórios antes de os publicar.
- **Ações de terceiros fixadas pelo *commit*** (por exemplo `actions/checkout@3d3c42e…` = v7.0.1), para uma alteração numa ação não mudar a pipeline sem revisão. Exceções no mobile e nos workflows complementares: lacunas L1 e L3 da secção 14.
- **Secrets do GitHub:** configuram-se em *Settings → Environments → avaliacao* e só um administrador os vê ou altera. Nunca se colocam credenciais em `env:` dos workflows, em `quality-gates.json` nem nas mensagens dos commits.

## 11. Workflows complementares

| Elemento | `integration-tests.yml` (I062) | `frontend-estatica.yml` (I046) |
|---|---|---|
| Finalidade | Verificar o script de reposição da base de dados da I062 numa base nova e executar os testes de integração | Executar a análise estática do frontend web da I046 (`npm run analise:estatica`: QG-01, QG-04 e QG-08) e guardar os resultados |
| Gatilhos | Pull Request e push para `develop` que alterem `src/backend/**` ou o próprio workflow; manual | Push e Pull Request que alterem `src/frontend/**` ou o próprio workflow; manual |
| Saídas | Registos do SQL Server em caso de falha | Artefacto `i046-analise-estatica-<commit>` (30 dias) |
| Relação com a pipeline | Não é verificação obrigatória e não bloqueia o merge; repete parte da etapa 3 do backend | Não é verificação obrigatória e não bloqueia o merge; as mesmas verificações bloqueiam pela etapa 2 do `frontend-ci.yml` |

## 12. Bloqueio do merge — proteção dos ramos

O ruleset **«G08 - Proteger main e develop»** aplica-se a `main` e `develop`, sem exceções (*bypass*):

| Regra | Configuração |
|---|---|
| Pull Request obrigatório | 1 aprovação; o último push tem de ser aprovado por outra pessoa |
| Método de merge | Só *squash* |
| Verificações obrigatórias | **`Resultado da pipeline`** (backend) e **`Resultado da pipeline mobile`** (desde a I143). A **`Resultado da pipeline web`** ainda não está nas verificações obrigatórias a 2026-12-02: a PR #304 mostra como pendente («Expected») só a verificação obrigatória do mobile, e não a do web (lacuna L2) |
| Ramo atualizado antes do merge | Não exigido |
| Apagar o ramo protegido / *force push* | Proibidos |

Consequência: um Pull Request só pode ser integrado com a aprovação do Revisor e com as verificações obrigatórias verdes.

**Pull Requests criados antes de um workflow novo.** Um ramo criado antes de um workflow (ou de uma versão nova dele) entrar em `develop` não produz a verificação nova, e o Pull Request fica com «Expected — Waiting for status to be reported». Resolve-se com *Update branch* no Pull Request, feito pelo autor do PR para não invalidar a aprovação do Revisor, ou com um push novo. Aconteceu com a PR #304 (I133), criada antes da I143.

## 13. Tratamento de falhas

**Como diagnosticar:**

1. No Pull Request, em *Checks*, abrir a etapa vermelha. A primeira linha `::error` diz o motivo.
2. No *Summary* da execução, ver a tabela dessa etapa.
3. Descarregar o artefacto da etapa para ver o pormenor.
4. Reproduzir no computador com os comandos do README de cada componente: `src/backend/README.md`, `src/frontend/tests/sistema/README.md`, `src/frontend-mobile/tests/sistema/README.md` e `04.16-ci-cd/m4-v02/README-*.md`.
5. Corrigir e fazer push. A execução nova cancela a anterior no mesmo ramo.

| Workflow e etapa | Causas habituais | O que fazer |
|---|---|---|
| Backend 1 | Erro de compilação; aviso de um analisador | Corrigir; ver a regra e a linha no relatório da etapa 5 |
| Backend 2 e 3 | Teste falhado ou bloqueado; contentor por destruir; Docker indisponível | Ver o TRX; `dotnet test --filter`; *Re-run failed jobs* se for do runner |
| Backend 4 | Cobertura abaixo de 70% | Acrescentar testes às classes indicadas no resumo |
| Backend 5 | Ocorrência Roslyn | Corrigir; suprimir só com justificação (relatório da I101, secção 10) |
| Backend 6 | Ficheiro por formatar | `dotnet format src/backend/ClinicaVeterinaria.sln` e commit |
| Backend 7 | Pedido falhado depois de uma alteração à API, aos dados ou à collection | Ver o pedido no resumo e no `resultado-newman.txt` |
| Backend 8 | Ambiente `avaliacao` incompleto; App Service parado | `m3-v03/README.md`, secções 3 e 7 |
| Web 1 | Erro de tipos ou de empacotamento | `npm run build` localmente |
| Web 2 | Regra do ESLint; ficheiro por formatar | `npm run lint`; `npm run format` e commit |
| Web 3 | Teste falhado; falha a instalar o Chromium (rede do `apt`) | Ver a captura e o *trace* no artefacto; repetir o cenário com `npm run test:sistema -- --grep <cenário>`; *Re-run failed jobs* se a falha for na instalação |
| Mobile «Análise estática» | Violação do ktlint ou do Android Lint | `./gradlew ktlintFormat` e `./gradlew lintDebug`; ver o relatório HTML |
| Mobile «Testes unitários» | Teste falhado; falha a descarregar o Robolectric (rede) | Ver o JUnit; *Re-run failed jobs* se for de rede (a cache das imagens reduz este caso) |
| Mobile «Compilação» | Erro Kotlin ou de recursos | `./gradlew assembleDebug` localmente |
| Mobile «Testes de sistema» | Cenário falhado; menos de 30 testes executados; emulador que não arranca | Ver a captura em `falhas/` e o `gradle.log`; repetir um cenário com `executar.py --execucoes 1 --case <cenário>` |
| Qualquer «Resultado …» | Uma etapa falhou, foi cancelada ou ficou *skipped* quando era precisa | Tratar a etapa indicada na tabela do resumo |

**Falhas transitórias.** Uma falha a descarregar pacotes, imagens, o Chromium ou dependências Gradle resolve-se com *Re-run failed jobs*, que não conta como push e não invalida a aprovação. Uma falha que se repete depois de duas tentativas não é transitória e trata-se como defeito.

**Execuções canceladas.** Uma execução cancelada por um push mais recente aparece como *cancelled*. Não é um defeito: conta o resultado da execução mais recente.

## 14. Lacunas conhecidas

| N.º | Lacuna | Impacto | Responsável | Data |
|---|---|---|---|---|
| L1 | No `mobile-ci.yml` e no `mobile-sistema.yml`, as ações `actions/setup-java@v5` e `reactivecircus/android-emulator-runner@v2` estão fixadas pela versão e não pelo *commit*, ao contrário das restantes | Uma nova versão destas ações pode mudar a pipeline sem revisão | André Filipe Moreira Mesquita (Executor da I143) | 2026-12-03, antes da entrega da M4 |
| L2 | A verificação «Resultado da pipeline web» ainda não é obrigatória no ruleset (correção D2 da revisão da I142): uma falha do web aparece vermelha, mas não bloqueia o merge por si | Um Pull Request com o frontend web a falhar pode ser integrado se o Revisor não reparar | Ivan Cristiano Silva Mendes (administrador do ruleset), com a demonstração do bloqueio por Gonçalo Magalhães Ribeiro (Executor da I142) | 2026-12-02, antes do Sprint Review |
| L3 | O `integration-tests.yml` (I062) usa ações não fixadas (`@v7`, `@v6`) e repete parte da etapa 3 do backend | Workflow complementar, fora das verificações obrigatórias | Decisão do grupo em Sprint Review do S08 (manter, fixar as ações ou retirar) | 2026-12-02 |
| L4 | Os testes unitários do frontend web (`npm test`, Vitest) não correm na pipeline (melhoria M2 da revisão da I142) | Os testes de sistema (QG-06) cobrem os fluxos; os unitários são facultativos no Plano de Testes do Frontend Web | Gonçalo Magalhães Ribeiro (Executor da I142), se o grupo o decidir | Fora do âmbito da M4 |

## 15. Ficheiros descritos e cópia em `m4-v02`

A pasta `04.16-ci-cd/m4-v02` guarda a cópia exata, no commit `f89cb32`, de todos os ficheiros descritos neste documento, para a verificação do Revisor («confrontar cada afirmação com os ficheiros de workflow de m4-v02»). O `README.md` da pasta lista a origem de cada ficheiro e o comando para confirmar que a cópia é igual ao original. A única diferença é o fim de linha do `frontend-estatica.yml`: o original está guardado com CRLF e a cópia com LF.

| Ficheiro em `m4-v02` | Origem | Tarefa |
|---|---|---|
| `workflows/backend-ci.yml` | `.github/workflows/backend-ci.yml` | I102–I104 (acrescentado por esta tarefa) |
| `workflows/frontend-ci.yml` | `.github/workflows/frontend-ci.yml` | I142 |
| `workflows/mobile-ci.yml` e `workflows/mobile-sistema.yml` | `.github/workflows/` | I143 |
| `workflows/integration-tests.yml` e `workflows/frontend-estatica.yml` | `.github/workflows/` | I062 e I046 (acrescentados por esta tarefa) |
| `actions/preparar-dotnet/action.yml` | `.github/actions/preparar-dotnet/action.yml` | I102 (acrescentado por esta tarefa) |
| `configuracao/quality-gates.json` | `.github/quality-gates.json` | I103 (acrescentado por esta tarefa) |
| `scripts/gate-analise-estatica.py`, `scripts/gate-cobertura.py`, `scripts/preparar-newman.py`, `scripts/resumo-testes.py` | `.github/scripts/` | I102 e I103 (acrescentados por esta tarefa) |
| `scripts/preparar-sistema-web.py` | `.github/scripts/preparar-sistema-web.py` | I142 |
| `README-frontend-web.md` e `README-mobile.md` | — | I142 e I143 |

As pastas `m3-v01` a `m3-v03` ficam como histórico da pipeline do backend.

## 16. Alterações face à v01

| Secção | Alteração |
|---|---|
| Título, cabeçalho e 1 | Âmbito alargado do backend ao sistema completo; três workflows e três verificações finais |
| 2 | Diagrama Mermaid novo, com os três workflows e o ruleset; tempos de referência dos três componentes |
| 3 | Gatilhos comuns; concorrência dos três workflows; decisão de etapas do mobile (secção 3.3) |
| 4 | Ambientes do web (Node.js 24, SQL Server e API dos testes de sistema) e do mobile (JDK 21, emulador, SQL Server e API) |
| 5.6 | Etapa 6 do backend: a uniformização dos fins de linha passou a ser feita por um script Python sobre os ficheiros `src/backend/*.cs`, incluindo os que misturam LF e CRLF (commit `1276a7d`), em vez de `core.autocrlf` |
| 5.7 | Etapa 7 do backend: collection `m4-collection-postman-v02.json` em vez de `m3-collection-postman-v01.json` (`.github/quality-gates.json`, commit `f3feedd`) |
| 6 e 7 | Novas: etapas do frontend web e do frontend mobile, com finalidade, entradas, saídas e condição de falha |
| 8 | QG-01 a QG-08 dos três componentes. Corrige a v01, que dizia que os QG-05 a QG-07 eram de análise estática Flutter: o mobile é Kotlin com Jetpack Compose (QG-05 = ktlint e Android Lint) e os QG-06 e QG-07 são os testes do web e do mobile |
| 9 | Artefactos do web e do mobile (30 dias) |
| 10 | Credenciais geradas nos testes de sistema web e mobile e limpeza dos ficheiros publicados |
| 11 | Novo workflow complementar `frontend-estatica.yml` (I046) |
| 12 | Verificações obrigatórias do web e do mobile; Pull Requests anteriores a um workflow novo |
| 13 | Falhas habituais do web e do mobile |
| 14 | Nova: lacunas conhecidas com responsável e data |
| 15 | Nova: cópia de todos os ficheiros descritos em `m4-v02` |
| Secções 12 e 13 da v01 | O procedimento para executar a pipeline num ramo novo e para a replicar noutro repositório mantém-se válido para o backend na v01. Para o web e o mobile, os procedimentos equivalentes estão em `m4-v02/README-frontend-web.md` (secção 9) e `m4-v02/README-mobile.md` |

## 17. Correspondência com os critérios de aceitação da I144

| Critério | Onde é cumprido |
|---|---|
| 1. Todas as etapas dos três componentes descritas com finalidade, entradas, saídas e condição de falha | Secções 5 (backend), 6 (web) e 7 (mobile) |
| 2. Quality gates e limites coincidem com a configuração real | Secção 8, conferida com os ficheiros de `m4-v02` (secção 15), cópia de `develop` em `f89cb32` |
| 3. Diagrama de etapas atualizado, com fonte textual | Secção 2 (Mermaid, fonte neste ficheiro) |
| 4. Histórico das alterações face à v01 | Histórico de versões e secção 16 |
