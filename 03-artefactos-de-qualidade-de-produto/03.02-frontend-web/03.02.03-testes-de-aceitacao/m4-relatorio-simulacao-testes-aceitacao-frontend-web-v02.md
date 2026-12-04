# Relatório da simulação de aceitação do frontend web

| Campo | Valor |
|---|---|
| Projeto / Grupo | Gestão de Clínica Veterinária - LDS G08 |
| Issue | I135 - GitHub #123; PR #320 em rascunho |
| Versão / data | v02 - 04/12/2026 |
| Estado | Relatório para entrega e revisão, com limitações assumidas; aceitação global não demonstrada |
| Executor manual confirmado | Ivan Cristiano Silva Mendes |
| Registador humano | Não presente; nenhum colega foi confirmado como participante |
| Apoio técnico e documental | Codex: instruções, conferência de capturas, reprodução complementar e redação |
| Sessão | 04/12/2026, repartida entre madrugada e manhã; sem tempos exatos certificados por cenário |
| Navegador | Firefox no computador de Ivan; confirmado diretamente no teste 17 |
| Frontend observado | http://localhost:5173 |
| Backend local | http://localhost:5159; configuração inicial preparada por Codex, reiniciada posteriormente no ambiente do utilizador |
| Versão de referência técnica | fd7047b04fc9b92e4d1b34f0fe003024dc442c84, com 73 ST aprovados na preparação |
| Rastreabilidade da execução manual | Identidade da compilação e base efetivamente usadas após reinício não certificada para todos os blocos; ver D-06 |
| Revisão independente / auditoria | Não realizadas nesta preparação |

## 1. Resultado e alcance

Este relatório documenta uma **simulação, não uma homologação por um cliente real**. Ivan percorreu os 19 cenários com instruções na conversa e forneceu capturas. O AT-WEB-17 foi tentado, mas o trabalho previsto não foi concluído pela navegação disponível. Os resultados da tabela são propostas para revisão; os casos favoráveis não constituem validação independente nem aprovação do grupo.

A conclusão global é **aceitação não demonstrada**: existe um cenário proposto como Não aceite, as limitações são assumidas nesta entrega por decisão de Ivan e a sessão não cumpre o protocolo humano de executor/registador e independência da I134. A I135 pode produzir um relatório que conclua negativamente a simulação; isso não autoriza declarar a aplicação aceite ou ignorar as condições da DoD para fechar a tarefa.

A v01 mantém o registo histórico da preparação, anterior à sessão. As afirmações da v01 de que não havia AT executados correspondem a essa fase e são atualizadas por esta v02. A suite de 73 ST (73 aprovados, zero falhados/ignorados) pertence à preparação identificada na v01; não se confunde com estes testes manuais nem certifica automaticamente a compilação usada após o reinício do ambiente.

## 2. Fontes, método e participantes

Fontes: Issue #123; I134 v01, secções 5 a 7 e 15; Plano de Testes Web v01; I128 v02; API v04 (EP-033/EP-034); requisitos v03 (RF036); capturas de Ivan e declarações da conversa de 04/12/2026. A proposta de ajuste do AT-WEB-17 arquivada na v01 continua por revisão; não substitui a I134 vigente.

Ivan comunicou estar sozinho, com colegas sem eletricidade. Nenhuma execução foi atribuída a André, Gonçalo Dinis ou Gonçalo Ribeiro. Codex orientou os passos e conferiu evidências, mas não é um registador humano do grupo nem substitui um executor independente. Ivan implementou pelo menos autenticação e clínica segundo a I134; por isso não se declara cumprido CG-06 por executar sozinho todos os cenários.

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

- **AT-WEB-01:** Ivan confirmou os quatro perfis, menus, refresh normal e saída/voltar. Reportou perda de sessão com refreshes rápidos; reprodução técnica complementar terminou em /login. D-01.

- **AT-WEB-02:** Capturas de credenciais erradas e conta bloqueada; Ivan confirmou as duas tentativas.

- **AT-WEB-03:** Conta Auxiliar criada, Ativo e apoio Autorizado; alteração de telefone e entrada confirmadas pelo executor. A captura final é de Acesso negado numa página não identificada, com sessão e menu Preparação de consultas visíveis; não prova por si que a página de preparação foi aberta.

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

- **AT-WEB-17:** Pelo percurso normal do Firefox, a Carla só tem Preparação de consultas; seleção do Bobi não oferece ligação à ficha ou ao histórico clínico. Não foi possível concluir a leitura prevista. Rececionista sem área clínica confirmada. Autorização da API e acesso por URL direto não foram verificados nesta confirmação. D-02 e D-03.

- **AT-WEB-18:** Primeiro registo PV-ACEIT ficou sem intervalo, embora o executor tenha indicado ter escrito 365. Nova administração PV-ACEIT-DIAS mostra 365 dias e próxima prevista 04/12/2027. Desparasitante sem próxima data, data futura recusada e Rececionista sem ligação à vacinação documentados. Causa do primeiro resultado não determinada; não se declara correção de código. D-04.

- **AT-WEB-19:** Captura mostra cliente.joao recusado com a mensagem Os Clientes não têm acesso à aplicação web. Utilize a aplicação móvel.

## 4. Limitações conhecidas e decisões desta entrega

**Decisão de Ivan Cristiano Silva Mendes, responsável da I135 e líder do grupo, comunicada em 04/12/2026:** entregar o relatório com os resultados e limitações efetivamente observados, sem novas correções do produto ou repetições da sessão para esta entrega. **Não existe compromisso de correção futura, prazo, executor ou trabalho posterior atribuído.** Esta é a decisão comunicada pelo responsável; não se apresenta como revisão ou auditoria já realizadas.

O registo e a decisão dos desvios ficam associados à [Issue I135 #123](https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/123) e ao PR #320. Não são criadas tarefas futuras nesta atualização. As severidades abaixo são avaliações propostas para revisão; o tratamento nesta entrega já está decidido e não fica descrito como decisão pendente.

| ID | Desvio e severidade proposta | Decisão registada para esta entrega |
|---|---|---|
| D-01 | Perda de sessão com refreshes rápidos; média, funcional | Limitação conhecida nesta entrega. Sem correção ou repetição adicional planeada. Preservar a observação e a reprodução técnica; causa por determinar |
| D-02 | Ausência de caminho da preparação para histórico/ficha no perfil Auxiliar; alta, funcional | Limitação conhecida nesta entrega. AT-WEB-17 mantém-se Não aceite. Sem implementação adicional planeada; não afirmar que o percurso funciona nem concluir sobre acesso direto/API não testado |
| D-03 | I134 v01 pede notas/diagnóstico ao Auxiliar; implementação e I128 v02 usam leitura reduzida; alta, documental | Divergência documental registada nesta entrega. Não alterar retroativamente o guião executado nem ampliar permissões. Sem nova versão da I134 ou repetição planeada nesta entrega |
| D-04 | Primeira vacinação sem intervalo; nova tentativa com 365 dias correta; média, ocorrência por esclarecer | Preservar os dois registos e documentar o sucesso da segunda tentativa. Sem investigação adicional planeada; causa inicial não determinada e sem alegação de correção de código |
| D-05 | Dados adaptados, reposição da clínica declarada sem captura e cobertura incompleta de alguns passos; baixa, evidência/processo | Entregar o conjunto de evidências disponível com as lacunas identificadas. Sem novas capturas solicitadas nesta atualização; distinguir as declarações do executor do que está visível |
| D-06 | Protocolo humano e rastreabilidade após reinício não cumpridos/certificados; alta, processo | Entregar o relato da sessão efetiva: Ivan executou sozinho com apoio de Codex, sem registador humano. Não atribuir participação aos colegas nem inventar versão, ambiente, horários ou independência. Sem nova sessão planeada |

As decisões de manter limitações não alteram os resultados dos testes nem fazem cumprir critérios de aceitação que falharam. A data futura recusada no AT-WEB-18 e os acessos proibidos recusados são resultados esperados, não defeitos. A impossibilidade de editar uma administração já gravada não é, por si, falha deste cenário: a alteração RF056 está fora do âmbito da I118 e da I128 conforme as fontes existentes.

As limitações funcionais e a decisão de entrega estão também descritas no anexo `04-artefactos-tecnicos/04.19-releases-e-deployment/m4-limitacoes-conhecidas-web-i135-v01.md`. Este anexo não substitui nem declara aprovadas as Notas de Release finais do sistema.

## 5. Critérios globais da I134

| Critério | Conclusão nesta v02 |
|---|---|
| CG-01: 19 cenários na mesma versão identificada | Não demonstrado. Percurso dos 19 tentado; o 17 não concluído e a compilação/base após reinício não certificadas por bloco |
| CG-02: nenhum Não aceite | Não cumprido: AT-WEB-17 proposto como Não aceite |
| CG-03: desvios decididos/corrigidos ou assumidos nas release notes | Não demonstrado integralmente: decisões de manter limitações registadas na #123 e no anexo desta entrega; incorporação nas Notas de Release finais não certificada. Não há correção/repetição planeada e o cenário 17 continua Não aceite |
| CG-04: nenhum desvio impede concluir o trabalho | Não cumprido: ausência do percurso de leitura clínica do Auxiliar |
| CG-05: nenhum acesso indevido | Evidências favoráveis de restrição nos percursos observados; não equivale a certificar toda a matriz de acessos. Sem acesso indevido observado nesta sessão |
| CG-06: executor não implementou a funcionalidade | Não cumprido: único executor, com implementação própria em funcionalidades abrangidas; registador humano ausente |

Não há base para declarar a aplicação globalmente aceite. Uma conclusão negativa é um resultado legítimo da simulação; as decisões dos desvios estão registadas, mas a revisão, auditoria e conformidade com as regras aplicáveis não são declaradas concluídas por esta atualização.

## 6. Entrega documental e estado do processo

Esta v02 e as evidências são entregues no PR #320 com a conclusão negativa da simulação e as limitações conhecidas identificadas. A presente atualização não exige ao executor novas funcionalidades, correções, capturas ou repetição dos 19 cenários e não assume continuidade do projeto após a entrega.

A revisão e a auditoria previstas na Issue #123 mantêm-se etapas do processo do grupo; não foram substituídas pela conferência de Codex e não são declaradas realizadas. A reprodução de três cenários pelo Revisor, o relatório de revisão e a checklist de auditoria devem ser avaliados pelos responsáveis segundo as regras aplicáveis. Registar esta pendência não cria um compromisso de desenvolvimento futuro.

O PR mantém-se em rascunho até existir a decisão de revisão aplicável. A Issue não é automaticamente fechada por esta atualização e a aplicação não é apresentada como globalmente aceite. O relatório distingue a entrega dos resultados da simulação da aprovação do produto.

## 7. Arquivo e integridade

As capturas manuais e notas complementares estão em `m4-i135-evidencias-manuais-v02`, separadas das 73 capturas automáticas da preparação v01. Os nomes foram preservados. O inventário inclui hashes e tempos dos ficheiros; o manifesto SHA-256 permite verificar o conteúdo. A reprodução técnica de refresh é identificada separadamente dentro do AT-WEB-01.

As capturas de criação de contas mostram palavras-passe mascaradas. Não foram copiados o ficheiro local de acesso, segredos do backend, tokens ou a cópia de segurança da organização. O conteúdo é de demonstração. O relatório deve ser revisto por uma pessoa responsável antes da submissão académica.
