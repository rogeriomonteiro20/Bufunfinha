package br.edu.ifpb.pweb2.spendwise.repository;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    String ORDER_BY_NATUREZA_E_ORDEM = """
            ORDER BY CASE UPPER(c.natureza)
                WHEN 'ENTRADA' THEN 1
                WHEN 'SAIDA' THEN 2
                WHEN 'SAÍDA' THEN 2
                WHEN 'INVESTIMENTO' THEN 3
                ELSE 4
            END, c.ordem ASC, c.nome ASC
            """;

    @Query("SELECT c FROM Categoria c WHERE c.ativo = true " + ORDER_BY_NATUREZA_E_ORDEM)
    List<Categoria> findByAtivoTrueOrderByOrdemAsc();

    @Query("SELECT c FROM Categoria c " + ORDER_BY_NATUREZA_E_ORDEM)
    List<Categoria> findAllOrdenadas();

    @Query(value = "SELECT c FROM Categoria c " + ORDER_BY_NATUREZA_E_ORDEM,
            countQuery = "SELECT COUNT(c) FROM Categoria c")
    Page<Categoria> findAllOrdenadas(Pageable pageable);

    List<Categoria> findAllByOrderByIdAsc();

    boolean existsByNomeIgnoreCase(String nome);
}
