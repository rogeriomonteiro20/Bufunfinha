package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Authority;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.model.User;
import br.edu.ifpb.pweb2.spendwise.model.dto.CorrentistaCadastroDTO;
import br.edu.ifpb.pweb2.spendwise.repository.CorrentistaRepository;
import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CorrentistaService {

    private final CorrentistaRepository correntistaRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public CorrentistaService(CorrentistaRepository correntistaRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.correntistaRepository = correntistaRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Correntista salvar(CorrentistaCadastroDTO dto) {
        String nome = dto.getNome() != null ? dto.getNome().trim() : "";
        String username = dto.getUsername() != null ? dto.getUsername().trim() : "";
        String password = dto.getPassword() != null ? dto.getPassword() : "";

        if (nome.isBlank() || username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Nome, username e senha são obrigatórios.");
        }

        if ("admin".equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Esse username é reservado e não pode ser utilizado.");
        }

        if (correntistaRepository.existsByNomeIgnoreCase(nome)) {
            throw new IllegalArgumentException("Já existe um correntista com esse nome.");
        }

        if (userRepository.existsById(username)) {
            throw new IllegalArgumentException("Esse username já está em uso.");
        }

        Correntista correntista = new Correntista();
        correntista.setNome(nome);

        correntista = correntistaRepository.save(correntista);

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.setCorrentista(correntista);

        Authority.AuthorityId authorityId = new Authority.AuthorityId(username, "ROLE_CORRENTISTA");

        Authority authority = new Authority();
        authority.setId(authorityId);
        authority.setUser(user);

        user.setAuthorities(new ArrayList<>(List.of(authority)));

        userRepository.save(user);
        correntista.setUser(user);

        return correntista;
    }

    public Correntista buscarPorId(Long id) {

        var correntista = correntistaRepository.findById(id);

        if (correntista.isEmpty()) {
            throw new IllegalArgumentException("Correntista não encontrado.");
        }

        return correntista.get();
    }

    public List<Correntista> listar() {
        return correntistaRepository.findAll();
    }

    public Page<Correntista> listarPaginado(Pageable pageable) {
        return correntistaRepository.findAllByOrderByIdAsc(pageable);
    }

    @Transactional
    public void alterarBloqueio(Long correntistaId, boolean bloquear) {
        Correntista correntista = buscarPorId(correntistaId);
        User user = correntista.getUser();

        if (user == null) {
            throw new IllegalArgumentException("Correntista não possui usuário associado.");
        }

        user.setEnabled(!bloquear);
        userRepository.save(user);
    }
}