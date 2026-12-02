package br.edu.ifpb.pweb2.spendwise.service;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import br.edu.ifpb.pweb2.spendwise.repository.CategoriaRepository;
import br.edu.ifpb.pweb2.spendwise.repository.TransacaoRepository;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private TransacaoRepository transacaoRepository;

    @InjectMocks
    private OrcamentoService orcamentoService;

    @Test
    void deveAgruparCategoriasPorNaturezaESomarValoresPorMes() {
        var salario = Categoria.builder().id(1L).nome("Salário").natureza("ENTRADA").ordem(1).ativo(true).build();
        var saude = Categoria.builder().id(2L).nome("Saúde").natureza("SAIDA").ordem(1).ativo(true).build();
        var aporte = Categoria.builder().id(3L).nome("Aporte Renda Fixa").natureza("INVESTIMENTO").ordem(1).ativo(true).build();
        var inativaSemUso = Categoria.builder().id(4L).nome("Antiga").natureza("SAIDA").ordem(2).ativo(false).build();

        when(categoriaRepository.findAllOrdenadas()).thenReturn(List.of(salario, saude, inativaSemUso, aporte));
        when(transacaoRepository.somarPorCategoriaEMes(1L, 2026)).thenReturn(List.of(
                new Object[] { 1L, 1, new BigDecimal("5000.00") },
                new Object[] { 1L, 2, new BigDecimal("5000.00") },
                new Object[] { 2L, 1, new BigDecimal("350.00") },
                new Object[] { 3L, 2, new BigDecimal("1000.00") }
        ));
        when(transacaoRepository.listarAnosComTransacoes(1L)).thenReturn(List.of(2026));

        var resultado = orcamentoService.gerarOrcamentoAnual(1L, 2026, null);

        assertEquals(2026, resultado.getAno());
        assertEquals(1, resultado.getEntradas().getLinhas().size());
        assertEquals(1, resultado.getSaidas().getLinhas().size());
        assertEquals(1, resultado.getInvestimentos().getLinhas().size());
        assertEquals(new BigDecimal("10000.00"), resultado.getEntradas().getTotalGeral());
        assertEquals(new BigDecimal("350.00"), resultado.getSaidas().getTotalGeral());
        assertEquals(new BigDecimal("1000.00"), resultado.getInvestimentos().getTotalGeral());
        assertEquals(new BigDecimal("8650.00"), resultado.getSaldoAnual());
        assertEquals(new BigDecimal("5000.00"), resultado.getEntradas().getLinhas().get(0).getValoresMes().get(0));
        assertEquals(BigDecimal.ZERO, resultado.getEntradas().getLinhas().get(0).getValoresMes().get(2));
    }
}
