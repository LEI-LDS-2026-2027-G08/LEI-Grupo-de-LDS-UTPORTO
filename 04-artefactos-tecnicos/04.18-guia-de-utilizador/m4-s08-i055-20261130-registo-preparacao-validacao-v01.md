# I055 — Preparação do guia e estado da validação

| Campo | Valor |
|---|---|
| Grupo / Issue | G08 / I055, GitHub #136 |
| Data / Versão | 30/11/2026 / v01; registo atualizado em 02/12/2026 |
| Executor do artefacto | Ivan Cristiano Silva Mendes |
| Guia | `m4-guia-utilizador-amostra-v01.pdf`; fonte editável `.md` com o mesmo nome |
| Funcionalidade | Criar uma marcação na aplicação web, com o perfil Rececionista |
| Código das capturas | `340da71cb862b14c7d7073160c9f307ef7451eda`, coincidente com `develop` na consulta de preparação |
| Estado | Validação por terceiro realizada em 01/12/2026 e registada abaixo; critério de aceitação 3 cumprido. Correção D1 sujeita a confirmação pelo Revisor; auditoria e autorização de integração pendentes. |

## 1. Preparação e percurso técnico

A aplicação foi arrancada a partir da branch da I055, sem alterações ao código da aplicação. O backend e o frontend usam o código do commit identificado acima. Foi criada no contentor SQL local uma base separada, `ClinicaVeterinaria_I055`, com as migrações e os dados de demonstração da I061. O script de verificação terminou com 28 OK e 0 falhadas. A base habitual não foi reposta nem usada para a criação da marcação do guia.

Ambiente: macOS ARM64; API em `http://localhost:5159`; aplicação web em `http://localhost:5173`; Chromium do Playwright, janela 1280 × 1000, idioma solicitado pt-PT e fuso Europe/Lisbon. O controlo de data do navegador apresentou mês/dia/ano; o guia explica essa diferença e manda confirmar a data escrita na lista de horários. As restantes instruções e os resultados estão em PT-PT.

O percurso técnico de preparação foi executado por automatização de navegador nesta sessão. Foram verificadas a pesquisa e seleção de Bobi, a disponibilidade da Dra. Ana, a escolha do horário, a criação e a presença da marcação na Agenda. Este ensaio técnico não constitui uma validação independente feita por outro elemento apenas com o guia.

| Dado de demonstração | Valor usado |
|---|---|
| Perfil / Conta | Rececionista / rececao@clinica-g08.test |
| Paciente / Proprietário | Bobi / João Costa (demonstração) |
| Veterinária | Dra. Ana Veterinária (demonstração) |
| Data / Hora | 04/12/2026 / 09:00, duração 30 minutos |
| Motivo | Consulta de rotina — exemplo do guia |
| Resultado | «Marcação criada no estado Pendente.» e uma linha correspondente na Agenda |

A marcação permanece apenas na base I055. As palavras-passe não constam do guia, das capturas ou deste registo. A conta da base isolada ficou com a credencial original dos dados de demonstração. Não foram alterados os user secrets ou a ligação habitual do Rider; a ligação à base I055 foi fornecida apenas ao processo do backend usado nesta preparação.

## 2. Capturas e correspondência ao guia

As seis capturas originais, sem sobreposições ou alterações dos dados apresentados, estão na pasta `m4-s08-i055-20261130-capturas-v01`. O PDF usa recortes dessas imagens para tornar legíveis os elementos relevantes; a imagem original completa de cada passo é conservada. O manifesto `SHA256-capturas.txt` identifica os ficheiros.

| Passo | Captura | Conteúdo observado |
|---|---|---|
| 1 | `passo-1.png` | Agenda e botão Nova marcação |
| 2 | `passo-2.png` | Resultado da pesquisa de Bobi e proprietário |
| 3 | `passo-3.png` | Paciente selecionado, Veterinária, dia e horários livres |
| 4 | `passo-4.png` | Horário escolhido e motivo preenchido |
| 5 | `passo-5.png` | Mensagem de sucesso e detalhe no estado Pendente |
| 6 | `passo-6.png` | Marcação visível na Agenda do dia escolhido |

Na entrega final, confirmar que a versão da aplicação usada para a validação e as capturas continuam a corresponder à versão entregue. Alterações posteriores aos ecrãs ou ao percurso exigem nova conferência e, quando necessário, atualização das capturas.

## 3. Validação por terceiro realizada

**Resultado: funcionalidade concluída apenas com o PDF por um elemento que não é o autor do guia; critério de aceitação 3 cumprido.** Este registo transcreve a validação comunicada pelo Revisor na PR #301 e documentada no relatório de revisão. Não corresponde a uma nova execução realizada pelo autor em 02/12/2026.

| Campo | Validação realizada |
|---|---|
| Validador | André Filipe Moreira Mesquita, Revisor da I055, distinto do autor do guia, Ivan Cristiano Silva Mendes |
| Data da execução | 01/12/2026; hora da execução não indicada pelo Revisor |
| Versão do guia | `m4-guia-utilizador-amostra-v01.pdf`, v01 |
| Aplicação e ambiente | Aplicação de `develop`, com base E2E; segundo o Revisor, sem alterações nos ecrãs desde `340da71cb862b14c7d7073160c9f307ef7451eda` |
| Perfil | Rececionista |
| Dados usados | Paciente Mia; Dra. Ana; 03/12/2026 às 10:30; motivo «Consulta de Rotina» |
| Método | O validador seguiu sozinho os seis passos, apenas com o PDF, e confirmou a correspondência das instruções e capturas |
| Evidência | Anexo A de `m4-s08-i055-20261201-relatorio-revisao-v01.pdf`, arquivado em `02-artefactos-de-qualidade-de-processo/02.04-revisoes`, no ramo `docs/s08`; confirmação e pedido de registo na [revisão da PR #301](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/pull/301#pullrequestreview-6142518225) |

Os resultados seguintes registam a correspondência dos seis passos confirmada pelo Revisor:

| Passo | Resultado registado na validação | Estado |
|---|---|---|
| 1 — Abrir a Agenda | A Agenda e o acesso a Nova marcação correspondem ao guia e às capturas | Cumprido |
| 2 — Procurar o paciente | O validador encontrou e selecionou Mia, usando a pesquisa descrita no guia | Cumprido |
| 3 — Consultar os horários livres | Consultou a disponibilidade da Dra. Ana para 03/12/2026 e encontrou o horário das 10:30 | Cumprido |
| 4 — Escolher o horário e rever os dados | Selecionou as 10:30 e preencheu «Consulta de Rotina», seguindo o guia | Cumprido |
| 5 — Criar a marcação | Criou a marcação; o Revisor confirmou a correspondência deste passo ao guia e às capturas | Cumprido |
| 6 — Verificar a marcação na Agenda | Encontrou a marcação de Mia na Agenda. Nesta execução, o estado final foi Confirmada, porque carregou também em «Confirmar marcação» | Cumprido, com ação adicional identificada |

A criação descrita no guia produz o estado **Pendente**. O estado **Confirmada** observado na validação resulta da ação adicional «Confirmar marcação» efetuada pelo validador; não é apresentado como o estado inicial da marcação nem como uma alteração ao resultado esperado do guia.

A validação independente fica assim identificada e separada do ensaio técnico da secção 1. A confirmação da correção D1 pelo Revisor, a auditoria e a autorização de integração continuam pendentes.

## 4. Estado dos critérios

| Critério da I055 | Estado e evidência |
|---|---|
| 1 — Uma funcionalidade, público-alvo e pré-requisitos | Preparado no guia: criar uma marcação como Rececionista |
| 2 — Instrução, resultado e captura em cada passo | Preparado: seis passos, seis capturas da versão identificada; PDF conferido visualmente |
| 3 — Execução apenas com o guia por quem não é o autor | Cumprido: validação por André Filipe Moreira Mesquita em 01/12/2026; seis passos registados na secção 3 e capturas no anexo A do relatório de revisão |
| Revisão, auditoria e autorização de integração | Revisão realizada; D1 registada nesta atualização e a aguardar confirmação pelo Revisor. Auditoria e autorização de integração pendentes |

## Histórico

| Versão | Data | Alteração |
|---|---|---|
| v01 | 30/11/2026 | Guia, capturas e preparação técnica; regista explicitamente a validação independente ainda por realizar |
| v01 — atualização do registo | 02/12/2026 | Regista a validação independente de 01/12/2026 comunicada pelo Revisor, os resultados dos seis passos e o cumprimento do critério 3; identifica a confirmação adicional da marcação e mantém pendentes a confirmação da D1 e a auditoria |
