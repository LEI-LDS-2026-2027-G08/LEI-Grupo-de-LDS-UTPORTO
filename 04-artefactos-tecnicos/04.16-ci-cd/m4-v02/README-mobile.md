# Pipeline do frontend mobile — m4-v02

| Campo | Valor |
|---|---|
| Projeto | Gestão de Clínica Veterinária — Grupo G08 — LDS 2026/2027 |
| Issue | I143 — Integrar a compilação, a análise estática e os testes do frontend mobile na pipeline |
| Milestone / Sprint | M4 / Sprint 08 |
| Executor / Revisor / Auditor | André Filipe Moreira Mesquita / Gonçalo Magalhães Ribeiro / Gonçalo Dinis Magalhães Teixeira |
| Plataforma de CI/CD | GitHub Actions, runner `ubuntu-latest` |
| Ficheiros em uso | `.github/workflows/mobile-ci.yml` e `.github/workflows/mobile-sistema.yml` |
| Dependências | I050 (análise estática, QG-05), I137 e I138 (testes de sistema), I103 (modelo do «Resultado da pipeline» e da proteção dos ramos) |
| Ferramentas | JDK 21 (Temurin), Gradle 9.6.0 (wrapper), Android Gradle Plugin 9.4.1, ktlint 1.5.0, Android Lint 9.4.1, JUnit 4, MockK, Robolectric, Compose UI Test, emulador Android API 37 |

## 1. Conteúdo desta pasta

| Ficheiro nesta pasta | Caminho no repositório | Origem |
|---|---|---|
| `workflows/mobile-ci.yml` | `.github/workflows/mobile-ci.yml` | Criado na I050 (análise estática); completado na I143 |
| `workflows/mobile-sistema.yml` | `.github/workflows/mobile-sistema.yml` | Criado na I137, atualizado na I138; na I143 passa a workflow reutilizável |
| `README-mobile.md` | — | Este documento |

A pipeline do backend continua documentada na m3-v03.

## 2. Etapas

| Job | Nome na verificação | O que faz | Artefacto (30 dias) | Falha quando |
|---|---|---|---|---|
| `alteracoes` | Alterações ao mobile | Compara o commit com a base (Pull Request: o ramo de destino; push: o commit anterior) e decide que etapas correm | — | Erro do próprio job |
| `analise-estatica` | Análise estática (QG-05) | `./gradlew ktlintCheck lintDebug` com a configuração da I050 | `i050-analise-estatica-mobile` (relatórios do ktlint e do Android Lint) | Qualquer violação do ktlint ou do Android Lint |
| `testes-unitarios` | Testes unitários e de componentes | `./gradlew testDebugUnitTest`, com o resumo dos totais na execução | `i143-testes-unitarios-mobile` (JUnit XML e relatório HTML) | Qualquer teste falhado |
| `compilacao` | Compilação do APK | `./gradlew assembleDebug`, com o tamanho e o SHA-256 do APK no resumo | `i143-apk-debug` (`app-debug.apk`) | Erro de compilação ou APK em falta |
| `sistema` | Testes de sistema / sistema | Workflow reutilizável `mobile-sistema.yml`: emulador API 37 sem interface, API e SQL Server criados na execução, 30 cenários (I137 e I138), duas vezes | `i137-testes-sistema-mobile` (resultado, JUnit, registos, capturas das falhas) | Menos de 30 aprovados ou qualquer falha, em qualquer uma das duas execuções |
| `resultado` | **Resultado da pipeline mobile** | Junta o resultado de todas as etapas numa só verificação | — | Uma etapa necessária falhou, foi cancelada ou não correu |

## 3. Quando corre cada etapa

O workflow corre em **cada push** (qualquer ramo), em **cada Pull Request** para `develop` ou `main` e à mão. Não há filtro de caminhos no evento, pelo mesmo motivo do backend (descrição da pipeline m3, secção 3): uma verificação obrigatória que não corresse deixaria o Pull Request à espera para sempre. O job «Alterações ao mobile» decide o que é preciso.

| Alterações | Análise, testes unitários e APK | Testes de sistema |
|---|---|---|
| `src/frontend-mobile/**` ou os workflows do mobile | Sim | Sim, no Pull Request e em `develop`/`main` |
| Só `src/backend/**`, os dados de demonstração (04.13) ou a ação `preparar-dotnet` | Não | Sim, no Pull Request e em `develop`/`main` |
| Só documentos ou outros componentes | Não | Não |
| Execução manual ou primeiro push de um ramo novo | Sim | Sim (manual) / não (push) |

Num push para um ramo de trabalho, os testes de sistema não correm, porque o emulador demora cerca de 15 minutos. Correm no Pull Request desse ramo. Uma etapa que não era necessária aparece como «não necessária» no «Resultado da pipeline mobile» e não o faz falhar. Uma etapa necessária que não correu faz falhar o resultado.

### Cache

Os jobs com Gradle usam a cache do `actions/setup-java` (`cache: gradle`), com as dependências e os plugins do Gradle. Os testes de componentes usam uma cache própria para as imagens Android do Robolectric (`~/.m2/repository/org/robolectric`). Antes da cache, duas execuções no evento push falharam por erros de rede ao descarregar, e não por erros do código: o plugin `foojay-resolver-convention` (PR #306) e o `android-all` do Robolectric (PR #305). As mesmas etapas passaram nas execuções da PR com o mesmo código. Com a cache, estas transferências deixam de acontecer em cada execução.

## 4. Bloqueio do merge

Como no backend, só uma verificação junta todas as etapas: **«Resultado da pipeline mobile»**. Para bloquear o merge, tem de ser acrescentada às verificações obrigatórias do ruleset **«G08 - Proteger main e develop»** (descrição da pipeline m3, secção 9), ao lado do «Resultado da pipeline» do backend. Só um administrador do repositório pode alterar o ruleset.

| Regra | Valor a acrescentar |
|---|---|
| Verificação obrigatória | `Resultado da pipeline mobile` |

Com essa regra, um Pull Request só pode ser integrado se a análise, os testes unitários, a compilação e os testes de sistema do mobile passarem, ou não forem necessários.

## 5. Instalar o APK produzido

1. Na execução, em **Summary → Artifacts**, descarregar `i143-apk-debug` e extrair `app-debug.apk`.
2. Com o emulador aberto: `adb install -r app-debug.apk`.
3. O APK de debug usa a API em `http://10.0.2.2:5159`, o backend local visto do emulador. Para usar `localhost`, com `adb reverse tcp:5159 tcp:5159`, compila-se localmente com `-PapiBaseUrl=http://localhost:5159` (README de `src/frontend-mobile`).

## 6. Segurança

- `permissions: contents: read` e `persist-credentials: false` em todos os *checkouts*.
- Ações de terceiros fixadas pelo commit (`actions/checkout`, `actions/upload-artifact`), como no backend.
- Nenhum secret: os testes de sistema geram as credenciais na execução e retiram-nas dos registos (I137 e I138).

## 7. Evidências

Capturas em `04-artefactos-tecnicos/04.16-ci-cd/m4-s08-i143-evidencias/`. As três falhas provocadas foram feitas em ramos descartáveis a partir da versão da PR #298 (`26dfa69`), cada um com uma só alteração, e abertas como PR para `develop` com o título «[NÃO INTEGRAR]». Depois das capturas, foram fechadas sem merge e os ramos apagados.

| N.º | Execução | Alteração | Resultado na execução da PR (`pull_request`) | Merge | Capturas |
|---|---|---|---|---|---|
| E0 | Regra do ruleset | `Resultado da pipeline mobile` acrescentado às verificações obrigatórias por um administrador (2026-12-01) | O check aparece com a etiqueta «Required» | — | `…-e0-regra-obrigatoria-pr298.png` |
| E1 | Sucesso — PR #298 | Pipeline completa da I143 | As 5 etapas e o «Resultado da pipeline mobile» com sucesso; testes de sistema 30/30 em duas execuções | Permitido pelas verificações (falta a aprovação do Revisor) | `…-e1-sucesso-checks-pr298.png` |
| E2 | Falha de análise — PR #305 | `ApiClient.kt`: `aguardar()` volta a `private` (SyntheticAccessor) | Só «Análise estática (QG-05)» falha; «Resultado da pipeline mobile» falha | **Bloqueado** | `…-e2-analise-*.png` |
| E3 | Falha de teste — PR #306 | Teste unitário `FalhaProvocadaI143Test` que falha de propósito | Só «Testes unitários e de componentes» falha; «Resultado da pipeline mobile» falha | **Bloqueado** | `…-e3-teste-*.png` |
| E4 | Falha de compilação — PR #307 | `FalhaProvocadaI143.kt` com um erro de tipos | Falham todas as etapas que compilam (análise, testes unitários, APK e testes de sistema); «Resultado da pipeline mobile» falha | **Bloqueado** | `…-e4-compilacao-*.png` |

Em cada PR de falha, a caixa do merge mostra «Merging is blocked», com o «Resultado da pipeline mobile» marcado como **Required** e a falhar. O botão «Squash and merge» fica inativo. A aprovação do Revisor, que também falta nessas PR, não chega para desbloquear: com o check obrigatório vermelho, o GitHub não deixa integrar.

Nas execuções do evento `push` dos mesmos ramos houve duas falhas que não vinham da alteração provocada, mas da rede. Na PR #305, os testes unitários falharam porque o Robolectric não conseguiu descarregar o `android-all` (`IOException` em `MavenArtifactFetcher`). Na PR #306, a análise estática falhou porque não foi possível resolver o plugin `foojay-resolver-convention`. As mesmas etapas passaram na execução `pull_request`, com o mesmo código. Foram estas falhas que levaram à cache descrita na secção 3.
