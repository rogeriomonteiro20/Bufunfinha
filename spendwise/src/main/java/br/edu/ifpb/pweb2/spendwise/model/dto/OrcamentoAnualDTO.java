package br.edu.ifpb.pweb2.spendwise.model.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrcamentoAnualDTO {

    private int ano;
    private List<Integer> anosDisponiveis;
    private SecaoOrcamentoDTO entradas;
    private SecaoOrcamentoDTO saidas;
    private SecaoOrcamentoDTO investimentos;
    private BigDecimal saldoAnual;
}
