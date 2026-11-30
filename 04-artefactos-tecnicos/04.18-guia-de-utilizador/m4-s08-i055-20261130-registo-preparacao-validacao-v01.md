# I055 — Preparação do guia e estado da validação

| Campo | Valor |
|---|---|
| Grupo / Issue | G08 / I055, GitHub #136 |
| Data / Versão | 30/11/2026 / v01 |
| Executor do artefacto | Ivan Cristiano Silva Mendes |
| Guia | `m4-guia-utilizador-amostra-v01.pdf`; fonte editável `.md` com o mesmo nome |
| Funcionalidade | Criar uma marcação na aplicação web, com o perfil Rececionista |
| Código das capturas | `340da71cb862b14c7d7073160c9f307ef7451eda`, coincidente com `develop` na consulta de preparação |
| Estado | Guia e capturas preparados. Validação por terceiro ainda não realizada; critério de aceitação 3 pendente. |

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

## 3. Validação por terceiro por realizar

**Resultado atual: não executada.** Ainda não há pessoa identificada, data de ensaio independente ou resultado que permita declarar cumprido o critério 3. Não se apresenta o percurso técnico da secção 1 como validação de um colega.

Para a validação real:

1. Escolher um elemento que não seja o autor do guia. Preparar uma sessão Rececionista num ambiente autorizado, com paciente registado e disponibilidade.
2. Entregar apenas o PDF para a execução da funcionalidade. O colega escolhe um horário livre; o horário das 09:00 do exemplo já está ocupado na base I055 e não deve ser reutilizado.
3. Deixar o colega seguir os seis passos sem instruções adicionais sobre a utilização. Se precisar de ajuda, registar qual foi o passo e o esclarecimento necessário.
4. Registar numa atualização deste documento o nome do validador, a data e hora, a versão do guia e da aplicação, o paciente/dia/hora usados, o resultado de cada passo e se conseguiu concluir apenas com o guia.
5. Guardar evidência da marcação criada e da confirmação do validador, sem palavras-passe ou tokens. Se houver dúvidas ou erros no guia, corrigi-los e repetir os passos afetados antes de concluir a validação.

A verificação formal do Revisor e a auditoria são distintas da preparação técnica. Podem aproveitar a execução de um elemento que não seja o autor, desde que a execução real, os papéis e as evidências fiquem identificados; não se presume que já tenham ocorrido.

## 4. Estado dos critérios

| Critério da I055 | Estado e evidência |
|---|---|
| 1 — Uma funcionalidade, público-alvo e pré-requisitos | Preparado no guia: criar uma marcação como Rececionista |
| 2 — Instrução, resultado e captura em cada passo | Preparado: seis passos, seis capturas da versão identificada; PDF conferido visualmente |
| 3 — Execução apenas com o guia por quem não é o autor | Pendente de execução e registo real por terceiro |
| Revisão, auditoria e autorização de integração | Pendentes; não foi publicada review nem efetuado merge nesta preparação |

## Histórico

| Versão | Data | Alteração |
|---|---|---|
| v01 | 30/11/2026 | Guia, capturas e preparação técnica; regista explicitamente a validação independente ainda por realizar |
