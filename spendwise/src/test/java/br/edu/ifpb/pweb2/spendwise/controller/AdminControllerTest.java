package br.edu.ifpb.pweb2.spendwise.controller;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.model.User;
import br.edu.ifpb.pweb2.spendwise.service.CategoriaService;
import br.edu.ifpb.pweb2.spendwise.service.CorrentistaService;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CorrentistaService correntistaService;

    @MockitoBean
    private CategoriaService categoriaService;

    @Test
    void deveCadastrarCorrentistaERedirecionarParaLista() throws Exception {
        mockMvc.perform(post("/admin/correntistas/cadastrar")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nome", "João da Silva")
                        .param("username", "joaosilva")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/correntistas"));

        verify(correntistaService).salvar(any());
    }

    @Test
    void deveRejeitarCorrentistaComCamposInvalidos() throws Exception {
        mockMvc.perform(post("/admin/correntistas/cadastrar")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nome", "")
                        .param("username", "")
                        .param("password", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/cadastroCorrentista"))
                .andExpect(model().attributeHasFieldErrors("correntistaForm", "nome", "username", "password"));
    }

    @Test
    void deveListarCorrentistasPaginado() throws Exception {
        var user = new User();
        user.setUsername("joao");
        user.setEnabled(true);

        var correntista = Correntista.builder()
                .id(1L)
                .nome("João")
                .user(user)
                .build();

        var pagina = new PageImpl<>(List.of(correntista), PageRequest.of(0, 10), 1);
        when(correntistaService.listarPaginado(any(Pageable.class))).thenReturn(pagina);

        mockMvc.perform(get("/admin/correntistas")
                        .with(user("admin").roles("ADMIN"))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/listaCorrentista"))
                .andExpect(model().attribute("pagina", pagina));
    }

    @Test
    void deveBloquearCorrentista() throws Exception {
        mockMvc.perform(post("/admin/correntistas/1/bloquear")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/correntistas?page=0&size=10"))
                .andExpect(flash().attributeExists("sucesso"));

        verify(correntistaService).alterarBloqueio(1L, true);
    }

    @Test
    void deveDesbloquearCorrentista() throws Exception {
        mockMvc.perform(post("/admin/correntistas/1/desbloquear")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/correntistas?page=0&size=10"))
                .andExpect(flash().attributeExists("sucesso"));

        verify(correntistaService).alterarBloqueio(1L, false);
    }

    @Test
    void deveListarCategoriasPaginado() throws Exception {
        var categoria = Categoria.builder()
                .id(1L)
                .nome("Salário")
                .natureza("ENTRADA")
                .ordem(1)
                .ativo(true)
                .build();

        var pagina = new PageImpl<>(List.of(categoria), PageRequest.of(0, 10), 1);
        when(categoriaService.listarPaginado(any(Pageable.class))).thenReturn(pagina);

        mockMvc.perform(get("/admin/categorias")
                        .with(user("admin").roles("ADMIN"))
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/listaCategoria"))
                .andExpect(model().attribute("pagina", pagina));
    }

    @Test
    void deveRejeitarCategoriaComNaturezaInvalida() throws Exception {
        mockMvc.perform(post("/admin/categorias/cadastrar")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nome", "Teste")
                        .param("natureza", "INVALIDA")
                        .param("ordem", "1")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/cadastroCategoria"))
                .andExpect(model().attributeHasFieldErrors("categoriaForm", "natureza"));
    }

    @Test
    void deveManterIdDaCategoriaQuandoValidacaoDeEdicaoFalhar() throws Exception {
        mockMvc.perform(post("/admin/categorias/editar/7")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nome", "")
                        .param("natureza", "SAIDA")
                        .param("ordem", "1")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/cadastroCategoria"))
                .andExpect(model().attributeHasFieldErrors("categoriaForm", "nome"))
                .andExpect(model().attribute("categoriaForm", hasProperty("id", is(7L))));
    }

    @Test
    void deveRedirecionarParaListaQuandoEditarCategoriaInexistente() throws Exception {
        when(categoriaService.buscarPorId(99L))
                .thenThrow(new IllegalArgumentException("Categoria não encontrada."));

        mockMvc.perform(get("/admin/categorias/editar/99")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"))
                .andExpect(flash().attribute("erro", "Categoria não encontrada."));
    }

    @Test
    void deveAtualizarCategoriaExistente() throws Exception {
        var existente = Categoria.builder()
                .id(7L)
                .nome("Antiga")
                .natureza("SAIDA")
                .ordem(1)
                .ativo(true)
                .build();

        when(categoriaService.buscarPorId(7L)).thenReturn(existente);

        mockMvc.perform(post("/admin/categorias/editar/7")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("nome", "Alimentação")
                        .param("natureza", "SAIDA")
                        .param("ordem", "2")
                        .param("ativo", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categorias"));

        verify(categoriaService).salvar(existente);
    }
}
