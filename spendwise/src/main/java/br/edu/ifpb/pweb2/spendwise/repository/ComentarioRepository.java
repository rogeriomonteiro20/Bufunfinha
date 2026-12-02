package br.edu.ifpb.pweb2.spendwise.repository;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    Optional<Comentario> findByTransacaoId(Long transacaoId);

    List<Comentario> findByTransacaoIdIn(List<Long> transacaoIds);
}
