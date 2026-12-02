package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import br.edu.ifpb.pweb2.spendwise.repository.TransacaoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransacaoServiceTest {

    @Mock
    private TransacaoRepository transacaoRepository;

    @Mock
    private ComentarioService comentarioService;

    @InjectMocks
    private TransacaoService transacaoService;

    @Test
    void deveCalcularSaldoInicialSaldoAcumuladoEComentariosNoExtrato() {
        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 31);
        PageRequest pageable = PageRequest.of(0, 10);

        var t1 = Transacao.builder().id(10L).data(LocalDate.of(2026, 12, 5))
                .valor(new BigDecimal("200.00")).movimento("ENTRADA").build();
        var t2 = Transacao.builder().id(11L).data(LocalDate.of(2026, 12, 10))
                .valor(new BigDecimal("80.00")).movimento("SAIDA").build();

        var comentario = Comentario.builder().id(1L).texto("Detalhe").transacao(t1).build();

        when(transacaoRepository.calcularSaldoAnterior(2L, inicio)).thenReturn(new BigDecimal("500.00"));
        when(transacaoRepository.somarPorContaPeriodoEMovimento(2L, inicio, fim, "ENTRADA"))
                .thenReturn(new BigDecimal("200.00"));
        when(transacaoRepository.somarPorContaPeriodoEMovimento(2L, inicio, fim, "SAIDA"))
                .thenReturn(new BigDecimal("80.00"));
        when(transacaoRepository.findByContaIdAndDataBetweenOrderByDataAscIdAsc(2L, inicio, fim, pageable))
                .thenReturn(new PageImpl<>(List.of(t1, t2), pageable, 2));
        when(comentarioService.buscarMapaPorTransacoes(List.of(10L, 11L)))
                .thenReturn(Map.of(10L, comentario));

        var extrato = transacaoService.gerarExtrato(2L, inicio, fim, pageable);

        assertEquals(new BigDecimal("500.00"), extrato.getSaldoInicial());
        assertEquals(new BigDecimal("620.00"), extrato.getSaldoFinal());
        assertEquals(new BigDecimal("700.00"), extrato.getItens().get(0).getSaldoApos());
        assertEquals(new BigDecimal("620.00"), extrato.getItens().get(1).getSaldoApos());
        assertTrue(extrato.getItens().get(0).isPossuiComentario());
        assertFalse(extrato.getItens().get(1).isPossuiComentario());
    }
}
