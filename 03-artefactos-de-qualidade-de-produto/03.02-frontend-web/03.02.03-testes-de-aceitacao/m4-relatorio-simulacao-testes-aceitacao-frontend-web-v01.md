# Relatório de preparação da simulação de aceitação do frontend web

| Campo | Valor |
|---|---|
| Projeto | Gestão de Clínica Veterinária - LDS G08 |
| Issue | I135 - GitHub #123 |
| Versão e data | v01 - 04/12/2026 |
| Estado | RASCUNHO: preparação técnica concluída; sessão manual por realizar |
| Responsável da I135 | Ivan Cristiano Silva Mendes |
| Método de verificação técnica | Testes automáticos de sistema no ambiente local |
| Participação humana confirmada | Ivan declarou estar disponível sozinho nesta conversa |
| Executor e registador da aceitação | Não constituídos; não houve sessão manual acompanhada |
| Versão frontend e backend | fd7047b04fc9b92e4d1b34f0fe003024dc442c84 |
| Janela da suite final | 2026-12-04T00:12:17.291Z a 2026-12-04T00:13:09+00:00 (UTC; Lisboa UTC+00 nesta data) |

## 1. Objetivo e conclusão

Preparar a I135 com um ambiente integrado e evidências reais, confrontando os 19 cenários AT-WEB da I134 com os testes de sistema relacionados. Este documento diz respeito a uma **simulação de aceitação, não a uma homologação por um cliente real**.

A verificação técnica final executou **73 testes de sistema: 73 aprovados, 0 falhados, 0 ignorados e 0 repetições**. A base isolada foi criada e os dados de demonstração passaram **28 verificações em 28**. Foram recolhidas 73 capturas finais dos testes.

**A simulação manual dos 19 AT-WEB não foi realizada. Não se declara a aplicação aceite nem a I135 concluída.** A I134, secções 6 e 15, prevê executor e registador e execução manual por uma pessoa que não implementou a funcionalidade. Os testes automáticos relacionados são evidência de preparação técnica e não substituem essa sessão. A disponibilidade de Ivan não demonstra que tenha executado qualquer cenário.

Há ainda uma divergência documental concreta no **AT-WEB-17**: a I134 v01 pede notas clínicas e diagnóstico para o Auxiliar, mas a versão testada omite esses campos. O ST-WEB-F004-07 confirma a omissão na API e no ecrã. O ajuste previsto na D-03 da I134 tem de ser revisto antes da sessão; ver D-04 deste relatório.

## 2. Fontes e âmbito

- Issue #123: https://github.com/LEI-LDS-2026-2027-G08/LEI-Grupo-de-LDS-UTPORTO/issues/123 . Define participantes, versão, resultados e evidências por cenário, desvios com Issue, severidade e decisão e conclusão global.
- I134 v01: `m4-especificacao-testes-aceitacao-frontend-web-v01.md`, secções 5 a 7 e 15. Os 19 cenários mantêm os critérios originais; a especificação não foi alterada.
- Plano de Testes do Frontend Web v01, secções 8.1 e 11; I128 v02 e automação I129, I130, I131 e I132.
- Guiões consultados no Ambiente de Trabalho: `LDS revisoes e audits/i135-preparacao/I135-guiao-e-registo-da-sessao.txt` e `I135-passo-a-passo/` (distribuição e quatro guiões individuais). São preparação, não registos de uma sessão ocorrida.
- Documentação da API v04 (EP-033 e EP-034), Requisitos v03 (RF036) e ST-WEB-F004-07: leitura reduzida do Auxiliar. Os documentos assinalam revisão/auditoria pendentes e remetem para a deliberação 5 da Sprint Review S07; a ata assinada referida não foi localizada na cópia local e a sua aprovação não foi certificada nesta preparação.
- I133: relatório já integrado em develop. Os resultados publicados nesse relatório pertencem à respetiva execução; a suite deste documento é uma execução nova e identificada separadamente.

Abrangidos: F001, F002, F003, F004, F006 e acesso web do Cliente (RNF003). F005, F007 e aceitação mobile ficam fora do âmbito.

## 3. Ambiente e preparação efetivamente realizada

| Elemento | Valor verificado |
|---|---|
| Sistema operativo | macOS 27.2.1, ambiente local do utilizador |
| SDK / Node / Playwright | .NET 10.0.100 / Node v24.22.3 / Playwright 1.64.1 |
| Navegador | Chromium, perfil Desktop Chrome, sem interface; pt-PT e Europe/Lisbon |
| Backend | ASP.NET Core em http://localhost:5159, compilado de fd7047b |
| Frontend | Vite em http://localhost:5173, código de fd7047b |
| Base isolada | ClinicaVeterinaria_I135_20261204, SQL Server no contentor local sql2025 |
| Migrações | Aplicadas pelo backend no arranque; base criada para esta preparação |
| Dados | I061 m3-v02: carga executada duas vezes e 28 verificações aprovadas |
| Contas | Contas fictícias de demonstração; palavras-passe temporárias apenas nesta base |
| Paralelismo | 2 workers na fase sistema; 1 na fase exclusiva; retries=0 |
| Recolha adicional | Configuração temporária para JSON e captura no fim de cada teste; sem traces |

A branch da I135 estava em 340da71 e foi avançada sem conflitos para develop em fd7047b. A execução preliminar dessa versão antiga teve 69 testes aprovados, mas não integra os totais finais. Depois da atualização, o backend foi recompilado e reiniciado e as duas fases foram repetidas com os 73 testes, incluindo a I131.

A base foi inicializada antes da execução preliminar; não foi novamente reposta entre a execução preliminar e a final. Os testes criam os próprios dados com sufixos e repõem a configuração da clínica. Antes da futura sessão formal deve voltar a ser preparada uma base limpa, como exige a secção 5 da I134.

As configurações e segredos locais foram lidos sem os copiar para o repositório. As credenciais de acesso ao ambiente preparado ficaram num ficheiro local restrito no Ambiente de Trabalho, fora das evidências e do controlo de versões. Nenhuma base preexistente foi reposta.

### 3.1. Comandos da verificação final

Na pasta src/frontend, com as variáveis E2E_SENHA_* definidas em memória e backend ativo:

```
E2E_GRUPO=sistema npx playwright test --config=.i135.playwright.config.ts --project=sistema --workers=2
E2E_GRUPO=sistema-exclusivo npx playwright test --config=.i135.playwright.config.ts --project=sistema-exclusivo --workers=2
```

A configuração realmente utilizada está arquivada em `m4-i135-evidencias-v01/configuracao-executada.ts.txt`. Importa a configuração de sistema existente e altera apenas a saída dos resultados, capturas e traces. A fase exclusiva restringe o paralelismo no próprio projeto e correu com 1 worker. O ficheiro temporário foi retirado da pasta do frontend após a recolha.

O sqlcmd instalado não aceita a opção -f do guião Bash original. A carga foi feita chamando diretamente os mesmos scripts SQL em UTF-8 sem essa opção; o resultado de verificação encontra-se arquivado. Não houve alteração dos scripts SQL nem do produto.

## 4. Participantes efetivos e separação dos papéis

Ivan confirmou ser o único elemento disponível para a sessão. André Filipe Moreira Mesquita, Gonçalo Dinis Magalhães Teixeira e Gonçalo Magalhães Ribeiro não foram confirmados como presentes. Não lhes é atribuída execução, registo, revisão ou auditoria.

Nesta fase foram preparados o ambiente, a execução dos testes automáticos e o rascunho do relatório. A verificação automática não constitui participação humana independente na simulação. Ivan é o responsável da I135 e a única pessoa que confirmou disponibilidade, sem execução manual observada.

A distribuição da I134 mantém-se como proposta, por confirmar. Antes da sessão, o grupo deve confirmar a implementação efetiva de cada funcionalidade e ajustar as atribuições sem perder a independência. Em particular, a I134 associa autenticação e clínica a Ivan; não basta atribuir-lhe todos os cenários.

## 5. Matriz dos 19 cenários

Em todas as linhas, **estado formal: não executado; resultado de aceitação não atribuído; executor e registador não constituídos; início e fim da sessão não existem**. Não se usa «Aceite», «Aceite com desvio» ou «Não aceite» para fingir uma execução inexistente.

A coluna técnica conta apenas os ST relacionados na secção 15 da I134. A relação é por requisitos partilhados e não prova, por si só, que todos os passos AT foram verificados, a usabilidade avaliada ou o resultado aceite por uma pessoa.

| AT-WEB | Situação | Preparação técnica | Evidência principal relacionada |
|---|---|---|---|
| AT-WEB-01 | Começar e terminar o dia de trabalho na aplicação | 6/6 ST aprovados; AT manual por executar | [ST-WEB-F001-01](m4-i135-evidencias-v01/capturas/ST-WEB-F001-01.png) |
| AT-WEB-02 | Impedir a entrada com dados errados ou com a conta bloqueada | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F001-02](m4-i135-evidencias-v01/capturas/ST-WEB-F001-02.png) |
| AT-WEB-03 | Admitir um novo Auxiliar Veterinário com autorização de apoio | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F001-06](m4-i135-evidencias-v01/capturas/ST-WEB-F001-06.png) |
| AT-WEB-04 | Bloquear a conta de um funcionário que saiu da clínica | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F001-02](m4-i135-evidencias-v01/capturas/ST-WEB-F001-02.png) |
| AT-WEB-05 | Registar um novo Cliente com acesso à aplicação móvel | 3/3 ST aprovados; AT manual por executar | [ST-WEB-F001-13](m4-i135-evidencias-v01/capturas/ST-WEB-F001-13.png) |
| AT-WEB-06 | Atualizar os contactos de um Cliente | 3/3 ST aprovados; AT manual por executar | [ST-WEB-F001-16](m4-i135-evidencias-v01/capturas/ST-WEB-F001-16.png) |
| AT-WEB-07 | Atualizar os dados e o horário da clínica | 6/6 ST aprovados; AT manual por executar | [ST-WEB-F001-19](m4-i135-evidencias-v01/capturas/ST-WEB-F001-19.png) |
| AT-WEB-08 | Registar o animal de um Cliente e encontrá-lo pelo tutor | 9/9 ST aprovados; AT manual por executar | [ST-WEB-F001-18](m4-i135-evidencias-v01/capturas/ST-WEB-F001-18.png) |
| AT-WEB-09 | Atualizar o peso de um paciente durante a consulta | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F002-04](m4-i135-evidencias-v01/capturas/ST-WEB-F002-04.png) |
| AT-WEB-10 | Marcar uma consulta numa vaga livre | 4/4 ST aprovados; AT manual por executar | [ST-WEB-F003-03](m4-i135-evidencias-v01/capturas/ST-WEB-F003-03.png) |
| AT-WEB-11 | Remarcar, confirmar e cancelar consultas | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F003-04](m4-i135-evidencias-v01/capturas/ST-WEB-F003-04.png) |
| AT-WEB-12 | Receber o animal no dia da consulta | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F003-05](m4-i135-evidencias-v01/capturas/ST-WEB-F003-05.png) |
| AT-WEB-13 | Ver as próprias consultas do dia | 3/3 ST aprovados; AT manual por executar | [ST-WEB-F003-05](m4-i135-evidencias-v01/capturas/ST-WEB-F003-05.png) |
| AT-WEB-14 | Preparar a consulta e deixar uma nota de apoio | 4/4 ST aprovados; AT manual por executar | [ST-WEB-F003-15](m4-i135-evidencias-v01/capturas/ST-WEB-F003-15.png) |
| AT-WEB-15 | Registar e corrigir o registo clínico de uma consulta | 4/4 ST aprovados; AT manual por executar | [ST-WEB-F004-01](m4-i135-evidencias-v01/capturas/ST-WEB-F004-01.png) |
| AT-WEB-16 | Consultar o histórico clínico de um paciente | 2/2 ST aprovados; AT manual por executar | [ST-WEB-F004-05](m4-i135-evidencias-v01/capturas/ST-WEB-F004-05.png) |
| AT-WEB-17 | Consultar só a informação clínica autorizada | 2/2 ST aprovados; divergência com I134 v01 (D-04) | [ST-WEB-F004-07](m4-i135-evidencias-v01/capturas/ST-WEB-F004-07.png) |
| AT-WEB-18 | Vacinar e desparasitar um animal e consultar o boletim | 5/5 ST aprovados; AT manual por executar | [ST-WEB-F006-01](m4-i135-evidencias-v01/capturas/ST-WEB-F006-01.png) |
| AT-WEB-19 | O Cliente usa a aplicação móvel, não a web | 1/1 ST aprovados; AT manual por executar | [ST-WEB-TRV-04](m4-i135-evidencias-v01/capturas/ST-WEB-TRV-04.png) |

### 5.1. Rastreabilidade completa

- **AT-WEB-01:** ST-WEB-F001-01, ST-WEB-F001-04, ST-WEB-F001-05, ST-WEB-TRV-03, ST-WEB-TRV-05, ST-WEB-TRV-06. Todos aprovados na execução final.
- **AT-WEB-02:** ST-WEB-F001-02, ST-WEB-F001-03, ST-WEB-F001-06, ST-WEB-F001-11, ST-WEB-F001-12. Todos aprovados na execução final.
- **AT-WEB-03:** ST-WEB-F001-06, ST-WEB-F001-07, ST-WEB-F001-08, ST-WEB-F001-09, ST-WEB-F001-10. Todos aprovados na execução final.
- **AT-WEB-04:** ST-WEB-F001-02, ST-WEB-F001-03, ST-WEB-F001-06, ST-WEB-F001-11, ST-WEB-F001-12. Todos aprovados na execução final.
- **AT-WEB-05:** ST-WEB-F001-13, ST-WEB-F001-14, ST-WEB-F001-15. Todos aprovados na execução final.
- **AT-WEB-06:** ST-WEB-F001-16, ST-WEB-F001-17, ST-WEB-F001-18. Todos aprovados na execução final.
- **AT-WEB-07:** ST-WEB-F001-19, ST-WEB-F001-20, ST-WEB-F001-21, ST-WEB-F003-01, ST-WEB-F003-02, ST-WEB-TRV-02. Todos aprovados na execução final.
- **AT-WEB-08:** ST-WEB-F001-18, ST-WEB-F002-01, ST-WEB-F002-02, ST-WEB-F002-03, ST-WEB-F002-04, ST-WEB-F002-05, ST-WEB-F002-08, ST-WEB-F002-09, ST-WEB-F002-10. Todos aprovados na execução final.
- **AT-WEB-09:** ST-WEB-F002-04, ST-WEB-F002-05, ST-WEB-F002-06, ST-WEB-F002-07, ST-WEB-F002-10. Todos aprovados na execução final.
- **AT-WEB-10:** ST-WEB-F003-03, ST-WEB-F003-04, ST-WEB-F003-05, ST-WEB-F003-06. Todos aprovados na execução final.
- **AT-WEB-11:** ST-WEB-F003-04, ST-WEB-F003-07, ST-WEB-F003-08, ST-WEB-F003-09, ST-WEB-F003-10. Todos aprovados na execução final.
- **AT-WEB-12:** ST-WEB-F003-05, ST-WEB-F003-11, ST-WEB-F003-12, ST-WEB-F003-13, ST-WEB-F003-14. Todos aprovados na execução final.
- **AT-WEB-13:** ST-WEB-F003-05, ST-WEB-F003-11, ST-WEB-F003-12. Todos aprovados na execução final.
- **AT-WEB-14:** ST-WEB-F003-15, ST-WEB-F003-16, ST-WEB-F003-17, ST-WEB-TRV-02. Todos aprovados na execução final.
- **AT-WEB-15:** ST-WEB-F004-01, ST-WEB-F004-02, ST-WEB-F004-03, ST-WEB-F004-04. Todos aprovados na execução final.
- **AT-WEB-16:** ST-WEB-F004-05, ST-WEB-F004-06. Todos aprovados na execução final.
- **AT-WEB-17:** ST-WEB-F004-07, ST-WEB-F004-08. Ambos aprovados para a leitura reduzida atual. O critério da I134 v01 que exige notas e diagnóstico não corresponde a esta regra; a captura mostra apenas tratamento e prescrição.
- **AT-WEB-18:** ST-WEB-F006-01, ST-WEB-F006-02, ST-WEB-F006-03, ST-WEB-F006-04, ST-WEB-F006-05. Todos aprovados na execução final.
- **AT-WEB-19:** ST-WEB-TRV-04. Todos aprovados na execução final.

## 6. Desvios, severidade e decisão

A suite final não apresentou falhas. Não foi identificado um defeito do produto nesta execução automática. Isto não certifica ausência de defeitos nem substitui os resultados da aceitação manual.

| ID | Esperado / observado | Severidade e tipo | Issue | Decisão e estado |
|---|---|---|---|---|
| D-01 | Sessão manual com executor independente e registador; só Ivan confirmou disponibilidade e não houve sessão manual | Alta, processo: impede concluir a aceitação | #123 | Manter I135 aberta; reunir participantes e executar os 19 AT. Bloqueio por resolver |
| D-02 | Executar sobre a versão integrada com I129 a I132; branch inicial ainda sem I131 | Média, preparação | #123 | Resolvido: atualização para fd7047b, reinício do backend e nova suite completa 73/73 |
| D-03 | Repor dados no início da futura sessão; base atual já contém dados das verificações automáticas | Média, preparação da sessão | #123 | Preparar nova base limpa antes dos AT; não reutilizar este estado como carga inicial formal |

Não há decisão de aceitar uma limitação funcional do produto ou de alterar as Notas de Versão com base nesta execução. D-01 e D-03 são ações do processo, não defeitos funcionais. Eventuais desvios observados na sessão terão de receber Issue própria ou referência concreta, severidade e decisão antes da conclusão.

### 6.1. D-04 - divergência do AT-WEB-17

**Severidade:** alta, especificação da aceitação. **Issue de acompanhamento:** #123; relacionada com a correção I125/#39 e defeito #281. **Estado:** por resolver documentalmente.

**Esperado pela I134 v01:** diagnóstico no histórico e notas clínicas e diagnóstico no detalhe do Auxiliar. **Observado:** sem coluna Diagnóstico no histórico; no detalhe apenas tratamentos e prescrições. O ST-WEB-F004-07 verifica também que as respostas não têm as propriedades notasClinicas e diagnostico. A captura arquivada confirma o ecrã reduzido.

**Decisão proposta:** confirmar a decisão funcional formal referida nos documentos, preparar a I134 v02 e submetê-la a revisão antes da simulação, conforme a própria D-03 da I134. A proposta de texto está em `m4-i135-evidencias-v01/AT-WEB-17-ajuste-proposto.md`. Não foi alterada a I134 aprovada nem se propõe revelar os campos clínicos na aplicação. A classificação de um AT executado só pode ser atribuída depois da sessão e com a especificação aplicável identificada.

## 7. Critérios globais da I134

| Critério | Avaliação nesta preparação | Fundamentação |
|---|---|---|
| CG-01: 19 AT na mesma versão | Não cumprido | Versão fixada, mas 0/19 AT formalmente executados |
| CG-02: nenhum AT Não aceite | Não avaliável | Não existem resultados formais; a ausência de resultados não equivale a cumprir |
| CG-03: decisão dos AT com desvio | Não aplicável nesta fase | Não há AT executados e classificados; reavaliar após a sessão |
| CG-04: nenhum desvio impede concluir o cenário | Não avaliável na aceitação | Suite técnica aprovada; falta a observação manual dos percursos |
| CG-05: permissões respeitadas | Evidência técnica favorável; aceitação não avaliada | ST de perfis e acesso aprovados; falta confirmação durante os AT |
| CG-06: executor não implementou | Não cumprido | Não foi constituída nem confirmada a distribuição efetiva da sessão |

**Conclusão global: aceitação não demonstrada.** A I135 mantém-se em preparação, sem autorização de fecho ou merge como trabalho concluído. A aprovação dos 73 ST satisfaz a verificação técnica local de entrada sobre esta versão, mas não demonstra a aprovação documental da I134 nem os restantes requisitos humanos e processuais.

## 8. Passos concretos para concluir a I135

1. Confirmar a aprovação da I134 e a decisão funcional da leitura reduzida do Auxiliar. Resolver D-04 por revisão da especificação antes da sessão, como previsto na D-03 da I134; o ajuste deve ter fundamento na regra funcional confirmada.
2. Confirmar executor e registador reais por cenário e independência face à implementação efetiva. A especificação prevê os quatro elementos; qualquer adaptação deve ter fundamento registado pelo grupo.
3. Preparar nova base isolada limpa com a mesma versão candidata e dados I061 verificados. Se o produto mudar, registar o novo commit e repetir os testes de entrada.
4. Executar manualmente os 19 guiões. Registar data, início/fim, executor, registador, observações de cada ponto, resultado e capturas ou gravações da própria execução.
5. Criar e decidir os desvios funcionais observados. Corrigir e repetir ou assumir limitações conhecidas apenas quando compatíveis com CG-02 a CG-05 e com as Notas de Versão.
6. Atualizar este relatório com os resultados reais e reavaliar CG-01 a CG-06. Substituir o estado de rascunho apenas quando sustentado pelos registos.
7. O Revisor deve reproduzir três cenários e elaborar a revisão; depois realiza-se a auditoria prevista na issue. Estes atos ainda não ocorreram nesta preparação.

## 9. Conservação e limites das evidências

A pasta `m4-i135-evidencias-v01` contém os dois JSON de resultados, CSV de 73 linhas, consola final, verificação dos dados, configuração temporária utilizada, 73 capturas e manifesto SHA-256. Os caminhos dos anexos dos JSON foram normalizados para o arquivo; os estados e tempos não foram alterados.

Cada captura mostra o estado final de um teste de sistema. Não documenta necessariamente todos os seus passos e não é uma captura de execução manual AT. Não foram guardados traces para evitar incluir sessões e credenciais. Os testes transversais de rede podem interromper pedidos deliberadamente conforme a automação já existente; esses testes não são prova de uma indisponibilidade espontânea do backend.

As evidências preliminares da versão antiga não foram incluídas neste arquivo final. O produto e os testes versionados existentes não foram alterados para obter estes resultados. O relatório e as evidências são um rascunho revisto tecnicamente nesta preparação; a revisão independente e a auditoria da I135 continuam pendentes.
