# Relatório da Simulação dos Testes de Aceitação do Frontend Mobile — Gestão de Clínica Veterinária

| Campo                | Valor |
| -------------------- | ----- |
| Grupo                | G08 |
| Projeto              | Gestão de Clínica Veterinária |
| Artefacto            | Relatório da Simulação dos Testes de Aceitação do Frontend Mobile |
| Ficheiro             | `m4-relatorio-simulacao-testes-aceitacao-frontend-mobile-v01.pdf` (fonte `.md` com o mesmo nome) |
| Versão               | v01 |
| Data                 | 2026-12-01 |
| Milestone de Entrega | m4 |
| Issue                | I141 — Simular a aceitação do frontend mobile e produzir o relatório (GitHub #129, Sprint 08) |
| Papéis               | Executor: Gonçalo Dinis Magalhães Teixeira · Revisor: Gonçalo Magalhães Ribeiro · Auditor: André Filipe Moreira Mesquita |
| Pasta de destino     | `/projeto/03-artefactos-de-qualidade-de-produto/03.03-frontend-mobile/03.03.03-testes-de-aceitacao` |
| Especificação        | `m4-especificacao-testes-aceitacao-frontend-mobile-v01.md` (I140, 9 cenários AT-MOB-01 a AT-MOB-09, critérios globais CG-01 a CG-06) |
| Evidências           | `m4-i141-evidencias-v01/` (31 capturas e `SHA256-evidencias.txt`) |

> **Simulação académica.** Um elemento do grupo fez o papel de Cliente (e de funcionário, no AT-MOB-03). O resultado não equivale a uma homologação por um cliente real (Plano de Testes do Frontend Mobile, secção 11).

## 1. Versão testada e ambiente

| Elemento                         | Valor |
| -------------------------------- | ----- |
| Data e hora da sessão            | 2026-12-01, preparação entre cerca das 16:50 e as 17:08 e cenários das 17:09 às 17:37 (hora de Lisboa, igual a UTC em dezembro) |
| Commit da aplicação Android      | `1374ac0` (`develop`, 2026-12-01 16:38:49 UTC) |
| Commit do backend                | `1374ac0` (mesmo repositório e mesmo commit) |
| Testes de sistema da versão      | I137 e I138 integradas nesta versão; suite completa 30/30 na pipeline do PR #298 (I143, execução pull_request 46670227046, versão `c914412`, integrada por squash como `1374ac0`) e nas duas rondas do Revisor da I138 (30/30, relatório `m4-s08-i138-20261201-relatorio-revisao-v02`) |
| Dispositivo                      | Emulador «Medium Phone API 37.0» (`emulator-5554`), Android 17 / API 37; fuso horário acertado de `GMT` para `Europe/Lisbon` antes da sessão (`adb shell cmd alarm set-timezone`) |
| Ligação à API                    | Backend local em `http://localhost:5159`, através de `adb reverse tcp:5159 tcp:5159`; APK de debug instalado com `gradlew installDebug -PapiBaseUrl=http://localhost:5159` |
| Base de dados                    | `ClinicaVeterinaria_E2E`, reposta com `reposicao-base-dados.ps1` (3 migrações) e com os dados de demonstração `m3-v02` carregados às 16:56: 28 verificações, 28 OK, 0 falhadas |
| Frontend web (só para preparar dados) | `http://localhost:5173` (Vite), ligado à mesma API |
| Computador                       | Windows 11 x64 (portátil do Executor), PowerShell 5.1 |

## 2. Preparação dos dados (Especificação I140, secção 5)

| Preparação | Criada por / perfil | Dados | Hora |
| ---------- | ------------------- | ----- | ---- |
| PD-01 | Gonçalo Dinis Magalhães Teixeira / Rececionista (web, `rececao`) | Consulta futura do Bobi com a Dra. Ana Veterinária a 08/12/2026 às 10:00 (30 min), motivo «Simulação 20261201», estado Pendente | 2026-12-01, entre as 16:58 e as 17:08 |
| PD-02 | Gonçalo Dinis Magalhães Teixeira / Rececionista (web, `rececao`) | Consulta futura do Kiko (Maria Silva) com a Dra. Ana Veterinária a 08/12/2026 às 10:30 (30 min), motivo «Simulação 20261201», estado Pendente | 2026-12-01, entre as 16:58 e as 17:08 |
| PD-04 | Gonçalo Dinis Magalhães Teixeira / Veterinário (web, `vet.ana`) | Vacina «Vacina simulação 20261201 (fictícia)» do Bobi, lote SIM-0112, administrada a 01/12/2026, 30 dias até à próxima (31/12/2026) | 2026-12-01, entre as 16:58 e as 17:08 |

A PD-02 ficou às 10:30, e não às 11:00 indicadas na especificação. O cenário só precisa de uma Consulta futura do Kiko no mesmo dia, por isso a diferença não tem impacto (secção 5, observação O1).

Datas do boletim do Bobi anotadas antes da sessão, no frontend web, com a conta `vet.ana` (para o AT-MOB-07):

| Produto | Administrada | Intervalo | Próxima prevista |
| ------- | ------------ | --------- | ---------------- |
| Vacina simulação 20261201 (fictícia) | 01/12/2026 | 30 dias | 31/12/2026 |
| Desparasitante interno (fictício) | 01/11/2026 | 90 dias | 30/01/2027 |
| Vacina polivalente (fictícia) | 01/11/2026 | 365 dias | 01/11/2027 |
| Vacina antirrábica (fictícia) | 27/10/2025 | 365 dias | 27/10/2026 (já passou: não deve aparecer como próxima) |

Confirmação dos nomes dos ecrãs (ponto D-03 da I140): «Os meus animais», «Ver detalhe», «Ver boletim», «Ver consultas», «Próximas administrações previstas», «Consultas» com os separadores «Próximas» e «Histórico», e «Só as Consultas deste animal.» são iguais aos da especificação, na versão `f3feedd` (validação da I054, 2026-11-27) e de novo nesta sessão, na versão `1374ac0`. Não foi necessária uma v02 da especificação.

## 3. Participantes

Regra: o executor de um cenário não implementou a funcionalidade nele usada (CG-06). A base da aplicação e a falha de ligação (I120) foram implementadas por Ivan Cristiano Silva Mendes; a autenticação, os animais, o boletim e as Consultas (I121 a I123), por Gonçalo Magalhães Ribeiro. André Filipe Moreira Mesquita não implementou nenhuma destas funcionalidades (implementou os testes de sistema I137 e I138).

| Cenário(s)           | Executor                      | Registador                       | Confirmado no início da sessão |
| -------------------- | ----------------------------- | -------------------------------- | ------------------------------ |
| AT-MOB-01 a AT-MOB-09 | André Filipe Moreira Mesquita | Gonçalo Dinis Magalhães Teixeira | Alteração (ver abaixo) |

A especificação (secção 6) propunha distribuir os cenários pelos quatro elementos, e a I141 podia confirmá-la ou ajustá-la no início da sessão, mantendo a regra. Por disponibilidade do grupo, a sessão foi feita com um executor e um registador, em videochamada no Teams. O registador partilhou o ecrã do emulador, leu a situação de cada cenário sem indicar os passos e tocou onde o executor indicou. Confirmou depois cada ponto do critério de aceitação e tirou as capturas. A regra CG-06 mantém-se cumprida em todos os cenários.

O executor da sessão é também o Auditor da I141. Audita o processo (revisão, prazos, pontos e arquivo), e não o resultado dos cenários, que é confirmado pelo Revisor ao reproduzir 3 cenários.

As palavras-passe das contas de demonstração foram combinadas fora do repositório e não constam deste relatório (D-06).

## 4. Resultados por cenário

Resultados possíveis: **Aceite**, **Aceite com desvio** ou **Não aceite** (Especificação I140, secção 7). Antes de cada cenário foram apagados os dados da aplicação no emulador (`adb shell pm clear pt.ipp.estg.g08.clinica`). A única exceção é o AT-MOB-09, que começa com a sessão da Maria aberta, como pede a especificação.

| Cenário   | Situação | Executor / registador | Início–fim | Resultado | Pontos do critério que falharam | Evidência |
| --------- | -------- | --------------------- | ---------- | --------- | ------------------------------- | --------- |
| AT-MOB-01 | Entrar na aplicação, voltar mais tarde e sair | André / Gonçalo Dinis | 17:09–17:11 | Aceite | — | `at-mob-01` |
| AT-MOB-02 | Enganar-se na palavra-passe | André / Gonçalo Dinis | 17:13–17:14 | Aceite | — | `at-mob-02a` a `02d` |
| AT-MOB-03 | Um funcionário da clínica não usa a aplicação dos Clientes | André / Gonçalo Dinis | 17:16–17:17 | Aceite | — | `at-mob-03a` a `03c` |
| AT-MOB-04 | Ver os meus animais e os dados de cada um | André / Gonçalo Dinis | 17:19–17:20 | Aceite | — | `at-mob-04a` a `04c` |
| AT-MOB-05 | Saber quando é a próxima Consulta do Bobi | André / Gonçalo Dinis | 17:20–17:21 | Aceite | — | `at-mob-05a`, `05b` |
| AT-MOB-06 | Rever as Consultas passadas sem ver informação clínica | André / Gonçalo Dinis | 17:22–17:23 | Aceite | — | `at-mob-06a` a `06c` |
| AT-MOB-07 | Saber quando é a próxima vacina do Bobi | André / Gonçalo Dinis | 17:24–17:27 | Aceite | — | `at-mob-07a` a `07c` |
| AT-MOB-08 | A Maria só vê o Kiko, mesmo no telemóvel do João | André / Gonçalo Dinis | 17:27–17:32 | Aceite | — | `at-mob-08a` a `08e` |
| AT-MOB-09 | Usar a aplicação com a ligação em baixo | André / Gonçalo Dinis | 17:33–17:37 | Aceite | — | `at-mob-09a` a `09d` |

O que foi observado em cada cenário, por ponto do critério de aceitação:

- **AT-MOB-01** (`cliente.joao`):
  1. Depois de entrar, «Os meus animais» mostra o Bobi e a Mia.
  2. Ao reabrir a aplicação (retirada das recentes), a sessão manteve-se sem pedir credenciais.
  3. Depois de «Terminar sessão» apareceu «Iniciar sessão» com «Terminou a sessão.».
  4. Ao reabrir, a aplicação pediu de novo o email e a palavra-passe.
- **AT-MOB-02** (`cliente.joao`):
  1. Com os campos vazios: «Indique o email.» e «Indique a palavra-passe.». Com `cliente.joao`: «Indique um email válido.».
  2. Com a palavra-passe errada: «Email ou palavra-passe incorretos.», sem indicar qual dos dois está errado, e nova tentativa sem reabrir.
  3. Com a palavra-passe certa entrou e viu o Bobi e a Mia.
- **AT-MOB-03** (`rececao`, depois `vet.ana`):
  1. As duas contas foram recusadas com «Esta aplicação destina-se apenas a clientes da clínica.».
  2. Não apareceu nenhum animal, Consulta ou ecrã da clínica.
  3. Ao reabrir, «Iniciar sessão» com os campos vazios: nada ficou guardado.
- **AT-MOB-04** (`cliente.joao`):
  1. A lista tem só o Bobi (Cão • Labrador Retriever) e a Mia (Gato • Europeu Comum).
  2. Detalhe do Bobi: Cão, Labrador Retriever, Macho, 10/03/2022, 4 anos, 28,4 kg. Detalhe da Mia: Gato, Europeu Comum, Fêmea, 01/06/2023, 3 anos, 4,2 kg.
  3. O detalhe tem «Ver boletim» e «Ver consultas», sem nenhuma forma de alterar os dados.
  4. «Voltar» regressa à lista.
- **AT-MOB-05** (`cliente.joao`):
  1. Em «Próximas»: Pendente, 08/12/2026 • 10:00, Bobi • Cão, Dra. Ana Veterinária (igual à PD-01).
  2. Não aparece a Consulta do Kiko (PD-02) nem Consultas passadas.
  3. Não há ações de marcar, mudar, confirmar ou cancelar; tocar na Consulta não abre nenhuma ação.
  4. «Ver consultas» do Bobi mostra «Só as Consultas deste animal.» e a mesma Consulta.
- **AT-MOB-06** (`cliente.joao`):
  1. O «Histórico», da mais recente para a mais antiga, mostra cada Consulta com o dia e a hora, o animal, o Veterinário e o estado:
     - Pendente, 05/11/2026 11:00, Bobi (Dra. Ana);
     - Cancelada, 20/10/2026 11:00, Mia (Dr. Bruno);
     - Realizada, 14/10/2026 10:30, Bobi (Dra. Ana).
  2. Não aparecem o diagnóstico («Otite externa»), as notas, o tratamento nem a prescrição.
  3. A partir da Mia, o «Histórico» tem só a Consulta cancelada de 20/10/2026 e «Próximas» diz «Este animal não tem Consultas marcadas.».
- **AT-MOB-07** (`cliente.joao`):
  1. O boletim do Bobi mostra a vacina de hoje (01/12/2026) e as administrações anteriores com as datas da clínica: desparasitante interno a 01/11/2026, polivalente a 01/11/2026 e antirrábica a 27/10/2025.
  2. «Próximas administrações previstas»: 31/12/2026 (vacina de hoje), 30/01/2027 (desparasitante interno) e 01/11/2027 (polivalente), iguais às do frontend web.
  3. A antirrábica não aparece como próxima.
  4. O boletim da Mia diz «Este animal ainda não tem vacinações nem desparasitações registadas.».
  5. Não há nenhuma forma de registar ou alterar.
- **AT-MOB-08** (`cliente.maria`, depois `cliente.joao`):
  1. A Maria só vê o Kiko (Cão • Sem raça definida, 5 anos • 12,8 kg); o Bobi e a Mia não aparecem.
  2. «Próximas»: só a Consulta do Kiko a 08/12/2026 • 10:30 (PD-02). «Histórico»: só a de 03/11/2026 • 09:00, Confirmada.
  3. O boletim do Kiko mostra a desparasitação com desparasitante externo (fictício), a 02/10/2026, e «Não há administrações previstas.».
  4. Depois de «Terminar sessão» e da entrada do João, só aparecem o Bobi e a Mia.
- **AT-MOB-09** (`cliente.maria`, sessão aberta). A falta de rede foi simulada parando o backend local, a alternativa prevista no passo 1 do cenário.
  1. No detalhe do Kiko e em «Consultas» apareceu «Sem ligação ao servidor. Verifique a sua ligação à rede.» com «Tentar novamente», sem a aplicação fechar, ficar presa ou mostrar mensagens técnicas. «Tentar novamente» sem ligação voltou a tentar e manteve a mensagem.
  2. A Maria conseguiu mudar de separador na barra inferior.
  3. Com o backend de novo ativo, «Tentar novamente» mostrou as Consultas do Kiko e «Os meus animais», sem novo início de sessão.

Dificuldades anotadas pelo registador (o executor disse o que procurava antes de lhe ser indicado o caminho): nenhuma. O executor chegou sozinho ao que cada situação pedia, sem ser preciso indicar-lhe o caminho.

## 5. Desvios e decisões

Nenhum cenário teve desvio. Por isso não foram abertas Issues e não há limitações a registar nas Notas de Release (I056).

| N.º | Cenário | Passo | O que aconteceu | O que era esperado | Severidade | Issue | Decisão |
| --- | ------- | ----- | --------------- | ------------------ | ---------- | ----- | ------- |
| —   | —       | —     | Sem desvios     | —                  | —          | —     | —       |

Observações sem impacto no resultado (não são desvios dos critérios de aceitação):

| N.º | Observação | Decisão |
| --- | ---------- | ------- |
| O1 | PD-02 criada às 10:30 em vez de 11:00 (secção 2) | Mantida: o AT-MOB-05 e o AT-MOB-08 só precisam de uma Consulta futura do Kiko |
| O2 | Executor e registador únicos, em vez da distribuição proposta na especificação (secção 3) | Ajuste previsto na secção 6 da I140; CG-06 cumprido |
| O3 | Fuso do emulador em `GMT`, acertado para `Europe/Lisbon` antes do primeiro cenário (secção 1) | Corrigido antes da sessão; em dezembro as duas horas coincidem |
| O4 | Nos AT-MOB-02 e AT-MOB-03 apareceu o aviso do sistema Android «… pasted from your clipboard», por a palavra-passe ter sido colada | É do sistema operativo e não da aplicação; sem ação |
| O5 | Na preparação, o `npm ci` do frontend web indicou 10 vulnerabilidades em dependências (9 moderadas, 1 crítica) | Fora do âmbito da aplicação móvel; comunicado ao grupo para análise nas Notas de Release finais (I056) |

## 6. Critérios globais de aceitação

| N.º   | Critério | Cumprido | Evidência |
| ----- | -------- | -------- | --------- |
| CG-01 | Os 9 cenários foram executados sobre a mesma versão identificada da aplicação e do backend | Sim — todos sobre `1374ac0`, a 2026-12-01 | Secção 1 |
| CG-02 | Nenhum cenário ficou Não aceite | Sim — 9 Aceite | Secção 4 |
| CG-03 | Cada cenário Aceite com desvio tem decisão registada, Issue e severidade | Sim — não há cenários com desvio | Secção 5 |
| CG-04 | Nenhum desvio impede o Cliente de concluir o que o cenário pede | Sim — sem desvios | Secção 5 |
| CG-05 | Nenhum cenário mostrou informação de outro Cliente, dados clínicos ou ações de marcar, alterar, cancelar ou registar; nenhum funcionário entrou | Sim | AT-MOB-03, 05, 06, 07, 08 (secção 4) |
| CG-06 | Cada cenário foi executado por quem não implementou a funcionalidade usada | Sim — executor André Filipe Moreira Mesquita, que não implementou I120 a I123 | Secção 3 |

## 7. Conclusão

A aplicação móvel é **aceite** na simulação: os seis critérios globais verificam-se. Os 9 cenários ficaram «Aceite» sobre a versão `1374ac0`, sem desvios e sem dificuldades do executor. Não há limitações conhecidas a acrescentar às Notas de Release finais (I056) a partir desta simulação, e nenhum cenário falhou num ponto sem cobertura nos cenários de sistema, pelo que não é preciso acrescentar cenários à Especificação dos Testes de Sistema (I136). A observação O5 (vulnerabilidades nas dependências do frontend web) segue para o grupo, fora do âmbito desta simulação.

Este resultado é de uma simulação académica feita por elementos do grupo e não substitui a aceitação por um cliente real.

## 8. Evidências

Pasta `m4-i141-evidencias-v01/`, ao lado deste relatório:

| Ficheiro | Conteúdo |
| -------- | -------- |
| `pd-01-consulta-bobi.png`, `pd-02-consulta-kiko.png`, `pd-04-vacina-bobi.png` | Preparação no frontend web: PD-01, PD-02 e PD-04 com o boletim do Bobi |
| `at-mob-01.png` | «Terminou a sessão.» depois de sair |
| `at-mob-02a.png` a `at-mob-02d.png` | Campos vazios, email inválido, credenciais erradas e entrada com sucesso |
| `at-mob-03a.png` a `at-mob-03c.png` | Recusa de `rececao` e `vet.ana`; aplicação reaberta sem sessão |
| `at-mob-04a.png` a `at-mob-04c.png` | Lista de animais, detalhe do Bobi e detalhe da Mia |
| `at-mob-05a.png`, `at-mob-05b.png` | «Próximas» e «Ver consultas» do Bobi |
| `at-mob-06a.png` a `at-mob-06c.png` | «Histórico» geral, «Histórico» e «Próximas» da Mia |
| `at-mob-07a.png` a `at-mob-07c.png` | Próximas administrações e histórico do Bobi; boletim da Mia |
| `at-mob-08a.png` a `at-mob-08e.png` | Animais, «Próximas» e «Histórico» da Maria; boletim do Kiko; animais do João no fim |
| `at-mob-09a.png` a `at-mob-09d.png` | Sem ligação no detalhe do Kiko e em «Consultas»; Consultas e animais depois de recuperar |
| `SHA256-evidencias.txt` | SHA-256 de cada captura |

As capturas não têm palavras-passe nem tokens: os campos de palavra-passe aparecem mascarados.

## 9. Assinaturas dos participantes

| Nome                             | Papel na simulação | Assinatura digital |
| -------------------------------- | ------------------ | ------------------ |
| Gonçalo Dinis Magalhães Teixeira | Executor da I141; registador da sessão |  |
| André Filipe Moreira Mesquita    | Executor dos cenários (faz de Cliente) |  |
