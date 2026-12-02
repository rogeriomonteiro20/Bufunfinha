package br.edu.ifpb.pweb2.spendwise.model.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SecaoOrcamentoDTO {

    private String titulo;
    private String natureza;
    private List<LinhaOrcamentoDTO> linhas;
    private List<BigDecimal> totaisMes;
    private BigDecimal totalGeral;
}
