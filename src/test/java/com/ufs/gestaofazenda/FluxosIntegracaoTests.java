package com.ufs.gestaofazenda;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import com.ufs.gestaofazenda.DTO.*;
import com.ufs.gestaofazenda.Entity.*;
import com.ufs.gestaofazenda.Repository.*;
import com.ufs.gestaofazenda.Service.*;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FluxosIntegracaoTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired SetupService setupService;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entidades;
    @Autowired UsuarioRepository usuarios;
    @Autowired FuncionarioRepository funcionarios;
    @Autowired PartidaEstoqueRepository partidas;
    @Autowired LancamentoRepository lancamentos;
    @Autowired CompraRepository compras;
    @Autowired VinculoAnimalLoteRepository vinculos;
    @Autowired TarefaRepository tarefas;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder;
    Long codFazenda;
    Long codFuncionario;

    @BeforeEach
    void preparar() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest()));
        var r = new SetupDTO.Request(
                "Fazenda Teste",
                new BigDecimal("200"),
                "Sergipe",
                "Responsável",
                "Dono",
                "dono",
                "Senha-Segura-123!");
        setupService.inicializar(r);
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                "dono",
                                "n/a",
                                List.of(new SimpleGrantedAuthority("ROLE_PROPRIETARIO"))));
        var u = usuarios.findByLoginIgnoreCase("dono").orElseThrow();
        codFazenda = u.getFuncionario().getFazenda().getFazendaId();
        codFuncionario = u.getFuncionario().getFuncionarioId();
    }

    @AfterEach
    void limpar() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    JsonNode enviar(String caminho, Object dados) throws Exception {
        return enviar(caminho, dados, UUID.randomUUID().toString());
    }

    JsonNode enviar(String caminho, Object dados, String chave) throws Exception {
        String corpo =
                mvc.perform(
                                post("/api/" + caminho)
                                        .with(user("dono").roles("PROPRIETARIO"))
                                        .with(csrf())
                                        .header("Idempotency-Key", chave)
                                        .contentType("application/json")
                                        .content(mapper.writeValueAsBytes(dados)))
                        .andExpect(status().is2xxSuccessful())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return corpo.isBlank() ? mapper.nullNode() : mapper.readTree(corpo);
    }

    Map<String, Object> item() {
        return new LinkedHashMap<>(
                Map.of(
                        "nome",
                        "Ração",
                        "categoria",
                        "RACAO",
                        "unidadeMedida",
                        "kg",
                        "estoqueMinimo",
                        2));
    }

    long novoLote(String identificacao) throws Exception {
        long pasto =
                enviar(
                                "pastagens",
                                Map.of(
                                        "identificacao",
                                        "P-" + identificacao,
                                        "descricao",
                                        "Pasto físico"))
                        .get("pastagemId")
                        .asLong();
        return enviar(
                        "lotes",
                        Map.of(
                                "identificacao",
                                identificacao,
                                "codPastagemAtual",
                                pasto,
                                "dtaFormacao",
                                LocalDate.now().minusDays(30)))
                .get("loteId")
                .asLong();
    }

    long novaSafra() throws Exception {
        long talhao =
                enviar(
                                "talhoes",
                                Map.of(
                                        "identificacao",
                                        "T-1",
                                        "areaHectares",
                                        10,
                                        "descricaoLimites",
                                        "Cerca norte"))
                        .get("talhaoId")
                        .asLong();
        return enviar(
                        "safras",
                        Map.of(
                                "codTalhao",
                                talhao,
                                "identificacao",
                                "Milho-2026",
                                "cultura",
                                "Milho",
                                "areaPlantadaHa",
                                10,
                                "dtaInicio",
                                LocalDate.now().minusDays(20)))
                .get("safraId")
                .asLong();
    }

    long entrada(long item, String validade) throws Exception {
        return enviar(
                        "estoque/partidas",
                        Map.of(
                                "codItem",
                                item,
                                "dtaEntrada",
                                LocalDate.now().minusDays(15),
                                "dtaValidade",
                                validade,
                                "quantidadeInicial",
                                10,
                                "valorUnitarioOrigem",
                                3,
                                "unidade",
                                "kg",
                                "referenciaOrigem",
                                UUID.randomUUID().toString()))
                .get("partidaEstoqueId")
                .asLong();
    }

    @Test
    void setupProtegeSenhaEContaInicial() {
        var u = usuarios.findByLoginIgnoreCase("dono").orElseThrow();
        assertThat(encoder.matches("Senha-Segura-123!", u.getSenhaHash())).isTrue();
        assertThat(u.getFazendas()).hasSize(1);
        assertThatThrownBy(() -> setupService.inicializar(new SetupDTO.Request(null, null, null, null, null, null, null)))
                .hasMessageContaining("já foi concluída");
    }

    @Test
    void proprietarioCriaContaEAdministraVariasFazendasIsoladas() throws Exception {
        TestSecurityContextHolder.clearContext();
        String email = "proprietaria@example.com";
        String senha = "Senha-Cadastro-123!";
        String cadastro = mapper.writeValueAsString(
                new CadastroProprietarioDTO("Ana da Silva", email, senha));
        mvc.perform(post("/api/cadastro/proprietario").with(anonymous()).with(csrf())
                        .contentType("application/json").content(cadastro))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/auth/login").with(anonymous())
                        .param("login", email).param("senha", "incorreta"))
                .andExpect(redirectedUrl("/fazendaweb/login.html?erro"));
        var login = mvc.perform(post("/api/auth/login").with(anonymous())
                        .param("login", email).param("senha", senha))
                .andExpect(redirectedUrl("/fazendaweb/principal.html"))
                .andReturn();
        var sessao = (org.springframework.mock.web.MockHttpSession)
                login.getRequest().getSession(false);
        assertThat(sessao).isNotNull();

        mvc.perform(get("/api/sessao").session(sessao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.primeiraFazendaPendente").value(true))
                .andExpect(jsonPath("$.termosUso").doesNotExist());
        mvc.perform(get("/fazendaweb/principal.html").session(sessao))
                .andExpect(redirectedUrl("/fazendaweb/cadastroGerais/cadastrarPropriedade.html"));
        mvc.perform(get("/api/usuarios").session(sessao))
                .andExpect(status().isForbidden());

        String primeira = mapper.writeValueAsString(Map.of(
                "nome", "Fazenda da Serra", "areaHectares", 25,
                "localizacao", "Sergipe", "responsavel", "Ana da Silva"));
        var resultado = mvc.perform(post("/api/cadastro/primeira-fazenda")
                        .session(sessao).with(csrf()).contentType("application/json").content(primeira))
                .andExpect(status().isCreated()).andReturn();
        long primeiraId = mapper.readTree(resultado.getResponse().getContentAsString())
                .get("fazendaId").asLong();

        String segunda = mapper.writeValueAsString(Map.of(
                "nome", "Fazenda do Vale", "areaHectares", 35,
                "localizacao", "Bahia", "responsavel", "Ana da Silva"));
        var criada = mvc.perform(post("/api/fazendas").session(sessao).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType("application/json").content(segunda))
                .andExpect(status().isCreated()).andReturn();
        long segundaId = mapper.readTree(criada.getResponse().getContentAsString())
                .get("fazendaId").asLong();

        mvc.perform(get("/api/sessao").session(sessao).header("X-Fazenda-Id", segundaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codFazenda").value(segundaId))
                .andExpect(jsonPath("$.primeiraFazendaPendente").value(false));
        mvc.perform(get("/api/fazendas").session(sessao))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/sessao").session(sessao).header("X-Fazenda-Id", codFazenda))
                .andExpect(status().isForbidden());
        assertThat(usuarios.findByLoginIgnoreCase(email).orElseThrow().getFazendas())
                .extracting(Fazenda::getFazendaId).containsExactlyInAnyOrder(primeiraId, segundaId);
    }

    @Test
    void doisProprietariosGerenciamAcessosEPropriedadesIsoladas() throws Exception {
        TestSecurityContextHolder.clearContext();
        String senha = "Senha-Fluxo-Acesso-123!";
        var a = criarEAutenticarProprietario("gestor-a@example.com", senha);
        var b = criarEAutenticarProprietario("gestor-b@example.com", senha);
        long fazendaA = criarPrimeiraFazenda(a, "Fazenda A");
        long fazendaB = criarPrimeiraFazenda(b, "Fazenda B");
        assertThat(fazendaA).isNotEqualTo(fazendaB);
        var contaA = usuarios.findByLoginIgnoreCase("gestor-a@example.com").orElseThrow();
        assertThat(contaA.getFuncionario()).isNull();
        assertThat(contaA.getFazendas()).extracting(Fazenda::getFazendaId).containsExactly(fazendaA);

        long cargoA = gravarContaAcesso(a, "/api/cargos", Map.of(
                "nome", "Equipe de campo", "atribuicoes", "Atividades de campo", "custoHoraReferencia", 10))
                .get("cargoId").asLong();
        long funcionarioGerente = gravarContaAcesso(a, "/api/funcionarios", Map.of(
                "codCargo", cargoA, "nome", "Gerente A", "horarioTrabalho", "Diurno"))
                .get("funcionarioId").asLong();
        long funcionarioOperador = gravarContaAcesso(a, "/api/funcionarios", Map.of(
                "codCargo", cargoA, "nome", "Operador A", "horarioTrabalho", "Diurno"))
                .get("funcionarioId").asLong();

        var dadosGerente = new UsuarioDTO.Request(null, funcionarioGerente,
                "gerente-a@example.com", Perfil.GERENTE_CAMPO, senha, Set.of(fazendaA));
        mvc.perform(post("/api/usuarios").session(a).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType("application/json").content(mapper.writeValueAsBytes(
                                new UsuarioDTO.Request(null, funcionarioGerente,
                                        "invalido@example.com", Perfil.PROPRIETARIO, senha, Set.of(fazendaA)))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/usuarios").session(a).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType("application/json").content(mapper.writeValueAsBytes(
                                new UsuarioDTO.Request(null, funcionarioGerente, "invalido@example.com",
                                        Perfil.GERENTE_CAMPO, senha, Set.of(fazendaA, fazendaB)))))
                .andExpect(status().isBadRequest());
        var gerenteCriado = gravarContaAcesso(a, "/api/usuarios", dadosGerente);
        assertThat(gerenteCriado.get("email").asText()).isEqualTo("gerente-a@example.com");
        long contaOperador = gravarContaAcesso(a, "/api/usuarios", new UsuarioDTO.Request(null, funcionarioOperador,
                "operador-a@example.com", Perfil.OPERADOR, senha, Set.of(fazendaA))).get("usuarioId").asLong();

        var gerente = autenticar("gerente-a@example.com", senha);
        var operador = autenticar("operador-a@example.com", senha);
        mvc.perform(get("/api/sessao").session(gerente))
                .andExpect(jsonPath("$.perfil").value("GERENTE_CAMPO"))
                .andExpect(jsonPath("$.codFazenda").value(fazendaA));
        mvc.perform(get("/api/sessao").session(operador))
                .andExpect(jsonPath("$.perfil").value("OPERADOR"))
                .andExpect(jsonPath("$.codFazenda").value(fazendaA));
        mvc.perform(get("/api/funcionarios").session(gerente)).andExpect(status().isOk());
        mvc.perform(get("/api/usuarios").session(gerente)).andExpect(status().isForbidden());
        mvc.perform(patch("/api/cargos/" + cargoA + "/desativacao").session(gerente).with(csrf())
                        .header("Idempotency-Key", "gerente-nao-inativa-cargo"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/cargos/" + cargoA + "/desativacao").session(b).with(csrf())
                        .header("Idempotency-Key", "outra-fazenda-nao-inativa-cargo"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/tarefas").session(operador)).andExpect(status().isOk());
        mvc.perform(get("/api/fluxo-caixa").session(operador)
                        .param("dtaInicio", "2026-01-01").param("dtaFim", "2026-01-31"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/tarefas").session(operador).header("X-Fazenda-Id", fazendaB))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/funcionarios/" + funcionarioGerente).session(b))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/fazendas").session(b))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].fazendaId").value(fazendaB));

        String rotaConta = "/api/usuarios/" + contaOperador;
        mvc.perform(patch(rotaConta + "/desativacao").session(a).with(csrf())
                        .header("Idempotency-Key", "desativar-operador-a"))
                .andExpect(status().isNoContent());
        mvc.perform(patch(rotaConta + "/reativacao").session(gerente).with(csrf())
                        .header("Idempotency-Key", "gerente-reativar-operador-a"))
                .andExpect(status().isForbidden());
        mvc.perform(patch(rotaConta + "/reativacao").session(b).with(csrf())
                        .header("Idempotency-Key", "outra-fazenda-reativar-operador-a"))
                .andExpect(status().isNotFound());
        mvc.perform(patch(rotaConta + "/reativacao").session(a).with(csrf())
                        .header("Idempotency-Key", "reativar-operador-a"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/sessao").session(operador)).andExpect(status().isUnauthorized());
        operador = autenticar("operador-a@example.com", senha);
        mvc.perform(post("/api/auth/logout").session(operador).with(csrf()))
                .andExpect(redirectedUrl("/fazendaweb/login.html?logout"));
        assertThat(operador.isInvalid()).isTrue();
        mvc.perform(get("/api/sessao").with(anonymous())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/sessao").session(autenticar("operador-a@example.com", senha)))
                .andExpect(jsonPath("$.perfil").value("OPERADOR"));
    }

    private org.springframework.mock.web.MockHttpSession criarEAutenticarProprietario(
            String email, String senha) throws Exception {
        var cadastro = new CadastroProprietarioDTO("Pessoa proprietária", email, senha);
        mvc.perform(post("/api/cadastro/proprietario").with(anonymous()).with(csrf())
                        .contentType("application/json").content(mapper.writeValueAsBytes(cadastro)))
                .andExpect(status().isCreated());
        var sessao = autenticar(email, senha);
        mvc.perform(get("/api/sessao").session(sessao))
                .andExpect(jsonPath("$.primeiraFazendaPendente").value(true));
        return sessao;
    }

    private org.springframework.mock.web.MockHttpSession autenticar(String login, String senha)
            throws Exception {
        return (org.springframework.mock.web.MockHttpSession) mvc.perform(
                        post("/api/auth/login").with(anonymous()).param("login", login).param("senha", senha))
                .andExpect(redirectedUrl("/fazendaweb/principal.html"))
                .andReturn().getRequest().getSession(false);
    }

    private long criarPrimeiraFazenda(org.springframework.mock.web.MockHttpSession sessao, String nome)
            throws Exception {
        return gravarContaAcesso(sessao, "/api/cadastro/primeira-fazenda", Map.of(
                "nome", nome, "areaHectares", 25, "localizacao", "Sergipe", "responsavel", "Responsável"))
                .get("fazendaId").asLong();
    }

    private JsonNode gravarContaAcesso(org.springframework.mock.web.MockHttpSession sessao, String rota,
            Object payload) throws Exception {
        return mapper.readTree(mvc.perform(post(rota).session(sessao).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType("application/json").content(mapper.writeValueAsBytes(payload)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void idsLongDtoPlanoNaoExpoeSenhaNemEntidadeRelacionada() throws Exception {
        var r =
                mvc.perform(get("/api/usuarios").with(user("dono").roles("PROPRIETARIO")))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(r)
                .contains("usuarioId", "codFuncionario", "codFazendas")
                .doesNotContain("senhaHash", "funcionario\":{");
        assertThat(Animal.class.getMethod("getAnimalId").getReturnType()).isEqualTo(Long.class);
    }

    @Test
    void impedeTalhaoMaiorQueFazendaEValidaTiposJakarta() throws Exception {
        mvc.perform(
                        post("/api/talhoes")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "area")
                                .contentType("application/json")
                                .content("{\"identificacao\":\"T\",\"areaHectares\":201}"))
                .andExpect(status().isBadRequest());
        mvc.perform(
                        post("/api/animais")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "invalid")
                                .contentType("application/json")
                                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reenvioRetornaMesmoResultadoSemNovaEntrada() throws Exception {
        var primeiro = enviar("estoque/itens", item(), "item-unico");
        var segundo = enviar("estoque/itens", item(), "item-unico");
        assertThat(segundo).isEqualTo(primeiro);
        var mudado = item();
        mudado.put("nome", "Outro");
        mvc.perform(
                        post("/api/estoque/itens")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "item-unico")
                                .contentType("application/json")
                                .content(mapper.writeValueAsBytes(mudado)))
                .andExpect(status().isConflict());
    }

    @Test
    void atualizaMeuPerfilSemTrocarSenhaEmBrancoERevogaSessoesQuandoCredenciaisMudam()
            throws Exception {
        TestSecurityContextHolder.clearContext();
        String senhaInicial = "Senha-Segura-123!";
        String novaSenha = "Senha-nova-perfil123";
        var sessao = autenticar("dono", senhaInicial);
        var outraSessao = autenticar("dono", senhaInicial);
        String rota = "/api/meu-perfil";

        mvc.perform(get(rota).session(sessao))
                .andExpect(status().isOk()).andExpect(jsonPath("$.login").value("dono"));
        byte[] alerta = mapper.writeValueAsBytes(
                new MeuPerfilDTO.Alteracao(null, "alertas@example.com", null, ""));
        mvc.perform(put(rota).session(sessao).contentType("application/json").content(alerta))
                .andExpect(status().isForbidden());
        mvc.perform(put(rota).session(sessao).with(csrf())
                        .contentType("application/json").content(alerta))
                .andExpect(status().isOk()).andExpect(jsonPath("$.exigeNovoLogin").value(false));

        byte[] semSenhaAtual = mapper.writeValueAsBytes(
                new MeuPerfilDTO.Alteracao("novo@example.com", "outro@example.com", null, ""));
        mvc.perform(put(rota).session(sessao).with(csrf())
                        .contentType("application/json").content(semSenhaAtual))
                .andExpect(status().isBadRequest());
        mvc.perform(get(rota).session(sessao))
                .andExpect(jsonPath("$.login").value("dono"))
                .andExpect(jsonPath("$.emailAlertas").value("alertas@example.com"));

        byte[] trocaSenha = mapper.writeValueAsBytes(
                new MeuPerfilDTO.Alteracao(null, "alertas@example.com", senhaInicial, novaSenha));
        mvc.perform(put(rota).session(sessao).with(csrf())
                        .contentType("application/json").content(trocaSenha))
                .andExpect(status().isOk()).andExpect(jsonPath("$.exigeNovoLogin").value(true));
        assertThat(sessao.isInvalid()).isTrue();
        mvc.perform(get(rota).session(outraSessao)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").with(anonymous()).param("login", "dono").param("senha", senhaInicial))
                .andExpect(redirectedUrl("/fazendaweb/login.html?erro"));

        var renovada = autenticar("dono", novaSenha);
        byte[] trocaLogin = mapper.writeValueAsBytes(
                new MeuPerfilDTO.Alteracao("novo@example.com", "alertas@example.com", novaSenha, ""));
        mvc.perform(put(rota).session(renovada).with(csrf())
                        .contentType("application/json").content(trocaLogin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.exigeNovoLogin").value(true));
        mvc.perform(get(rota).session(autenticar("novo@example.com", novaSenha)))
                .andExpect(jsonPath("$.login").value("novo@example.com"))
                .andExpect(jsonPath("$.emailAlertas").value("alertas@example.com"));
    }

    @Test
    void cadastrosInativosPodemSerReativadosComMesmoId() throws Exception {
        long cargo = enviar("cargos", Map.of("nome", "Cargo reversível", "atribuicoes", "Campo",
                "custoHoraReferencia", 20)).get("cargoId").asLong();
        long funcionario = enviar("funcionarios", Map.of("nome", "Funcionário reversível", "codCargo", cargo,
                "horarioTrabalho", "Dia")).get("funcionarioId").asLong();
        long item = enviar("estoque/itens", item()).get("itemEstoqueId").asLong();
        long fornecedor = enviar("fornecedores", Map.of("identificacao", "Fornecedor reversível",
                "contato", "Contato")).get("fornecedorId").asLong();
        long maquina = enviar("maquinas", Map.of("identificacao", "Trator reversível", "modelo", "Trator",
                "ano", 2020)).get("maquinaId").asLong();
        long alerta = enviar("configuracoes-alerta", Map.of("diasVacina", 1, "diasValidade", 2,
                "diasManutencao", 3, "margemHoras", 4, "margemKm", 5)).get("configuracaoAlertaId").asLong();
        long talhao = enviar("talhoes", Map.of("identificacao", "Talhão reversível",
                "areaHectares", 3)).get("talhaoId").asLong();
        long pasto = enviar("pastagens", Map.of("identificacao", "Pasto reversível",
                "descricao", "Pasto")).get("pastagemId").asLong();
        long fazenda = enviar("fazendas", Map.of("nome", "Fazenda reversível", "areaHectares", 15,
                "localizacao", "Sergipe", "responsavel", "Pessoa")).get("fazendaId").asLong();

        mvc.perform(patch("/api/cargos/" + cargo + "/desativacao")
                        .with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "cargo-tem-funcionario"))
                .andExpect(status().isConflict());
        alterarSituacaoCadastro("/api/funcionarios/" + funcionario, false);
        alterarSituacaoCadastro("/api/cargos/" + cargo, false);
        mvc.perform(post("/api/funcionarios").with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "usar-cargo-inativo")
                        .contentType("application/json").content(mapper.writeValueAsBytes(Map.of(
                                "nome", "Outro", "codCargo", cargo, "horarioTrabalho", "Dia"))))
                .andExpect(status().isBadRequest());
        alterarSituacaoCadastro("/api/cargos/" + cargo, true);
        alterarSituacaoCadastro("/api/funcionarios/" + funcionario, true);
        for (String rota : List.of("/api/estoque/itens/" + item, "/api/fornecedores/" + fornecedor,
                "/api/maquinas/" + maquina, "/api/configuracoes-alerta/" + alerta, "/api/talhoes/" + talhao,
                "/api/pastagens/" + pasto, "/api/fazendas/" + fazenda)) {
            alterarSituacaoCadastro(rota, false);
            if (rota.startsWith("/api/fazendas/")) {
                mvc.perform(get("/api/animais").with(user("dono").roles("PROPRIETARIO"))
                                .header("X-Fazenda-Id", fazenda))
                        .andExpect(status().isForbidden());
                mvc.perform(patch("/api/fazendas/" + codFazenda + "/desativacao")
                                .with(user("dono").roles("PROPRIETARIO")).with(csrf())
                                .header("Idempotency-Key", "ultima-fazenda"))
                        .andExpect(status().isConflict());
            }
            alterarSituacaoCadastro(rota, true);
        }
    }

    private void alterarSituacaoCadastro(String rota, boolean ativo) throws Exception {
        mvc.perform(patch(rota + (ativo ? "/reativacao" : "/desativacao"))
                        .with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", UUID.randomUUID().toString()))
                .andExpect(status().isNoContent());
        String statusCampo = rota.contains("/fazendas/") || rota.contains("/pastagens/") ? "ativa" : "ativo";
        mvc.perform(get(rota).with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$." + statusCampo).value(ativo));
    }

    @Test
    void baixaAnimalEEncerraLoteSemPerderHistorico() throws Exception {
        long lote = novoLote("L-CICLO");
        LocalDate hoje = LocalDate.now();
        LocalDate entrada = hoje.minusDays(2);
        LocalDate nascimento = entrada.minusYears(2);
        var criado = enviar("animais", Map.of(
                "identificacao", "A-CICLO", "especie", "Bovino", "raca", "Nelore",
                "peso", 250, "codLoteAtual", lote, "dtaNascimento", nascimento,
                "dtaEntrada", entrada, "idadeMeses", 3));
        long animal = criado.get("animalId").asLong();
        assertThat(criado.get("idadeMeses").asInt()).isEqualTo(24);

        String rotaLote = "/api/lotes/" + lote + "/encerramento";
        String rotaAnimal = "/api/animais/" + animal + "/baixa";
        mvc.perform(patch(rotaLote).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "encerrar-preenchido"))
                .andExpect(status().isConflict());
        String baixa = mapper.writeValueAsString(Map.of("motivo", "VENDA"));
        for (int i = 0; i < 2; i++) {
            mvc.perform(patch(rotaAnimal).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                            .header("Idempotency-Key", "baixar-animal")
                            .contentType("application/json").content(baixa))
                    .andExpect(status().isNoContent());
        }
        mvc.perform(get("/api/animais/" + animal).with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.motivoBaixa").value("VENDA"))
                .andExpect(jsonPath("$.codLoteAtual").doesNotExist());
        assertThat(vinculos.findByAnimal_AnimalIdAndDtaFimIsNull(animal)).isEmpty();

        mvc.perform(patch(rotaLote).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "encerrar-vazio"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/lotes/" + lote).with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$.ativo").value(false))
                .andExpect(jsonPath("$.dtaEncerramento").value(hoje.toString()));
        enviar("pesagens", Map.of("codAnimal", animal, "dtaPesagem", entrada.plusDays(1), "peso", 251));
        mvc.perform(post("/api/pesagens").with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "pesar-apos-baixa")
                        .contentType("application/json").content(mapper.writeValueAsBytes(
                                Map.of("codAnimal", animal, "dtaPesagem", hoje, "peso", 260))))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/animais").with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "animal-em-lote-encerrado")
                        .contentType("application/json").content(mapper.writeValueAsBytes(Map.of(
                                "identificacao", "Outro animal", "especie", "Bovino", "raca", "Nelore",
                                "peso", 250, "codLoteAtual", lote, "dtaEntrada", hoje))))
                .andExpect(status().isBadRequest());

        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM auditorias WHERE entidade='Animal' AND registro_id=? AND tipo_evento='BAIXA'",
                Long.class, animal)).isEqualTo(1L);
        String reativarAnimal = "/api/animais/" + animal + "/reativacao";
        mvc.perform(patch(reativarAnimal).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "reativar-com-lote-encerrado"))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/lotes/" + lote + "/reativacao")
                        .with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "reativar-lote"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/lotes/" + lote).with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.dtaEncerramento").doesNotExist());
        mvc.perform(patch(reativarAnimal).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "reativar-animal"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/animais/" + animal).with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.codLoteAtual").value(lote))
                .andExpect(jsonPath("$.dtaBaixa").doesNotExist())
                .andExpect(jsonPath("$.motivoBaixa").doesNotExist());
        assertThat(vinculos.findByAnimal_AnimalIdAndDtaFimIsNull(animal)).isPresent();
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM auditorias WHERE entidade='Animal' AND registro_id=? "
                        + "AND tipo_evento IN ('BAIXA', 'REATIVACAO')", Long.class, animal)).isEqualTo(2L);
        mvc.perform(get("/api/pesagens").with(user("dono").roles("PROPRIETARIO")))
                .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(patch(rotaAnimal).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "baixar-animal-novamente")
                        .contentType("application/json").content(baixa))
                .andExpect(status().isNoContent());
        LocalDate ontem = hoje.minusDays(1);
        jdbc.update("UPDATE animais SET dta_baixa=? WHERE id=?", ontem, animal);
        jdbc.update("UPDATE vinculos_animal_lote SET data_fim=? WHERE cod_animal=?", ontem, animal);
        entidades.clear();
        mvc.perform(patch(reativarAnimal).with(user("dono").roles("PROPRIETARIO")).with(csrf())
                        .header("Idempotency-Key", "reativar-animal-apos-um-dia"))
                .andExpect(status().isNoContent());
        assertThat(vinculos.findByAnimal_AnimalIdAndDtaFimIsNull(animal).orElseThrow().getDtaInicio())
                .isEqualTo(hoje);
        assertThat(jdbc.queryForObject(
                "SELECT count(*) FROM vinculos_animal_lote WHERE cod_animal=? AND data_fim=?",
                Long.class, animal, ontem)).isEqualTo(1L);
    }

    @Test
    void transferenciaPreservaVinculoEEventosAnteriores() throws Exception {
        long origem = novoLote("L-1"), destino = novoLote("L-2");
        long animal =
                enviar(
                                "animais",
                                Map.of(
                                        "identificacao",
                                        "BR-1",
                                        "especie",
                                        "Bovino",
                                        "raca",
                                        "Nelore",
                                        "peso",
                                        180,
                                        "dtaEntrada",
                                        LocalDate.now().minusDays(10),
                                        "codLoteAtual",
                                        origem))
                        .get("animalId")
                        .asLong();
        enviar(
                "animais/" + animal + "/transferencias",
                Map.of("codLoteDestino", destino, "dtaOperacao", LocalDate.now()));
        var historico =
                vinculos.findAll().stream()
                        .filter(v -> v.getAnimal().getAnimalId().equals(animal))
                        .toList();
        assertThat(historico).hasSize(2);
        assertThat(historico)
                .anySatisfy(
                        v -> {
                            assertThat(v.getLote().getLoteId()).isEqualTo(origem);
                            assertThat(v.getDtaFim()).isEqualTo(LocalDate.now().minusDays(1));
                        });
        assertThat(historico)
                .anySatisfy(
                        v -> {
                            assertThat(v.getLote().getLoteId()).isEqualTo(destino);
                            assertThat(v.getDtaFim()).isNull();
                        });
    }

    @Test
    void vencidoBloqueiaUsoMasPermiteDescarte() throws Exception {
        long item = enviar("estoque/itens", item()).get("itemEstoqueId").asLong();
        long partida = entrada(item, LocalDate.now().minusDays(1).toString());
        var dados =
                new LinkedHashMap<String, Object>(
                        Map.of(
                                "codPartida",
                                partida,
                                "tipo",
                                "USO",
                                "quantidade",
                                2,
                                "dtaOperacao",
                                LocalDate.now(),
                                "unidade",
                                "kg",
                                "motivo",
                                "Uso",
                                "referenciaOrigem",
                                "MOV-1",
                                "codLote",
                                novoLote("L-1")));
        mvc.perform(
                        post("/api/estoque/movimentacoes")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "vencido")
                                .contentType("application/json")
                                .content(mapper.writeValueAsBytes(dados)))
                .andExpect(status().isBadRequest());
        assertThat(partidas.findById(partida).orElseThrow().getQuantidadeAtual())
                .isEqualByComparingTo("10");
        dados.put("tipo", "DESCARTE");
        dados.remove("codLote");
        enviar("estoque/movimentacoes", dados);
        assertThat(partidas.findById(partida).orElseThrow().getQuantidadeAtual())
                .isEqualByComparingTo("8");
    }

    @Test
    void compraGeraEstoqueObrigacaoMasNaoCaixa() throws Exception {
        long fornecedor =
                enviar(
                                "fornecedores",
                                Map.of("identificacao", "F-1", "contato", "contato@exemplo.com"))
                        .get("fornecedorId")
                        .asLong();
        long item = enviar("estoque/itens", item()).get("itemEstoqueId").asLong();
        var compra =
                Map.of(
                        "codFornecedor",
                        fornecedor,
                        "referencia",
                        "NF-001",
                        "dtaOperacao",
                        LocalDate.now(),
                        "total",
                        30,
                        "itens",
                        List.of(
                                Map.of(
                                        "codItem",
                                        item,
                                        "quantidade",
                                        10,
                                        "unidade",
                                        "kg",
                                        "valorUnitario",
                                        3,
                                        "dtaValidade",
                                        LocalDate.now().plusDays(90))));
        enviar("compras", compra, "compra-1");
        enviar("compras", compra, "compra-1");
        assertThat(compras.count()).isEqualTo(1);
        assertThat(partidas.count()).isEqualTo(1);
        assertThat(lancamentos.count()).isEqualTo(1);
        var fluxo =
                mvc.perform(
                                get("/api/fluxo-caixa")
                                        .param("dtaInicio", LocalDate.now().minusDays(1).toString())
                                        .param("dtaFim", LocalDate.now().toString())
                                        .with(user("dono").roles("PROPRIETARIO")))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(mapper.readTree(fluxo).get("pagamentos").decimalValue())
                .isEqualByComparingTo("0");
        assertThat(mapper.readTree(fluxo).get("despesasPendentes").decimalValue())
                .isEqualByComparingTo("30");
    }

    @Test
    void liquidacaoParcialAtualizaSaldoERejeitaExcesso() throws Exception {
        long id =
                enviar(
                                "lancamentos",
                                Map.of(
                                        "tipo",
                                        "DESPESA",
                                        "dtaOperacao",
                                        LocalDate.now(),
                                        "descricao",
                                        "Serviço",
                                        "categoria",
                                        "GERAL",
                                        "referencia",
                                        "DOC-1",
                                        "emitente",
                                        "Pessoa",
                                        "valor",
                                        100))
                        .get("lancamentoId")
                        .asLong();
        enviar(
                "liquidacoes",
                Map.of(
                        "codLancamento",
                        id,
                        "dtaOperacao",
                        LocalDate.now(),
                        "valor",
                        30,
                        "comprovante",
                        "PIX-1"));
        assertThat(lancamentos.findById(id).orElseThrow().getValorLiquidado())
                .isEqualByComparingTo("30");
        mvc.perform(
                        post("/api/liquidacoes")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "excesso")
                                .contentType("application/json")
                                .content(
                                        mapper.writeValueAsBytes(
                                                Map.of(
                                                        "codLancamento",
                                                        id,
                                                        "dtaOperacao",
                                                        LocalDate.now(),
                                                        "valor",
                                                        80,
                                                        "comprovante",
                                                        "PIX-2"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void etapasColheitaNaoPermitemPularOuEncerrarSemProducao() throws Exception {
        long safra = novaSafra();
        mvc.perform(
                        post("/api/etapas-cultivo")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "pular")
                                .contentType("application/json")
                                .content(
                                        mapper.writeValueAsBytes(
                                                Map.of(
                                                        "codSafra",
                                                        safra,
                                                        "etapa",
                                                        "COLHEITA",
                                                        "dtaOperacao",
                                                        LocalDate.now()))))
                .andExpect(status().isBadRequest());
        for (String etapa : List.of("PREPARO", "PLANTIO", "COLHEITA"))
            enviar(
                    "etapas-cultivo",
                    Map.of("codSafra", safra, "etapa", etapa, "dtaOperacao", LocalDate.now()));
        enviar(
                "producoes-colheita",
                Map.of(
                        "codSafra",
                        safra,
                        "dtaOperacao",
                        LocalDate.now(),
                        "quantidade",
                        20,
                        "unidade",
                        "kg"));
        enviar(
                "etapas-cultivo",
                Map.of("codSafra", safra, "etapa", "ENCERRAMENTO", "dtaOperacao", LocalDate.now()));
    }

    @Test
    void restricaoFinanceiroOperadorEOutraFazenda() throws Exception {
        var dono = usuarios.findByLoginIgnoreCase("dono").orElseThrow();
        Funcionario funcionario = new Funcionario();
        funcionario.setFazenda(dono.getFuncionario().getFazenda());
        funcionario.setCargo(dono.getFuncionario().getCargo());
        funcionario.setNome("Operador");
        funcionario.setHorarioTrabalho("Dia");
        funcionario.setCustoHoraEfetivo(BigDecimal.TEN);
        funcionarios.save(funcionario);
        Usuario operador = new Usuario();
        operador.setFuncionario(funcionario);
        operador.setLogin("operador");
        operador.setSenhaHash(encoder.encode("Senha-Segura-123!"));
        operador.setPerfil(Perfil.OPERADOR);
        operador.getFazendas().addAll(dono.getFazendas());
        usuarios.save(operador);
        mvc.perform(get("/api/lancamentos").with(user("operador").roles("OPERADOR")))
                .andExpect(status().isForbidden());
        mvc.perform(
                        get("/api/animais")
                                .header("X-Fazenda-Id", "999999")
                                .with(user("dono").roles("PROPRIETARIO")))
                .andExpect(status().isForbidden());
        mvc.perform(
                        post("/api/estoque/itens")
                                .with(user("operador").roles("OPERADOR"))
                                .with(csrf())
                                .header("Idempotency-Key", "negado")
                                .contentType("application/json")
                                .content(mapper.writeValueAsBytes(item())))
                .andExpect(status().isForbidden());
    }

    @Test
    void ultimoProprietarioNaoPodeSerDesativado() throws Exception {
        long id = usuarios.findByLoginIgnoreCase("dono").orElseThrow().getUsuarioId();
        mvc.perform(
                        patch("/api/usuarios/" + id + "/desativacao")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "ultimo"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aplicacaoBaixaUmaVezEPreservaCustoDaOrigem() throws Exception {
        long lote = novoLote("L-CONSUMO");
        long item = enviar("estoque/itens", item()).get("itemEstoqueId").asLong();
        long partida = entrada(item, LocalDate.now().plusDays(90).toString());
        var aplicacao =
                Map.of(
                        "codPartida",
                        partida,
                        "codLote",
                        lote,
                        "quantidade",
                        2,
                        "unidade",
                        "kg",
                        "dtaOperacao",
                        LocalDate.now(),
                        "codResponsavel",
                        codFuncionario,
                        "referencia",
                        "AP-1");
        enviar("aplicacoes", aplicacao, "aplicacao-1");
        enviar("aplicacoes", aplicacao, "aplicacao-1");
        assertThat(partidas.findById(partida).orElseThrow().getQuantidadeAtual())
                .isEqualByComparingTo("8");
        assertThat(lancamentos.count()).isZero();
        var resposta =
                mvc.perform(
                                get("/api/custos/LOTE/" + lote)
                                        .param(
                                                "dtaInicio",
                                                LocalDate.now().minusDays(10).toString())
                                        .param("dtaFim", LocalDate.now().toString())
                                        .with(user("dono").roles("PROPRIETARIO")))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        assertThat(mapper.readTree(resposta).get("total").decimalValue()).isEqualByComparingTo("6");
    }

    @Test
    void tarefaPreservaTaxaDuracaoENaoRecalculaAposReenvio() throws Exception {
        long safra = novaSafra();
        long cargo =
                enviar(
                                "cargos",
                                Map.of(
                                        "nome",
                                        "Trabalhador",
                                        "atribuicoes",
                                        "Campo",
                                        "custoHoraReferencia",
                                        20))
                        .get("cargoId")
                        .asLong();
        long funcionario =
                enviar(
                                "funcionarios",
                                Map.of(
                                        "nome",
                                        "Operador",
                                        "codCargo",
                                        cargo,
                                        "horarioTrabalho",
                                        "Dia"))
                        .get("funcionarioId")
                        .asLong();
        enviar(
                "usuarios",
                Map.of(
                        "codFuncionario",
                        funcionario,
                        "login",
                        "operador@exemplo.test",
                        "senha",
                        "Senha-Segura-123!",
                        "perfil",
                        "OPERADOR",
                        "codFazendas",
                        List.of(codFazenda)));
        var inicio = LocalDateTime.now().minusHours(3).withNano(0);
        var fim = inicio.plusHours(2);
        long tarefa =
                enviar(
                                "tarefas",
                                Map.of(
                                        "codExecutante",
                                        funcionario,
                                        "codSafra",
                                        safra,
                                        "atividade",
                                        "Manejo",
                                        "local",
                                        "Talhão",
                                        "dtaInicioPrevisto",
                                        inicio,
                                        "dtaFimPrevisto",
                                        fim))
                        .get("tarefaId")
                        .asLong();
        var conclusao = Map.of("dtaInicio", inicio, "dtaFim", fim);
        enviar("tarefas/" + tarefa + "/concluir", conclusao);
        funcionarios.findById(funcionario).orElseThrow().setCustoHoraEfetivo(new BigDecimal("100"));
        enviar("tarefas/" + tarefa + "/concluir", conclusao);
        assertThat(tarefas.findById(tarefa).orElseThrow().getCustoMaoObra())
                .isEqualByComparingTo("40");
        mvc.perform(get("/api/tarefas/" + tarefa).with(user("operador@exemplo.test").roles("OPERADOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.custoMaoObra").isEmpty());
    }

    @Test
    void maquinaMantemUnidadeEImpedeLeituraRegressiva() throws Exception {
        long maquina =
                enviar(
                                "maquinas",
                                Map.of(
                                        "identificacao",
                                        "TR-1",
                                        "modelo",
                                        "Trator",
                                        "ano",
                                        2020,
                                        "abastecivel",
                                        true,
                                        "unidadeMedidor",
                                        "HORAS",
                                        "leitura",
                                        100))
                        .get("maquinaId")
                        .asLong();
        enviar(
                "usos-maquina",
                Map.of("codMaquina", maquina, "dtaOperacao", LocalDate.now(), "leitura", 110));
        mvc.perform(
                        post("/api/usos-maquina")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .header("Idempotency-Key", "regressiva")
                                .contentType("application/json")
                                .content(
                                        mapper.writeValueAsBytes(
                                                Map.of(
                                                        "codMaquina",
                                                        maquina,
                                                        "dtaOperacao",
                                                        LocalDate.now(),
                                                        "leitura",
                                                        105))))
                .andExpect(status().isBadRequest());
        enviar(
                "planos-manutencao",
                Map.of("codMaquina", maquina, "servico", "Revisão", "limiteMedidor", 120));
        enviar(
                "configuracoes-alerta",
                Map.of(
                        "diasVacina",
                        5,
                        "diasValidade",
                        7,
                        "diasManutencao",
                        3,
                        "margemHoras",
                        10,
                        "margemKm",
                        20));
        mvc.perform(get("/api/alertas").with(user("dono").roles("PROPRIETARIO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoria").value("MANUTENCAO"));
    }

    @Test
    void relatoriosUsamMesmosDadosParaJsonCsvEPdf() throws Exception {
        String inicio = LocalDate.now().minusDays(1).toString(), fim = LocalDate.now().toString();
        mvc.perform(
                        get("/api/relatorios/custos")
                                .param("dtaInicio", inicio)
                                .param("dtaFim", fim)
                                .param("formato", "csv")
                                .with(user("dono").roles("PROPRIETARIO")))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
        byte[] pdf =
                mvc.perform(
                                get("/api/relatorios/custos")
                                        .param("dtaInicio", inicio)
                                        .param("dtaFim", fim)
                                        .param("formato", "pdf")
                                        .with(user("dono").roles("PROPRIETARIO")))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsByteArray();
        assertThat(new String(pdf, java.nio.charset.StandardCharsets.ISO_8859_1))
                .startsWith("%PDF-1.4")
                .contains("%%EOF");
        java.nio.file.Path destino = java.nio.file.Path.of("target", "relatorio-amostra.pdf");
        java.nio.file.Files.write(destino, pdf);
    }

    @Test
    void agendamentoNaoBaixaEstoqueEAplicacaoSanitariaConcluiComCarencia() throws Exception {
        long lote = novoLote("SANIDADE");
        long item =
                enviar(
                                "estoque/itens",
                                Map.of(
                                        "nome",
                                        "Produto sanitário",
                                        "categoria",
                                        "VACINA",
                                        "unidadeMedida",
                                        "kg",
                                        "estoqueMinimo",
                                        0))
                        .get("itemEstoqueId")
                        .asLong();
        long partida = entrada(item, LocalDate.now().plusDays(90).toString());
        long calendario =
                enviar(
                                "calendarios-sanitarios",
                                Map.of(
                                        "codLote",
                                        lote,
                                        "codProduto",
                                        item,
                                        "acao",
                                        "Ação informada pelo técnico",
                                        "orientacaoTecnica",
                                        "Orientação fictícia apenas para teste",
                                        "dtaPrevista",
                                        LocalDate.now()))
                        .get("calendarioSanitarioId")
                        .asLong();
        long agendamento =
                enviar(
                                "agendamentos-sanitarios",
                                Map.of(
                                        "codCalendario",
                                        calendario,
                                        "codLote",
                                        lote,
                                        "codResponsavel",
                                        codFuncionario,
                                        "dtaPrevista",
                                        LocalDate.now()))
                        .get("agendamentoSanitarioId")
                        .asLong();
        assertThat(partidas.findById(partida).orElseThrow().getQuantidadeAtual())
                .isEqualByComparingTo("10");
        enviar(
                "aplicacoes",
                Map.of(
                        "codPartida",
                        partida,
                        "codLote",
                        lote,
                        "codAgendamento",
                        agendamento,
                        "codResponsavel",
                        codFuncionario,
                        "dtaOperacao",
                        LocalDate.now(),
                        "quantidade",
                        1,
                        "unidade",
                        "kg",
                        "dosagem",
                        "Registro do técnico",
                        "referencia",
                        "SAN-1",
                        "carenciaDias",
                        5));
        var producao =
                enviar(
                        "producoes-pecuarias",
                        Map.of(
                                "codLote",
                                lote,
                                "produto",
                                "Leite",
                                "dtaOperacao",
                                LocalDate.now(),
                                "quantidade",
                                10,
                                "unidade",
                                "L",
                                "destinacao",
                                "VENDA"));
        assertThat(producao.get("avisoCarencia").asText()).contains("pendentes");
        assertThat(partidas.findById(partida).orElseThrow().getQuantidadeAtual())
                .isEqualByComparingTo("9");
    }

    @Test
    void rejeitaGravacaoSemChaveOuSemCsrf() throws Exception {
        mvc.perform(
                        post("/api/estoque/itens")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .with(csrf())
                                .contentType("application/json")
                                .content(mapper.writeValueAsBytes(item())))
                .andExpect(status().isBadRequest());
        mvc.perform(
                        post("/api/estoque/itens")
                                .with(user("dono").roles("PROPRIETARIO"))
                                .header("Idempotency-Key", "csrf")
                                .contentType("application/json")
                                .content(mapper.writeValueAsBytes(item())))
                .andExpect(status().isForbidden());
    }

    @Test
    void contaDesativadaNaoPodeUsarSessaoAnterior() throws Exception {
        usuarios.findByLoginIgnoreCase("dono").orElseThrow().setAtivo(false);
        mvc.perform(get("/api/animais").with(user("dono").roles("PROPRIETARIO")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void novoCicloEPrimeiroPreparoSaoRegistradosJuntos() throws Exception {
        long talhao =
                enviar("talhoes", Map.of("identificacao", "NOVO-CICLO", "areaHectares", 8))
                        .get("talhaoId")
                        .asLong();
        var etapa =
                enviar(
                        "etapas-cultivo",
                        Map.of(
                                "etapa",
                                "PREPARO",
                                "dtaOperacao",
                                LocalDate.now(),
                                "novaSafra",
                                Map.of(
                                        "codTalhao",
                                        talhao,
                                        "identificacao",
                                        "CICLO-NOVO",
                                        "cultura",
                                        "Milho",
                                        "areaPlantadaHa",
                                        8,
                                        "dtaInicio",
                                        LocalDate.now())));
        assertThat(etapa.get("codSafra").asLong()).isPositive();
    }
}
