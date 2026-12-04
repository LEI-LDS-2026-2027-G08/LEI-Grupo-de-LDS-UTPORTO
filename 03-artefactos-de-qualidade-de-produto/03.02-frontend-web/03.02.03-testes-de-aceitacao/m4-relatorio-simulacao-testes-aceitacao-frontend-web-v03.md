# Relatório da simulação de aceitação do frontend web

| Campo | Valor |
|---|---|
| Projeto / Grupo | Gestão de Clínica Veterinária - LDS G08 |
| Issue | I135 - GitHub #123; PR #320 |
| Versão / data | v03 - 04/12/2026 |
| Estado | Correções à revisão de 5da17dd; versão para assinatura e nova verificação; aceitação global não demonstrada |
| Executor manual confirmado | Ivan Cristiano Silva Mendes |
| Registador humano | Não presente; nenhum colega foi confirmado como participante |
| Sessão | 04/12/2026, repartida entre madrugada e manhã; sem tempos exatos certificados por cenário |
| Navegador | Firefox no computador de Ivan; confirmado diretamente no teste 17 |
| Frontend observado | http://localhost:5173 |
| Backend local | http://localhost:5159; configuração inicial de testes, reiniciada posteriormente no ambiente do executor |
| Versão de referência técnica | fd7047b04fc9b92e4d1b34f0fe003024dc442c84, com 73 ST aprovados na preparação |
| Rastreabilidade da execução manual | Identidade da compilação e base efetivamente usadas após reinício não certificada para todos os blocos; ver D-06 |
| Revisão independente / auditoria | Pedido de alterações de Gonçalo Magalhães Ribeiro publicado no PR #320; nova verificação e auditoria por concluir |

## Histórico de versões

| Versão | Data | Alterações |
|---|---|---|
| v01 | 04/12/2026 | Preparação técnica, anterior à sessão manual |
| v02 | 04/12/2026 | Resultados da sessão manual e decisão de entrega com limitações; versão revista em 5da17dd |
| v03 | 04/12/2026 | Issues próprias D-01 a D-07; destino I056; D-07 e reprodução do Revisor; retirada de justificação não confirmada; distinção dos navegadores e métodos. Sem alteração do produto ou das capturas |

## 1. Resultado e alcance

Este relatório documenta uma **simulação, não uma homologação por um cliente real**. Ivan percorreu os 19 cenários com instruções na conversa e forneceu capturas. O AT-WEB-17 foi tentado, mas o trabalho previsto não foi concluído pela navegação disponível. Os resultados da tabela são propostas para revisão; os casos favoráveis não constituem validação independente nem aprovação do grupo.

A conclusão global é **aceitação não demonstrada**: existe um cenário proposto como Não aceite, as limitações são assumidas nesta entrega por decisão de Ivan e a sessão não cumpre o protocolo humano de executor/registador e independência da I134. A I135 pode produzir um relatório que conclua negativamente a simulação; isso não autoriza declarar a aplicação aceite ou ignorar as condições da DoD para fechar a tarefa.

A v01 mantém o registo histórico da preparação, anterior à sessão. As afirmações da v01 de que não havia AT executados correspondem a essa fase e foram atualizadas pela v02. A presente v03 preserva os resultados da sessão e acrescenta a reprodução independente do Revisor, sem a confundir com a execução do Executor. A suite de 73 ST (73 aprovados, zero falhados/ignorados) pertence à preparação identificada na v01; não se confunde com estes testes manuais nem certifica automaticamente a compilação usada após o reinício do ambiente.

## 2. Fontes, método e participantes

Fontes: Issue #123; I134 v01, secções 5 a 7 e 15; Plano de Testes Web v01; I128 v02; API v04 (EP-033/EP-034); requisitos v03 (RF036); capturas de Ivan e declarações da conversa de 04/12/2026. A proposta de ajuste do AT-WEB-17 arquivada na v01 continua por revisão; não substitui a I134 vigente. É também fonte desta v03 o pedido de alterações publicado por Gonçalo Magalhães Ribeiro no PR #320, em 04/12/2026, sobre o commit 5da17dd.

A sessão foi executada apenas por Ivan, sem registador humano nem outros executores independentes. Não se atribuem aos restantes elementos circunstâncias pessoais ou motivos para a ausência. Nenhuma execução da sessão foi atribuída a André, Gonçalo Dinis ou Gonçalo Ribeiro. A sessão foi guiada e não contou com um registador humano do grupo. Ivan implementou pelo menos autenticação e clínica segundo a I134; por isso não se declara cumprido CG-06 por executar sozinho todos os cenários.

As capturas demonstram os estados visíveis; uma declaração de conclusão do executor não transforma em observado um passo sem imagem. A distinção está registada por cenário. Não se inventaram horas de início/fim: os metadados dos ficheiros foram inventariados apenas como metadados. O fuso de referência é Europe/Lisbon (UTC+00 nesta data).

O ambiente inicialmente preparado tinha base isolada e dados I061 verificados. Durante a sessão o utilizador comunicou perda de acesso, retomou com credenciais próprias e posteriormente foi observado novo processo backend. Não se repôs a base durante essa mudança e não foi capturada a configuração efetiva após o reinício. A existência de alterações de demonstração anteriores visíveis nas capturas reforça a necessidade de confirmar a base, não de assumir que era a base limpa inicialmente preparada.

## 3. Resultados por cenário

Aceite (proposto) significa resultado favorável reportado pelo executor e suportado pelas evidências descritas, sujeito à revisão. Aceite com desvio significa que o percurso foi realizado com uma diferença; as decisões desta entrega estão registadas na secção 4. Não aceite significa que o trabalho previsto não ficou concluído. As limitações do protocolo aplicam-se a todos os cenários, independentemente do resultado funcional.

| Cenário | Resultado proposto | Evidências |
|---|---|---|
| AT-WEB-01 | Aceite com desvio | 11 captura na pasta AT-WEB-01 |
| AT-WEB-02 | Aceite (proposto) | 2 capturas na pasta AT-WEB-02 |
| AT-WEB-03 | Aceite (proposto) | 5 capturas na pasta AT-WEB-03 |
| AT-WEB-04 | Aceite (proposto) | 3 capturas na pasta AT-WEB-04 |
| AT-WEB-05 | Aceite (proposto) | 3 capturas na pasta AT-WEB-05 |
| AT-WEB-06 | Aceite (proposto) | 3 capturas na pasta AT-WEB-06 |
| AT-WEB-07 | Aceite (proposto) | 5 capturas na pasta AT-WEB-07 |
| AT-WEB-08 | Aceite (proposto) | 4 capturas na pasta AT-WEB-08 |
| AT-WEB-09 | Aceite (proposto) | 2 capturas na pasta AT-WEB-09 |
| AT-WEB-10 | Aceite com desvio | 4 capturas na pasta AT-WEB-10 |
| AT-WEB-11 | Aceite (proposto) | 6 capturas na pasta AT-WEB-11 |
| AT-WEB-12 | Aceite (proposto) | 6 capturas na pasta AT-WEB-12 |
| AT-WEB-13 | Aceite (proposto) | 10 capturas na pasta AT-WEB-13 |
| AT-WEB-14 | Aceite (proposto) | 4 capturas na pasta AT-WEB-14 |
| AT-WEB-15 | Aceite (proposto) | 4 capturas na pasta AT-WEB-15 |
| AT-WEB-16 | Aceite (proposto) | 1 captura na pasta AT-WEB-16 |
| AT-WEB-17 | Não aceite | 2 capturas na pasta AT-WEB-17 |
| AT-WEB-18 | Aceite com desvio | 5 capturas na pasta AT-WEB-18 |
| AT-WEB-19 | Aceite (proposto) | 1 captura na pasta AT-WEB-19 |

### 3.1. Observações e limites por cenário

- **AT-WEB-01:** Ivan confirmou os quatro perfis, menus, recarregamento normal e saída/voltar no Firefox. Reportou perda de sessão com recarregamentos rápidos (D-01). Uma execução técnica automática de 17 recarregamentos em Chromium/Playwright terminou em /login; não foi uma execução manual do Executor nem do Revisor. O Revisor não reproduziu D-01 no Chrome, mas confirmou outro desvio, D-07: destino do utilizador anterior e página Acesso negado após troca de perfil. Mantém-se Aceite com desvio, com as ocorrências distinguidas.

- **AT-WEB-02:** Capturas de credenciais erradas e conta bloqueada; Ivan confirmou as duas tentativas.

- **AT-WEB-03:** Conta Auxiliar criada, Ativo e apoio Autorizado; alteração de telefone e entrada confirmadas pelo executor. A captura final mostra Acesso negado com sessão e menu Preparação de consultas visíveis. É compatível com o redirecionamento D-07 reproduzido pelo Revisor, mas a rota de origem dessa captura não foi registada; não se afirma que tenha a mesma causa com certeza. A imagem não demonstra, por si, abertura da preparação.

- **AT-WEB-04:** Executor confirmou o percurso de bloqueio; capturas incluem motivo, conta bloqueada e recusa de entrada.

- **AT-WEB-05:** Cliente e conta criados, Ativo, sem animais e pesquisa. A validação capturada é de NIF inválido, não do formulário vazio; este passo só está confirmado pela declaração de execução. Morada preenchida na criação, em diferença aos dados propostos.

- **AT-WEB-06:** Executor confirmou alteração e persistência de telefone/morada; capturas antes, durante e depois.

- **AT-WEB-07:** Sobreposição recusada e configuração de 45 minutos/domingo guardada nas capturas. Reposição para 30 minutos/domingo encerrado posteriormente declarada por Ivan; não há captura específica da reposição no conjunto recebido. D-05.

- **AT-WEB-08:** Rex criado para o Cliente de teste, Cão/Labrador/Macho, 01/01/2023, 10,5 kg. Capturas da criação, ficha e associação. Pesquisa por proprietário confirmada na conversa.

- **AT-WEB-09:** Peso zero recusado e peso 11,2 kg guardado. Executor confirmou persistência depois de recarregar.

- **AT-WEB-10:** Consulta da Ana criada para 07/12 às 10:30, Pendente, visível na agenda. Motivo efetivo Desparasitação e outras vacinas, diferente de Consulta de rotina; criada com 45 minutos antes da reposição da clínica. Diferença de dados D-05, sem demonstração de defeito do produto.

- **AT-WEB-11:** Primeira consulta remarcada para 07/12 às 11:30 e Confirmada; segunda consulta de 08/12 às 12:00 Cancelada conforme declaração e capturas. Ações de marcação Pendente capturadas.

- **AT-WEB-12:** Chegada registada às 02:18 de 04/12 para a consulta Confirmada de 07/12. Criada marcação Pendente para verificar ausência da ação. O guião permite escolher o dia da marcação; a simulação não ocorreu no dia real da consulta. Não se conclui uma restrição de data não especificada.

- **AT-WEB-13:** Rececionista criou consulta do Bruno e explorou filtros. Captura adicional como Ana mostra apenas as suas consultas de 07/12, sem Nova marcação; detalhe da consulta sem gestão de agenda e com ligação à ficha. Abertura da ficha confirmada pelo executor.

- **AT-WEB-14:** Nota da Carla guardada com autora e data/hora (04/12, 02:37); Diogo sem autorização, com mensagem explícita; leitura pela Rececionista e estado Confirmada documentados.

- **AT-WEB-15:** Registo clínico criado; segunda prescrição sem dose/frequência recusada. Diagnóstico corrigido para Otite externa bilateral, com atualização às 02:43. Captura e declaração do executor suportam persistência; conferir no ato de revisão.

- **AT-WEB-16:** Uma captura mostra simultaneamente histórico e detalhe do Bobi de 14/10/2026, como Ana, com Otite externa e Limpeza auricular com solução fisiológica. Só existe uma linha no histórico mostrado; não demonstra ordenação entre múltiplos registos.

- **AT-WEB-17:** Pelo percurso normal do Firefox, a Carla só tem Preparação de consultas; seleção do Bobi não oferece ligação à ficha ou ao histórico clínico. Não foi possível concluir a leitura prevista. Rececionista sem área clínica confirmada. Na reprodução independente, o Revisor abriu /pacientes/1 por endereço direto como Auxiliar, depois o histórico e o registo em leitura, com tratamentos/prescrições e sem opções de alteração, notas ou diagnóstico. A lacuna D-02 é o caminho da Preparação de consultas para esses ecrãs; não é ausência geral de autorização. A comparação com a I134 v01 mantém D-03. O AT-WEB-17 continua Não aceite.

- **AT-WEB-18:** Primeiro registo PV-ACEIT ficou sem intervalo, embora o executor tenha indicado ter escrito 365. Nova administração PV-ACEIT-DIAS mostra 365 dias e próxima prevista 04/12/2027. Desparasitante sem próxima data, data futura recusada e Rececionista sem ligação à vacinação documentados. Causa do primeiro resultado não determinada; não se declara correção de código. Na reprodução do Revisor em Chrome/284ec16, D-04 não se reproduziu: intervalo correto logo na primeira vacina e AT-WEB-18 Aceite nessa execução. O resultado original do Executor permanece Aceite com desvio (D-04), sem apagar a ocorrência.

- **AT-WEB-19:** Captura mostra cliente.joao recusado com a mensagem Os Clientes não têm acesso à aplicação web. Utilize a aplicação móvel.

## 4. Limitações conhecidas e decisões desta entrega

Decisão comunicada por Ivan Cristiano Silva Mendes em 04/12/2026: entregar os resultados com as limitações conhecidas, sem novas correções do produto ou repetições da sessão para esta entrega, e sem compromisso de implementação futura. A decisão não substitui revisão ou auditoria. As Issues abaixo registam as ocorrências, severidades e decisões; não atribuem prazos, pontos ou executores de desenvolvimento.

**Destino obrigatório das limitações assumidas:** [I056 - Notas de Release finais, #137](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/137), no ficheiro previsto `04-artefactos-tecnicos/04.19-releases-e-deployment/m4-notas-release-v02.md`. Cada linha inclui esse encaminhamento. O anexo `m4-limitacoes-conhecidas-web-i135-v02.md` é a fonte de integração, com os números das Issues e texto de síntese. O encaminhamento está efetuado documentalmente; a presença nas Notas finais deve ser confirmada pela I056 e pela auditoria, sem a presumir concluída nesta v03.

| ID | Issue própria | Desvio e severidade | Decisão e destino nas Notas finais |
|---|---|---|---|
| D-01 | [#321](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/321) | Perda de sessão com recarregamentos rápidos; média, ocorrência funcional | Limitação/ocorrência conhecida, sem correção nesta entrega. Causa por determinar; não reproduzida no Chrome do Revisor. I056 #137: registar contexto, métodos e diferença de reprodução. |
| D-02 | [#322](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/322) | Caminho para histórico clínico em falta no Auxiliar; alta, navegação | Limitação conhecida. O acesso direto funciona segundo o Revisor; falta navegação a partir da preparação. AT-WEB-17 Não aceite. I056 #137: indicar o percurso indisponível e a existência de acesso direto. |
| D-03 | [#323](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/323) | Guião AT-WEB-17 diverge da leitura reduzida; alta, documental | Divergência documentada; sem alteração retroativa do guião ou ampliação de permissões. I056 #137: identificar restrições e diferença para a I134 v01. |
| D-04 | [#324](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/324) | Primeira vacinação sem intervalo; média, ocorrência por esclarecer | Preservar ambos os registos e a repetição independente correta; não reproduzida pelo Revisor. I056 #137: ocorrência de causa indeterminada, sem declarar defeito ou correção confirmados. |
| D-05 | [#325](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/325) | Dados adaptados e lacunas de capturas; baixa, evidência/processo | Entregar o conjunto disponível e discriminar as lacunas. I056 #137: nota sobre o alcance das evidências de aceitação, sem apresentar estas lacunas como defeito funcional. |
| D-06 | [#326](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/326) | Sessão individual e rastreabilidade após reinício; alta, processo | Descrever a sessão efetiva e os limites de CG-01/CG-06, sem justificar a ausência dos colegas. I056 #137: indicar o alcance da validação de aceitação, sem certificação indevida. |
| D-07 | [#327](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/327) | Destino após início de sessão de outro perfil; baixa, usabilidade | Limitação conhecida, sem correção nesta entrega; não houve acesso indevido. AT-WEB-01 Aceite com desvio. I056 #137: registar possibilidade de Acesso negado após mudança de perfil e necessidade de escolher uma opção permitida do menu. |

A data futura recusada no AT-WEB-18 e os acessos proibidos recusados são resultados esperados, não defeitos. A impossibilidade de editar uma administração já gravada não é, por si, falha deste cenário: RF056 está fora do âmbito da I118 e da I128 segundo as fontes existentes. Nenhuma das decisões acima converte o AT-WEB-17 em Aceite nem elimina as limitações do protocolo.

### 4.1. Reprodução independente comunicada pelo Revisor

**Revisor:** Gonçalo Magalhães Ribeiro. **Data e horário:** 04/12/2026, 11:57-12:51. **Ambiente:** Windows 11 e Chrome, backend localhost:5159, frontend localhost:5173, base ClinicaVeterinaria_E2E reposta, dados de demonstração com 28/28 verificações aprovadas às 11:54:41. **Commit:** develop em 284ec16. Foi confirmada por comparação Git a ausência de alterações em src/frontend/src e src/backend entre fd7047b e 284ec16.

O navegador do Executor foi **Firefox**. **Chrome** foi usado pelo Revisor. A reprodução técnica complementar inicial de D-01 foi uma execução automática em **Chromium/Playwright**, com 17 recarregamentos e sem intervenção manual do Executor/Revisor nesses recarregamentos. Estes três contextos não são intercambiáveis; os testes de sistema aprovados na preparação constituem ainda uma execução separada.

| Cenário | Execução do Executor | Reprodução do Revisor |
|---|---|---|
| AT-WEB-01 | Aceite com desvio; D-01 reportado no Firefox e reprodução automática complementar em Chromium | Aceite com desvio por D-07. D-01 não se reproduziu com 5 F5 a um por segundo e 10 F5 seguidos, feitos manualmente no Chrome. Página Acesso negado observada nas trocas admin → rececao, vet.ana → aux.carla, aux.carla → vet.ana e vet.ana → rececao; sem acesso indevido |
| AT-WEB-17 | Não aceite: não encontrou caminho da preparação para histórico | Não aceite confirmado. /pacientes/1 e histórico funcionam por endereço direto para a Auxiliar, só em leitura; sem notas/diagnóstico e sem criação/alteração. A Rececionista não tem área clínica |
| AT-WEB-18 | Aceite com desvio; primeira vacina sem intervalo, nova administração correta | Aceite; D-04 não se reproduziu. Vacina com 365 dias e próxima dose 04/12/2027; desparasitante sem intervalo, data futura recusada e Rececionista sem Vacinação. O Revisor comunicou ter corrigido uma seleção inicial do Tipo no desparasitante antes de confirmar o percurso |

Estes resultados são atribuídos ao Revisor e à sua comunicação no PR #320; não se afirma ter repetido essa execução localmente. As capturas e o relatório de revisão assinado pertencem à entrega do Revisor. Nesta correção não foram inventadas nem copiadas imagens que ainda não estavam disponíveis no PR. A causa de D-01 e D-04 continua por determinar; não reproduzir uma ocorrência não apaga a observação inicial nem confirma um defeito em todos os navegadores.

## 5. Critérios globais da I134

| Critério | Conclusão nesta v03 |
|---|---|
| CG-01: 19 cenários na mesma versão identificada | Não demonstrado. Percurso dos 19 tentado; o 17 não concluído e a compilação/base após reinício não certificadas por bloco |
| CG-02: nenhum Não aceite | Não cumprido: AT-WEB-17 proposto como Não aceite |
| CG-03: desvios decididos/corrigidos ou assumidos nas notas de versão | Encaminhamento documentado: Issues #321 a #327, decisões e fonte para I056 #137/m4-notas-release-v02.md. Inclusão efetiva nas Notas finais ainda por confirmar pela I056/auditoria. AT-WEB-17 continua Não aceite |
| CG-04: nenhum desvio impede concluir o trabalho | Não cumprido: ausência do percurso de leitura clínica do Auxiliar |
| CG-05: nenhum acesso indevido | Evidências favoráveis de restrição nos percursos observados; não equivale a certificar toda a matriz de acessos. Sem acesso indevido observado nesta sessão |
| CG-06: executor não implementou a funcionalidade | Não cumprido: único executor, com implementação própria em funcionalidades abrangidas; registador humano ausente |

Não há base para declarar a aplicação globalmente aceite. Uma conclusão negativa é um resultado legítimo da simulação; as decisões dos desvios estão registadas, mas a revisão, auditoria e conformidade com as regras aplicáveis não são declaradas concluídas por esta atualização.

## 6. Entrega documental e estado do processo

Esta v03 e as evidências são apresentadas no PR #320 com a conclusão negativa da simulação e as limitações conhecidas identificadas. A presente atualização não exige ao executor novas funcionalidades, correções, capturas ou repetição dos 19 cenários e não assume continuidade do projeto após a entrega.

O Revisor já comunicou a reprodução de três cenários e pediu alterações sobre 5da17dd. A presente v03 responde aos pontos documentais D1-D4 e às melhorias M1-M2; não equivale à autorização da nova versão. O relatório final de revisão assinado, a nova verificação e a lista de verificação de auditoria continuam a cargo dos responsáveis. A assinatura do PDF desta versão pelo Executor é uma etapa de entrega; não deve ser apresentada como concluída antes de existir assinatura verificável no ficheiro.

O PR já se encontra fora de rascunho. A nova versão será apresentada para nova verificação do mesmo Revisor; a integração continua sujeita à autorização do Auditor. A Issue não é automaticamente fechada por esta atualização e a aplicação não é apresentada como globalmente aceite. O relatório distingue a entrega dos resultados da simulação da aprovação do produto.

## 7. Conservação e integridade das evidências

As capturas manuais e notas complementares estão em `m4-i135-evidencias-manuais-v02`, separadas das 73 capturas automáticas da preparação v01. Os nomes foram preservados. O inventário inclui hashes e tempos dos ficheiros; o manifesto SHA-256 permite verificar o conteúdo. A reprodução técnica dos recarregamentos é identificada separadamente dentro do AT-WEB-01.

As capturas de criação de contas mostram palavras-passe mascaradas. Não foram copiados o ficheiro local de acesso, segredos do backend, tokens ou a cópia de segurança da organização. O conteúdo é de demonstração. Os conjuntos de evidências v01/v02 e respetivos manifestos foram preservados nesta correção. A revisão não altera capturas nem reatribui execuções. O registo de correções v03 distingue correções documentais de assinatura e aprovações ainda pendentes.
