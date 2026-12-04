# Registo do Ensaio de Deployment do Sistema Completo — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Registo do ensaio de deployment do sistema completo (backend/API, base de dados, frontend web e APK Android) |
| Ficheiro | `m4-s08-i145-20261202-registo-ensaio-deployment-v01.md` |
| Versão | v01 |
| Data do ensaio | 2026-12-02, 15:10–22:13 (hora de Lisboa, igual a UTC em dezembro) |
| Milestone | m4 |
| Issue | I145 — Ensaiar o deployment do sistema completo (Sprint 08) |
| Papéis | Executor: Gonçalo Dinis Magalhães Teixeira · Revisor: Gonçalo Magalhães Ribeiro · Auditor: Ivan Cristiano Silva Mendes |
| Pasta | `/projeto/04-artefactos-tecnicos/04.19-releases-e-deployment` |
| Evidências | `m4-s08-i145-20261202-evidencias-v01/` (15 capturas) |
| Uso seguinte | Base do Guia de Deployment (I057) e dos endereços do README final (I146) |

Nenhuma palavra-passe, token, chave ou cadeia de ligação consta deste registo nem das capturas. As palavras-passe das contas foram lidas com `Read-Host -AsSecureString`, e o token de deployment do Static Web App foi lido da mesma forma e apagado da sessão depois de cada utilização.

## 1. Ambiente de avaliação adotado

| Componente | Recurso Azure | Endereço / configuração |
|---|---|---|
| Grupo de recursos | `rg-clinica-g08` (subscrição Azure for Students, tenant Instituto Politécnico do Porto) | — |
| Backend/API | App Service `clinica-g08-api` (Linux, .NET 10, Spain Central), plano `ASP-rgclinicag08-afbc` (Free F1) | `https://clinica-g08-api-ehf2bfe5fweuaner.spaincentral-01.azurewebsites.net` (Swagger em `/swagger`) |
| Base de dados | Azure SQL `clinica-g08-avaliacao` no servidor `sql-clinica-g08-us` (West US 2, oferta gratuita serverless) | Migrações aplicadas no arranque da API (`BaseDados__AplicarMigracoesNoArranque = true`) |
| Frontend web | **Static Web App `clinica-g08-web` (Free; criado neste ensaio)** | `https://white-tree-0e6639710.8.azurestaticapps.net` |
| Aplicação Android | APK de debug compilado com `-PapiBaseUrl` igual ao endereço HTTPS da API | Instalado no emulador «Medium Phone API 37.0» (Android 17 / API 37) |
| Entrega da API | Etapa 8 do `backend-ci.yml` («8 · Entrega no ambiente público (I104)»), em push para `main` | Secret `AZURE_WEBAPP_PUBLISH_PROFILE` do ambiente GitHub `avaliacao` |
| Entrega do web | Azure Static Web Apps CLI 2.1.0 (`npx @azure/static-web-apps-cli deploy`) a partir do PC do Executor | Token de deployment do Static Web App |

Acesso do Executor: papel **Contributor**, atribuído por Ivan Cristiano Silva Mendes (dono da subscrição) no grupo de recursos `rg-clinica-g08`, como atribuição **ativa**. A primeira atribuição ficou como «Elegível» (PIM) e foi refeita como ativa.

## 2. Estado inicial (versão `bf68c70`, de 2026-11-25)

| Hora | Verificação | Resultado |
|---|---|---|
| 15:10–15:15 | `GET /clinica` e `GET /swagger/index.html` | **503** (arranque a frio do plano gratuito; App Service «Running», runtime «Healthy») — captura 01 |
| ~15:25 | `GET /clinica` sem token | **401** (API a responder e a exigir sessão) |
| ~15:30 | `POST /auth/login` com cada perfil | admin → Administrador; rececao → Rececionista; vet.ana → Veterinario; aux.carla → AuxiliarVeterinario; cliente.joao → Cliente (todos OK) |
| 15:41 | Recursos do grupo | Plano, App Service, servidor SQL e base; **sem alojamento para o frontend web** — captura 02 |

Versão publicada: `main` em `bf68c70`, publicada à mão com `az webapp deploy` (como na I104). A execução da pipeline desse commit (Backend CI #420) tinha falhado, por isso nunca houve entrega pela etapa 8.

## 3. Publicação

### 3.1. Frontend web (alojamento novo)

| Hora | Passo | Resultado |
|---|---|---|
| ~15:45 | Portal → `rg-clinica-g08` → Create → Static Web App: nome `clinica-g08-web`, plano Free, fonte de deployment «Other» (sem workflow no repositório) | Criado; URL `https://white-tree-0e6639710.8.azurestaticapps.net`; região dos metadados `centralus`, conteúdo servido globalmente — capturas 03 e 04 |
| ~15:43 | App Service `clinica-g08-api` → Environment variables → app setting `Cors__AllowedOrigins__0 = https://white-tree-0e6639710.8.azurestaticapps.net` | Gravado; a app reinicia. Antes não havia nenhuma origem autorizada — capturas 05 e 06 |
| 15:46 | Compilação do web de `bf68c70` (worktree), com `VITE_API_URL` = endereço da API; `staticwebapp.config.json` acrescentado ao `dist` com `navigationFallback` para `/index.html` (os endereços diretos, como `/agenda`, carregam a aplicação) | `index-DXVhkeoL.js` (418,07 kB); confirmado que o pacote contém o endereço da API e não `localhost` |
| ~15:50 | `npx @azure/static-web-apps-cli deploy .\dist --deployment-token … --env production` | «Project deployed» |
| ~15:51 | Rececionista no web publicado | Agenda aberta em `/agenda`, sem erros — captura 07 |

### 3.2. Aplicação Android

| Hora | Passo | Resultado |
|---|---|---|
| ~15:55 | `adb reverse --remove-all`; `gradlew installDebug -PapiBaseUrl=https://clinica-g08-api-…azurewebsites.net` | Instalado; ecrã técnico com a URL do Azure; «Testar ligação» → 401 sem sessão — captura 08 |
| ~15:56 | Início de sessão como `cliente.joao` | «Os meus animais» com o Bobi e a Mia — captura 09 |

### 3.3. Versão nova (`b2a01e7`)

| Hora | Passo | Resultado |
|---|---|---|
| 21:08 | Integração `develop → main` por Ivan Cristiano Silva Mendes (PR #313, commit `b2a01e7`) | `main` igual a `develop` em `src` e `.github` (exceto 3 linhas de um ficheiro de testes, ignorando fins de linha); **sem migrações novas** desde `bf68c70` |
| 21:08–21:17 | Backend CI #555 em `main` | A primeira tentativa falhou no job «8 · Entrega no ambiente público (I104)». A anotação dessa execução mostra que o job não recebeu a configuração obrigatória de publicação do ambiente «avaliacao» («Falta a variável AZURE_WEBAPP_NAME ou AZURE_WEBAPP_URL, ou o secret AZURE_WEBAPP_PUBLISH_PROFILE, no ambiente «avaliacao»»). A causa dessa falta não foi apurada. Depois do *re-run* por Ivan, sucesso e entrega pela etapa 8 — capturas 10 e 11 |
| ~21:45 | `GET /swagger/v1/swagger.json` | Contém «resposta reduzida, sem notas clínicas nem diagnóstico» (filtro do Swagger que só existe depois de `bf68c70`) → **API nova no ar** |
| ~21:50 | Compilação do web de `b2a01e7` e publicação com o SWA CLI | `index-BnejRsNx.js` (418,38 kB); «Project deployed»; a página publicada referencia `index-BnejRsNx.js` |
| ~21:55 | APK de `b2a01e7` com a API pública | Instalado no emulador |

## 4. Validação pós-deployment (versão `b2a01e7`)

| Verificação | Resultado |
|---|---|
| Versões no ar | API com o marcador da versão nova (`True`); web com `index-BnejRsNx.js` (`True`) |
| Início de sessão por perfil (`POST /auth/login`) | admin → Administrador; rececao → Rececionista; vet.ana → Veterinario; aux.carla → AuxiliarVeterinario; cliente.joao → Cliente (todos OK) |
| Fluxo completo web → API/base → app | `vet.ana` no web publicado registou no Bobi a vacina «Vacina ensaio I145 (fictícia)», lote I145-0212, a 02/12/2026, 30 dias → «Próxima administração prevista: 01/01/2027» (captura 12); `cliente.joao` na app viu-a no histórico e nas próximas administrações (01/01/2027) — captura 13 |

## 5. Ensaio de reversão

Janela controlada, anunciada ao grupo. Como a versão anterior nunca foi entregue pela pipeline (#420 falhou), a reversão da API não podia ser um *re-run* dessa execução. Por isso foi feita como a publicação manual da I104. O regresso à versão nova foi feito pela pipeline.

| Hora | Passo | Resultado |
|---|---|---|
| 22:03:05 | `dotnet publish` Release da API de `bf68c70` (worktree); ZIP com `tar.exe`; `az webapp deploy --resource-group rg-clinica-g08 --name clinica-g08-api --type zip` (Azure CLI 2.94.0, sessão do Executor) | «Site started successfully» em 32 s; `RuntimeSuccessful`, 1 instância com sucesso, 0 falhadas (22:04:40) |
| até 22:05 | Publicação do `dist` de `bf68c70` no Static Web App | «Project deployed» |
| 22:05:57 | Confirmação | Swagger **sem** o marcador da versão nova (`False`); web com `index-DXVhkeoL.js` (`True`) → **sistema na versão anterior** |
| ~22:07 | `vet.ana` no web revertido → Bobi → Vacinação | Funciona, e a «Vacina ensaio I145 (fictícia)» registada na versão nova **continua lá** (a reversão muda o código e não a base) — captura 14 |
| ~22:10 | GitHub Actions → Backend CI #555 → *Re-run* do job «8 · Entrega no ambiente público (I104)» | Success (1 min 35 s) — captura 15 |
| até 22:12:57 | Publicação do `dist` de `b2a01e7` no Static Web App | «Project deployed» |
| 22:13:21 | Confirmação | API nova `True`; web novo `True` → **sistema de novo na versão `b2a01e7`** |

Compatibilidade da base: entre `bf68c70` e `b2a01e7` não há migrações novas, por isso a mesma base serve às duas versões. Se uma versão futura acrescentar migrações, a reversão do código deixa colunas ou tabelas a mais na base. As migrações do projeto só acrescentam; se a versão anterior não as tolerar, é preciso repor a base (`m3-v03/README.md`, secção 6).

## 6. Segredos, variáveis e rotação

Nenhum segredo está no repositório.

| Segredo / variável | Onde está | Rotação |
|---|---|---|
| Cadeia de ligação `ClinicaDb` (palavra-passe do administrador SQL) | Connection strings do App Service; servidor `sql-clinica-g08-us` | `m3-v03/README.md`, secção 5 |
| `Jwt__Key` | App settings do App Service | `m3-v03/README.md`, secção 5 (os tokens antigos deixam de valer) |
| Perfil de publicação | Secret `AZURE_WEBAPP_PUBLISH_PROFILE` do ambiente GitHub `avaliacao` | `m3-v03/README.md`, secção 5 |
| **Token de deployment do Static Web App** (novo) | Só no portal (`clinica-g08-web` → *Manage deployment token*); nunca gravado em ficheiro | *Manage deployment token → Reset token*; o token antigo deixa de publicar. Rodar se houver suspeita de exposição, quando um elemento sai do grupo e depois da avaliação |
| **`Cors__AllowedOrigins__0`** (novo; não secreto) | App settings do App Service | Atualizar se o endereço do Static Web App mudar (por exemplo, domínio próprio); sem a origem certa, o web deixa de conseguir iniciar sessão |
| Palavras-passe das contas de avaliação | Hashes na base; valores só no ficheiro de credenciais da submissão (`m4-credenciais-avaliacao-v02.md`, I146), fora do repositório | `m3-v03/README.md`, secção 5 |

## 7. Critérios de aceitação

| Critério (Backlog v06) | Evidência | Estado |
|---|---|---|
| 1. Backend, base de dados e frontend web respondem por HTTPS e o APK instala e inicia sessão contra o backend publicado | Secções 2, 3 e 4; capturas 07 a 09, 12 e 13 | Cumprido |
| 2. Validação pós-deployment (início de sessão por perfil e um fluxo completo) registada | Secção 4; capturas 12 e 13 | Cumprido |
| 3. Reversão para a versão anterior ensaiada e sistema no estado esperado | Secção 5; capturas 14 e 15 | Cumprido |
| 4. Segredos e variáveis fora do repositório e rotação descrita | Secção 6 | Cumprido |

## 8. Observações e pendências

| N.º | Observação | Seguimento |
|---|---|---|
| O1 | O plano gratuito adormece: o primeiro pedido pode dar 503 durante o arranque e a base em pausa demora cerca de 1 minuto a acordar | Indicar no Guia de Deployment (I057), nas Notas de Release (I056) e no README (I146) |
| O2 | A primeira execução da pipeline em `main` depois da integração (#555) falhou; passou no *re-run* | Guia de Deployment: repetir a execução antes de publicar à mão |
| O3 | A reversão documentada na I104 (`m3-v03/README.md`, secção 7, passo 2) pressupõe uma execução anterior com sucesso em `main`, que não existia | Guia de Deployment (I057): reversão manual com `az webapp deploy` do pacote anterior, como neste ensaio, e regresso pela pipeline |
| O4 | O registo «Vacina ensaio I145 (fictícia)» ficou na base pública (dados fictícios; a aplicação não permite apagar administrações, RF056 excluído) | Mantido; é visível no boletim do Bobi. A reposição da base (secção 6 do README m3-v03) remove-o, se o grupo quiser |
| O5 | O `npm ci` do frontend web indica 10 vulnerabilidades nas dependências (9 moderadas, 1 crítica) | Notas de Release finais (I056) |
| O6 | O endereço do frontend web é novo | README final (I146) e ficheiro de credenciais da submissão |

## 9. Evidências (`m4-s08-i145-20261202-evidencias-v01/`)

Integridade: `SHA256-evidencias.txt` na mesma pasta (calculado a partir dos ficheiros entregues; verificar com `Get-FileHash -Algorithm SHA256`).

| Captura | Conteúdo |
|---|---|
| 01 | App Service `clinica-g08-api` no estado inicial (Running, .NET 10, Healthy) |
| 02 | Recursos do `rg-clinica-g08` antes do ensaio |
| 03, 04 | Criação e página do Static Web App `clinica-g08-web` |
| 05, 06 | App settings da API antes e depois de `Cors__AllowedOrigins__0` |
| 07 | Web (versão anterior) publicado, Agenda da Rececionista |
| 08, 09 | APK contra a API pública: ecrã técnico e animais do João |
| 10, 11 | GitHub Actions: Backend CI #555 falhada e execuções de `main` |
| 12 | Web (versão nova): vacina de ensaio registada pela Veterinária |
| 13 | APK (versão nova): a mesma vacina no boletim do Bobi |
| 14 | Web revertido: o registo da vacina continua na base |
| 15 | Backend CI #555: *re-run* do job 8 com sucesso (regresso à versão nova) |
