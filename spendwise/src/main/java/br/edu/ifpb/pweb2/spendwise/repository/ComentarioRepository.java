package br.edu.ifpb.pweb2.spendwise.repository;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    Page<Comentario> findAllByTransacao_IdOrderByIdAsc(Long transacaoId, Pageable pageable);

    Optional<Comentario> findByIdAndTransacao_Id(Long comentarioId, Long transacaoId);

    Optional<Comentario> findFirstByTransacao_IdOrderByIdAsc(Long transacaoId);

    List<Comentario> findByTransacaoIdIn(List<Long> transacaoIds);
}
