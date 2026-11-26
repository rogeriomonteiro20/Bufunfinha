package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Authority;
import br.edu.ifpb.pweb2.spendwise.model.Correntista;
import br.edu.ifpb.pweb2.spendwise.model.User;
import br.edu.ifpb.pweb2.spendwise.model.dto.CorrentistaCadastroDTO;
import br.edu.ifpb.pweb2.spendwise.repository.CorrentistaRepository;
import br.edu.ifpb.pweb2.spendwise.repository.UserRepository;
import jakarta.transaction.Transactional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@Service
public class CorrentistaService {

    @PersistenceContext
    private EntityManager entityManager;
    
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
        if (correntistaRepository.existsByNomeIgnoreCase(dto.getNome())) {
            throw new IllegalArgumentException("Já existe um correntista com esse nome.");
        }

        if (userRepository.existsById(dto.getUsername())) {
            throw new IllegalArgumentException("Esse username já está em uso.");
        }

        Correntista correntista = new Correntista();
        correntista.setNome(dto.getNome());

        correntista = correntistaRepository.save(correntista);

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEnabled(true);
        user.setCorrentista(correntista);

        Authority.AuthorityId authorityId = new Authority.AuthorityId(dto.getUsername(), "ROLE_CORRENTISTA");

        Authority authority = new Authority();
        authority.setId(authorityId);
        authority.setUser(user);

        user.setAuthorities(java.util.List.of(authority));

        userRepository.save(user);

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
}