package br.edu.ifpb.pweb2.spendwise.controller;

import br.edu.ifpb.pweb2.spendwise.enums.TipoConta;
import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import br.edu.ifpb.pweb2.spendwise.model.Conta;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.model.dto.ExtratoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.ItemExtratoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.LinhaOrcamentoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.OrcamentoAnualDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.SecaoOrcamentoDTO;
import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.ComentarioService;
import br.edu.ifpb.pweb2.spendwise.service.ContaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;
import br.edu.ifpb.pweb2.spendwise.service.OrcamentoService;
import br.edu.ifpb.pweb2.spendwise.service.TransacaoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasProperty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(CorrentistaController.class)
class CorrentistaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CorrentistaService correntistaService;

    @MockitoBean
    private ContaService contaService;

    @MockitoBean
    private TransacaoService transacaoService;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private ComentarioService comentarioService;

    @MockitoBean
    private OrcamentoService orcamentoService;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        when(userRepository.buscarEnabledPorUsername("joao")).thenReturn(true);
    }

    @Test
    void deveCarregarTextoDoComentarioSelecionadoParaEdicao() throws Exception {
        var correntista = new Correntista();
        correntista.setId(1L);

        var conta = new Conta();
        conta.setId(2L);
        conta.setCorrentista(correntista);

        var transacao = new Transacao();
        transacao.setId(3L);
        transacao.setDescricao("Compra no mercado");
        transacao.setConta(conta);

        var primeiroComentario = Comentario.builder()
                .id(4L)
                .texto("Compra da semana")
                .transacao(transacao)
                .build();

        var comentarioEscolhido = Comentario.builder()
                .id(5L)
                .texto("Inclui os produtos de limpeza")
                .transacao(transacao)
                .build();

        var comentarios = List.of(primeiroComentario, comentarioEscolhido);
        var pagina = new PageImpl<>(comentarios, PageRequest.of(0, 3), comentarios.size());

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(contaService.buscarPorId(2L)).thenReturn(conta);
        when(transacaoService.buscarPorId(3L)).thenReturn(transacao);
        when(comentarioService.listarPorTransacao(eq(3L), any(Pageable.class)))
                .thenReturn(pagina);
        when(comentarioService.buscarNaTransacao(3L, 5L)).thenReturn(comentarioEscolhido);

        mockMvc.perform(get("/correntista/1/conta/2/transacao/3/comentarios")
                        .param("editar", "5")
                        .with(user("joao").roles("CORRENTISTA")))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/comentarios"))
                .andExpect(model().attribute("comentarioEmEdicao", comentarioEscolhido))
                .andExpect(model().attribute("comentarioForm",
                        hasProperty("texto", equalTo("Inclui os produtos de limpeza"))));
    }

    @Test
    void deveNegarAcessoQuandoCorrentistaNaoEhDono() throws Exception {
        when(userRepository.buscarEnabledPorUsername("maria")).thenReturn(true);
        when(userRepository.buscarIdCorrentistaPorUsername("maria")).thenReturn(2L);

        mockMvc.perform(get("/correntista/1/contas")
                        .with(user("maria").roles("CORRENTISTA")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveNegarAcessoQuandoCorrentistaEstaBloqueado() throws Exception {
        when(userRepository.buscarEnabledPorUsername("joao")).thenReturn(false);

        mockMvc.perform(get("/correntista/1/contas")
                        .with(user("joao").roles("CORRENTISTA")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveCadastrarContaCorrenteSemDiaFechamento() throws Exception {
        var correntista = new Correntista();
        correntista.setId(1L);

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(correntistaService.buscarPorId(1L)).thenReturn(correntista);

        mockMvc.perform(post("/correntista/1/cadastrar")
                        .with(user("joao").roles("CORRENTISTA"))
                        .with(csrf())
                        .param("numero", "1234-5")
                        .param("descricao", "Conta Principal")
                        .param("tipo", TipoConta.CORRENTE.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/correntista/1/contas"));

        verify(contaService).salvar(any(Conta.class));
    }

    @Test
    void deveExigirDiaFechamentoParaCartaoDeCredito() throws Exception {
        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);

        mockMvc.perform(post("/correntista/1/cadastrar")
                        .with(user("joao").roles("CORRENTISTA"))
                        .with(csrf())
                        .param("numero", "1234-5")
                        .param("descricao", "Cartão Roxinho")
                        .param("tipo", TipoConta.CARTAO.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/cadastroConta"))
                .andExpect(model().attributeHasFieldErrors("contaForm", "diaFechamento"));
    }

    @Test
    void deveExibirExtratoPaginadoComDestaqueDeComentario() throws Exception {
        var correntista = Correntista.builder().id(1L).nome("João").build();
        var conta = Conta.builder()
                .id(2L)
                .numero("3212-1")
                .descricao("Conta BB")
                .tipo(TipoConta.CORRENTE)
                .correntista(correntista)
                .build();
        var categoria = Categoria.builder().id(1L).nome("Salário").natureza("ENTRADA").ordem(1).ativo(true).build();
        var transacao = Transacao.builder()
                .id(5L)
                .descricao("Salário mensal")
                .valor(new BigDecimal("3500.00"))
                .data(LocalDate.of(2026, 12, 5))
                .movimento("ENTRADA")
                .categoria(categoria)
                .conta(conta)
                .build();
        var comentario = Comentario.builder().id(1L).texto("Referente ao mês").transacao(transacao).build();
        var pagina = new PageImpl<>(List.of(transacao), PageRequest.of(0, 10), 1);
        var extrato = new ExtratoDTO(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                new BigDecimal("100.00"),
                new BigDecimal("3500.00"),
                BigDecimal.ZERO,
                new BigDecimal("3600.00"),
                pagina,
                List.of(new ItemExtratoDTO(transacao, new BigDecimal("3600.00"), comentario)));

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(correntistaService.buscarPorId(1L)).thenReturn(correntista);
        when(contaService.buscarPorId(2L)).thenReturn(conta);
        when(transacaoService.gerarExtrato(eq(2L), eq(LocalDate.of(2026, 12, 1)), eq(LocalDate.of(2026, 12, 31)), any(Pageable.class)))
                .thenReturn(extrato);

        mockMvc.perform(get("/correntista/1/conta/2")
                        .with(user("joao").roles("CORRENTISTA"))
                        .param("dataInicio", "2026-12-01")
                        .param("dataFim", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/transacoes"))
                .andExpect(model().attribute("extrato", extrato))
                .andExpect(model().attribute("pagina", pagina));
    }

    @Test
    void deveExibirOrcamentoAnual() throws Exception {
        var correntista = Correntista.builder().id(1L).nome("João").build();
        var categoria = Categoria.builder().id(1L).nome("Salário").natureza("ENTRADA").ordem(1).ativo(true).build();
        List<BigDecimal> dozeZeros = Collections.nCopies(12, BigDecimal.ZERO);

        var entradas = new SecaoOrcamentoDTO(
                "Entradas", "ENTRADA",
                List.of(new LinhaOrcamentoDTO(categoria, dozeZeros, BigDecimal.ZERO)),
                dozeZeros, BigDecimal.ZERO);
        var saidas = new SecaoOrcamentoDTO("Saídas", "SAIDA", List.of(), dozeZeros, BigDecimal.ZERO);
        var investimentos = new SecaoOrcamentoDTO("Investimentos", "INVESTIMENTO", List.of(), dozeZeros, BigDecimal.ZERO);

        var orcamento = new OrcamentoAnualDTO(2026, List.of(2026, 2025), entradas, saidas, investimentos, BigDecimal.ZERO);

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(correntistaService.buscarPorId(1L)).thenReturn(correntista);
        when(orcamentoService.gerarOrcamentoAnual(1L, 2026, null)).thenReturn(orcamento);
        when(contaService.listarPorCorrentista(1L)).thenReturn(List.of());

        mockMvc.perform(get("/correntista/1/orcamento")
                        .with(user("joao").roles("CORRENTISTA"))
                        .param("ano", "2026"))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/orcamento"))
                .andExpect(model().attribute("orcamento", orcamento));
    }

    @Test
    void deveRetornarPaginaNaoEncontradoQuandoContaInexistenteAoSalvarTransacao() throws Exception {
        var correntista = new Correntista();
        correntista.setId(1L);

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(correntistaService.buscarPorId(1L)).thenReturn(correntista);
        when(contaService.buscarPorId(99L)).thenThrow(new IllegalArgumentException("Conta não encontrada."));

        mockMvc.perform(post("/correntista/1/conta/99/transacao/cadastrar")
                        .with(user("joao").roles("CORRENTISTA"))
                        .with(csrf())
                        .param("descricao", "Mercado")
                        .param("valor", "50.00")
                        .param("data", "2026-12-01")
                        .param("movimento", "SAIDA")
                        .param("categoriaId", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/correntistaNaoEncontrado"))
                .andExpect(model().attribute("mensagemErro", "Conta não encontrada."));
    }

    @Test
    void devePreservarCategoriaEGruposQuandoDescricaoDaTransacaoForInvalida() throws Exception {
        var correntista = new Correntista();
        correntista.setId(1L);

        var conta = new Conta();
        conta.setId(2L);
        conta.setDescricao("Principal");
        conta.setCorrentista(correntista);

        var categoria = new Categoria();
        categoria.setId(10L);
        categoria.setNome("Alimentação");
        categoria.setNatureza("SAIDA");
        categoria.setAtivo(true);

        var grupos = Map.of("Saídas", List.of(categoria));

        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(1L);
        when(correntistaService.buscarPorId(1L)).thenReturn(correntista);
        when(contaService.buscarPorId(2L)).thenReturn(conta);
        when(categoriaService.listarAtivasPorNatureza()).thenReturn(grupos);

        mockMvc.perform(post("/correntista/1/conta/2/transacao/cadastrar")
                        .with(user("joao").roles("CORRENTISTA"))
                        .with(csrf())
                        .param("descricao", "")
                        .param("valor", "50.00")
                        .param("data", "2026-12-01")
                        .param("movimento", "SAIDA")
                        .param("categoriaId", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("correntista/cadastroTransacao"))
                .andExpect(model().attributeHasFieldErrors("transacaoForm", "descricao"))
                .andExpect(model().attribute("categoriaId", 10L))
                .andExpect(model().attribute("categoriasPorNatureza", grupos));
    }
}
