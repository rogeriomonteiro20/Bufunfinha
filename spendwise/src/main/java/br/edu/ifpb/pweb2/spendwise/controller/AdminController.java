package br.edu.ifpb.pweb2.spendwise.controller;

import br.edu.ifpb.pweb2.spendwise.model.dto.CorrentistaCadastroDTO;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;
import jakarta.validation.Valid;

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
    public String salvarCorrentista(@Valid @ModelAttribute("correntistaForm") CorrentistaCadastroDTO correntista, BindingResult bindingResult, Model model){
        if (bindingResult.hasErrors()) {
            return "admin/cadastroCorrentista";
        }

        try {
            correntistaService.salvar(correntista);

            return "redirect:/admin/cadastrar";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());

            model.addAttribute("correntistaForm", correntista);

            return "admin/cadastroCorrentista";
        }
    }

    @GetMapping("/correntistas")
    public String listarCorrentistas(Model model) {
        model.addAttribute("correntistas", correntistaService.listar());

        return "admin/listaCorrentista";
    }

    @GetMapping("/categorias")
    public String listarCategorias(Model model) {
        model.addAttribute("categorias", categoriaService.listar());

        return "admin/listaCategoria";
    }

    @GetMapping("/categorias/cadastrar")
    public String cadastrarCategorias(Model model) {
        model.addAttribute("categoriaForm", new Categoria());
        return "admin/cadastroCategoria";
    }

    @PostMapping("/categorias/cadastrar")
    public String salvarCategoria(@Valid @ModelAttribute("categoriaForm") Categoria categoria, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "admin/cadastroCategoria";
        }

        try {
            categoriaService.salvar(categoria);

            return "redirect:/admin/categorias";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categoriaForm", categoria);

            return "admin/cadastroCategoria";
        }
    }
    
    @GetMapping("/categorias/editar/{id}")
    public String editarCategoria(@PathVariable Long id, Model model) {
        Categoria categoria = categoriaService.buscarPorId(id);

        model.addAttribute("categoriaForm", categoria);

        return "admin/cadastroCategoria";
    }

    @PostMapping("/categorias/editar/{id}")
    public String atualizarCategoria(@PathVariable Long id, @Valid @ModelAttribute("categoriaForm") Categoria categoria, BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            return "admin/cadastroCategoria";
        }

        try {
            categoria.setId(id);
            categoriaService.salvar(categoria);

            return "redirect:/admin/categorias";

        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("categoriaForm", categoria);

            return "admin/cadastroCategoria";
        }
    }
}