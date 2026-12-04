# Instructions

- Following Playwright test failed.
- Explain why, be concise, respect Playwright best practices.
- Provide a snippet of code with the fix, if possible.

# Test info

- Name: i135-intervalo-temporario.spec.ts >> ST-WEB-F006-01 — Registar uma vacinação com intervalo
- Location: tests/sistema/i135-intervalo-temporario.spec.ts:79:1

# Error details

```
Error: expect(locator).toContainText(expected) failed

Locator: locator('.app-utilizador')
Expected substring: "Rita Rececionista (demonstração) · Rececionista"
Timeout: 10000ms
Error: element(s) not found

Call log:
  - Expect "toContainText" locator('.app-utilizador') with timeout 10000ms
  - waiting for locator('.app-utilizador')

```

```yaml
- main:
  - heading "Iniciar sessão" [level=1]
  - alert: Email ou palavra-passe incorretos.
  - text: Email
  - textbox "Email": rececao@clinica-g08.test
  - text: Palavra-passe
  - textbox "Palavra-passe"
  - button "Entrar"
```

# Test source

```ts
  1  | import { expect, type Page } from "@playwright/test";
  2  | import { LayoutApp } from "../paginas/LayoutApp";
  3  | import { PaginaLogin } from "../paginas/PaginaLogin";
  4  | import { CONTAS, senhaDe, type Conta } from "./contas";
  5  | 
  6  | /** Credenciais de uma conta criada pelo próprio cenário. */
  7  | export interface ContaCriada {
  8  |   email: string;
  9  |   senha: string;
  10 |   nome: string;
  11 |   perfil: string;
  12 | }
  13 | 
  14 | /**
  15 |  * PC-01 — Iniciar sessão como <conta>. Espera que o cabeçalho mostre o nome
  16 |  * e o perfil e que «Terminar sessão» esteja visível.
  17 |  */
  18 | export async function iniciarSessao(
  19 |   page: Page,
  20 |   conta: Conta | ContaCriada,
  21 | ): Promise<void> {
  22 |   const senha = "senha" in conta ? conta.senha : senhaDe(conta);
  23 |   const login = new PaginaLogin(page);
  24 |   await login.abrir();
  25 |   await login.preencherEEntrar(conta.email, senha);
  26 |   const layout = new LayoutApp(page);
> 27 |   await expect(layout.cabecalho).toContainText(
     |                                  ^ Error: expect(locator).toContainText(expected) failed
  28 |     `${conta.nome} · ${conta.perfil}`,
  29 |   );
  30 |   await expect(layout.terminarSessao).toBeVisible();
  31 | }
  32 | 
  33 | /** PC-02 — Terminar sessão e esperar pelo ecrã «Iniciar sessão». */
  34 | export async function terminarSessao(page: Page): Promise<void> {
  35 |   await new LayoutApp(page).terminarSessao.click();
  36 |   await expect(new PaginaLogin(page).titulo).toBeVisible();
  37 | }
  38 | 
  39 | /** Ajudante de autenticação por perfil (critério 4 da I129). */
  40 | export const entrarComo = {
  41 |   administrador: (page: Page) => iniciarSessao(page, CONTAS.admin),
  42 |   rececionista: (page: Page) => iniciarSessao(page, CONTAS.rececao),
  43 |   veterinario: (page: Page) => iniciarSessao(page, CONTAS.vetAna),
  44 |   auxiliar: (page: Page) => iniciarSessao(page, CONTAS.auxCarla),
  45 |   /** Dr. Bruno: o segundo Veterinário (I130). */
  46 |   outroVeterinario: (page: Page) => iniciarSessao(page, CONTAS.vetBruno),
  47 |   /** Diogo: Auxiliar sem a autorização de registo de apoio (I130). */
  48 |   auxiliarSemApoio: (page: Page) => iniciarSessao(page, CONTAS.auxDiogo),
  49 | };
  50 | 
```