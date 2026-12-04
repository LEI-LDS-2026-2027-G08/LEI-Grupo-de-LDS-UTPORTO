# Notas de Release do Sistema Completo — m4

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Notas de Release finais do sistema (backend/API, base de dados, frontend web e aplicação Android) |
| Ficheiro | `m4-notas-release-v02.md` |
| Versão do documento | v02 |
| Milestone | m4 |
| Issue | I056 — Elaborar as Notas de Release finais do sistema (GitHub #137; Sprint 08) |
| Executor | Gonçalo Dinis Magalhães Teixeira |
| Revisor | Ivan Cristiano Silva Mendes |
| Auditor | André Filipe Moreira Mesquita |
| Pasta | `/projeto/04-artefactos-tecnicos/04.19-releases-e-deployment` |

## Histórico de versões

| Versão | Data | Autor | Descrição |
|---|---|---|---|
| v01 | 2026-11-04 | Ivan Cristiano Silva Mendes | Notas de release do backend da m3 (I039), sobre `develop` em `df5b5f2`. Ficheiro `m3-notas-release-v01.md`, que se mantém nesta pasta. |
| v02 | 2026-12-04 | Gonçalo Dinis Magalhães Teixeira | Notas finais do sistema completo (I056): versão e commit de cada componente, funcionalidades entregues e não entregues, correções do backend face à m3, resultados de testes e de qualidade, limitações conhecidas, compatibilidade, instalação e atualização. |

---

## 1. Identificação da versão

| Componente | Versão | Commit e origem |
|---|---|---|
| Backend/API | **m4** (segunda versão; a m3 foi a primeira) | `b2a01e765705c49a01d29509fb3ab1bcf06abf52` em `main` (2026-12-02 21:08 UTC, «Integracao final main (#313)»), publicado no ambiente público |
| Base de dados | Esquema com as migrações até `20261113092251_ObservacaoEMotivoBloqueio` | Mesmo commit; script idempotente em `04.13-scripts-de-base-de-dados/m4-v03` |
| Frontend web | **m4** (primeira versão) — `package.json` sem número de versão próprio (`0.0.0`) | Mesmo commit (`src/frontend`) |
| Aplicação Android | **1.0** (`versionName` 1.0, `versionCode` 1), `pt.ipp.estg.g08.clinica` (primeira versão) | Mesmo commit (`src/frontend-mobile`) |

`develop` em `fd7047b` (2026-12-03, integração da I139) tem o mesmo conteúdo de `src` que `main` em `b2a01e7`, ignorando os fins de linha (`git diff --ignore-cr-at-eol --stat b2a01e7 fd7047b -- src` sem diferenças): as integrações seguintes só acrescentam documentação e um ajuste de formatação num teste do backend (`392a40b`), que em `main` já tinha sido feito. Estas notas descrevem esse código. A versão entregue na m4 é a que o grupo promover para `main` com a etiqueta `m4`; se o código mudar antes disso, esta secção é atualizada.

| Elemento | Valor |
|---|---|
| Execuções de referência (`main`, `b2a01e7`) | Backend CI #555 (etapas 1 a 7 na tentativa #1; entrega na tentativa #5), Frontend web — CI #23 e Mobile — CI #51, todas com sucesso (evidências da I053) |
| API pública (Swagger em `/swagger`) | https://clinica-g08-api-ehf2bfe5fweuaner.spaincentral-01.azurewebsites.net |
| Frontend web público | https://white-tree-0e6639710.8.azurestaticapps.net |
| Aplicação Android | APK de debug compilado para a API pública (Guia de Deployment, P5); disponibilizado com a submissão da m4 (README final, I146) |
| Contrato da API | Documentação da API v04 (`04.11-documentacao-de-api/m4-documentacao-api-v04.md`): 38 endpoints (EP-001 a EP-034, EP-042 a EP-044 e EP-052) |
| Requisitos e rastreabilidade | Especificação de Requisitos v03 e RTM v03 (I051) |
| Âmbito | Declaração de Âmbito v05 |

**Dependências (Backlog de Projeto v06):**

| Dependência | Uso nestas notas |
|---|---|
| I039 — Notas de Release do backend (v01) | Base da v02 e da comparação com a m3 (secção 4) |
| I051 — RTM final | Estado dos requisitos (secções 2, 3 e 6) |
| I133 — Resultados dos testes de sistema do frontend web | Secção 6 |
| I139 — Resultados dos testes de sistema do frontend mobile | Secção 6 |
| I135 — Simulação da aceitação do frontend web (relatório v03, PR #320) | Secções 6 e 7: o relatório encaminha para estas notas as limitações D-01 a D-07 (Issues #321 a #327) |

## 2. Funcionalidades entregues

Os 41 requisitos funcionais e os 6 requisitos não funcionais em âmbito estão implementados nos componentes aplicáveis. Na RTM v03, 40 RF e os 6 RNF estão «5 - Verificado»; o **RF036** está «6 - Não conforme», porque o Auxiliar Veterinário não tem caminho na interface web para a leitura clínica autorizada (LW-02, secção 7), embora essa leitura funcione por endereço direto e passe nos testes de sistema.

| Funcionalidade | Requisitos | Backend (API v04) | Frontend web (perfis internos) | Aplicação Android (Cliente) |
|---|---|---|---|---|
| F001 — Autenticação e controlo de acessos | RF001–RF013 | EP-001 a EP-014 | Início e fim de sessão, sessão protegida por perfil; funcionários (criar, atualizar, perfil, autorização de apoio, bloquear); Clientes (registar, pesquisar, atualizar); dados, configurações e horário da clínica | Início e fim de sessão, sessão guardada cifrada, recusa de contas de funcionários (RF001–RF005) |
| F002 — Gestão de pacientes | RF014–RF018 | EP-015 a EP-020 | Registar, pesquisar por proprietário, consultar e atualizar a ficha administrativa; ficha só em leitura para o Auxiliar | «Os meus animais» e detalhe de cada animal (RF018) |
| F003 — Agendamento de consultas | RF019–RF029 | EP-021 a EP-030 | Horário de funcionamento; disponibilidade; criar, alterar, confirmar e cancelar marcações; agenda; chegada; preparação da consulta e notas de apoio | Próximas Consultas e histórico administrativo, só em leitura (RF028, RF029) |
| F004 — Registo clínico e tratamentos | RF030–RF036 | EP-031 a EP-034 | Registo e atualização de notas, diagnóstico, tratamentos e prescrições; histórico clínico; leitura reduzida para o Auxiliar (sem notas clínicas nem diagnóstico) | — (o Cliente não acede a registos clínicos) |
| F006 — Boletim de vacinas e desparasitações | RF043–RF047 | EP-042 a EP-044 (e EP-052, ver secção 3) | Registar vacinações e desparasitações; próxima administração calculada; boletim do paciente | Boletim do animal com próximas administrações (RF047) |

Requisitos não funcionais: RNF001 (controlo de acesso por perfil, também por endereço direto), RNF002 (isolamento dos dados de cada Cliente), RNF003 (canais separados: web para funcionários, Android para Clientes), RNF004 (validação de entrada), RNF005 (persistência) e RNF006 (dependência de rede, sem modo offline, com mensagem e nova tentativa).

## 3. Funcionalidades não entregues

| Não entregue | Requisitos / operações | Motivo |
|---|---|---|
| F005 — Gestão de contas e pagamentos | RF037–RF042 (anteriores EP-035 a EP-041; ecrã M05 da aplicação) | Fora do âmbito desde a Declaração de Âmbito v05 (transição autorizada pelo docente a 2026-10-20). Requisitos «7 - Descontinuado» na RTM. |
| F007 — Gestão de internamento | RF048–RF052 (anteriores EP-045 a EP-051) | Fora do âmbito desde a Declaração de Âmbito v05, pelo mesmo motivo. |
| Cliente sem conta de acesso | RF053, RF054 | Sem texto aprovado na Especificação de Requisitos (ponto em aberto 1); excluídos da I111 (Backlog Refinement de 2026-11-07, deliberações 5 e 12). EP-013 cria sempre a conta do Cliente. |
| Horários regulares de atendimento por Veterinário | RF055 | Sem texto aprovado; excluído da I110 (mesmas deliberações). Existe só o horário de funcionamento da clínica (RF019). |
| Atualização de uma administração do boletim nos frontends | RF056 | Sem requisito nem caso de uso aprovados; excluído da I118. A operação existe no backend (EP-052, `PUT /animais/{id}/vacinacoes/{administracaoId}`, só Veterinário) e está testada, mas nenhum frontend a usa. |

Continuam também fora do âmbito (Declaração de Âmbito v05 e API v04, secção 11): autenticação externa ou multifator; marcação, alteração ou cancelamento de consultas pelo Cliente; criação ou edição de fichas de animais pelo Cliente; pagamentos e faturação; notificações por SMS ou e-mail; prescrições em PDF; integrações externas (SIAC, microchips, equipamentos); acesso do Cliente a registos clínicos; migração de dados; funcionamento offline.

## 4. Alterações desde a m3

### 4.1. Backend (face a `df5b5f2`, notas v01)

| Tema | Alteração | Origem |
|---|---|---|
| D-01 (erro 500) | A resposta de uma exceção inesperada passa a ter uma mensagem genérica, sem a mensagem interna; o teste `UT-TRV-007` foi reativado. | PR #270 (2026-11-17) |
| D-02 (e-mail) | EP-010, EP-013 e EP-014 validam o e-mail com a regra R-EMAIL do grupo (`EmailValidoAttribute`), que recusa, por exemplo, `joao@mail`. | PR #270 |
| N1 (palavra-passe do Cliente) | A palavra-passe inicial do Cliente é validada com a regra de palavra-passe forte (`[PalavraPasseForte]`). | PR #270 |
| Base de dados | Migração `20261113092251_ObservacaoEMotivoBloqueio`: colunas `Utilizador.MotivoBloqueio` e `Marcacao.Observacao` (`NVARCHAR(500) NULL`). Script idempotente em `04.13-scripts-de-base-de-dados/m4-v03`. | PR #270 |
| Estrutura | DTOs passam do projeto `Application` para o `Api`; `TimeProvider` usado no token e na limpeza de revogações; testes de integração do boletim com datas relativas ao dia em Lisboa (deixam de falhar a partir de 2027-01-13, limitação da v01). | PR #270 |
| Leitura clínica do Auxiliar (R01, defeito #281) | EP-033 e EP-034 devolvem ao Auxiliar Veterinário só tratamentos, prescrições e contexto, sem notas clínicas nem diagnóstico; o Veterinário mantém a resposta completa. O Swagger descreve a resposta reduzida. | I125, PR #283 (deliberação 5 do Sprint Review do S07) |
| Qualidade | Correções dos problemas indicados pelo SonarQube, menos código duplicado e mais testes unitários; ordem dos `using` de um teste corrigida para o QG-08. | PR #312 e #316 |
| Contrato | API v03 (EP-052 para o RF056, formato de erro `code`/`message`/`detail`, 412 nas gravações simultâneas, sem prefixo `/api/v1`) e API v04 (leitura reduzida do Auxiliar). As limitações de documentação da v01 sobre o formato de erro, o 409 e o número do RF056 ficam resolvidas. | Documentação da API v03 e v04 |
| Configuração | Origem do frontend web público autorizada em `Cors:AllowedOrigins` no ambiente público. | I145 |

### 4.2. Frontends (primeira versão)

| Componente | Conteúdo | Origem |
|---|---|---|
| Frontend web | React e TypeScript (Vite): base, sessão e rotas por perfil (I107, I108), funcionários (I109), clínica e horários (I110), Clientes (I111), pacientes (I112), marcações e agenda (I113, I114), registo e histórico clínico (I115, I116), boletim (I118); validação integrada e correções (I125, I126). | PR #255 a #277, #283, #292 |
| Aplicação Android | Kotlin e Jetpack Compose: base, cliente HTTP e sessão (I120), autenticação do Cliente (I121), animais e boletim (I122), Consultas (I123); validação nos ambientes local e público (I127). | PR #258, #261, #273, #274, #285 |
| Pipeline | Compilação, análise estática e testes do frontend web (I142) e do mobile (I143) integrados na pipeline, com verificações obrigatórias para os três componentes. | PR #303, #298 |

## 5. Requisitos técnicos

| Componente | Tecnologia |
|---|---|
| Backend | ASP.NET Core em .NET 10, Entity Framework Core 10.0.13 com SQL Server, JWT HS256 (8 h) com revogação no fim de sessão, autorização por perfil e por propriedade dos dados do Cliente, Swagger/OpenAPI |
| Frontend web | React com TypeScript, Vite, Node.js 24 LTS; endereço da API por `VITE_API_URL` na compilação; sessão no `sessionStorage` |
| Aplicação Android | Kotlin, Jetpack Compose, minSdk 26 (Android 8.0), targetSdk 37; endereço da API por `-PapiBaseUrl` na compilação; sessão guardada cifrada (Android Keystore); ecrã técnico com o endereço da API |
| Ambiente público | Azure App Service (Linux, plano Free F1), Azure SQL Database (oferta gratuita serverless) e Azure Static Web Apps (Free) |
| Pipeline | GitHub Actions: «Backend CI», «Frontend web — CI» e «Mobile — CI», com os quality gates QG-01 a QG-08 e a Collection Postman; entrega automática da API em `main` |

## 6. Resultados dos testes e das verificações de qualidade

| Verificação | Resultado | Fonte |
|---|---|---|
| Backend — testes unitários (QG-02) | 759 testes, 759 aprovados, 0 falhados, 0 ignorados | Backend CI #555 (`b2a01e7`), evidências da I053 |
| Backend — testes de integração (QG-02) | 470 testes, 470 aprovados, 0 falhados | Backend CI #555 |
| Backend — cobertura (QG-03) | 98,68% das linhas (2400 de 2432) e 92,84% dos ramos em Application, Domain e Infrastructure (limiar 70%) | Backend CI #555 |
| Backend — análise estática (QG-04) e formatação (QG-08) | 0 ocorrências que bloqueiam; 0 ficheiros por formatar | Backend CI #555 |
| Backend — Collection Postman | 270 pedidos e 865 verificações, 0 falhadas | Backend CI #555 |
| Frontend web — testes de sistema (QG-06) | 73 cenários, 73 aprovados, 0 falhados, 0 ignorados; nenhum defeito do produto | Relatório de resultados da I133 (execução 46498649574) e Frontend web — CI #23 |
| Frontend web — análise estática (QG-04, QG-08) | ESLint com 0 erros e 0 avisos em 149 ficheiros; Prettier e compilação sem erros | Relatório da I046 |
| Aplicação Android — testes de sistema (QG-07) | 30 cenários, 30 aprovados em cada uma de duas execuções seguidas; nenhum defeito do produto | Relatório de resultados da I139 (execução 46693719523) e Mobile — CI #51 |
| Aplicação Android — testes unitários e de componentes | 166 testes, 0 falhas, 0 erros, 0 ignorados | Relatório da I139 |
| Aplicação Android — análise estática (QG-05) | ktlint e Android Lint com 0 violações | Resultados da I050 |
| Aceitação — aplicação Android | 9 cenários «Aceite», sem desvios | Relatório da simulação de aceitação da I141 |
| Aceitação — frontend web | 19 cenários: 15 «Aceite», 3 «Aceite com desvio» (AT-WEB-01, 10 e 18) e 1 «Não aceite» (AT-WEB-17). **Aceitação global não demonstrada** (critérios CG-01, CG-02, CG-04 e CG-06 da I134 não cumpridos); desvios D-01 a D-07 na secção 7 | Relatório v03 da simulação de aceitação da I135 (PR #320) |
| Bloqueio da integração | Uma falha provocada em cada componente bloqueou o merge pelas três verificações obrigatórias | Evidências da I053 (PR #317) |
| Rastreabilidade | 40 RF e 6 RNF em «5 - Verificado»; RF036 em «6 - Não conforme»; 11 RF descontinuados | RTM v03 (I051) |

Os testes de sistema não encontraram defeitos do produto. A simulação de aceitação web registou as ocorrências D-01 a D-07 (Issues #321 a #327), assumidas nesta entrega como limitações conhecidas (secção 7).

## 7. Limitações conhecidas

| Ref. | Limitação | Impacto | Seguimento |
|---|---|---|---|
| LA-01 | `GET /auth/me` não devolve `podeRegistarApoio`: o frontend web não sabe, pela sessão, se o Auxiliar Veterinário tem autorização de registo de apoio. A autorização é aplicada pela API (EP-029 recusa o Auxiliar sem autorização) e a interface mostra a mensagem. | Baixa | Limitação aceite no Backlog Refinement do Sprint 07 (deliberação 3, alínea (e)); RTM v03, folha «Limitações e RF053–RF056» |
| LA-02 | Não há endpoint de espécies e raças: são texto livre, validado no formulário (obrigatório, até 50 caracteres). | Baixa: grafias diferentes da mesma espécie são aceites | Mesma decisão |
| LA-03 | A leitura de registos clínicos entre Veterinários não foi revista. | Baixa | Ponto em aberto 3 da Especificação de Requisitos v03 |
| RF053–RF056 | Sem requisito aprovado; o RF056 só existe no backend (EP-052). | Baixa | Secção 3 |
| LW-01 (D-01, #321) | Frontend web: na simulação de aceitação, recarregamentos rápidos da página no Firefox levaram ao ecrã de início de sessão. Causa por determinar; o Revisor não a reproduziu no Chrome (10 recarregamentos manuais), e uma execução automática em Chromium terminou no início de sessão. | Média: o utilizador pode ter de voltar a iniciar sessão | Sem correção nesta entrega (decisão de Ivan Cristiano Silva Mendes, I135, relatório v03, secção 4) |
| LW-02 (D-02, #322) | Frontend web: na preparação da consulta, o Auxiliar Veterinário não tem caminho para a ficha e o histórico clínico do paciente. A leitura reduzida (tratamentos e prescrições, sem notas nem diagnóstico) funciona por endereço direto (`/pacientes/{id}`) e nos testes de sistema. AT-WEB-17 «Não aceite»; RF036 «6 - Não conforme» na RTM. | Alta: o Auxiliar não chega à leitura clínica pela navegação normal | Sem correção nesta entrega (mesma decisão) |
| LW-03 (D-03, #323) | Especificação: o AT-WEB-17 da I134 v01 pede ao Auxiliar notas clínicas e diagnóstico, em divergência com o RF036 da Especificação de Requisitos v03 e com a I128 v02. Prevalece o RF036 (leitura reduzida); o guião não foi alterado. | Alta (documental) | Divergência mantida explícita (mesma decisão) |
| LW-04 (D-04, #324) | Frontend web: na simulação, a primeira vacinação ficou sem intervalo; uma nova administração com 365 dias mostrou a próxima data correta. O Revisor não reproduziu a ocorrência. | Média: causa por determinar; não se declara defeito nem correção | Sem correção nesta entrega (mesma decisão) |
| LW-05 (D-07, #327) | Frontend web: depois de terminar a sessão e entrar com outro perfil, pode abrir a última página do perfil anterior e aparecer «Acesso negado». Não há acesso indevido. | Baixa: escolher uma opção do menu | Sem correção nesta entrega (mesma decisão) |
| LW-06 (D-05 e D-06, #325 e #326) | Aceitação web: dados adaptados e lacunas de capturas; sessão feita por um único executor, sem registador, e versão usada depois de um reinício não certificada. | Alcance da validação de aceitação limitado; não é defeito funcional | Registado no relatório da I135 e no anexo `m4-limitacoes-conhecidas-web-i135-v02.md`, nesta pasta |
| Dependências do frontend web | O `npm ci` indica 10 vulnerabilidades em dependências (9 moderadas e 1 crítica); o GitHub assinala 3 no ramo predefinido (1 crítica e 2 moderadas). | A avaliar: a análise estática (I046) não cobre vulnerabilidades de dependências | Analisar com `npm audit` e o Dependabot numa versão seguinte |
| SDK do .NET na pipeline | O runner do GitHub usou o SDK do .NET 11.0.100 (o `global.json` pede 10.0.100 com `rollForward: latestFeature`). Todos os quality gates passaram. | Baixa | Fixar o SDK numa próxima versão da pipeline (observação O1 da I053) |
| Ambiente público em plano gratuito | A API adormece sem pedidos e a base entra em pausa: o primeiro pedido pode dar 503 ou demorar cerca de 1 minuto; ao atingir o limite gratuito mensal, a base fica em pausa até ao mês seguinte. | Baixa (avaliação) | Guia de Deployment, P8 |
| APK de debug | A aplicação é distribuída como APK de debug, compilado para a API pública; não há versão assinada para loja. | Baixa (avaliação) | Guia de Deployment, P5 |
| Data num teste web | O cenário ST-WEB-F006-01 tem uma data de próxima administração (29/01/2027) que deixa de aparecer nas próximas a partir de 30/01/2027. | Baixa (só o teste) | Rever a data do cenário antes dessa data (relatório da I133, secção 7) |

## 8. Compatibilidade e pré-requisitos

| Elemento | Versão / requisito |
|---|---|
| SDK do .NET | .NET SDK 10 (`src/backend/global.json`: `10.0.100`, `rollForward: latestFeature`) e `dotnet-ef` 10.0.x |
| Base de dados | SQL Server 2025 ou Azure SQL Database, com a collation `Latin1_General_100_CI_AS`; `sqlcmd` para os dados de demonstração |
| Frontend web | Node.js 24 LTS e npm; navegador atual (os testes usam Chromium) |
| Aplicação Android | JDK 21 e Android SDK para compilar; Android 8.0 (API 26) ou superior para instalar |
| Testes | Docker (testes de integração do backend e testes de sistema); emulador Android (testes de sistema do mobile) |
| Contrato | Os dois frontends seguem a API v04 (JSON, autenticação Bearer; `ETag`/`If-Match` nas marcações). A origem do frontend web tem de constar em `Cors:AllowedOrigins`. |

Compatibilidade com a m3: a API mantém as rotas e as permissões da m3. Mudam a resposta de EP-033 e EP-034 para o Auxiliar Veterinário (sem notas clínicas nem diagnóstico) e as validações de e-mail e de palavra-passe (dados que antes eram aceites podem agora ser recusados com 400). A base de dados precisa da migração `20261113092251_ObservacaoEMotivoBloqueio`, que só acrescenta colunas opcionais.

## 9. Instalação

O procedimento completo do sistema (base de dados, backend, frontend web e aplicação Android), com a verificação final e os problemas frequentes, está no **Manual de Instalação e Configuração v02** (I054, `04-artefactos-tecnicos/04.17-manual-de-instalacao-e-configuracao/m4-manual-instalacao-configuracao-v02.pdf`). A publicação no ambiente de avaliação, a validação e a reversão estão no **Guia de Deployment v01** (I057, `m4-guia-deployment-v01.pdf`, nesta pasta).

Resumo, a partir de um clone do repositório:

1. **Base de dados e backend** (`src/backend`): configurar `Jwt:Key` e `ConnectionStrings:ClinicaDb` nos *user secrets*, criar a base com as migrações, carregar os dados de demonstração (o registo termina com «28 verificações, 28 OK, 0 falhadas») e arrancar a API em `http://localhost:5159` (Manual v02).
2. **Frontend web** (`src/frontend`): `npm ci`, definir `VITE_API_URL` (ver `.env.example`) e `npm run dev` (desenvolvimento, `http://localhost:5173`) ou `npm run build` (publicação).
3. **Aplicação Android** (`src/frontend-mobile`): `.\gradlew.bat installDebug "-PapiBaseUrl=<endereço da API>"` com um emulador ou telemóvel ligado; para a API local num emulador, usar `adb reverse tcp:5159 tcp:5159` e `http://localhost:5159`.
4. **Verificar:** iniciar sessão com uma conta de cada perfil. As palavras-passe das contas de demonstração não estão no repositório: estão no ficheiro de credenciais da submissão.

## 10. Atualização a partir da m3

1. Obter o código da nova versão (`git pull` ou checkout da etiqueta `m4`).
2. Aplicar a migração nova sem apagar os dados, com `dotnet ef database update` (Manual v02) ou com o script idempotente `04.13-scripts-de-base-de-dados/m4-v03/01-migracoes-idempotentes.sql`. No ambiente público, a API aplica-a no arranque (`BaseDados:AplicarMigracoesNoArranque = true`).
3. Compilar e arrancar a API; confirmar o início de sessão.
4. Instalar o frontend web e a aplicação Android, que são novos nesta versão (secção 9, passos 2 e 3), e acrescentar a origem do frontend web a `Cors:AllowedOrigins`.
5. Rever os dados que possam não cumprir as validações novas de e-mail e de palavra-passe (secção 8) antes de os voltar a gravar.

## 11. Referências

- Notas de Release do backend v01 (I039) — `m3-notas-release-v01.md` (nesta pasta)
- Documentação da API v04 — `04-artefactos-tecnicos/04.11-documentacao-de-api/m4-documentacao-api-v04.md`
- Especificação de Requisitos v03 e RTM v03 (I051) — `04-artefactos-tecnicos/04.03-requisitos-e-rtm`
- Manual de Instalação e Configuração v02 (I054) — `04-artefactos-tecnicos/04.17-manual-de-instalacao-e-configuracao`
- Guia de Deployment v01 (I057) e Registo do ensaio de deployment (I145) — nesta pasta
- Relatórios de resultados dos testes de sistema — I133 (`03.02-frontend-web/03.02.02-testes-de-sistema`) e I139 (`03.03-frontend-mobile/03.03.02-testes-de-sistema`)
- Relatórios de aceitação — I135, v03 (`03.02-frontend-web/03.02.03-testes-de-aceitacao`), com o anexo de limitações `m4-limitacoes-conhecidas-web-i135-v02.md` (nesta pasta), e I141 (`03.03-frontend-mobile/03.03.03-testes-de-aceitacao`)
- Análise estática — I046 (`03.02-frontend-web/03.02.06-analise-estatica`) e I050 (`03.03-frontend-mobile/03.03.06-analise-estatica`)
- Evidências finais da pipeline (I053) e Descrição da Pipeline v02 (I144) — `04-artefactos-tecnicos/04.16-ci-cd`
- Scripts da base de dados m4-v03 — `04-artefactos-tecnicos/04.13-scripts-de-base-de-dados/m4-v03`
