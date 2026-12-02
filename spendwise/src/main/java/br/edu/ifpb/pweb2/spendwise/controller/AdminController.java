package br.edu.ifpb.pweb2.spendwise.controller;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.model.dto.CorrentistaCadastroDTO;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoriaService categoriaService;
    private final CorrentistaService correntistaService;

    public AdminController(CorrentistaService correntistaService, CategoriaService categoriaService) {
        this.correntistaService = correntistaService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String inicio() {
        return "admin/index";
    }

    @GetMapping("/correntistas/cadastrar")
    public String cadastrarCorrentista(Model model) {
        model.addAttribute("correntistaForm", new CorrentistaCadastroDTO());
        return "admin/cadastroCorrentista";
    }

    @PostMapping("/correntistas/cadastrar")
    public String salvarCorrentista(@Valid @ModelAttribute("correntistaForm") CorrentistaCadastroDTO correntista,
            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/cadastroCorrentista";
        }

        try {
            correntistaService.salvar(correntista);

            return "redirect:/admin/correntistas";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("correntistaForm", correntista);

            return "admin/cadastroCorrentista";
        }
    }

    @GetMapping("/correntistas")
    public String listarCorrentistas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        int paginaAtual = Math.max(page, 0);
        int tamanho = Math.min(Math.max(size, 1), 50);

        Page<Correntista> pagina = correntistaService.listarPaginado(PageRequest.of(paginaAtual, tamanho));

        model.addAttribute("pagina", pagina);
        model.addAttribute("correntistas", pagina.getContent());

        return "admin/listaCorrentista";
    }

    @PostMapping("/correntistas/{id}/bloquear")
    public String bloquearCorrentista(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            RedirectAttributes redirectAttributes) {
        try {
            correntistaService.alterarBloqueio(id, true);
            redirectAttributes.addFlashAttribute("sucesso", "Correntista bloqueado com sucesso.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/correntistas?page=" + Math.max(page, 0) + "&size=" + Math.min(Math.max(size, 1), 50);
    }

    @PostMapping("/correntistas/{id}/desbloquear")
    public String desbloquearCorrentista(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            RedirectAttributes redirectAttributes) {
        try {
            correntistaService.alterarBloqueio(id, false);
            redirectAttributes.addFlashAttribute("sucesso", "Correntista desbloqueado com sucesso.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/admin/correntistas?page=" + Math.max(page, 0) + "&size=" + Math.min(Math.max(size, 1), 50);
    }

    @GetMapping("/categorias")
    public String listarCategorias(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        int paginaAtual = Math.max(page, 0);
        int tamanho = Math.min(Math.max(size, 1), 50);

        Page<Categoria> pagina = categoriaService.listarPaginado(PageRequest.of(paginaAtual, tamanho));

        model.addAttribute("pagina", pagina);
        model.addAttribute("categorias", pagina.getContent());

        return "admin/listaCategoria";
    }

    @GetMapping("/categorias/cadastrar")
    public String cadastrarCategorias(Model model) {
        Categoria categoria = new Categoria();
        categoria.setAtivo(true);
        model.addAttribute("categoriaForm", categoria);
        return "admin/cadastroCategoria";
    }

    @PostMapping("/categorias/cadastrar")
    public String salvarCategoria(@Valid @ModelAttribute("categoriaForm") Categoria categoria,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "admin/cadastroCategoria";
        }

        try {
            categoria.setId(null);
            categoria.setNome(categoria.getNome().trim());
            categoria.setNatureza(CategoriaService.normalizarNatureza(categoria.getNatureza()));
            categoriaService.salvar(categoria);

            return "redirect:/admin/categorias";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categoriaForm", categoria);

            return "admin/cadastroCategoria";
        }
    }

    @GetMapping("/categorias/editar/{id}")
    public String editarCategoria(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Categoria categoria = categoriaService.buscarPorId(id);
            categoria.setNatureza(CategoriaService.normalizarNatureza(categoria.getNatureza()));

            model.addAttribute("categoriaForm", categoria);

            return "admin/cadastroCategoria";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/admin/categorias";
        }
    }

    @PostMapping("/categorias/editar/{id}")
    public String atualizarCategoria(@PathVariable Long id,
            @Valid @ModelAttribute("categoriaForm") Categoria categoria,
            BindingResult bindingResult, Model model) {

        categoria.setId(id);

        if (bindingResult.hasErrors()) {
            return "admin/cadastroCategoria";
        }

        try {
            Categoria categoriaExistente = categoriaService.buscarPorId(id);
            categoriaExistente.setNome(categoria.getNome().trim());
            categoriaExistente.setNatureza(CategoriaService.normalizarNatureza(categoria.getNatureza()));
            categoriaExistente.setOrdem(categoria.getOrdem());
            categoriaExistente.setAtivo(categoria.isAtivo());

            categoriaService.salvar(categoriaExistente);

            return "redirect:/admin/categorias";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categoriaForm", categoria);

            return "admin/cadastroCategoria";
        }
    }
}
