# I138 — Matriz cenários ↔ requisitos não funcionais (v01)

**Tarefa:** I138 — Automatizar os testes de sessão, permissões e falhas de rede do frontend mobile.
**Executor:** André Mesquita · **Revisor:** Ivan Mendes · **Auditor:** Gonçalo Dinis · Sprint 08 / m4.
**Referência:** Especificação dos Testes de Sistema do Frontend Mobile v01 (I136), secções 7, 11, 12 e 13.
**Testes:** `src/frontend-mobile/app/src/androidTest/java/pt/ipp/estg/g08/clinica/sistema/FluxosTransversaisSistemaTest.kt` (12 métodos, um por cenário, com o identificador exato no nome).
**Execução:** `src/frontend-mobile/tests/sistema/executar.py`, que corre os 30 cenários (I137 e I138) duas vezes; na pipeline, `.github/workflows/mobile-sistema.yml`.

## 1. Por requisito não funcional

| RNF | Descrição (Especificação de Requisitos) | Cenários da I138 | O que o teste verifica |
|---|---|---|---|
| RNF001 | Controlo de acesso | TRV-02, TRV-05, TRV-07 | Só «Animais», «Consultas» e «Terminar sessão», sem ações internas nem de escrita, e só pedidos `GET` a `/auth/*` e `/me/*` (TRV-02). Erro 500 em português, sem código, exceção, rota nem corpo técnico (TRV-05). Ficheiro da sessão só com dados cifrados, ecrã técnico sem token e `allowBackup=false` (TRV-07). |
| RNF002 | Isolamento dos dados de Clientes | TRV-01 | A Maria vê só o Kiko (animais, Próximas, Histórico, boletim). O João, depois, no mesmo dispositivo, não vê nada da Maria. Nenhum 403. |
| RNF003 | Separação dos canais | F001-05, TRV-02 | Administrador, Rececionista, Veterinária e Auxiliar recusados com «Esta aplicação destina-se apenas a clientes da clínica.». O token é revogado (`POST /auth/logout` 204) e nada fica guardado ao reabrir. |
| RNF006 | Dependência de ligação à rede | TRV-03, TRV-04, TRV-06 | Sem ligação em M03, nos dois separadores de M04, no início de sessão e no arranque: mensagem, «Tentar novamente» e recuperação, com a sessão mantida (TRV-03, TRV-04). Indicadores de carregamento e «Entrar» inativo durante os pedidos (TRV-06). |

## 2. Por cenário

| Cenário | Método de teste | Requisitos | Critério de aceitação da I138 |
|---|---|---|---|
| ST-MOB-F001-05 | `` `ST-MOB-F001-05` `` | RNF003, RF005 | 1 — perfis internos recusados e nada guardado |
| ST-MOB-F001-06 | `` `ST-MOB-F001-06` `` | RF003 | 4 — sessão (fim de sessão e token antigo recusado) |
| ST-MOB-F001-07 | `` `ST-MOB-F001-07` `` | RF004 | 4 — a sessão válida mantém-se ao reabrir |
| ST-MOB-F001-08 | `` `ST-MOB-F001-08` `` | RF004 | 2 — token inválido conduz ao início de sessão |
| ST-MOB-F001-09 | `` `ST-MOB-F001-09` `` | RF004, RF003 | 2 — token revogado conduz ao início de sessão |
| ST-MOB-TRV-01 | `` `ST-MOB-TRV-01` `` | RNF002, RF018, RF028, RF029, RF047 | 3 — dois Clientes não veem dados um do outro |
| ST-MOB-TRV-02 | `` `ST-MOB-TRV-02` `` | RNF001, RNF003 | 1 — sem funcionalidades internas |
| ST-MOB-TRV-03 | `` `ST-MOB-TRV-03` `` | RNF006 | 2 — perda de ligação: mensagem e nova tentativa |
| ST-MOB-TRV-04 | `` `ST-MOB-TRV-04` `` | RNF006, RF004 | 2 e 4 — sem ligação no arranque, a sessão mantém-se |
| ST-MOB-TRV-05 | `` `ST-MOB-TRV-05` `` | RNF001 | 2 — 5xx: mensagem e nova tentativa |
| ST-MOB-TRV-06 | `` `ST-MOB-TRV-06` `` | RNF006 | 2 — estados de carregamento sem ecrã preso |
| ST-MOB-TRV-07 | `` `ST-MOB-TRV-07` `` | RNF001 | 1 — nada em claro no dispositivo |

Os 12 cenários estão todos automatizados; nenhum fica para execução manual.

## 3. Desvios face à I136 e decisões

| N.º | Desvio | Decisão e razão |
|---|---|---|
| D1 | TRV-03 e TRV-04: em vez de `adb reverse --remove tcp:5159` ou de parar o backend, a falha de rede é provocada por um intermediário no cliente HTTP do teste (`Intermediario`), que lança `ConnectException`. | O teste corre dentro do emulador e não pode remover o túnel, que é criado do lado do computador. Parar o backend afetaria a preparação dos cenários seguintes. A aplicação recebe o mesmo `IOException` que com o túnel removido e mostra a mesma mensagem. Nenhum dado é simulado. |
| D2 | TRV-05 e TRV-06: o «servidor intermédio» da I136 é o mesmo intermediário. Devolve 500 só a `GET /me/animais` e retém a resposta real até o teste verificar o indicador. | Mesmo efeito, sem um segundo serviço a arrancar na execução. Os restantes pedidos vão ao backend real. A retenção tem um limite de 20 s, abaixo do tempo máximo do pedido (30 s), e o teste espera por condições, sem pausas fixas. |
| D3 | TRV-05: o erro 500 está ativo desde o primeiro carregamento de M02, a seguir ao início de sessão. O teste verifica o erro, carrega em «Tentar novamente» (de novo 500) e, sem o erro, recupera. | Voltar a carregar em «Animais» quando já se está em M02 não repete o pedido. O passo 3 da I136 («Animais» ou «Tentar novamente») fica coberto por «Tentar novamente». |
| D4 | «Fechar e reabrir a aplicação» (F001-05 a F001-09, TRV-04) é feito descartando a interface, os ViewModels e o contentor de dependências e criando-os de novo, na mesma Activity de teste. | É equivalente a um arranque novo para o que a aplicação guarda: só a sessão cifrada no dispositivo sobrevive. Não exige reinstalar nem `am force-stop`, que terminaria também a instrumentação. |
| D5 | F001-07: o indicador de arranque é verificado retendo a resposta real de `GET /auth/me` até o teste o observar. | Sem retenção, o arranque é demasiado rápido para observar o indicador de forma repetível. |
| D6 | O orquestrador da I137 passou a correr as duas classes (30 cenários) e a gerar também as palavras-passe de `admin` e `aux.carla` na base descartável. | Uma só suite e uma só pipeline para os testes de sistema do mobile, como pede o resultado esperado da I138. |

## 4. Execuções

Duas execuções completas na pipeline da Pull Request #297, no workflow `mobile-sistema.yml` ([execução 46337634527](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/actions/runs/46337634527)), a 2026-11-30. O commit executado foi a integração temporária da PR (`018c636` sobre o develop `340da71`). Detalhe por cenário em `m4-i138-resultados-execucoes-v01.json`.

| Execução | I137 (FluxosClienteSistemaTest) | I138 (FluxosTransversaisSistemaTest) | Total | Falhas / erros / ignorados |
|---|---|---|---|---|
| 1 | 18 aprovados (136 s) | 12 aprovados (94 s) | 30 | 0 / 0 / 0 |
| 2 | 18 aprovados (136 s) | 12 aprovados (95 s) | 30 | 0 / 0 / 0 |

Antes desta execução houve uma tentativa na mesma PR (orquestrador `7807aace56fe`, commit `b9280dd`). Nela só correram os 18 testes da I137, porque com a lista de classes separadas por vírgula o AGP 9 executou só a primeira. O orquestrador recusou a execução (18 ≠ 30), como devia. A correção foi filtrar pelo pacote `pt.ipp.estg.g08.clinica.sistema` (commit `018c636`).
