package br.edu.ifpb.pweb2.spendwise.repository;

import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    List<Transacao> findByContaId(Long contaId);

    Page<Transacao> findByContaIdAndDataBetweenOrderByDataAscIdAsc(
            Long contaId,
            LocalDate dataInicio,
            LocalDate dataFim,
            Pageable pageable);

    @Query("SELECT SUM(CASE WHEN t.movimento = 'ENTRADA' THEN t.valor ELSE -t.valor END) "
            + "FROM Transacao t WHERE t.conta.id = :contaId AND t.data < :dataInicio")
    BigDecimal calcularSaldoAnterior(
            @Param("contaId") Long contaId,
            @Param("dataInicio") LocalDate dataInicio);

    @Query("SELECT SUM(CASE WHEN t.movimento = 'ENTRADA' THEN t.valor ELSE -t.valor END) "
            + "FROM Transacao t WHERE t.conta.id = :contaId AND t.data >= :dataInicio "
            + "AND (t.data < :dataLimite OR (t.data = :dataLimite AND t.id < :idLimite))")
    BigDecimal calcularSaldoNoPeriodoAntesDe(
            @Param("contaId") Long contaId,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataLimite") LocalDate dataLimite,
            @Param("idLimite") Long idLimite);

    @Query("SELECT SUM(t.valor) FROM Transacao t "
            + "WHERE t.conta.id = :contaId AND t.data BETWEEN :dataInicio AND :dataFim AND t.movimento = :movimento")
    BigDecimal somarPorContaPeriodoEMovimento(
            @Param("contaId") Long contaId,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("movimento") String movimento);

    @Query("SELECT t.categoria.id, MONTH(t.data), SUM(t.valor) FROM Transacao t "
            + "WHERE t.conta.correntista.id = :correntistaId AND YEAR(t.data) = :ano "
            + "GROUP BY t.categoria.id, MONTH(t.data)")
    List<Object[]> somarPorCategoriaEMes(
            @Param("correntistaId") Long correntistaId,
            @Param("ano") int ano);

    @Query("SELECT t.categoria.id, MONTH(t.data), SUM(t.valor) FROM Transacao t "
            + "WHERE t.conta.correntista.id = :correntistaId AND YEAR(t.data) = :ano AND t.conta.id = :contaId "
            + "GROUP BY t.categoria.id, MONTH(t.data)")
    List<Object[]> somarPorCategoriaEMesDaConta(
            @Param("correntistaId") Long correntistaId,
            @Param("ano") int ano,
            @Param("contaId") Long contaId);

    @Query("SELECT DISTINCT YEAR(t.data) FROM Transacao t "
            + "WHERE t.conta.correntista.id = :correntistaId ORDER BY YEAR(t.data) DESC")
    List<Integer> listarAnosComTransacoes(@Param("correntistaId") Long correntistaId);
}
