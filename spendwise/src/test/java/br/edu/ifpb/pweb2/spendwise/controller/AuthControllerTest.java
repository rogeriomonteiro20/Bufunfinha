package br.edu.ifpb.pweb2.spendwise.controller;

import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void deveRenderizarPaginaDeLogin() throws Exception {
        mockMvc.perform(get("/auth/login")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    void deveRedirecionarAdminDaRaizParaPainelAdmin() throws Exception {
        mockMvc.perform(get("/")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void deveRedirecionarCorrentistaDaRaizParaAreaDoCorrentista() throws Exception {
        when(userRepository.buscarIdCorrentistaPorUsername("joao")).thenReturn(5L);

        mockMvc.perform(get("/")
                        .with(user("joao").roles("CORRENTISTA")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/correntista/5"));
    }
}
