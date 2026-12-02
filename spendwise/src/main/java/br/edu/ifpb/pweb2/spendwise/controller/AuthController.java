package br.edu.ifpb.pweb2.spendwise.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;

@Controller
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));

        if (isAdmin) {
            return "redirect:/admin";
        }

        Long id = userRepository.buscarIdCorrentistaPorUsername(authentication.getName());
        if (id == null) {
            return "redirect:/auth/login";
        }

        return "redirect:/correntista/" + id;
    }

    @GetMapping("/auth/login")
    public String login(CsrfToken csrfToken) {
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        return "auth/login";
    }
}