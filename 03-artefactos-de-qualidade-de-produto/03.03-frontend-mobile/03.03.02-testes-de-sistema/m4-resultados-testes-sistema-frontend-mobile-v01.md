# Relatório de Resultados dos Testes de Sistema do Frontend Mobile — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Relatório de resultados dos testes de sistema do frontend mobile (I139; QG-07 do Plano de Testes do Frontend Mobile) |
| Ficheiro | `m4-resultados-testes-sistema-frontend-mobile-v01.pdf` (fonte: `m4-resultados-testes-sistema-frontend-mobile-v01.md`) |
| Versão | v01 |
| Milestone | m4 |
| Issue | I139 — Executar os testes de sistema do frontend mobile e produzir o relatório de resultados (GitHub #127) |
| Sprint | S08 |
| Executor | André Filipe Moreira Mesquita |
| Revisor | Ivan Cristiano Silva Mendes |
| Auditor | Gonçalo Dinis Magalhães Teixeira |
| Versão testada | Aplicação móvel (`src/frontend-mobile`) e backend (`src/backend`) de `develop` em `1374ac0` (2026-12-01 16:38:49 UTC, integração da I143) |
| Pasta | `/projeto/03-artefactos-de-qualidade-de-produto/03.03-frontend-mobile/03.03.02-testes-de-sistema` |

## Histórico de versões

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| v01 | 2026-12-02 | André Filipe Moreira Mesquita | Resultados da execução automática da suite completa de testes de sistema do frontend mobile (30 cenários da I136) na pipeline da I143, em duas execuções completas seguidas, com os testes unitários e de componentes da mesma execução, análise das falhas registadas no Sprint 08 e verificação dos critérios de saída do Plano de Testes do Frontend Mobile. |

## Resumo

Suite completa de testes de sistema do frontend mobile — os **30 cenários** da Especificação dos Testes de Sistema do Frontend Mobile v01 (I136), automatizados pela I137 (18) e pela I138 (12) — executada pela pipeline do mobile (I143) sobre a aplicação e o backend de `develop` em `1374ac0`, num emulador Android 17 (API 37) sem interface, contra uma API e um SQL Server criados na execução. **Execução oficial: duas execuções completas seguidas, cada uma com 30 cenários, 30 aprovados, 0 falhados, 0 erros e 0 ignorados.** Na mesma execução da pipeline passaram os **166 testes unitários e de componentes** (0 falhados), a compilação do APK (QG-01) e a análise estática (QG-05). Não foi encontrado nenhum defeito do produto. As duas falhas registadas durante o Sprint 08 foram do orquestrador dos testes e da rede do runner, e estão corrigidas (secção 6). Os sete critérios de saída do Plano de Testes estão cumpridos, o 7.º com o arquivo deste relatório (secção 8).

---

## 1. Objetivo

Documentar de forma verificável o resultado dos testes de sistema do frontend mobile que sustentam a entrega da m4. O relatório indica a versão testada da aplicação e do backend, o ambiente (emulador e versão do Android), o comando, o número de cenários executados, aprovados, falhados e ignorados, a correspondência com a execução automática da pipeline, a análise de cada falha e o cumprimento dos critérios de saída do Plano de Testes do Frontend Mobile (QG-07: 100 % dos testes definidos a passar).

Segue a definição da I139 no Backlog de Projeto (critérios de aceitação 1 a 4 e evidências 1 a 3) e o Sprint Backlog do Sprint 08.

## 2. Documentos de referência

| Documento | Versão | Utilização neste relatório |
|---|---|---|
| Backlog de Projeto (I139) | v06 | Critérios de aceitação, evidências e verificação do Revisor |
| Sprint Backlog do Sprint 08 | v01 | Papéis, pontos e prazo |
| Plano de Testes do Frontend Mobile (I047) | `m4-plano-testes-frontend-mobile-v01.md` | Ferramentas (secção 5), ambiente (secção 6), comandos (secção 7), critérios de saída (secção 8.2), quality gates (secção 9), defeitos (secção 12) e decisão D-05 |
| Especificação dos Testes de Sistema do Frontend Mobile (I136) | `m4-especificacao-testes-sistema-frontend-mobile-v01.md` | 30 cenários, ambiente (secção 5), matriz de requisitos (secção 12) e automação (secção 13) |
| Testes automáticos (I137 e I138) | `src/frontend-mobile/app/src/androidTest/.../sistema` e `src/frontend-mobile/tests/sistema` (orquestrador `executar.py` e `README.md`) | Correspondência cenário ↔ teste, preparação dos dados e critério de aprovação |
| Pipeline do frontend mobile (I143) | `.github/workflows/mobile-ci.yml` e `.github/workflows/mobile-sistema.yml` | Comando e ambiente da execução oficial |
| Relatório da simulação dos testes de aceitação (I141) | `m4-relatorio-simulacao-testes-aceitacao-frontend-mobile-v01` | Critério de saída 6 |
| Relatório de análise estática do frontend mobile (I050) | `m4-relatorio-analise-estatica-frontend-mobile-v01.pdf` | Critérios de saída 4 e 7 |
| Dados de demonstração (I061) | `04.13-scripts-de-base-de-dados/m3-v02/dados-demonstracao` | Dados de base dos cenários |

## 3. Versão testada e âmbito

- **Aplicação e backend testados:** `src/frontend-mobile` e `src/backend` de `develop` no commit `1374ac09949896481a0b8bbaedb71af773888d4b` (2026-12-01 16:38:49 UTC), que integra a I143. O commit vem indicado no próprio resultado da execução (`resultado.json`, campo `base`).
- **Versão atual de `develop`:** depois de `1374ac0` entraram em `develop` a I131 (`bf34eec`, testes do frontend web) e a I141 (`ba91fc6`, documentos de aceitação). Nenhuma altera `src/frontend-mobile`, `src/backend` nem os scripts de base de dados, por isso a aplicação testada é a mesma da versão atual. Por esse motivo, as execuções automáticas de `develop` desses dois commits não voltaram a correr os testes de sistema (job «Alterações ao mobile»: testes de sistema `false`).
- **Cenários:** os 30 cenários da I136 v01 — F001 (9), F002 (4), F003 (6), F006 (4) e transversais TRV (7) —, 12 positivos e 18 negativos, um teste por cenário, com o identificador do cenário no nome do método. A lista completa, com o resultado de cada execução, está no anexo A.
- **Requisitos cobertos:** os 9 requisitos funcionais do Cliente (RF001–RF005, RF018, RF028, RF029 e RF047) e os requisitos não funcionais com verificação na aplicação (RNF001, RNF002, RNF003, RNF005 e RNF006).
- **Testes unitários e de componentes:** pela decisão D-05 do Plano, os resultados do `testDebugUnitTest` (JUnit, MockK, Robolectric e Compose UI Test na JVM) entram neste relatório. São os da mesma execução da pipeline (secção 5.4).
- **Fora do âmbito:** F005 e F007 (Declaração de Âmbito); funcionalidades dos perfis internos, que são exclusivas da aplicação web e aqui só se verifica a recusa; a análise estática (I050) e a simulação de aceitação (I141), que têm relatórios próprios.

## 4. Ambiente e comando

### 4.1. Execução oficial — pipeline

| Elemento | Valor |
|---|---|
| Workflow | «Mobile — CI» (`.github/workflows/mobile-ci.yml`), evento `push` em `develop` (integração da I143, PR #298) |
| Execução | Mobile — CI, execução #21 (id 46693719523) — https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46693719523 |
| Commit | `1374ac09949896481a0b8bbaedb71af773888d4b` (`develop`) |
| Estado e duração | Success; duração total 16 min 42 s |
| Jobs | «Alterações ao mobile» — success (12 s; análise estática, testes unitários e APK: `true`; testes de sistema: `true`); «Análise estática (QG-05)» — success (3 min 4 s); «Testes unitários e de componentes» — success (2 min 35 s); «Compilação do APK» — success (2 min 34 s); «Testes de sistema / sistema» — success (16 min 16 s); «Resultado da pipeline mobile» — success (4 s) |
| Artefactos | 4: `i137-testes-sistema-mobile`, `i143-testes-unitarios-mobile`, `i143-apk-debug` e `i050-analise-estatica-mobile` |
| Runner | GitHub Actions `ubuntu-latest`, com aceleração KVM |
| Emulador | `reactivecircus/android-emulator-runner@v2`: API 37.0 (Android 17), imagem `google_apis` `x86_64`, perfil `pixel_8`, sem interface (`-no-window -gpu swiftshader_indirect -noaudio -no-boot-anim -no-snapshot`), fuso `Europe/Lisbon`, animações desligadas. Dispositivo nos resultados JUnit: `test(AVD) - 17`, `emulator-5554` |
| Ferramentas | JDK 21 (Temurin), Gradle 9.6.0, Android Gradle Plugin 9.4.1, Kotlin 2.2.10, Compose BOM 2026.02.01; aplicação com compileSdk e targetSdk 37 e minSdk 26 |
| Backend e base de dados | Criados na execução pelo `executar.py`: SQL Server 2025 (`mcr.microsoft.com/mssql/server:2025-latest`) num contentor Docker exclusivo (base `I137_4d61d23335ce`); API real (.NET 10) em `http://localhost:5159`, com as migrações aplicadas; dados de demonstração da I061 carregados; antes de cada teste a base é reposta a partir de uma cópia limpa e os dados PD-01 a PD-04 são criados pela API real |
| Ligação da aplicação | APK de debug compilado com `-PapiBaseUrl=http://localhost:5159` e túneis `adb reverse` para as portas 5159 (API) e 5160 (serviço de preparação) |
| Credenciais | Geradas na execução e passadas como argumentos de instrumentação; retiradas de todos os ficheiros publicados (0 ocorrências da forma `Aa1!…` no artefacto) |
| Resultados | Artefacto `i137-testes-sistema-mobile` (identificador do orquestrador `4d61d23335ce`): `resultado.json`, `backend.log` e, por execução, `gradle.log` e o JUnit XML. Cópia no anexo B |

Comando executado pela pipeline (passo «Duas execuções num emulador sem interface» do `mobile-sistema.yml`):

```
python3 src/frontend-mobile/tests/sistema/executar.py --serial emulator-5554
```

O `executar.py` (I137 e I138) cria a base e a API, prepara os dados e corre duas vezes seguidas, no mesmo emulador, a tarefa Gradle dos testes instrumentados:

```
./gradlew connectedDebugAndroidTest --no-configuration-cache --console=plain \
  -PapiBaseUrl=http://localhost:5159 \
  -Pandroid.testInstrumentationRunnerArguments.package=pt.ipp.estg.g08.clinica.sistema \
  (+ token de preparação, identificador da execução e palavras-passe geradas)
```

Cada execução só é aprovada se o Gradle terminar com sucesso **e** o JUnit tiver exatamente 30 testes, 0 falhas, 0 erros e 0 ignorados. Um conjunto vazio ou incompleto nunca passa.

### 4.2. Testes unitários e de componentes (mesma execução)

Job «Testes unitários e de componentes» do `mobile-ci.yml`, na pasta `src/frontend-mobile`:

```
./gradlew --no-daemon testDebugUnitTest
```

Resultados no artefacto `i143-testes-unitarios-mobile` (JUnit XML e relatório HTML do Gradle).

## 5. Resultados

### 5.1. Resumo das execuções de sistema

| Execução | Código de saída | Gradle | Cenários | Aprovados | Falhados | Erros | Ignorados | Soma das durações dos testes |
|---|---|---|---|---|---|---|---|---|
| 1.ª | 0 | BUILD SUCCESSFUL in 7m 48s | 30 | 30 | 0 | 0 | 0 | 280,3 s |
| 2.ª (seguida) | 0 | BUILD SUCCESSFUL in 4m 40s | 30 | 30 | 0 | 0 | 0 | 270,6 s |

O `resultado.json` da execução regista `"passou": true` nas duas execuções e `"erros_limpeza": []` (a API, o contentor SQL e os túneis foram fechados sem erros). As duas execuções completas e seguidas sem falhas intermitentes cumprem o critério 4 da I137 e o critério de saída 1 do Plano.

### 5.2. Resultados por funcionalidade (cada uma das duas execuções)

| Funcionalidade | Automação | Classe de teste | Cenários | Aprovados | Falhados | Ignorados |
|---|---|---|---|---|---|---|
| F001 — Autenticação e sessão | I137 (01–04), I138 (05–09) | `FluxosClienteSistemaTest`, `FluxosTransversaisSistemaTest` | 9 | 9 | 0 | 0 |
| F002 — Os meus animais | I137 | `FluxosClienteSistemaTest` | 4 | 4 | 0 | 0 |
| F003 — Consultas futuras e histórico administrativo | I137 | `FluxosClienteSistemaTest` | 6 | 6 | 0 | 0 |
| F006 — Boletim de vacinação e desparasitação | I137 | `FluxosClienteSistemaTest` | 4 | 4 | 0 | 0 |
| Transversais — perfis, isolamento, rede e erros | I138 | `FluxosTransversaisSistemaTest` | 7 | 7 | 0 | 0 |
| **Total** | I137 e I138 | 2 classes | **30** | **30** | **0** | **0** |

### 5.3. Requisitos

Com todos os cenários aprovados, e segundo a matriz da I136 (secção 12.1):

- cada um dos 9 requisitos funcionais do Cliente tem pelo menos um cenário positivo aprovado; os que têm caso de erro aplicável têm também um negativo aprovado (o RF001 e o RF002 são o par positivo/negativo do início de sessão);
- os requisitos não funcionais RNF001, RNF002, RNF003, RNF005 e RNF006 têm todos os seus cenários aprovados;
- as quatro situações do critério 3 da I136 passam: sessão expirada (ST-MOB-F001-08 e F001-09), conta de perfil interno (F001-05), dois Clientes diferentes (TRV-01, F002-04, F003-06 e F006-04) e falha de rede (TRV-03 e TRV-04).

### 5.4. Testes unitários e de componentes

| Execução | Classes | Testes | Falhados | Erros | Ignorados | Soma das durações |
|---|---|---|---|---|---|---|
| Pipeline #21, job «Testes unitários e de componentes» (2026-12-01, 16:41 UTC) | 26 | 166 | 0 | 0 | 0 | 16,4 s |

A lista das 26 classes e o número de testes de cada uma está no anexo C.

## 6. Falhas e defeitos

Na execução oficial não houve nenhuma falha. As falhas registadas durante o Sprint 08 nas execuções da suite e da pipeline do mobile, segundo a secção 12 do Plano de Testes:

| Campo | F-01 | F-02 |
|---|---|---|
| Execução | Execução `7807aace56fe` dos testes de sistema na PR #297 (I138), antes da integração da I138 | Eventos `push` nos ramos das PR #305 e #306 (demonstração da I143), a 2026-12-01 |
| Etapa | Testes de sistema (orquestrador `executar.py`) | Testes unitários e de componentes (#305) e preparação do Gradle (#306) |
| Descrição | A execução correu 18 testes em vez de 30, e o orquestrador recusou-a, porque exige exatamente 30 | O job falhou antes de executar os testes: falha ao descarregar a imagem Android do Robolectric (`MavenArtifactFetcher`, `IOException`) e ao resolver o plugin `foojay` do Gradle |
| Causa | **Falha do orquestrador dos testes, não defeito do produto.** O orquestrador indicava as duas classes numa lista separada por vírgulas (`class=A,B`); com o Android Gradle Plugin 9 só a primeira classe (18 cenários da I137) foi executada | **Falha transitória de rede do runner do GitHub, não defeito do produto** |
| Ação | O filtro passou a ser o pacote `pt.ipp.estg.g08.clinica.sistema`, que contém as duas classes (`executar.py`, I138, integrada em `b86b89f`) | Cache das dependências do Gradle (`actions/setup-java` com `cache: gradle`) e cache das imagens do Robolectric (`actions/cache`, `~/.m2/repository/org/robolectric`) em todos os jobs Gradle (I143, integrada em `1374ac0`) |
| Estado | **Corrigida.** Na execução oficial, as duas execuções correram os 30 testes das duas classes | **Corrigida.** Não voltou a ocorrer na execução oficial (job dos testes unitários com sucesso em 2 min 35 s) |

Não foi encontrado nenhum defeito do produto (MQ-04 = 100 %), por isso não há Issues de defeito a abrir a partir desta execução.

**Capturas de ecrã.** Os testes só guardam capturas quando um cenário falha, e o orquestrador junta-as à pasta `falhas` de cada execução. Como na execução oficial não houve falhas, o artefacto não tem capturas de falhas. As capturas das falhas F-01 e F-02 não foram guardadas: em F-01 nenhum cenário falhou (a execução foi recusada por ter menos testes) e em F-02 os testes não chegaram a correr. A captura da página da execução oficial, com os seis jobs com sucesso, está no anexo B.2. Para mostrar como fica a captura de uma falha, o anexo B.3 reproduz a da falha controlada da I137 (critério 3 da I137), que está arquivada com essa tarefa.

## 7. Notas sobre o Plano e a especificação

Diferenças entre o Plano de Testes (I047) e a forma como os testes correm, já registadas nos PR da I137, I138 e I143. Nenhuma muda o critério do QG-07 (100 % dos testes a passar):

- **Palavras-passe (Plano, secção 6.2).** O Plano prevê _secrets_ do GitHub. Os testes usam palavras-passe geradas em cada execução, apenas numa base descartável, passadas como argumentos de instrumentação e retiradas dos ficheiros publicados. Não há segredos no repositório nem contas privadas.
- **Base de dados (Plano, secção 6.2).** O Plano prevê a reposição antes de cada execução completa. O orquestrador repõe a base antes de **cada teste** e cria PD-01 a PD-04 pela API real, o que torna os testes independentes da ordem e da data.
- **Ordem da pipeline (Plano, secção 7.2).** A compilação, a análise estática, os testes unitários e os testes de sistema correm em jobs paralelos, e o job «Resultado da pipeline mobile» junta-os numa só verificação obrigatória. Nos pushes para ramos de trabalho os testes de sistema não correm (correm nos Pull Requests, em `develop`, em `main` e à mão).
- **Filtro dos testes.** A pipeline executa os testes pelo pacote `pt.ipp.estg.g08.clinica.sistema` (F-01). O `ExampleInstrumentedTest`, que é o exemplo gerado pelo Android Studio e fica fora desse pacote, não faz parte da suite de sistema.

## 8. Critérios de saída do Plano de Testes

| N.º | Critério (Plano de Testes, secção 8.2) | Evidência | Estado |
|---|---|---|---|
| 1 | Todos os testes unitários e de sistema automáticos passam na pipeline (MQ-03 = 100 %, QG-07), em duas execuções completas consecutivas sem falhas intermitentes, e o relatório de resultados refere essa execução | Secções 4.1 e 5: execução #21, 30 de 30 em cada uma das duas execuções seguidas e 166 de 166 testes unitários | Cumprido |
| 2 | Cada requisito do Cliente tem pelo menos um cenário de sistema positivo a passar e, quando aplicável, um negativo | Secção 5.3 e I136, secção 12.1 | Cumprido |
| 3 | Passam os cenários transversais de sessão expirada, perfil interno recusado, dois Clientes diferentes e falha de rede | Secção 5.3 (F001-08, F001-09, F001-05, TRV-01, F002-04, F003-06, F006-04, TRV-03 e TRV-04) | Cumprido |
| 4 | QG-01 e QG-05 cumpridos na versão entregue | Jobs «Compilação do APK» (2 min 34 s) e «Análise estática (QG-05)» (3 min 4 s) da mesma execução, com sucesso; relatório da I050 | Cumprido |
| 5 | Nenhum defeito válido por corrigir (MQ-04 = 100 %) | Secção 6: as duas falhas foram do orquestrador e da rede, e estão corrigidas; sem defeitos do produto | Cumprido |
| 6 | Simulação de aceitação concluída e todos os desvios com Issue, severidade e decisão (I141) | Relatório da I141, integrado em `develop` (`ba91fc6`): 9 cenários «Aceite» sobre `1374ac0`, sem desvios | Cumprido |
| 7 | Relatórios de resultados (I139), de aceitação (I141) e de análise estática (I050) arquivados nas pastas previstas | I050 em `03.03.06-analise-estatica` (`b12b873`); I141 em `03.03.03-testes-de-aceitacao` (`ba91fc6`); este relatório em `03.03.02-testes-de-sistema` | Cumprido com a integração deste relatório |

## 9. Conclusão

A suite completa de testes de sistema do frontend mobile — os 30 cenários da I136 v01 — passou a 100 % na execução automática da pipeline (execução #21 do «Mobile — CI», id 46693719523, commit `1374ac0`), em duas execuções completas seguidas num emulador Android 17 sem interface, contra a API real e uma base criada na execução. Na mesma execução passaram os 166 testes unitários e de componentes, a compilação e a análise estática. O QG-07 (100 % dos testes definidos a passar) está cumprido, tal como o QG-01 e o QG-05. As duas falhas registadas no sprint (F-01, do orquestrador, e F-02, da rede do runner) foram corrigidas e não voltaram a ocorrer, e não há defeitos do produto por corrigir. Os critérios de saída do Plano de Testes do Frontend Mobile estão cumpridos, o 7.º com a integração deste relatório. Os números referem-se à aplicação e ao backend de `1374ac0`, que são os da versão atual de `develop`. Qualquer alteração posterior a `src/frontend-mobile`, `src/backend` ou aos scripts de base de dados volta a correr os testes de sistema na pipeline.

## 10. Assinatura

| Papel | Nome | Data | Assinatura digital |
|---|---|---|---|
| Executor | André Filipe Moreira Mesquita | 2026-12-02 | &nbsp;<br>&nbsp;<br>&nbsp;<br>&nbsp; |

---

## Anexo A — Cenários e resultado na execução oficial

| Cenário | Título (I136) | Classe | Automação | 1.ª execução | 2.ª execução |
|---|---|---|---|---|---|
| ST-MOB-F001-01 | Iniciar sessão como Cliente | `FluxosClienteSistemaTest` | I137 | Aprovado (11,7 s) | Aprovado (9,6 s) |
| ST-MOB-F001-02 | Recusar credenciais inválidas e e-mail inexistente | `FluxosClienteSistemaTest` | I137 | Aprovado (11,3 s) | Aprovado (10,8 s) |
| ST-MOB-F001-03 | Recusar uma conta bloqueada | `FluxosClienteSistemaTest` | I137 | Aprovado (7,9 s) | Aprovado (8,3 s) |
| ST-MOB-F001-04 | Assinalar campos em falta ou e-mail inválido antes do pedido | `FluxosClienteSistemaTest` | I137 | Aprovado (8,4 s) | Aprovado (8,5 s) |
| ST-MOB-F001-05 | Recusar cada perfil interno | `FluxosTransversaisSistemaTest` | I138 | Aprovado (14,3 s) | Aprovado (13,4 s) |
| ST-MOB-F001-06 | Terminar sessão | `FluxosTransversaisSistemaTest` | I138 | Aprovado (8,7 s) | Aprovado (8,2 s) |
| ST-MOB-F001-07 | Restaurar a sessão ao reabrir a aplicação | `FluxosTransversaisSistemaTest` | I138 | Aprovado (7,8 s) | Aprovado (7,6 s) |
| ST-MOB-F001-08 | Sessão inválida ou revogada ao abrir a aplicação | `FluxosTransversaisSistemaTest` | I138 | Aprovado (6,8 s) | Aprovado (6,1 s) |
| ST-MOB-F001-09 | Sessão terminada no servidor durante a utilização | `FluxosTransversaisSistemaTest` | I138 | Aprovado (8,0 s) | Aprovado (8,0 s) |
| ST-MOB-F002-01 | Ver a lista dos próprios animais | `FluxosClienteSistemaTest` | I137 | Aprovado (8,5 s) | Aprovado (8,4 s) |
| ST-MOB-F002-02 | Ver o detalhe de um animal | `FluxosClienteSistemaTest` | I137 | Aprovado (9,2 s) | Aprovado (8,3 s) |
| ST-MOB-F002-03 | Cliente sem animais | `FluxosClienteSistemaTest` | I137 | Aprovado (8,1 s) | Aprovado (8,2 s) |
| ST-MOB-F002-04 | Recusar o detalhe de um animal de outro Cliente | `FluxosClienteSistemaTest` | I137 | Aprovado (8,8 s) | Aprovado (8,0 s) |
| ST-MOB-F003-01 | Ver as Consultas futuras dos próprios animais | `FluxosClienteSistemaTest` | I137 | Aprovado (8,6 s) | Aprovado (8,1 s) |
| ST-MOB-F003-02 | Ver o histórico administrativo sem dados clínicos | `FluxosClienteSistemaTest` | I137 | Aprovado (9,5 s) | Aprovado (8,6 s) |
| ST-MOB-F003-03 | Sem ações de marcar, alterar, confirmar ou cancelar | `FluxosClienteSistemaTest` | I137 | Aprovado (9,6 s) | Aprovado (9,4 s) |
| ST-MOB-F003-04 | Consultas de um só animal a partir do detalhe | `FluxosClienteSistemaTest` | I137 | Aprovado (8,4 s) | Aprovado (8,7 s) |
| ST-MOB-F003-05 | Listas vazias de Consultas | `FluxosClienteSistemaTest` | I137 | Aprovado (11,6 s) | Aprovado (11,0 s) |
| ST-MOB-F003-06 | Recusar as Consultas de um animal de outro Cliente | `FluxosClienteSistemaTest` | I137 | Aprovado (7,8 s) | Aprovado (7,2 s) |
| ST-MOB-F006-01 | Ver o boletim de um animal | `FluxosClienteSistemaTest` | I137 | Aprovado (9,0 s) | Aprovado (8,5 s) |
| ST-MOB-F006-02 | Próximas administrações calculadas pela API | `FluxosClienteSistemaTest` | I137 | Aprovado (8,7 s) | Aprovado (8,6 s) |
| ST-MOB-F006-03 | Boletim sem registos e boletim sem próximas | `FluxosClienteSistemaTest` | I137 | Aprovado (10,7 s) | Aprovado (10,5 s) |
| ST-MOB-F006-04 | Recusar o boletim de um animal de outro Cliente | `FluxosClienteSistemaTest` | I137 | Aprovado (8,6 s) | Aprovado (8,8 s) |
| ST-MOB-TRV-01 | Dois Clientes veem só a sua informação | `FluxosTransversaisSistemaTest` | I138 | Aprovado (12,0 s) | Aprovado (13,0 s) |
| ST-MOB-TRV-02 | Sem funcionalidades internas nem fora do âmbito | `FluxosTransversaisSistemaTest` | I138 | Aprovado (10,8 s) | Aprovado (10,3 s) |
| ST-MOB-TRV-03 | Backend indisponível ao abrir um ecrã e «Tentar novamente» | `FluxosTransversaisSistemaTest` | I138 | Aprovado (10,0 s) | Aprovado (9,2 s) |
| ST-MOB-TRV-04 | Backend indisponível no início de sessão e no arranque | `FluxosTransversaisSistemaTest` | I138 | Aprovado (10,3 s) | Aprovado (10,1 s) |
| ST-MOB-TRV-05 | Erro do servidor mostrado em português, sem detalhe técnico | `FluxosTransversaisSistemaTest` | I138 | Aprovado (8,7 s) | Aprovado (8,8 s) |
| ST-MOB-TRV-06 | Estados de carregamento | `FluxosTransversaisSistemaTest` | I138 | Aprovado (8,2 s) | Aprovado (8,5 s) |
| ST-MOB-TRV-07 | Sessão guardada só cifrada e sem token visível | `FluxosTransversaisSistemaTest` | I138 | Aprovado (8,5 s) | Aprovado (8,1 s) |

## Anexo B — Evidências

### B.1. Ficheiros arquivados

Pasta `m4-s08-i139-20261202-evidencias-v01/`, ao lado deste relatório. Os ficheiros são cópias sem alterações dos artefactos da execução #21, com os nomes prefixados pelo id da execução, e o `SHA256-evidencias.txt` tem a soma de cada um:

| Ficheiro | Conteúdo |
|---|---|
| `pipeline-46693719523-resultado.json` | Resultado do orquestrador: commit, data, imagem SQL, as duas execuções (30/0/0/0, `passou: true`) e erros de limpeza (nenhum) |
| `pipeline-46693719523-execucao-1-junit.xml` e `-execucao-2-junit.xml` | JUnit de cada execução (30 casos, dispositivo `emulator-5554`) |
| `pipeline-46693719523-execucao-1-gradle.txt` e `-execucao-2-gradle.txt` | Consola do Gradle de cada execução, sem credenciais |
| `pipeline-46693719523-backend.txt` | Registo da API durante a execução |
| `pipeline-46693719523-testes-unitarios/` | JUnit XML das 26 classes de testes unitários e de componentes |
| `pipeline-46693719523-resumo.png` | Captura da página da execução #21 (anexo B.2) |
| `SHA256-evidencias.txt` | Somas SHA-256 dos ficheiros acima |

### B.2. Execução oficial

![Execução #21 do «Mobile — CI» (id 46693719523): os seis jobs com sucesso, 16 min 42 s, 4 artefactos](m4-s08-i139-20261202-evidencias-v01/pipeline-46693719523-resumo.png)

### B.3. Captura de uma falha (falha controlada da I137)

Falha provocada pelo Executor da I137 no ST-MOB-F001-01: o serviço de animais foi alterado temporariamente para retirar o Bobi da lista, e o teste falhou como esperado e guardou esta captura com o identificador do cenário. O código foi reposto (mesma soma SHA-256 antes e depois). Ficheiros: `04-artefactos-tecnicos/04.15-frontend-mobile/m4-v01/m4-i137-falha-controlada-v01.json` e `evidencias-i137/falha-controlada/ST-MOB-F001-01.png`. Não é uma execução da versão testada e não conta para os resultados deste relatório.

![Captura guardada pelo teste ST-MOB-F001-01 na falha controlada da I137: a lista mostra só a Mia, sem o Bobi](../../../04-artefactos-tecnicos/04.15-frontend-mobile/m4-v01/evidencias-i137/falha-controlada/ST-MOB-F001-01.png)

## Anexo C — Testes unitários e de componentes (execução #21)

| Classe | Testes | Resultado |
|---|---|---|
| `core.api.ApiClientTest` | 12 | 12 aprovados |
| `core.api.ApiExceptionTest` | 6 | 6 aprovados |
| `core.api.InstantSerializerTest` | 3 | 3 aprovados |
| `core.api.LocalDateSerializerTest` | 4 | 4 aprovados |
| `core.formatacao.FormatadoresTest` | 5 | 5 aprovados |
| `core.storage.TokenStorageCifradoTest` | 7 | 7 aprovados |
| `features.animais.AnimaisConteudoTest` | 7 | 7 aprovados |
| `features.animais.AnimaisServiceTest` | 6 | 6 aprovados |
| `features.animais.AnimaisViewModelTest` | 5 | 5 aprovados |
| `features.animais.AnimalDetalheConteudoTest` | 6 | 6 aprovados |
| `features.animais.AnimalDetalheViewModelTest` | 4 | 4 aprovados |
| `features.boletim.BoletimConteudoTest` | 7 | 7 aprovados |
| `features.boletim.BoletimServiceTest` | 5 | 5 aprovados |
| `features.boletim.BoletimViewModelTest` | 6 | 6 aprovados |
| `features.consultas.ConsultasConteudoTest` | 12 | 12 aprovados |
| `features.consultas.ConsultasServiceTest` | 10 | 10 aprovados |
| `features.consultas.ConsultasViewModelTest` | 8 | 8 aprovados |
| `features.login.LoginConteudoTest` | 7 | 7 aprovados |
| `navegacao.NavegacaoSeparadoresTest` | 7 | 7 aprovados |
| `navegacao.RotasTest` | 3 | 3 aprovados |
| `sessao.AuthServiceTest` | 5 | 5 aprovados |
| `sessao.DadosSensiveisTest` | 2 | 2 aprovados |
| `sessao.SessaoAutenticadaTest` | 2 | 2 aprovados |
| `sessao.SessaoLocalTest` | 2 | 2 aprovados |
| `sessao.SessaoViewModelTest` | 20 | 20 aprovados |
| `sessao.ValidacaoLoginTest` | 5 | 5 aprovados |
| **Total (26 classes)** | **166** | **166 aprovados, 0 falhados, 0 ignorados** |
