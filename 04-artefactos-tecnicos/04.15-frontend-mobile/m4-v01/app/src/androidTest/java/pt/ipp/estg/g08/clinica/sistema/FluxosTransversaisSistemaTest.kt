package pt.ipp.estg.g08.clinica.sistema

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.ParcelFileDescriptor
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.core.content.edit
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import pt.ipp.estg.g08.clinica.AppContainer
import pt.ipp.estg.g08.clinica.core.config.AppConfig
import pt.ipp.estg.g08.clinica.navegacao.AppNavHost
import pt.ipp.estg.g08.clinica.ui.theme.GestãoDeClínicaVeterináriaTheme

private const val API = "http://localhost:5159"
private const val ESPERA_MS = 30_000L
private const val RETENCAO_MAXIMA_S = 20L
private const val MSG_SEM_LIGACAO = "Sem ligação ao servidor. Verifique a sua ligação à rede."
private const val MSG_ERRO_SERVIDOR = "Ocorreu um erro no servidor. Tente novamente mais tarde."
private const val MSG_SO_CLIENTES = "Esta aplicação destina-se apenas a clientes da clínica."
private const val MSG_SESSAO_TERMINOU = "A sua sessão terminou. Inicie sessão novamente."

/** Corpo técnico devolvido pelo intermediário no ST-MOB-TRV-05; nada dele pode aparecer no ecrã. */
private const val CORPO_ERRO_500 =
    "{\"type\":\"https://tools.ietf.org/html/rfc9110#section-15.6.1\"," +
        "\"title\":\"An error occurred while processing your request.\",\"status\":500," +
        "\"detail\":\"System.InvalidOperationException: " +
        "falha provocada pela I138 em GET /me/animais\"," +
        "\"traceId\":\"00-i138-traco\"}"

/** Um pedido feito pela aplicação, como o intermediário o viu (sem guardar o token). */
class PedidoRegistado(
    val metodo: String,
    val caminho: String,
    val codigo: Int,
    val autorizacao: String?,
)

/** Uma resposta real retida até o teste verificar o estado de carregamento (ST-MOB-TRV-06). */
class RespostaRetida(val caminho: String) {
    val porta = CountDownLatch(1)
}

/**
 * Intermediário no cliente HTTP da aplicação (secção 13.2 da I136): regista os pedidos e,
 * quando pedido pelo teste, recusa a ligação (TRV-03, TRV-04), devolve 500 só a
 * `GET /me/animais` (TRV-05) ou retém a resposta real (TRV-06, F001-07). Fora disso, todos
 * os pedidos seguem para o backend real; nunca devolve dados simulados.
 */
class Intermediario : Interceptor {
    val pedidos = CopyOnWriteArrayList<PedidoRegistado>()
    val retidas = CopyOnWriteArrayList<RespostaRetida>()

    @Volatile
    var semLigacao = false

    @Volatile
    var erroServidorEmAnimais = false

    @Volatile
    var reterRespostas = false
        set(valor) {
            field = valor
            if (!valor) retidas.forEach { it.porta.countDown() }
        }

    override fun intercept(chain: Interceptor.Chain): Response {
        val pedido = chain.request()
        val caminho = pedido.url.encodedPath
        if (semLigacao) {
            // Registado com código 0: o pedido não chegou ao backend.
            pedidos += PedidoRegistado(pedido.method, caminho, 0, pedido.header("Authorization"))
            throw ConnectException("Ligação recusada pelo intermediário de teste (I138).")
        }
        val resposta =
            if (erroServidorEmAnimais && pedido.method == "GET" && caminho == "/me/animais") {
                Response.Builder()
                    .request(pedido)
                    .protocol(Protocol.HTTP_1_1)
                    .code(500)
                    .message("Internal Server Error")
                    .body(CORPO_ERRO_500.toResponseBody("application/problem+json".toMediaType()))
                    .build()
            } else {
                chain.proceed(pedido)
            }
        pedidos +=
            PedidoRegistado(pedido.method, caminho, resposta.code, pedido.header("Authorization"))
        if (reterRespostas) {
            val retida = RespostaRetida(caminho)
            retidas += retida
            try {
                // Libertada pelo teste depois de verificar o indicador; o limite evita bloquear a execução.
                retida.porta.await(RETENCAO_MAXIMA_S, TimeUnit.SECONDS)
            } finally {
                retidas -= retida
            }
        }
        return resposta
    }
}

/**
 * I136, secção 13.1: os 12 cenários atribuídos à I138 (sessão, perfis internos, isolamento entre
 * Clientes, falhas de rede e erros), contra a API e o SQL reais preparados pelo orquestrador
 * `tests/sistema/executar.py`.
 *
 * "Fechar e reabrir a aplicação" é feito descartando os ViewModels e o contentor de dependências
 * e criando-os de novo, como num novo arranque do processo: só o que a aplicação guardou no
 * dispositivo (a sessão cifrada) sobrevive.
 *
 * Os membros chamados a partir da regra de teste não são privados, para não exigir acessores
 * sintéticos (Android Lint, SyntheticAccessor; I050).
 */
@RunWith(AndroidJUnit4::class)
class FluxosTransversaisSistemaTest {
    private val compose = createAndroidComposeRule<SistemaTestActivity>()
    private val instrumentacao = InstrumentationRegistry.getInstrumentation()
    private val argumentos = InstrumentationRegistry.getArguments()
    private val rede = Intermediario()
    private lateinit var dados: JSONObject
    private var container: AppContainer? = null
    private var donoAtual: ViewModelStoreOwner? = null

    /** Reposição antes de cada cenário; a falha é capturada antes de fechar a Activity. */
    private val ambiente = TestRule { base, descricao ->
        object : Statement() {
            override fun evaluate() {
                try {
                    preparar()
                    base.evaluate()
                } catch (falha: Throwable) {
                    capturarFalha(descricao)
                    throw falha
                } finally {
                    fecharAplicacao()
                }
            }
        }
    }

    @get:Rule
    val regras: RuleChain = RuleChain.outerRule(compose).around(ambiente)

    fun preparar() {
        val ligacao = URL("http://localhost:5160/reset").openConnection() as HttpURLConnection
        ligacao.requestMethod = "POST"
        ligacao.setRequestProperty("Authorization", "Bearer ${argumento("tokenPreparacao")}")
        ligacao.connectTimeout = 120_000
        ligacao.readTimeout = 120_000
        try {
            check(ligacao.responseCode == 200) { "Falhou a preparação da base isolada." }
            dados = JSONObject(ligacao.inputStream.bufferedReader().use { it.readText() })
        } finally {
            ligacao.disconnect()
        }
        // PC-03: aplicação sem sessão guardada.
        val sessao = instrumentacao.targetContext.getSharedPreferences(
            "sessao",
            Context.MODE_PRIVATE,
        )
        sessao.edit(commit = true) { clear() }
        check(sessao.all.isEmpty()) { "Não foi possível limpar a sessão guardada." }
        abrirAplicacao()
    }

    /** Fecha a aplicação: descarta a interface, os ViewModels e o contentor (sem apagar dados). */
    fun fecharAplicacao() {
        val dono = donoAtual ?: return
        donoAtual = null
        container = null
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent { }
            dono.viewModelStore.clear()
        }
        compose.waitForIdle()
    }

    /** Abre a aplicação como num arranque novo: só a sessão guardada no dispositivo se mantém. */
    fun abrirAplicacao() {
        fecharAplicacao()
        val contexto = instrumentacao.targetContext
        val cliente = OkHttpClient.Builder().addInterceptor(rede).build()
        val novo = AppContainer(contexto, AppConfig(API), cliente)
        val dono = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        container = novo
        donoAtual = dono
        compose.activityRule.scenario.onActivity { activity ->
            activity.setContent {
                CompositionLocalProvider(LocalViewModelStoreOwner provides dono) {
                    GestãoDeClínicaVeterináriaTheme {
                        AppNavHost(novo)
                    }
                }
            }
        }
    }

    fun argumento(nome: String): String =
        requireNotNull(argumentos.getString(nome)) { "Argumento de instrumentação em falta: $nome" }

    fun esperar(matcher: SemanticsMatcher) {
        compose.waitUntil(ESPERA_MS) {
            compose.onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun texto(valor: String) {
        esperar(hasText(valor, substring = true))
    }

    fun ausente(valor: String) {
        compose.onAllNodesWithText(valor, substring = true, useUnmergedTree = true)
            .assertCountEquals(0)
    }

    fun semEtiqueta(tag: String) {
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).assertCountEquals(0)
    }

    fun clicar(tag: String) {
        esperar(hasTestTag(tag))
        compose.onNodeWithTag(tag).performClick()
    }

    fun credenciais(email: String, senha: String) {
        esperar(hasTestTag("m01-email"))
        compose.onNodeWithTag("m01-email").performTextReplacement(email)
        compose.onNodeWithTag("m01-password").performTextReplacement(senha)
        clicar("m01-entrar")
    }

    fun entrar(conta: String = "joao") {
        val senha = if (conta ==
            "maria"
        ) {
            argumento("senhaClienteMaria")
        } else {
            argumento("senhaClienteJoao")
        }
        credenciais("cliente.$conta@clinica-g08.test", senha)
        esperar(hasTestTag("m02-lista-animais"))
    }

    fun sair() {
        clicar("nav-terminar-sessao")
        esperar(hasTestTag("m01-aviso"))
        compose.onNodeWithTag("m01-aviso").assertTextEquals("Terminou a sessão.")
    }

    /** Erro de um ecrã (EstadoVista ou arranque), com «Tentar novamente». */
    fun erroNoEcra(mensagem: String) {
        esperar(hasTestTag("estado-erro"))
        compose.onNodeWithTag("estado-erro").assertTextEquals(mensagem)
        compose.onNodeWithTag("estado-tentar-novamente").assertExists()
    }

    /** Carrega em «Tentar novamente» e espera pelo novo pedido ao [caminho] (prefixo). */
    fun tentarNovamente(caminho: String) {
        val antes = rede.pedidos.size
        clicar("estado-tentar-novamente")
        compose.waitUntil(ESPERA_MS) {
            rede.pedidos.drop(antes).any { it.caminho.startsWith(caminho) }
        }
    }

    fun esperarPedido(metodo: String, caminho: String, codigo: Int, depoisDe: Int = 0) {
        compose.waitUntil(ESPERA_MS) {
            rede.pedidos.drop(depoisDe).any {
                it.metodo == metodo && it.caminho == caminho && it.codigo == codigo
            }
        }
    }

    fun esperarRetida(caminho: String) {
        compose.waitUntil(ESPERA_MS) { rede.retidas.any { it.caminho.startsWith(caminho) } }
    }

    fun libertar(caminho: String) {
        rede.retidas.filter { it.caminho.startsWith(caminho) }.forEach { it.porta.countDown() }
    }

    /** Sessão guardada no dispositivo, lida com o mesmo `TokenStorage` da aplicação. */
    fun sessaoGuardada(): String? {
        val armazenamento = requireNotNull(container).tokenStorage
        return runBlocking { armazenamento.obter() }?.token
    }

    /** Pedido feito pelo teste diretamente ao backend real, com o token indicado. */
    fun pedidoDireto(metodo: String, caminho: String, token: String): Int {
        val ligacao = URL(API + caminho).openConnection() as HttpURLConnection
        ligacao.requestMethod = metodo
        ligacao.setRequestProperty("Authorization", "Bearer $token")
        ligacao.connectTimeout = 30_000
        ligacao.readTimeout = 30_000
        if (metodo == "POST") {
            ligacao.doOutput = true
            ligacao.setFixedLengthStreamingMode(0)
            ligacao.outputStream.close()
        }
        return try {
            ligacao.responseCode
        } finally {
            ligacao.disconnect()
        }
    }

    fun naoAutenticado() {
        esperar(hasTestTag("m01-email"))
        semEtiqueta("nav-animais")
        semEtiqueta("m02-lista-animais")
    }

    // Falso positivo do SdCardPath (I050): o caminho é usado em comandos da shell do
    // dispositivo (screencap), não em acesso a ficheiros pela aplicação, e é o que o
    // orquestrador tests/sistema/executar.py recolhe com adb pull.
    @SuppressLint("SdCardPath")
    fun capturarFalha(descricao: Description) {
        runCatching {
            val execucao = argumento("idExecucao")
            require(execucao.matches(Regex("[A-Za-z0-9-]+")))
            val pasta = "/sdcard/Download/i137/$execucao"
            val nome = descricao.methodName.replace(Regex("[^A-Za-z0-9_-]"), "_")
            for (comando in listOf("mkdir -p $pasta", "screencap -p $pasta/$nome.png")) {
                ParcelFileDescriptor.AutoCloseInputStream(
                    instrumentacao.uiAutomation.executeShellCommand(comando),
                ).use { it.readBytes() }
            }
        }.onFailure { println("Não foi possível guardar a captura: ${it.javaClass.simpleName}") }
    }

    @Test
    fun `ST-MOB-F001-05`() {
        val contas = listOf(
            "admin@clinica-g08.test" to "senhaAdmin",
            "rececao@clinica-g08.test" to "senhaRececao",
            "vet.ana@clinica-g08.test" to "senhaVetAna",
            "aux.carla@clinica-g08.test" to "senhaAuxCarla",
        )
        for ((email, argumentoSenha) in contas) {
            val antes = rede.pedidos.size
            credenciais(email, argumento(argumentoSenha))
            esperarPedido("POST", "/auth/login", 200, antes)
            esperar(hasText(MSG_SO_CLIENTES))
            compose.onNodeWithTag("m01-erro").assertTextEquals(MSG_SO_CLIENTES)
            // O token recebido é revogado no servidor (EP-002) e nada fica guardado.
            esperarPedido("POST", "/auth/logout", 204, antes)
            semEtiqueta("nav-animais")
            assertNull(sessaoGuardada())
            abrirAplicacao()
            naoAutenticado()
            assertNull(sessaoGuardada())
        }
        assertFalse(rede.pedidos.any { it.caminho.startsWith("/me/") })
    }

    @Test
    fun `ST-MOB-F001-06`() {
        entrar()
        val token = requireNotNull(sessaoGuardada())
        val antes = rede.pedidos.size
        sair()
        esperarPedido("POST", "/auth/logout", 204, antes)
        val logout = rede.pedidos.drop(antes).first { it.caminho == "/auth/logout" }
        // Sem mostrar o token na mensagem de falha.
        assertTrue(
            "O fim de sessão não usou o token da sessão.",
            logout.autorizacao == "Bearer $token",
        )
        assertEquals(401, pedidoDireto("GET", "/auth/me", token))
        assertNull(sessaoGuardada())
        abrirAplicacao()
        naoAutenticado()
    }

    @Test
    fun `ST-MOB-F001-07`() {
        entrar()
        assertNotNull(sessaoGuardada())
        fecharAplicacao()
        rede.reterRespostas = true
        val antes = rede.pedidos.size
        abrirAplicacao()
        esperarRetida("/auth/me")
        // Indicador de arranque enquanto a sessão guardada é confirmada (EP-003).
        compose.onNodeWithTag("estado-a-carregar").assertExists()
        semEtiqueta("m01-email")
        rede.reterRespostas = false
        esperar(hasTestTag("m02-lista-animais"))
        texto("Bobi")
        texto("Mia")
        esperarPedido("GET", "/auth/me", 200, antes)
        assertFalse(rede.pedidos.drop(antes).any { it.caminho == "/auth/login" })
    }

    @Test
    fun `ST-MOB-F001-08`() {
        clicar("m01-abrir-tecnico")
        clicar("tecnico-guardar-teste")
        esperar(hasText("Sessão guardada (cifrada): Sim"))
        assertNotNull(sessaoGuardada())
        val antes = rede.pedidos.size
        abrirAplicacao()
        esperarPedido("GET", "/auth/me", 401, antes)
        esperar(hasTestTag("m01-aviso"))
        compose.onNodeWithTag("m01-aviso").assertTextEquals(MSG_SESSAO_TERMINOU)
        naoAutenticado()
        assertNull(sessaoGuardada())
    }

    @Test
    fun `ST-MOB-F001-09`() {
        entrar()
        val token = requireNotNull(sessaoGuardada())
        assertEquals(204, pedidoDireto("POST", "/auth/logout", token))
        val antes = rede.pedidos.size
        clicar("nav-consultas")
        esperarPedido("GET", "/me/consultas", 401, antes)
        esperar(hasTestTag("m01-aviso"))
        compose.onNodeWithTag("m01-aviso").assertTextEquals(MSG_SESSAO_TERMINOU)
        naoAutenticado()
        assertNull(sessaoGuardada())
        abrirAplicacao()
        naoAutenticado()
    }

    @Test
    fun `ST-MOB-TRV-01`() {
        val kiko = dados.getInt("kiko")
        entrar("maria")
        texto("Kiko")
        listOf("Bobi", "Mia").forEach(::ausente)
        clicar("nav-consultas")
        esperar(hasTestTag("m04-lista-futuras"))
        listOf("Kiko", dados.getString("dataConsultaTexto"), "11:00").forEach(::texto)
        listOf("Bobi", "Mia", "10:00").forEach(::ausente)
        clicar("m04-separador-historico")
        esperar(hasTestTag("m04-lista-historico"))
        listOf("03/11/2026", "Confirmada", "Kiko").forEach(::texto)
        listOf("Bobi", "Mia", "14/10/2026", "20/10/2026", "05/11/2026").forEach(::ausente)
        clicar("nav-animais")
        clicar("m02-animal-$kiko")
        clicar("m03-ver-boletim")
        texto("Desparasitante externo (fictício)")
        listOf("polivalente", "antirrábica", dados.getString("produtoVacina")).forEach(::ausente)
        // Troca de conta no mesmo dispositivo.
        clicar("nav-terminar-sessao")
        esperar(hasTestTag("m01-email"))
        entrar("joao")
        texto("Bobi")
        texto("Mia")
        ausente("Kiko")
        clicar("nav-consultas")
        esperar(hasTestTag("m04-lista-futuras"))
        texto("Bobi")
        listOf("Kiko", "11:00").forEach(::ausente)
        clicar("m04-separador-historico")
        esperar(hasTestTag("m04-lista-historico"))
        listOf("Kiko", "03/11/2026", "Confirmada").forEach(::ausente)
        assertTrue(rede.pedidos.none { it.codigo == 403 })
    }

    @Test
    fun `ST-MOB-TRV-02`() {
        val antes = rede.pedidos.size
        entrar()
        listOf("nav-animais", "nav-consultas", "nav-terminar-sessao").forEach {
            compose.onNodeWithTag(it).assertExists()
        }
        val internas = listOf(
            "Despesas", "Agenda", "Pacientes", "Clientes", "Funcionários", "Registo clínico",
            "Internamento", "Criar", "Alterar", "Eliminar", "Marcar consulta", "Confirmar",
            "Cancelar", "Registar",
        )
        internas.forEach(::ausente)
        clicar("nav-consultas")
        esperar(hasTestTag("m04-lista-futuras"))
        internas.forEach(::ausente)
        clicar("m04-separador-historico")
        esperar(hasTestTag("m04-lista-historico"))
        internas.forEach(::ausente)
        clicar("nav-animais")
        clicar("m02-animal-${dados.getInt("bobi")}")
        esperar(hasTestTag("m03-nome"))
        internas.forEach(::ausente)
        clicar("m03-ver-consultas")
        esperar(hasTestTag("m04-lista-futuras"))
        internas.forEach(::ausente)
        clicar("m04-voltar")
        clicar("m03-ver-boletim")
        esperar(hasTestTag("m06-historico"))
        internas.forEach(::ausente)
        val feitos = rede.pedidos.drop(antes)
        assertTrue(feitos.isNotEmpty())
        val fora = feitos.filterNot {
            it.caminho.startsWith("/auth/") ||
                it.caminho.startsWith("/me/")
        }
        assertTrue("Pedidos fora de /auth/ e /me/: ${fora.map { it.caminho }}", fora.isEmpty())
        assertTrue(feitos.none { it.metodo != "GET" && it.caminho.startsWith("/me/") })
    }

    @Test
    fun `ST-MOB-TRV-03`() {
        val kiko = dados.getInt("kiko")
        entrar("maria")
        // M03 sem ligação: erro, nova tentativa ainda sem ligação, recuperação.
        rede.semLigacao = true
        clicar("m02-animal-$kiko")
        erroNoEcra(MSG_SEM_LIGACAO)
        tentarNovamente("/me/animais/$kiko")
        erroNoEcra(MSG_SEM_LIGACAO)
        compose.onNodeWithTag("nav-consultas").assertIsEnabled()
        rede.semLigacao = false
        tentarNovamente("/me/animais/$kiko")
        esperar(hasTestTag("m03-nome"))
        compose.onNodeWithTag("m03-nome").assertTextEquals("Kiko")
        // M04 sem ligação, nos dois separadores.
        rede.semLigacao = true
        clicar("nav-consultas")
        erroNoEcra(MSG_SEM_LIGACAO)
        tentarNovamente("/me/consultas")
        erroNoEcra(MSG_SEM_LIGACAO)
        clicar("m04-separador-historico")
        erroNoEcra(MSG_SEM_LIGACAO)
        rede.semLigacao = false
        tentarNovamente("/me/consultas")
        esperar(hasTestTag("m04-lista-historico"))
        texto("03/11/2026")
        clicar("m04-separador-futuras")
        erroNoEcra(MSG_SEM_LIGACAO)
        tentarNovamente("/me/consultas")
        esperar(hasTestTag("m04-lista-futuras"))
        texto(dados.getString("dataConsultaTexto"))
        // A sessão manteve-se durante as falhas.
        compose.onNodeWithTag("nav-terminar-sessao").assertExists()
        semEtiqueta("m01-email")
        assertNotNull(sessaoGuardada())
    }

    @Test
    fun `ST-MOB-TRV-04`() {
        // Passo 1: início de sessão sem ligação.
        rede.semLigacao = true
        credenciais("cliente.joao@clinica-g08.test", argumento("senhaClienteJoao"))
        esperar(hasTestTag("m01-erro"))
        compose.onNodeWithTag("m01-erro").assertTextEquals(MSG_SEM_LIGACAO)
        semEtiqueta("nav-animais")
        assertNull(sessaoGuardada())
        // Passo 2: com ligação, inicia sessão e fecha a aplicação.
        rede.semLigacao = false
        entrar()
        fecharAplicacao()
        // Passo 3: arranque sem ligação mantém a sessão guardada.
        rede.semLigacao = true
        abrirAplicacao()
        erroNoEcra(MSG_SEM_LIGACAO)
        semEtiqueta("m01-email")
        assertNotNull(sessaoGuardada())
        // Passo 4: com ligação, «Tentar novamente» abre a área autenticada sem pedir credenciais.
        rede.semLigacao = false
        tentarNovamente("/auth/me")
        esperar(hasTestTag("m02-lista-animais"))
        texto("Bobi")
        semEtiqueta("m01-email")
    }

    @Test
    fun `ST-MOB-TRV-05`() {
        rede.erroServidorEmAnimais = true
        credenciais("cliente.joao@clinica-g08.test", argumento("senhaClienteJoao"))
        erroNoEcra(MSG_ERRO_SERVIDOR)
        val tecnicos =
            listOf(
                "500",
                "InvalidOperationException",
                "/me/animais",
                "traceId",
                "Internal Server Error",
                "rfc9110",
            )
        tecnicos.forEach(::ausente)
        tentarNovamente("/me/animais")
        erroNoEcra(MSG_ERRO_SERVIDOR)
        tecnicos.forEach(::ausente)
        assertTrue(rede.pedidos.count { it.caminho == "/me/animais" && it.codigo == 500 } >= 2)
        // A sessão mantém-se: sem o erro provocado, os dados aparecem.
        rede.erroServidorEmAnimais = false
        tentarNovamente("/me/animais")
        esperar(hasTestTag("m02-lista-animais"))
        texto("Bobi")
        compose.onNodeWithTag("nav-terminar-sessao").assertExists()
        assertNotNull(sessaoGuardada())
    }

    @Test
    fun `ST-MOB-TRV-06`() {
        rede.reterRespostas = true
        credenciais("cliente.joao@clinica-g08.test", argumento("senhaClienteJoao"))
        // Início de sessão: botão inativo e indicador enquanto o pedido não termina.
        esperarRetida("/auth/login")
        compose.onNodeWithTag("m01-entrar").assertIsNotEnabled()
        compose.onAllNodesWithTag("estado-a-carregar", useUnmergedTree = true).fetchSemanticsNodes()
            .let { assertTrue(it.isNotEmpty()) }
        libertar("/auth/login")
        // M02: indicador até chegarem os dados.
        esperarRetida("/me/animais")
        esperar(hasTestTag("estado-a-carregar"))
        semEtiqueta("m02-lista-animais")
        libertar("/me/animais")
        esperar(hasTestTag("m02-lista-animais"))
        semEtiqueta("estado-a-carregar")
        // M04: indicador até chegarem os dados.
        clicar("nav-consultas")
        esperarRetida("/me/consultas")
        esperar(hasTestTag("estado-a-carregar"))
        rede.reterRespostas = false
        esperar(hasTestTag("m04-lista-futuras"))
        semEtiqueta("estado-a-carregar")
    }

    @Test
    fun `ST-MOB-TRV-07`() {
        entrar()
        val token = requireNotNull(sessaoGuardada())
        // O ficheiro de preferências da sessão só tem dados cifrados.
        val ficheiro = File(instrumentacao.targetContext.dataDir, "shared_prefs/sessao.xml")
        compose.waitUntil(ESPERA_MS) {
            ficheiro.exists() &&
                ficheiro.readText().contains("name=\"sessao\"")
        }
        val conteudo = ficheiro.readText()
        listOf(
            token,
            "cliente.joao",
            "@clinica-g08.test",
            "\"token\"",
            "Cliente",
            "expiraEm",
        ).forEach {
            assertFalse("O ficheiro da sessão contém texto em claro.", conteudo.contains(it))
        }
        sair()
        clicar("m01-abrir-tecnico")
        esperar(hasTestTag("tecnico-sessao"))
        compose.onNodeWithTag("tecnico-sessao").assertTextEquals("Sessão guardada (cifrada): Não")
        val comToken = compose.onAllNodesWithText(token, substring = true, useUnmergedTree = true)
        assertTrue("O token aparece no ecrã técnico.", comToken.fetchSemanticsNodes().isEmpty())
        // Dados da sessão excluídos das cópias de segurança (allowBackup=false) na build testada.
        val flags = instrumentacao.targetContext.applicationInfo.flags
        assertEquals(0, flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }
}
