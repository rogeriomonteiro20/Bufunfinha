package br.edu.ifpb.pweb2.spendwise.controller;

import java.util.List;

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

import br.edu.ifpb.pweb2.spendwise.model.Conta;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.ComentarioService;
import br.edu.ifpb.pweb2.spendwise.service.ContaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;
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
    private final UserRepository userRepository;

    public CorrentistaController(
            CorrentistaService correntistaService,
            ContaService contaService,
            TransacaoService transacaoService,
            CategoriaService categoriaService,
            ComentarioService comentarioService,
            UserRepository userRepository) {

        this.correntistaService = correntistaService;
        this.contaService = contaService;
        this.transacaoService = transacaoService;
        this.categoriaService = categoriaService;
        this.comentarioService = comentarioService;
        this.userRepository = userRepository;
    }

    private void verificarAcesso(Long correntistaId, Authentication authentication) {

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

    @GetMapping("/{id}/cadastrar")
    public String cadastrarConta(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        verificarAcesso(id, authentication);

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
            Authentication authentication) {

        verificarAcesso(id, authentication);

        try {
            List<Conta> contas = contaService.listarPorCorrentista(id);

            correntistaService.buscarPorId(id);

            if (contas.isEmpty()) {
                return "redirect:/correntista/" + id + "/cadastrar";
            }

            return "redirect:/correntista/" + id + "/contas";

        } catch (IllegalArgumentException e) {
            return "correntista/correntistaNaoEncontrado";
        }
    }

    @GetMapping("/{id}/contas")
    public String listarContas(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        verificarAcesso(id, authentication);

        List<Conta> contas = contaService.listarPorCorrentista(id);

        model.addAttribute("contas", contas);
        model.addAttribute("id", id);

        return "correntista/contas";
    }

    @GetMapping("/{correntistaId}/conta/{contaId}")
    public String listarTransacoes(
            @PathVariable Long correntistaId,
            @PathVariable Long contaId,
            Authentication authentication,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            correntistaService.buscarPorId(correntistaId);

            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            List<Transacao> transacoes = transacaoService.listarPorConta(contaId);

            model.addAttribute("conta", conta);
            model.addAttribute("transacoes", transacoes);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", categoriaService.listarAtivas());

            return "correntista/transacoes";

        } catch (IllegalArgumentException e) {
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
            model.addAttribute("categorias", categoriaService.listarAtivas());

            return "correntista/cadastroTransacao";

        } catch (IllegalArgumentException e) {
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
            @RequestParam(value = "comentarioTexto", required = false) String comentarioTexto,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            correntistaService.buscarPorId(correntistaId);

            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            if (categoriaId == null) {
                bindingResult.rejectValue("categoria", "NotNull", "Categoria obrigatória!");
            }

            if (bindingResult.hasErrors()) {
                model.addAttribute("conta", conta);
                model.addAttribute("correntistaId", correntistaId);
                model.addAttribute("categorias", categoriaService.listarAtivas());

                return "correntista/cadastroTransacao";
            }

            var categoria = categoriaService.buscarPorId(categoriaId);

            transacao.setId(null);
            transacao.setConta(conta);
            transacao.setCategoria(categoria);

            transacaoService.salvar(transacao);

            if (comentarioTexto != null && !comentarioTexto.isBlank()) {
                comentarioService.salvar(transacao.getId(), comentarioTexto);
            }

            return "redirect:/correntista/" + correntistaId + "/conta/" + contaId;

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("conta", contaService.buscarPorId(contaId));
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", categoriaService.listarAtivas());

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

            var comentario = comentarioService.buscarPorTransacao(transacaoId);

            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("conta", conta);
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", categoriaService.listarAtivas());

            model.addAttribute("comentarioTexto",
                    comentario.map(comentarioAtual -> comentarioAtual.getTexto()).orElse(""));

            return "correntista/editarTransacao";

        } catch (IllegalArgumentException e) {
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
            @RequestParam(value = "comentarioTexto", required = false) String comentarioTexto,
            Model model) {

        verificarAcesso(correntistaId, authentication);

        try {
            correntistaService.buscarPorId(correntistaId);

            Conta conta = buscarContaDoCorrentista(contaId, correntistaId);

            // Impede editar uma transação de outra conta
            buscarTransacaoDaConta(transacaoId, conta);

            if (categoriaId == null) {
                bindingResult.rejectValue("categoria", "NotNull", "Categoria obrigatória!");
            }

            if (bindingResult.hasErrors()) {
                transacao.setId(transacaoId);

                model.addAttribute("conta", conta);
                model.addAttribute("correntistaId", correntistaId);
                model.addAttribute("categorias", categoriaService.listarAtivas());

                return "correntista/editarTransacao";
            }

            var categoria = categoriaService.buscarPorId(categoriaId);

            transacao.setId(transacaoId);
            transacao.setConta(conta);
            transacao.setCategoria(categoria);

            transacaoService.salvar(transacao);

            var comentarioOpt = comentarioService.buscarPorTransacao(transacaoId);

            if (comentarioOpt.isPresent()) {
                if (comentarioTexto == null || comentarioTexto.isBlank()) {
                    comentarioService.deletar(comentarioOpt.get().getId());
                } else {
                    comentarioService.atualizar(comentarioOpt.get().getId(), comentarioTexto);
                }

            } else if (comentarioTexto != null && !comentarioTexto.isBlank()) {
                comentarioService.salvar(transacaoId, comentarioTexto);
            }

            return "redirect:/correntista/" + correntistaId + "/conta/" + contaId;

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("transacaoForm", transacao);
            model.addAttribute("conta", contaService.buscarPorId(contaId));
            model.addAttribute("correntistaId", correntistaId);
            model.addAttribute("categorias", categoriaService.listarAtivas());

            return "correntista/editarTransacao";
        }
    }
}