import { expect, type Locator, type Page } from "@playwright/test";
import { URL_API } from "../apoio/ambiente";

/** W16 — Boletim de vacinação e desparasitação do paciente (EP-042, EP-043). */
export class PaginaVacinacao {
  readonly titulo: Locator;
  /** «Paciente: <nome> · <espécie>». */
  readonly paciente: Locator;
  readonly registarAdministracao: Locator;
  /** Formulário «Registar vacinação ou desparasitação». */
  readonly formulario: Locator;
  readonly tipo: Locator;
  readonly produto: Locator;
  readonly lote: Locator;
  readonly data: Locator;
  readonly intervalo: Locator;
  readonly guardar: Locator;
  /** Faixa de erro da API dentro do formulário (FormErro). */
  readonly erro: Locator;
  /** Mensagem depois de registar. */
  readonly aviso: Locator;
  /** Filtro «Mostrar». */
  readonly filtro: Locator;
  readonly proximas: Locator;
  readonly linhasProximas: Locator;
  readonly semProximas: Locator;
  readonly boletim: Locator;
  readonly linhasBoletim: Locator;
  readonly boletimVazio: Locator;
  private readonly aCarregar: Locator;

  constructor(private readonly page: Page) {
    this.titulo = page.getByRole("heading", {
      name: "Vacinação e desparasitação",
      level: 1,
    });
    this.paciente = page
      .locator("main p.detalhe-conta")
      .filter({ hasText: /^Paciente:/ });
    this.registarAdministracao = page.getByRole("button", {
      name: "Registar administração",
    });
    this.formulario = page.getByRole("form", {
      name: "Registar vacinação ou desparasitação",
    });
    this.tipo = this.formulario.getByLabel("Tipo", { exact: true });
    this.produto = this.formulario.getByLabel("Produto", { exact: true });
    this.lote = this.formulario.getByLabel("Lote", { exact: true });
    this.data = this.formulario.getByLabel("Data de administração");
    this.intervalo = this.formulario.getByLabel(
      "Intervalo até à próxima, em dias (opcional)",
    );
    this.guardar = this.formulario.getByRole("button", {
      name: "Guardar",
      exact: true,
    });
    this.erro = this.formulario.locator("div.form-erro");
    this.aviso = page.locator("main p.sucesso");
    this.filtro = page.getByLabel("Mostrar", { exact: true });
    this.proximas = page.getByRole("region", {
      name: "Próximas administrações",
    });
    this.linhasProximas = this.proximas.locator("tbody tr");
    this.semProximas = this.proximas.getByText(
      "Sem próximas administrações previstas.",
    );
    this.boletim = page.getByRole("region", { name: "Boletim", exact: true });
    this.linhasBoletim = this.boletim.locator("tbody tr");
    this.boletimVazio = this.boletim.locator("p.tabela-vazia");
    this.aCarregar = page
      .getByRole("status")
      .filter({ hasText: "A carregar…" });
  }

  async abrir(animalId: string | number): Promise<void> {
    await this.page.goto(`/pacientes/${animalId}/vacinacao`);
    await this.esperar();
  }

  /** Espera que o boletim pedido mais recentemente esteja no ecrã. */
  async esperar(): Promise<void> {
    await this.titulo.waitFor();
    await expect(this.aCarregar).toHaveCount(0);
    await expect(this.boletim).toBeVisible();
  }

  /**
   * Executa uma ação que volta a pedir o boletim (EP-042) e espera pela
   * resposta e pelo ecrã atualizado.
   */
  async aposNovoBoletim(acao: () => Promise<void>): Promise<void> {
    const resposta = this.page.waitForResponse(
      (r) =>
        r.request().method() === "GET" &&
        /^\/animais\/\d+\/vacinacoes$/.test(new URL(r.url()).pathname) &&
        r.url().startsWith(URL_API),
    );
    await acao();
    await resposta;
    await this.esperar();
  }

  /** Abre o formulário e preenche-o (os campos vazios ficam vazios). */
  async preencher(dados: {
    tipo: "Vacina" | "Desparasitação";
    produto: string;
    lote: string;
    data: string;
    intervalo: string;
  }): Promise<void> {
    if (!(await this.formulario.isVisible())) {
      await this.registarAdministracao.click();
    }
    await this.tipo.selectOption({ label: dados.tipo });
    await this.produto.fill(dados.produto);
    await this.lote.fill(dados.lote);
    await this.data.fill(dados.data);
    await this.intervalo.fill(dados.intervalo);
  }

  /** Linha do boletim de um produto. */
  linhaDoBoletim(produto: string): Locator {
    return this.linhasBoletim.filter({ hasText: produto });
  }

  /** Linha das próximas administrações de um produto. */
  linhaDasProximas(produto: string): Locator {
    return this.linhasProximas.filter({ hasText: produto });
  }
}
