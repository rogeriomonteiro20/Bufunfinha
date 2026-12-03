package br.edu.ifpb.pweb2.spendwise.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifpb.pweb2.spendwise.enums.TipoConta;
import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.Conta;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.model.dto.ExtratoDTO;
import br.edu.ifpb.pweb2.spendwise.model.dto.OrcamentoAnualDTO;
import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.ComentarioService;
import br.edu.ifpb.pweb2.spendwise.service.ContaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;
import br.edu.ifpb.pweb2.spendwise.service.OrcamentoService;
import br.edu.ifpb.pweb2.spendwise.service.TransacaoService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/correntista")
public class CorrentistaController {

    private final CorrentistaService correntistaService;
    private final ContaService contaService;
    private final TransacaoService transacaoService;
    private final CategoriaService categoriaService;
    private final ComentarioService comentarioService;
    private final OrcamentoService orcamentoService;
    private final UserRepository userRepository;

    public CorrentistaController(
            CorrentistaService correntistaService,
            ContaService contaService,
            TransacaoService transacaoService,
            CategoriaService categoriaService,
            ComentarioService comentarioService,
            OrcamentoService orcamentoService,
            UserRepository userRepository) {

        this.correntistaService = correntistaService;
        this.contaService = contaService;
        this.transacaoService = transacaoService;
        this.categoriaService = categoriaService;
        this.comentarioService = comentarioService;
        this.orcamentoService = orcamentoService;
        this.userRepository = userRepository;
    }

    private void verificarAcesso(Long correntistaId, Authentication authentication) {
        if (authentication == null) {
            throw new AccessDeniedException("Usuário não autenticado.");
        }

        if (Boolean.FALSE.equals(userRepository.buscarEnabledPorUsername(authentication.getName()))) {
            throw new AccessDeniedException("Seu acesso está bloqueado.");
        }

        Long idUsuario = userRepository.buscarIdCorrentistaPorUsername(authentication.getName());

        if (idUsuario == null || !idUsuario.equals(correntistaId)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para acessar este correntista.");
        }
    }

    private Conta buscarContaDoCorrentista(Long contaId, Long correntistaId) {
        Conta conta = contaService.buscarPorId(contaId);

        if (conta.getCorrentista() == null
                || !conta.getCorrentista().getId().equals(correntistaId)) {
            throw new AccessDeniedException(
                    "Esta conta não pertence ao correntista informado.");
        }

        return conta;
    }

    private Transacao buscarTransacaoDaConta(Long transacaoId, Conta conta) {
        Transacao transacao = transacaoService.buscarPorId(transacaoId);

        if (transacao.getConta() == null
                || !transacao.getConta().getId().equals(conta.getId())) {
            throw new AccessDeniedException(
                    "Esta transação não pertence à conta informada.");
        }

        return transacao;
    }

    private List<Categoria> listarCategoriasParaEdicao(Categoria categoriaAtual) {
        List<Categoria> categorias = new ArrayList<>(categoriaService.listarAtivas());

        if (categoriaAtual != null && categoriaAtual.getId() != null) {
            boolean jaIncluida = categorias.stream()
                    .anyMatch(c -> categoriaAtual.getId().equals(c.getId()));
            if (!jaIncluida) {
                categorias.add(categoriaAtual);
            }
        }

        return categorias;
    }

    @GetMapping("/{id}/cadastrar")
    public String cadastrarConta(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        verificarAcesso(id, authentication);

        try {
            correntistaService.buscarPorId(id);
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }


        model.addAttribute("contaForm", new Conta());
        model.addAttribute("id", id);

        return "correntista/cadastroConta";
    }

    @PostMapping("/{id}/cadastrar")
    public String cadastrarConta(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @ModelAttribute("contaForm") Conta conta,
            BindingResult bindingResult,
            Model model) {

        verificarAcesso(id, authentication);

        if (conta.getTipo() == TipoConta.CARTAO && conta.getDiaFechamento() == null) {
            bindingResult.rejectValue("diaFechamento", "NotNull",
                    "O dia de fechamento é obrigatório para cartão de crédito");
        } else if (conta.getTipo() == TipoConta.CORRENTE) {
            conta.setDiaFechamento(null);
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("id", id);
            return "correntista/cadastroConta";
        }

        try {
            var correntista = correntistaService.buscarPorId(id);

            conta.setId(null);
            conta.setCorrentista(correntista);

            contaService.salvar(conta);

            return "redirect:/correntista/" + id + "/contas";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("contaForm", conta);
            model.addAttribute("id", id);

            return "correntista/cadastroConta";
        }
    }

    @GetMapping("/{id}")
    public String inicio(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        verificarAcesso(id, authentication);

        try {
            correntistaService.buscarPorId(id);

            List<Conta> contas = contaService.listarPorCorrentista(id);

            if (contas.isEmpty()) {
                return "redirect:/correntista/" + id + "/cadastrar";
            }

            return "redirect:/correntista/" + id + "/contas";

        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @GetMapping("/{id}/contas")
    public String listarContas(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        verificarAcesso(id, authentication);

        try {
            correntistaService.buscarPorId(id);

            List<Conta> contas = contaService.listarPorCorrentista(id);

            model.addAttribute("contas", contas);
            model.addAttribute("id", id);

            return "correntista/contas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @GetMapping({ "/{correntistaId}/conta/{contaId}", "/{correntistaId}/conta/{contaId}/extrato" })
    public String listarTransacoes(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            var correntista = correntistaService.buscarPorId(correntistaId);
            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            YearMonth mesAtual = YearMonth.now();
            LocalDate inicio;
            LocalDate fim;
            Integer mesSelecionado = null;
            int anoSelecionado = ano != null ? ano : mesAtual.getYear();

            if (dataInicio != null && dataFim != null) {
                inicio = dataInicio;
                fim = dataFim;
                if (inicio.isAfter(fim)) {
                    model.addAttribute("erroFiltro", "A data inicial não pode ser maior que a data final.");
                    LocalDate temp = inicio;
                    inicio = fim;
                    fim = temp;
                }
                if (inicio.getDayOfMonth() == 1
                        && fim.equals(YearMonth.from(inicio).atEndOfMonth())
                        && inicio.getYear() == fim.getYear()
                        && inicio.getMonthValue() == fim.getMonthValue()) {
                    mesSelecionado = inicio.getMonthValue();
                    anoSelecionado = inicio.getYear();
                }
            } else if (mes != null && mes >= 1 && mes <= 12) {
                YearMonth ym = YearMonth.of(anoSelecionado, mes);
                inicio = ym.atDay(1);
                fim = ym.atEndOfMonth();
                mesSelecionado = mes;
            } else if (dataInicio != null) {
                inicio = dataInicio;
                fim = YearMonth.from(dataInicio).atEndOfMonth();
            } else if (dataFim != null) {
                inicio = YearMonth.from(dataFim).atDay(1);
                fim = dataFim;
            } else {
                inicio = mesAtual.atDay(1);
                fim = mesAtual.atEndOfMonth();
                mesSelecionado = mesAtual.getMonthValue();
                anoSelecionado = mesAtual.getYear();
            }

            int paginaAtual = Math.max(page, 0);
            int tamanho = Math.min(Math.max(size, 1), 50);

            ExtratoDTO extrato = transacaoService.gerarExtrato(
                    contaId, inicio, fim, PageRequest.of(paginaAtual, tamanho));

            model.addAttribute("correntista", correntista);
            model.addAttribute("conta", conta);
            model.addAttribute("extrato", extrato);
            model.addAttribute("pagina", extrato.getPagina());
            model.addAttribute("itensExtrato", extrato.getItens());
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("dataInicio", inicio);
            model.addAttribute("dataFim", fim);
            model.addAttribute("mesSelecionado", mesSelecionado);
            model.addAttribute("anoSelecionado", anoSelecionado);

            return "correntista/transacoes";

        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @GetMapping("/{correntistaId}/orcamento")
    public String consultarOrcamentoAnual(
            @PathVariable Long correntistaId,
            @RequestParam(required = false) Integer ano,
            @RequestParam(required = false) Long contaId,
            Authentication authentication,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            var correntista = correntistaService.buscarPorId(correntistaId);

            if (contaId != null) {
                buscarContaDoCorrentista(contaId, correntistaId);
            }

            int anoConsulta = ano != null ? ano : LocalDate.now().getYear();
            OrcamentoAnualDTO orcamento = orcamentoService.gerarOrcamentoAnual(correntistaId, anoConsulta, contaId);
            List<Conta> contas = contaService.listarPorCorrentista(correntistaId);

            model.addAttribute("correntista", correntista);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("orcamento", orcamento);
            model.addAttribute("contas", contas);
            model.addAttribute("contaSelecionadaId", contaId);

            return "correntista/orcamento";

        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @GetMapping("/{correntistaId}/conta/{contaId}/transacao/cadastrar")
    public String cadastrarTransacao(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            Authentication authentication,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            correntistaService.buscarPorId(correntistaId);

            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            model.addAttribute("transacaoForm", new Transacao());
            model.addAttribute("conta", conta);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categoriasPorNatureza", categoriaService.listarAtivasPorNatureza());


            return "correntista/cadastroTransacao";

        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @PostMapping("/{correntistaId}/conta/{contaId}/transacao/cadastrar")
    public String salvarTransacao(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            Authentication authentication,
            @Valid @ModelAttribute("transacaoForm") Transacao transacao,
            BindingResult bindingResult,
            @RequestParam(required = false) Long categoriaId,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        Conta conta = null;

        try {
            correntistaService.buscarPorId(correntistaId);

            conta = buscarContaDoCorrentista(contaId, correntistaId);

            if (categoriaId == null) {
                bindingResult.rejectValue("categoria", "NotNull", "Categoria obrigatória!");
            }

            if (bindingResult.hasErrors()) {
                model.addAttribute("conta", conta);
                model.addAttribute("correntistaId", correntistaId);
                model.addAttribute("categoriasPorNatureza", categoriaService.listarAtivasPorNatureza());
                model.addAttribute("categoriaId", categoriaId);

                return "correntista/cadastroTransacao";
            }

            var categoria = categoriaService.buscarPorId(categoriaId);
            if (!categoria.isAtivo()) {
                throw new IllegalArgumentException("A categoria selecionada está inativa.");
            }

            transacao.setId(null);
            transacao.setDescricao(transacao.getDescricao().trim());
            transacao.setConta(conta);
            transacao.setCategoria(categoria);

            transacaoService.salvar(transacao);

            return "redirect:/correntista/" + correntistaId + "/conta/" + contaId;

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (conta == null) {
                model.addAttribute("mensagemErro", e.getMessage());
                return "correntista/correntistaNaoEncontrado";
            }

            model.addAttribute("erro", e.getMessage());
            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("conta", conta);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", categoriaService.listarAtivas());
            model.addAttribute("categoriaId", categoriaId);

            return "correntista/cadastroTransacao";
        }
    }

    @GetMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/editar")
    public String editarTransacao(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            Authentication authentication,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            correntistaService.buscarPorId(correntistaId);

            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            Transacao transacao = buscarTransacaoDaConta(transacaoId, conta);


            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("transacaoId", transacaoId);
            model.addAttribute("conta", conta);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", listarCategoriasParaEdicao(transacao.getCategoria()));
            model.addAttribute("categoriaId",
                    transacao.getCategoria() != null ? transacao.getCategoria().getId() : null);


            return "correntista/editarTransacao";

        } catch (IllegalArgumentException e) {
            model.addAttribute("mensagemErro", e.getMessage());
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @PostMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/editar")
    public String salvarEdicaoTransacao(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            Authentication authentication,
            @Valid @ModelAttribute("transacaoForm") Transacao transacao,
            BindingResult bindingResult,
            @RequestParam(required = false) Long categoriaId,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        transacao.setId(transacaoId);

        Conta conta = null;
        Transacao transacaoExistente = null;

        try {
            correntistaService.buscarPorId(correntistaId);

            conta = buscarContaDoCorrentista(contaId, correntistaId);

            transacaoExistente = buscarTransacaoDaConta(transacaoId, conta);

            if (categoriaId == null) {
                bindingResult.rejectValue("categoria", "NotNull", "Categoria obrigatória!");
            }

            if (bindingResult.hasErrors()) {
                model.addAttribute("transacaoId", transacaoId);
                model.addAttribute("conta", conta);
                model.addAttribute("correntistaId", correntistaId);
                model.addAttribute("categorias", listarCategoriasParaEdicao(transacaoExistente.getCategoria()));
                model.addAttribute("categoriaId", categoriaId);

                return "correntista/editarTransacao";
            }

            var categoria = categoriaService.buscarPorId(categoriaId);
            boolean mesmaCategoriaAtual = transacaoExistente.getCategoria() != null
                    && categoria.getId().equals(transacaoExistente.getCategoria().getId());

            if (!categoria.isAtivo() && !mesmaCategoriaAtual) {
                throw new IllegalArgumentException("A categoria selecionada está inativa.");
            }

            transacaoExistente.setDescricao(transacao.getDescricao().trim());
            transacaoExistente.setValor(transacao.getValor());
            transacaoExistente.setData(transacao.getData());
            transacaoExistente.setMovimento(transacao.getMovimento());
            transacaoExistente.setCategoria(categoria);

            transacaoService.salvar(transacaoExistente);

            return "redirect:/correntista/" + correntistaId + "/conta/" + contaId;

        } catch (IllegalArgumentException | IllegalStateException e) {
            if (conta == null || transacaoExistente == null) {
                model.addAttribute("mensagemErro", e.getMessage());
                return "correntista/correntistaNaoEncontrado";
            }

            model.addAttribute("erro", e.getMessage());
            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("transacaoId", transacaoId);
            model.addAttribute("conta", conta);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", listarCategoriasParaEdicao(transacaoExistente.getCategoria()));
            model.addAttribute("categoriaId", categoriaId);

            return "correntista/editarTransacao";
        }
    }


    private Transacao acessarTransacao(Long correntistaId, Long contaId,
                                       Long transacaoId, Authentication authentication) {
        verificarAcesso(correntistaId, authentication);

        try {
            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);
            return buscarTransacaoDaConta(transacaoId, conta);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @GetMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios")
    public String listarComentarios(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            @RequestParam(name = "editar", required = false) Long comentarioId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        Transacao transacao = acessarTransacao(correntistaId, contaId, transacaoId, authentication);

        int numeroPagina = Math.max(page, 0);
        int tamanhoPagina = 3;
        var pagina = comentarioService.listarPorTransacao(
                transacaoId, PageRequest.of(numeroPagina, tamanhoPagina));

        int ultimaPagina = Math.max(pagina.getTotalPages() - 1, 0);
        if (numeroPagina > ultimaPagina) {
            pagina = comentarioService.listarPorTransacao(
                    transacaoId, PageRequest.of(ultimaPagina, tamanhoPagina));
        }

        model.addAttribute("correntistaId", correntistaId);
        model.addAttribute("contaId", contaId);
        model.addAttribute("transacao", transacao);
        model.addAttribute("comentarios", pagina.getContent());
        model.addAttribute("pagina", pagina);

        Comentario formulario = new Comentario();

        if (comentarioId != null) {
            try {
                Comentario comentario = comentarioService.buscarNaTransacao(transacaoId, comentarioId);
                model.addAttribute("comentarioEmEdicao", comentario);
                formulario.setTexto(comentario.getTexto());
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
            }
        }

        if (!model.containsAttribute("comentarioForm")) {
            model.addAttribute("comentarioForm", formulario);
        }

        return "correntista/comentarios";
    }

    @PostMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios")
    public String adicionarComentario(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            @Valid @ModelAttribute("comentarioForm") Comentario formulario,
            BindingResult bindingResult,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        acessarTransacao(correntistaId, contaId, transacaoId, authentication);

        if (bindingResult.hasErrors()) {
            return listarComentarios(correntistaId, contaId, transacaoId,
                    null, page, authentication, model);
        }

        try {
            comentarioService.salvar(transacaoId, formulario.getTexto());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }

        redirectAttributes.addAttribute("page", Math.max(page, 0));
        return "redirect:/correntista/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios";
    }

    @PostMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios/{comentarioId}/editar")
    public String editarComentario(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            @PathVariable Long comentarioId,
            @Valid @ModelAttribute("comentarioForm") Comentario formulario,
            BindingResult bindingResult,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        acessarTransacao(correntistaId, contaId, transacaoId, authentication);

        if (bindingResult.hasErrors()) {
            return listarComentarios(correntistaId, contaId, transacaoId,
                    comentarioId, page, authentication, model);
        }

        try {
            comentarioService.atualizar(transacaoId, comentarioId, formulario.getTexto());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }

        redirectAttributes.addAttribute("page", Math.max(page, 0));
        return "redirect:/correntista/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios";
    }

    @PostMapping("/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios/{comentarioId}/excluir")
    public String excluirComentario(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            @PathVariable Long transacaoId,
            @PathVariable Long comentarioId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Authentication authentication, RedirectAttributes redirectAttributes) {

        acessarTransacao(correntistaId, contaId, transacaoId, authentication);

        try {
            comentarioService.deletar(transacaoId, comentarioId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
        redirectAttributes.addAttribute("page", Math.max(page, 0));
        return "redirect:/correntista/{correntistaId}/conta/{contaId}/transacao/{transacaoId}/comentarios";
    }
}
