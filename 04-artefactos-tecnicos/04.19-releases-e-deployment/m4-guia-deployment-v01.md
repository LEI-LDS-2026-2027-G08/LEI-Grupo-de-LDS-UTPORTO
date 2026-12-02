# Guia de Deployment do Sistema Completo — Gestão de Clínica Veterinária

| Campo | Valor |
|---|---|
| Grupo | G08 |
| Projeto | Gestão de Clínica Veterinária |
| Artefacto | Guia de Deployment do sistema completo (backend/API, base de dados, frontend web e aplicação Android) |
| Ficheiro | `m4-guia-deployment-v01.pdf` (fonte: `m4-guia-deployment-v01.md`) |
| Versão | v01 |
| Data | 2026-12-02 |
| Milestone | m4 |
| Issue | I057 — Elaborar o Guia de Deployment (Sprint 08) |
| Papéis | Executor: Gonçalo Dinis Magalhães Teixeira · Revisor: Gonçalo Magalhães Ribeiro · Auditor: André Filipe Moreira Mesquita |
| Pasta | `/projeto/04-artefactos-tecnicos/04.19-releases-e-deployment` |
| Fundamento | Ensaio real da I145: `m4-s08-i145-20261202-registo-ensaio-deployment-v01.md` e as suas evidências, na mesma pasta |
| Referências | Pipeline e ambiente público da I104 (`04.16-ci-cd/m3-v03/README.md`); Descrição da Pipeline de CI/CD v02 (I144); Manual de Instalação e Configuração v02 (I054) |

## 1. Âmbito e convenções

Este guia permite a outra equipa publicar, validar e reverter o sistema completo no ambiente de avaliação adotado. Os passos de publicação e de reversão são os executados no ensaio da I145, a 2026-12-02. A secção 6 indica, para cada procedimento, o ponto do registo do ensaio que o fundamenta.

Cada procedimento tem quatro partes: **pré-requisitos**, **passos numerados**, **resultado esperado** e **critério de falha** (com o que fazer nesse caso).

- Os comandos são de PowerShell, em Windows, a partir da raiz de um clone do repositório, salvo indicação em contrário.
- `⟨commit⟩` é o commit a publicar (por exemplo, `b2a01e7`).
- **Segredos:** nenhuma palavra-passe, token, chave ou cadeia de ligação se escreve neste guia, no repositório, em ficheiros ou no histórico da consola. Lê-se sempre com `Read-Host -AsSecureString` (ou `-MaskInput`) e apaga-se com `Remove-Variable` logo depois de usar.

Endereços do ambiente de avaliação:

| Componente | Endereço |
|---|---|
| API (Swagger em `/swagger`) | `https://clinica-g08-api-ehf2bfe5fweuaner.spaincentral-01.azurewebsites.net` |
| Frontend web | `https://white-tree-0e6639710.8.azurestaticapps.net` |
| Aplicação Android | APK de debug compilado para a API acima (procedimento P5) |

No início de cada sessão de PowerShell:

```powershell
$api = "https://clinica-g08-api-ehf2bfe5fweuaner.spaincentral-01.azurewebsites.net"
$web = "https://white-tree-0e6639710.8.azurestaticapps.net"
```

## 2. Arquitetura do ambiente

| Componente | Recurso Azure (grupo `rg-clinica-g08`) | Como é publicado |
|---|---|---|
| Backend/API (.NET 10) | App Service `clinica-g08-api` (Linux, Spain Central), plano `ASP-rgclinicag08-afbc` (Free F1) | Etapa 8 do `backend-ci.yml`, em push para `main` (P3-A); ou manual com `az webapp deploy` (P3-B) |
| Base de dados | Azure SQL `clinica-g08-avaliacao`, servidor `sql-clinica-g08-us` (West US 2, oferta gratuita serverless) | Migrações aplicadas pela API no arranque (P2) |
| Frontend web (React + Vite) | Static Web App `clinica-g08-web` (Free, fonte «Other») | Compilação local e Azure Static Web Apps CLI (P4) |
| Aplicação Android | — (ficheiro APK) | Compilação local com `-PapiBaseUrl` (P5) |

Configuração do App Service (*Settings → Environment variables*):

| Nome | Tipo | Valor |
|---|---|---|
| `ClinicaDb` | Connection string (SQLAzure) | Cadeia ADO.NET da base `clinica-g08-avaliacao`, com `Connection Timeout=60;ConnectRetryCount=6;ConnectRetryInterval=10` (**segredo**) |
| `Jwt__Key` | App setting | Chave Base64 de 64 bytes (**segredo**) |
| `ASPNETCORE_ENVIRONMENT` | App setting | `Production` |
| `Swagger__Ativo` | App setting | `true` |
| `BaseDados__AplicarMigracoesNoArranque` | App setting | `true` |
| `Cors__AllowedOrigins__0` | App setting | `https://white-tree-0e6639710.8.azurestaticapps.net` |

No GitHub, o ambiente `avaliacao` (limitado a `main`) tem o secret `AZURE_WEBAPP_PUBLISH_PROFILE` e as variáveis `AZURE_WEBAPP_NAME` e `AZURE_WEBAPP_URL`.

## 3. Papéis, responsabilidades e contactos

| Papel | Quem | Responsabilidade |
|---|---|---|
| Dono da subscrição Azure e administrador do repositório | Ivan Cristiano Silva Mendes (Líder) | Acessos ao grupo de recursos, segredos do ambiente GitHub `avaliacao`, promoção `develop → main` |
| Responsável pelo deployment (Executor do ensaio) | Gonçalo Dinis Magalhães Teixeira | Publicação do web e do APK, validação pós-deployment, reversão |
| Elementos do grupo | André Filipe Moreira Mesquita, Gonçalo Magalhães Ribeiro | Validação funcional e apoio à reversão, com acesso Contributor quando necessário |

Contacto: canal de comunicação do grupo (Discord) e e-mail institucional da ESTG de cada elemento. Um problema no ambiente de avaliação comunica-se primeiro ao Líder, com a hora, o passo e a mensagem de erro, **sem** segredos.

## 4. Procedimentos

### P1 — Preparação: acessos, ferramentas e segredos

**Pré-requisitos.** Conta institucional com acesso à subscrição Azure for Students do grupo; Git; .NET 10 SDK; Node.js 24 LTS; JDK 21 e Android SDK (Android Studio); acesso de escrita ao repositório.

**Passos.**

1. Pedir ao dono da subscrição o papel **Contributor** no grupo de recursos `rg-clinica-g08` (*Access control (IAM) → Add role assignment*), com o tipo de atribuição **Ativa**. Uma atribuição «Elegível» (PIM) não dá acesso sem ativação.
2. Confirmar o acesso: no portal, `rg-clinica-g08` mostra os recursos da secção 2.
3. Instalar a Azure CLI (`winget install -e --id Microsoft.AzureCLI`), abrir uma consola nova e fazer `az login` com a conta institucional.
4. Confirmar a configuração do App Service (secção 2). Se o Static Web App não existir: *Create → Static Web App*, plano Free, fonte de deployment **Other**. Depois pôr o URL dele em `Cors__AllowedOrigins__0` no App Service e aplicar (a API reinicia).
5. Obter o token de deployment do Static Web App só quando for preciso (P4): *clinica-g08-web → Overview → Manage deployment token*. Não o guardar em ficheiros.

**Resultado esperado.** `az account show` mostra a subscrição do grupo; o portal mostra o grupo de recursos; as definições da secção 2 existem.

**Critério de falha.** O grupo de recursos não aparece ou dá «sem autorização» (passo 2): a atribuição ainda não está ativa. Pedir ao Líder que a refaça como **Ativa**, esperar alguns minutos e reabrir a sessão no portal.

### P2 — Aplicação das migrações

**Pré-requisitos.** P1; `BaseDados__AplicarMigracoesNoArranque = true` no App Service.

**Passos.**

1. Confirmar se a versão a publicar traz migrações novas face à que está no ar (lista só os ficheiros de migração **acrescentados**; alterações só de fins de linha ou de formatação não contam):

   ```powershell
   git diff --name-status --diff-filter=A ⟨commit-no-ar⟩ ⟨commit⟩ -- src/backend/ClinicaVeterinaria.Infrastructure/Migrations
   ```

2. Lista vazia = sem migrações novas: não há nada a fazer; segue para P3.
3. Se aparecerem ficheiros (linhas `A …_⟨Nome⟩.cs`), há migrações novas: a API aplica-as no primeiro arranque depois da publicação (P3), sem passo manual.
4. Só se a aplicação no arranque falhar, aplicá-las à mão: no servidor `sql-clinica-g08-us`, *Networking → Add your client IPv4 address → Save*; depois, em `src/backend`:

   ```powershell
   $cadeia = Read-Host -MaskInput "Cadeia ClinicaDb do App Service"
   dotnet ef database update --project ClinicaVeterinaria.Infrastructure --startup-project ClinicaVeterinaria.Api --context ClinicaDbContext --connection $cadeia
   Remove-Variable cadeia
   ```

   No fim, retirar o IP em *Networking*.

**Resultado esperado.** Depois de P3, `GET $api/clinica` sem token devolve 401 (a API arrancou com o esquema atualizado).

**Critério de falha.** A API não arranca e o *Log stream* do App Service mostra um erro de migração. Fazer o passo 4. Se continuar a falhar, reverter (P7). **Nunca** usar `scripts/reposicao-base-dados.ps1` neste ambiente: apaga a base, e a base recriada perde a oferta gratuita.

No ensaio da I145, entre `bf68c70` e `b2a01e7` não havia migrações novas: a lista do passo 1 sai vazia. Um `git diff --stat` mostraria 7 ficheiros de migração alterados, mas são só fins de linha (uniformização da formatação em `bd2d5ff`).

### P3 — Publicação do backend/API

#### P3-A — Pela pipeline (procedimento normal)

**Pré-requisitos.** A versão está integrada em `develop` com a pipeline verde; existe permissão para integrar em `main`.

**Passos.**

1. Abrir um Pull Request `develop → main`. Integrar só com o «Resultado da pipeline» em sucesso.
2. Em *Actions → Backend CI*, abrir a execução do push em `main` e acompanhar o job **«8 · Entrega no ambiente público (I104)»**.
3. Se a execução falhar por um motivo externo ao código (por exemplo, um incidente do GitHub), usar *Re-run failed jobs* uma vez.
4. Confirmar a versão no ar: o resumo da execução mostra o commit entregue. Confirmar também, se existir, um marcador da versão nova no `swagger.json`:

   ```powershell
   (Invoke-WebRequest "$api/swagger/v1/swagger.json" -UseBasicParsing).Content -match "⟨texto que só existe na versão nova⟩"
   ```

**Resultado esperado.** O job 8 fica em Success (no ensaio, cerca de 1 min 35 s). `GET $api/swagger/v1/swagger.json` devolve 200, `GET $api/clinica` sem token devolve 401 e o marcador devolve `True`.

**Critério de falha.** O job 8 falha duas vezes seguidas, ou fica *skipped* (porque uma etapa anterior falhou). Corrigir pela pipeline (nova integração) ou publicar à mão (P3-B) uma versão que já passou a pipeline em `develop`.

#### P3-B — Manual com a Azure CLI (alternativa e reversão)

**Pré-requisitos.** P1 (incluindo `az login`); .NET 10 SDK; uma worktree limpa no commit a publicar.

**Passos.**

1. Preparar o código do commit numa pasta à parte:

   ```powershell
   git fetch origin
   git worktree add ..\deploy-⟨commit⟩ ⟨commit⟩
   cd ..\deploy-⟨commit⟩
   ```

2. Publicar em Release e criar o ZIP:

   ```powershell
   $out = "$env:TEMP\api-⟨commit⟩"; $zip = "$env:TEMP\api-⟨commit⟩.zip"
   dotnet publish src\backend\ClinicaVeterinaria.Api\ClinicaVeterinaria.Api.csproj --configuration Release --output $out
   tar.exe -a -c -f $zip -C $out .
   ```

3. Entregar no App Service:

   ```powershell
   az webapp deploy --resource-group rg-clinica-g08 --name clinica-g08-api --src-path $zip --type zip
   ```

4. Confirmar a versão como em P3-A, passo 4.

**Resultado esperado.** A saída do `az webapp deploy` tem «Site started successfully» e, no estado do deployment, `RuntimeSuccessful` com 1 instância em sucesso e 0 falhadas (no ensaio, cerca de 1 min 35 s). Depois, as verificações de P3-A, passo 4.

**Critério de falha.** O deployment termina com `RuntimeFailed`, ou a API não responde 401 em 5 minutos. Ver o *Log stream* do App Service, corrigir e repetir. Se não for possível, voltar à versão anterior com este mesmo procedimento (P7).

### P4 — Compilação e publicação do frontend web

**Pré-requisitos.** P1; Node.js 24 LTS; a API da mesma versão já publicada (P3); `Cors__AllowedOrigins__0` com o URL do Static Web App.

**Passos.**

1. Numa worktree no commit a publicar (P3-B, passo 1), na pasta `src\frontend`:

   ```powershell
   npm ci
   $env:VITE_API_URL = $api
   npm run build
   ```

2. Acrescentar ao `dist` (não ao repositório) a configuração de navegação, para que os endereços diretos (por exemplo `/agenda`) carreguem a aplicação:

   ```powershell
   Set-Content dist\staticwebapp.config.json '{"navigationFallback":{"rewrite":"/index.html","exclude":["/assets/*"]}}' -Encoding ascii
   ```

3. Confirmar que o pacote usa a API pública e não `localhost`:

   ```powershell
   Select-String -Path dist\assets\*.js -Pattern "azurewebsites.net" -List | Select-Object Filename
   Select-String -Path dist\assets\*.js -Pattern "localhost:5159" -List
   ```

   O primeiro comando mostra o ficheiro `index-….js`; o segundo não mostra nada.

4. Anotar o nome do ficheiro `dist\assets\index-….js` (identifica a versão publicada).
5. Publicar:

   ```powershell
   $tok = Read-Host -AsSecureString "Token de deployment do Static Web App"
   $t = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($tok))
   npx --yes @azure/static-web-apps-cli deploy .\dist --deployment-token $t --env production
   Remove-Variable t, tok
   ```

6. Confirmar que o site serve a versão nova:

   ```powershell
   (Invoke-WebRequest $web -UseBasicParsing).Content -match "⟨nome do index-….js do passo 4⟩"
   ```

**Resultado esperado.** `npm run build` sem erros; a CLI termina com «Project deployed»; o passo 6 devolve `True`; `$web/agenda` abre a aplicação (não dá 404).

**Critério de falha.**

- A compilação falha: corrigir pelo fluxo normal (a versão não está pronta).
- O deploy é recusado: obter o token outra vez (P1, passo 5); se foi rodado, usar o novo.
- O passo 6 devolve `False`: esperar 1 minuto e repetir.
- O início de sessão no web dá erro de rede (CORS): confirmar `Cors__AllowedOrigins__0` (P1, passo 4).

O artefacto `i142-frontend-web-dist` do Frontend CI **não** serve para publicar: é compilado para a API local.

### P5 — Geração e disponibilização do APK Android

**Pré-requisitos.** JDK 21 e Android SDK; a API publicada (P3); para testar, um emulador ou telemóvel com Android 8.0 ou superior (minSdk 26).

Numa worktree nova não existe `local.properties`, e o Gradle não encontra o Android SDK. Antes do passo 1, na mesma consola, indicar a pasta do SDK (a predefinida do Android Studio):

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
```

Em alternativa, criar `src\frontend-mobile\local.properties` (não versionado) com `sdk.dir=C\:\\Users\\⟨utilizador⟩\\AppData\\Local\\Android\\Sdk`.

**Passos.**

1. Numa worktree no commit a publicar, na pasta `src\frontend-mobile`, compilar com a API pública:

   ```powershell
   .\gradlew.bat assembleDebug "-PapiBaseUrl=$api"
   ```

2. O APK fica em `app\build\outputs\apk\debug\app-debug.apk`. Registar o SHA-256:

   ```powershell
   Get-FileHash app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256
   ```

3. Testar a instalação. Com um emulador aberto, remover primeiro túneis locais antigos:

   ```powershell
   adb reverse --remove-all
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

   Em alternativa, `.\gradlew.bat installDebug "-PapiBaseUrl=$api"` compila e instala de uma vez (como no ensaio).

4. Abrir a app → «Abrir ecrã técnico» e confirmar que a URL da API é o endereço público. «Testar ligação» deve indicar que a API respondeu (401 sem sessão).
5. Disponibilizar o APK com o nome `clinica-g08-⟨commit⟩.apk`, junto da submissão (ver README final da M4, I146), com o SHA-256 do passo 2.

**Resultado esperado.** A instalação termina com «Success»; o ecrã técnico mostra a API pública; o Cliente inicia sessão e vê os seus animais.

**Critério de falha.** O Gradle termina com «SDK location not found»: falta indicar o SDK (pré-requisitos). O ecrã técnico mostra `10.0.2.2` ou `localhost`: o APK foi compilado sem `-PapiBaseUrl`, por isso recompilar. «Sem ligação ao servidor» com a API a responder no browser: confirmar a rede do emulador e repetir depois de a API acordar (secção 5, arranque a frio). O APK do Mobile CI (`i143-apk-debug`) **não** serve para avaliação: aponta para `http://10.0.2.2:5159`.

### P6 — Validação pós-deployment

**Pré-requisitos.** P3, P4 e P5 da mesma versão; palavras-passe das contas de avaliação (ficheiro de credenciais da submissão, fora do repositório).

**Passos.**

1. **API e versões:** `GET $api/clinica` sem token devolve 401; o marcador de versão da API e o do web (P3-A passo 4 e P4 passo 6) devolvem `True`.
2. **Início de sessão por perfil** (uma conta de cada perfil):

   ```powershell
   foreach ($c in "admin","rececao","vet.ana","aux.carla","cliente.joao") {
     $s = Read-Host -AsSecureString "Palavra-passe de $c"
     $p = [Runtime.InteropServices.Marshal]::PtrToStringBSTR([Runtime.InteropServices.Marshal]::SecureStringToBSTR($s))
     $corpo = @{ email = "$c@clinica-g08.test"; password = $p } | ConvertTo-Json
     try { $r = Invoke-RestMethod -Method Post -Uri "$api/auth/login" -ContentType "application/json" -Body $corpo
           "$c -> OK $($r.utilizador.perfil)" }
     catch { "$c -> FALHOU $($_.Exception.Response.StatusCode.value__)" }
     Remove-Variable s, p, corpo
   }
   ```

3. **Web:** iniciar sessão como Rececionista e abrir a Agenda.
4. **Fluxo completo web → API/base → app:** no web, como Veterinário (`vet.ana`), abrir o Bobi → Vacinação e registar uma administração fictícia identificada (por exemplo «Vacina validação ⟨data⟩ (fictícia)», intervalo de 30 dias). Na app, como `cliente.joao`, abrir o boletim do Bobi.
5. Registar a hora, a versão (commit e `index-….js`) e o resultado de cada passo, com uma captura dos passos 3 e 4.

**Resultado esperado.** Passo 2: admin → Administrador, rececao → Rececionista, vet.ana → Veterinario, aux.carla → AuxiliarVeterinario, cliente.joao → Cliente. Passo 3: a Agenda abre sem erros. Passo 4: a administração aparece no boletim da app, no histórico, e com a próxima administração a +30 dias.

**Critério de falha.** Qualquer perfil sem OK; o web ou a app sem dados; ou o registo do passo 4 não aparece na app. Primeiro excluir o arranque a frio (repetir depois de 2 minutos). Se a falha se mantiver e vier da versão nova, reverter (P7).

O passo 4 deixa um registo fictício na base pública: a aplicação não permite apagar administrações. Usar sempre um nome que o identifique como validação.

### P7 — Reversão para a versão anterior

Usar quando P6 falha por causa da versão nova, ou quando é detetado um defeito grave já em produção. A reversão muda o código; a base de dados fica como está.

**Pré-requisitos.** P1 (incluindo `az login`); o commit da versão anterior (`⟨commit-anterior⟩`, por exemplo do registo da última validação); aviso ao grupo da janela de reversão.

**Passos.**

1. **Compatibilidade da base:** comparar as migrações (P2, passo 1) entre `⟨commit-anterior⟩` e a versão no ar. Sem migrações novas, a mesma base serve as duas versões. Com migrações novas: as migrações do projeto só acrescentam, por isso a versão anterior normalmente funciona. Se não funcionar, é preciso repor a base (secção 6 do `04.16-ci-cd/m3-v03/README.md`), o que apaga os dados criados depois da carga de demonstração.
2. **API:** publicar `⟨commit-anterior⟩` com o P3-B (passos 1 a 3). Se existir em `main` uma execução **com sucesso** do Backend CI para esse commit, é equivalente usar *Re-run* do job 8 dessa execução.
3. **Web:** compilar e publicar `⟨commit-anterior⟩` com o P4.
4. **APK:** se a versão anterior da app for necessária, compilá-la com o P5 e substituí-la na submissão.
5. **Confirmação:** o marcador da API nova devolve `False` e o `index-….js` da versão anterior devolve `True`. Repetir o P6, passos 2 e 3.
6. **Código:** em `develop`, `git revert` do que causou o problema, por Pull Request, e depois promover para `main`, para que `main` fique igual ao que está publicado.

**Resultado esperado.** No ensaio: API em 1 min 35 s (`RuntimeSuccessful`) e web em menos de 1 minuto; sistema confirmado na versão anterior cerca de 3 minutos depois do início; dados criados na versão nova preservados.

**Critério de falha.** A versão anterior não arranca (erro de esquema no *Log stream*): fazer o passo 1 com reposição da base. A confirmação do passo 5 falha: repetir o passo 2 ou 3 do componente em causa.

#### P7-R — Regresso à versão nova (depois de corrigida ou da reversão de ensaio)

1. **API:** em *Actions → Backend CI*, abrir a execução com sucesso de `main` do commit a repor e usar *Re-run* do job «8 · Entrega no ambiente público (I104)». Em alternativa, usar o P3-B com esse commit.
2. **Web:** P4 com o mesmo commit.
3. **Confirmação:** os marcadores da versão nova devolvem `True` (P3-A passo 4 e P4 passo 6).

**Resultado esperado.** O job 8 fica em Success, a CLI dá «Project deployed» e os dois marcadores devolvem `True` (no ensaio, cerca de 3 minutos no total).

**Critério de falha.** O re-run falha: usar o P3-B. Se o problema se mantiver, ficar na versão anterior e comunicar ao Líder.

### P8 — Operação inicial

**Pré-requisitos.** Sistema publicado e validado (P6).

**Passos.**

1. **Arranque a frio:** o plano Free F1 adormece a API sem pedidos, e a base serverless entra em pausa. Antes de uma demonstração ou avaliação, abrir `$api/swagger` e esperar a resposta. O primeiro pedido pode dar 503 ou demorar cerca de 1 minuto.
2. **Acompanhamento:** App Service → *Log stream* (erros da API) e *Deployment Center* (histórico de entregas); GitHub → *Actions* e *Environments → avaliacao* (o que foi entregue e quando); Static Web App → *Overview* (estado).
3. **Limites gratuitos:** o App Service tem até 60 minutos de CPU por dia. A base pausa até ao mês seguinte se atingir o limite gratuito mensal; nesse caso os pedidos falham com erro de base de dados, e há que comunicar ao Líder.
4. **Contas de avaliação:** as palavras-passe só estão no ficheiro de credenciais da submissão. Alterá-las pela API (EP-007, Administrador) ou repondo a base, e atualizar o ficheiro.
5. **Dados:** a base pública só tem dados fictícios (I061) e os registos de validação identificados como tal. Para voltar ao estado inicial, seguir a reposição em `04.16-ci-cd/m3-v03/README.md`, secção 6.
6. **Segredos e rotação:** rodar sempre que houver suspeita de exposição, quando um elemento sai do grupo e depois da avaliação:

   | Segredo | Onde está | Como rodar |
   |---|---|---|
   | Palavra-passe do administrador SQL | Servidor `sql-clinica-g08-us` e `ClinicaDb` | *Reset password* no servidor; substituir `Password=…` em `ClinicaDb`; aplicar; confirmar com o P6, passo 2 |
   | `Jwt__Key` | App settings do App Service | Gerar com `[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(64))`; substituir e aplicar (as sessões abertas terminam) |
   | Perfil de publicação | Secret `AZURE_WEBAPP_PUBLISH_PROFILE` (ambiente `avaliacao`) | *Reset publish profile*; descarregar; substituir o secret; confirmar com o re-run do job 8 |
   | Token de deployment do Static Web App | Só no portal | *Manage deployment token → Reset token*; o antigo deixa de publicar |
   | Palavras-passe das contas de avaliação | Hashes na base; valores no ficheiro de credenciais | Passo 4 |

7. **Fim da avaliação:** bloquear as contas de avaliação (EP-008), ou apagar o grupo de recursos `rg-clinica-g08`, depois de o grupo decidir.

**Resultado esperado.** O sistema responde antes de cada sessão de avaliação. Nenhum segredo está fora dos sítios da tabela.

**Critério de falha.** A API não acorda em 5 minutos: ver o *Log stream* e o estado da base no portal; se a base estiver pausada por limite, comunicar ao Líder. Um segredo aparece num ficheiro, mensagem ou commit: rodá-lo de imediato (passo 6).

## 5. Problemas conhecidos

| Sintoma | Causa | O que fazer |
|---|---|---|
| 503 ou espera longa no primeiro pedido | Arranque a frio do plano gratuito e pausa da base | Esperar 1 a 2 minutos e repetir (P8, passo 1) |
| Grupo de recursos invisível depois de receber acesso | Atribuição «Elegível» em vez de «Ativa» | P1, passo 1 |
| Execução de `main` falhada sem alteração de código | Falha transitória do GitHub Actions | *Re-run* (P3-A, passo 3) |
| Web publicado mas com erro de rede ao iniciar sessão | Origem do web em falta no CORS da API | P1, passo 4 |
| Endereço direto (por exemplo `/agenda`) dá 404 | `staticwebapp.config.json` em falta no `dist` | P4, passo 2 |
| App sem ligação com a API a responder | APK compilado sem `-PapiBaseUrl`, ou túnel `adb reverse` antigo | P5 |
| Gradle: «SDK location not found» | Worktree nova sem `local.properties` | P5, pré-requisitos (`ANDROID_HOME`) |

## 6. Correspondência com o ensaio (I145) e com os critérios de aceitação

| Procedimento | Executado no ensaio de 2026-12-02 | Registo da I145 |
|---|---|---|
| P1 | Acesso Contributor (refeito como Ativo), criação do Static Web App, CORS | Secções 1 e 3.1; capturas 02 a 06 |
| P2 | Verificação de migrações entre `bf68c70` e `b2a01e7` (nenhuma) | Secções 3.3 e 5 |
| P3-A | Backend CI #555 em `main` (`b2a01e7`), com re-run depois de falha externa | Secção 3.3; capturas 10 e 11 |
| P3-B | `az webapp deploy` de `bf68c70` (22:03:05–22:04:40, `RuntimeSuccessful`) | Secção 5 |
| P4 | Publicação de `bf68c70` e de `b2a01e7` com o SWA CLI 2.1.0 | Secções 3.1, 3.3 e 5; captura 07 |
| P5 | APK de `f89cb32` e de `b2a01e7` com `-PapiBaseUrl` público | Secções 3.2 e 3.3; capturas 08 e 09 |
| P6 | 5 perfis OK; vacina de ensaio registada no web e vista na app | Secção 4; capturas 12 e 13 |
| P7 | Reversão para `bf68c70`, confirmada às 22:05:57, dados preservados | Secção 5; captura 14 |
| P7-R | Re-run do job 8 da #555 e web `b2a01e7`, confirmado às 22:13:21 | Secção 5; captura 15 |
| P8 | Arranque a frio observado; segredos e rotação | Secções 2, 6 e 8 |

| Critério da I057 (Backlog v06) | Onde |
|---|---|
| 1. Cada procedimento tem passos numerados, pré-requisitos, resultado esperado e critério de falha | Secção 4 (P1 a P8) |
| 2. Os passos de publicação e reversão correspondem aos efetivamente ensaiados na tarefa anterior | Secção 6 e o registo da I145 |
| 3. Inclui validação pós-deployment, operação inicial e contactos ou responsabilidades | P6, P8 e secção 3 |

## 7. Diferenças face ao procedimento da M3

O procedimento de reversão da I104 (`04.16-ci-cd/m3-v03/README.md`, secção 7, passo 2) mandava fazer o *Re-run* da última execução com sucesso de `main`. No ensaio isso não era possível: a versão anterior (`bf68c70`) nunca tinha sido entregue pela pipeline (a execução #420 falhou, e foi publicada à mão). Este guia usa por isso a publicação manual (P3-B) como caminho principal da reversão, e o *Re-run* só quando essa execução existe (P7, passo 2, e P7-R).

## 8. Histórico de versões

| Versão | Data | Alteração |
|---|---|---|
| v01 | 2026-12-02 | Primeira versão, a partir do ensaio da I145 |
| v01 (correção) | 2026-12-03 | Correções D1 e D2 da revisão: P2 deteta só migrações acrescentadas (`--diff-filter=A`); P5 indica a localização do Android SDK (`ANDROID_HOME`) |
