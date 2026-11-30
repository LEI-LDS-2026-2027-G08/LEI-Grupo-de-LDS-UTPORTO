import { expect, test, type Locator, type Page } from "@playwright/test";
import { CONTAS } from "./apoio/contas";
import { dataLisboa, dataPt, somarDias, sufixo } from "./apoio/dados";
import { pedidosA, registarPedidos, respostaDe } from "./apoio/pedidos";
import {
  idDoPaciente,
  prepararPaciente,
  type PacienteDeTeste,
} from "./apoio/procedimentos";
import { idDoBobi } from "./apoio/respostas";
import { entrarComo, terminarSessao } from "./apoio/sessao";
import { PaginaPaciente } from "./paginas/PaginaPaciente";
import { PaginaVacinacao } from "./paginas/PaginaVacinacao";

// I128 v02, secção 11 — F006: boletim de vacinas e desparasitações (W08,
// W16). Automação: I131. O ST-WEB-F006-05 (acesso por perfil) é da I132.

const ANA = CONTAS.vetAna;

/** Pedido de registo de uma administração (EP-043). */
const REGISTO = /^\/animais\/\d+\/vacinacoes$/;

/** Mensagens locais do W16 (validacaoAdministracao.ts). */
const PRODUTO_OBRIGATORIO = "O produto é obrigatório.";
const LOTE_OBRIGATORIO = "O lote é obrigatório.";
const INTERVALO_INVALIDO =
  "O intervalo, quando indicado, deve ser um número inteiro de dias entre 1 e 32767.";
/** Mensagem da API (VacinacoesService.MensagemDataFutura). */
const DATA_FUTURA = "A data de administração não pode ser futura.";
const BOLETIM_VAZIO =
  "Este paciente ainda não tem vacinações nem desparasitações registadas.";

/** Boletim do Bobi nos dados de demonstração (I128, secção 5.3). */
const BOBI = {
  antirrabica: {
    produto: "Vacina antirrábica (fictícia)",
    tipo: "Vacina",
    lote: "RB-2291",
    intervalo: 365,
  },
  polivalente: {
    produto: "Vacina polivalente (fictícia)",
    tipo: "Vacina",
    lote: "PV-1187",
    intervalo: 365,
  },
  desparasitante: {
    produto: "Desparasitante interno (fictício)",
    tipo: "Desparasitação",
    lote: "DP-0042",
    intervalo: 90,
  },
};

/** dd/mm/aaaa → aaaa-mm-dd. */
function isoDe(data: string): string {
  return data.trim().split("/").reverse().join("-");
}

/** PC-01 com vet.ana@: ficha do paciente → «Área clínica» → «Vacinação». */
async function abrirVacinacaoPelaFicha(
  page: Page,
  paciente: PacienteDeTeste,
): Promise<PaginaVacinacao> {
  await page.goto(paciente.caminho);
  await new PaginaPaciente(page).areaClinica
    .getByRole("link", { name: "Vacinação", exact: true })
    .click();
  const vacinacao = new PaginaVacinacao(page);
  await vacinacao.esperar();
  return vacinacao;
}

/** Texto das células de uma linha. */
async function celulas(linha: Locator): Promise<string[]> {
  return (await linha.locator("td").allTextContents()).map((t) => t.trim());
}

test("ST-WEB-F006-01 — Registar uma vacinação com intervalo", async ({
  page,
}) => {
  const suf = sufixo("F006-01");
  const { paciente } = await prepararPaciente(page, suf);
  await terminarSessao(page);
  const produto = `Vacina ${suf}`;
  const lote = `L-${suf}`;

  const vacinacao = await test.step("1. ficha → «Vacinação»", async () => {
    await entrarComo.veterinario(page);
    const pagina = await abrirVacinacaoPelaFicha(page, paciente);
    await expect(pagina.paciente).toContainText(paciente.nome);
    await expect(pagina.boletimVazio).toHaveText(BOLETIM_VAZIO);
    return pagina;
  });

  /** O boletim e as próximas com a vacinação registada. */
  async function verificarBoletim() {
    await expect(vacinacao.linhaDoBoletim(produto).locator("td")).toHaveText([
      "01/10/2026",
      "Vacina",
      produto,
      lote,
      "121 dias", // I142: falha provocada (temporária)
      "29/01/2027",
      ANA.nome,
    ]);
    await expect(vacinacao.linhasProximas).toHaveCount(1);
    await expect(vacinacao.linhaDasProximas(produto).locator("td")).toHaveText([
      "29/01/2027",
      "Vacina",
      produto,
    ]);
  }

  await test.step("2. registar a vacinação de 2026-10-01 com 120 dias", async () => {
    await vacinacao.preencher({
      tipo: "Vacina",
      produto,
      lote,
      data: "2026-10-01",
      intervalo: "120",
    });
    const resposta = respostaDe(page, "POST", REGISTO);
    await vacinacao.aposNovoBoletim(() => vacinacao.guardar.click());
    const registada = await resposta;
    expect(registada.status()).toBe(201);
    // A próxima administração é a calculada pela API: 2026-10-01 + 120 dias.
    expect(await registada.json()).toMatchObject({
      tipo: "Vacina",
      dataAdministracao: "2026-10-01",
      intervaloDias: 120,
      dataProximaPrevista: "2027-01-29",
    });
    await expect(vacinacao.aviso).toHaveText(
      `Vacina ${produto} registada (administrada em 01/10/2026). Próxima administração prevista: 29/01/2027.`,
    );
    await expect(vacinacao.formulario).toHaveCount(0);
    await verificarBoletim();
  });

  await test.step("3. recarregar a página", async () => {
    await page.reload();
    await vacinacao.esperar();
    await expect(vacinacao.linhasBoletim).toHaveCount(1);
    await verificarBoletim();
  });
});

test("ST-WEB-F006-02 — Registar uma desparasitação sem próxima administração", async ({
  page,
}) => {
  const suf = sufixo("F006-02");
  const { paciente } = await prepararPaciente(page, suf);
  await terminarSessao(page);
  const produto = `Desparasitante ${suf}`;
  const lote = `D-${suf}`;
  const hoje = dataLisboa(0);
  const vacinacao = new PaginaVacinacao(page);

  await test.step("1. «Vacinação» do paciente de teste", async () => {
    await entrarComo.veterinario(page);
    await vacinacao.abrir(idDoPaciente(paciente));
    await expect(vacinacao.boletimVazio).toHaveText(BOLETIM_VAZIO);
  });

  await test.step("2. registar a desparasitação sem intervalo", async () => {
    await vacinacao.preencher({
      tipo: "Desparasitação",
      produto,
      lote,
      data: hoje,
      intervalo: "",
    });
    const resposta = respostaDe(page, "POST", REGISTO);
    await vacinacao.aposNovoBoletim(() => vacinacao.guardar.click());
    const registada = await resposta;
    expect(registada.status()).toBe(201);
    expect(await registada.json()).toMatchObject({
      tipo: "Desparasitacao",
      dataAdministracao: hoje,
      intervaloDias: null,
      dataProximaPrevista: null,
    });
    await expect(vacinacao.aviso).toHaveText(
      `Desparasitação ${produto} registada (administrada em ${dataPt(hoje)}). Sem próxima administração prevista (não foi indicado intervalo).`,
    );
    await expect(vacinacao.linhaDoBoletim(produto).locator("td")).toHaveText([
      dataPt(hoje),
      "Desparasitação",
      produto,
      lote,
      "—",
      "—",
      ANA.nome,
    ]);
    // Nenhuma linha nas próximas administrações.
    await expect(vacinacao.linhasProximas).toHaveCount(0);
    await expect(vacinacao.semProximas).toBeVisible();
  });
});

test("ST-WEB-F006-03 — Recusar administrações inválidas", async ({ page }) => {
  const suf = sufixo("F006-03");
  const { paciente } = await prepararPaciente(page, suf);
  await terminarSessao(page);
  const hoje = dataLisboa(0);
  const vacinacao = new PaginaVacinacao(page);
  const pedidos = registarPedidos(page);

  await test.step("1. «Vacinação» do paciente de teste", async () => {
    await entrarComo.veterinario(page);
    await vacinacao.abrir(idDoPaciente(paciente));
    await expect(vacinacao.boletimVazio).toHaveText(BOLETIM_VAZIO);
  });

  await test.step("2a. sem produto", async () => {
    await vacinacao.preencher({
      tipo: "Vacina",
      produto: "",
      lote: `L-${suf}`,
      data: hoje,
      intervalo: "",
    });
    await vacinacao.guardar.click();
    await expect(vacinacao.produto).toHaveAccessibleDescription(
      PRODUTO_OBRIGATORIO,
    );
    expect(pedidosA(pedidos, "POST", REGISTO)).toHaveLength(0);
  });

  await test.step("2b. sem lote", async () => {
    await vacinacao.produto.fill(`Vacina ${suf}`);
    await vacinacao.lote.fill("");
    await vacinacao.guardar.click();
    await expect(vacinacao.lote).toHaveAccessibleDescription(LOTE_OBRIGATORIO);
    await expect(vacinacao.produto).not.toHaveAttribute("aria-invalid", "true");
    expect(pedidosA(pedidos, "POST", REGISTO)).toHaveLength(0);
  });

  await test.step("2c. data de amanhã: recusa da API", async () => {
    await vacinacao.lote.fill(`L-${suf}`);
    await vacinacao.data.fill(somarDias(hoje, 1));
    const resposta = respostaDe(page, "POST", REGISTO);
    await vacinacao.guardar.click();
    expect((await resposta).status()).toBe(400);
    await expect(vacinacao.erro).toContainText(DATA_FUTURA);
    await expect(vacinacao.lote).not.toHaveAttribute("aria-invalid", "true");
  });

  await test.step("2d. intervalo 0", async () => {
    await vacinacao.data.fill(hoje);
    await vacinacao.intervalo.fill("0");
    await vacinacao.guardar.click();
    // Validação local equivalente à da API («… deve ser superior a 0 dias.»).
    await expect(vacinacao.intervalo).toHaveAccessibleDescription(
      INTERVALO_INVALIDO,
    );
    // Só o pedido do caso (c) chegou à API.
    expect(pedidosA(pedidos, "POST", REGISTO)).toHaveLength(1);
    // O formulário não fica bloqueado.
    await expect(vacinacao.formulario).toBeVisible();
    await expect(vacinacao.guardar).toBeEnabled();
    await expect(vacinacao.intervalo).toBeEditable();
  });

  await test.step("3. recarregar: o boletim continua vazio", async () => {
    await page.reload();
    await vacinacao.esperar();
    await expect(vacinacao.linhasBoletim).toHaveCount(0);
    await expect(vacinacao.boletimVazio).toHaveText(BOLETIM_VAZIO);
    await expect(vacinacao.semProximas).toBeVisible();
  });
});

test("ST-WEB-F006-04 — Consultar o boletim completo do paciente", async ({
  page,
  request,
}) => {
  // As datas do boletim do Bobi são relativas ao dia em que os dados de
  // demonstração foram carregados (I061: 400, 30 e 30 dias antes). O teste
  // confirma as relações que a I128 fixa — produto, lote, intervalo,
  // Veterinário, próxima = data + intervalo, só as próximas a partir de hoje —
  // em vez das datas absolutas, que dependem do dia da carga.
  const bobi = await idDoBobi(request);
  const hoje = dataLisboa(0);
  const vacinacao = new PaginaVacinacao(page);

  const datas =
    await test.step("1. PC-01 com vet.bruno@: ficha do Bobi → «Vacinação»", async () => {
      await entrarComo.outroVeterinario(page);
      await page.goto(`/pacientes/${bobi}`);
      await new PaginaPaciente(page).areaClinica
        .getByRole("link", { name: "Vacinação", exact: true })
        .click();
      await vacinacao.esperar();
      await expect(vacinacao.paciente).toContainText("Bobi");

      const lidas: Record<keyof typeof BOBI, string> = {
        antirrabica: "",
        polivalente: "",
        desparasitante: "",
      };
      for (const chave of Object.keys(BOBI) as (keyof typeof BOBI)[]) {
        const esperado = BOBI[chave];
        const linha = vacinacao.linhaDoBoletim(esperado.produto);
        await expect(linha).toHaveCount(1);
        const [data, tipo, produto, lote, intervalo, proxima, veterinario] =
          await celulas(linha);
        expect(data).toMatch(/^\d{2}\/\d{2}\/\d{4}$/);
        expect([tipo, produto, lote, intervalo, veterinario]).toEqual([
          esperado.tipo,
          esperado.produto,
          esperado.lote,
          `${esperado.intervalo} dias`,
          ANA.nome,
        ]);
        // Próxima prevista = data de administração + intervalo (calculada pela API).
        expect(isoDe(proxima)).toBe(somarDias(isoDe(data), esperado.intervalo));
        lidas[chave] = isoDe(data);
      }

      // Do mais recente para o mais antigo.
      const ordem = (
        await vacinacao.linhasBoletim
          .locator("td:first-child")
          .allTextContents()
      ).map(isoDe);
      expect(ordem).toEqual([...ordem].sort().reverse());
      expect(lidas.polivalente).toBe(lidas.desparasitante);
      expect(lidas.antirrabica < lidas.polivalente).toBe(true);
      return lidas;
    });

  await test.step("próximas administrações a partir de hoje", async () => {
    const proximaAntirrabica = somarDias(
      datas.antirrabica,
      BOBI.antirrabica.intervalo,
    );
    const proximaPolivalente = somarDias(
      datas.polivalente,
      BOBI.polivalente.intervalo,
    );
    const proximaDesparasitante = somarDias(
      datas.desparasitante,
      BOBI.desparasitante.intervalo,
    );
    // Pré-condição dos dados: a antirrábica já passou e as outras duas não.
    expect(proximaAntirrabica < hoje).toBe(true);
    expect(proximaDesparasitante >= hoje).toBe(true);

    await expect(vacinacao.linhasProximas).toHaveCount(2);
    await expect(vacinacao.linhasProximas.locator("td:first-child")).toHaveText(
      [dataPt(proximaDesparasitante), dataPt(proximaPolivalente)],
    );
    await expect(
      vacinacao.linhaDasProximas(BOBI.desparasitante.produto).locator("td"),
    ).toHaveText([
      dataPt(proximaDesparasitante),
      "Desparasitação",
      BOBI.desparasitante.produto,
    ]);
    await expect(
      vacinacao.linhaDasProximas(BOBI.polivalente.produto).locator("td"),
    ).toHaveText([
      dataPt(proximaPolivalente),
      "Vacina",
      BOBI.polivalente.produto,
    ]);
    await expect(
      vacinacao.linhaDasProximas(BOBI.antirrabica.produto),
    ).toHaveCount(0);
  });

  await test.step("2. filtrar por Vacina e depois por Desparasitação", async () => {
    await vacinacao.aposNovoBoletim(async () => {
      await vacinacao.filtro.selectOption({ label: "Só vacinas" });
    });
    await expect(vacinacao.linhasBoletim).toHaveCount(2);
    await expect(vacinacao.linhasBoletim.locator("td:nth-child(2)")).toHaveText(
      ["Vacina", "Vacina"],
    );
    await expect(
      vacinacao.linhaDoBoletim(BOBI.desparasitante.produto),
    ).toHaveCount(0);
    await expect(vacinacao.linhasProximas).toHaveCount(1);
    await expect(vacinacao.linhasProximas).toContainText(
      BOBI.polivalente.produto,
    );

    await vacinacao.aposNovoBoletim(async () => {
      await vacinacao.filtro.selectOption({ label: "Só desparasitações" });
    });
    await expect(vacinacao.linhasBoletim).toHaveCount(1);
    await expect(vacinacao.linhasBoletim).toContainText(
      BOBI.desparasitante.produto,
    );
    await expect(vacinacao.linhasProximas).toHaveCount(1);
    await expect(vacinacao.linhasProximas).toContainText(
      BOBI.desparasitante.produto,
    );
  });
});
