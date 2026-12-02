package br.edu.ifpb.pweb2.spendwise.model.dto;

import java.math.BigDecimal;
import java.util.List;

import br.edu.ifpb.pweb2.spendwise.model.Categoria;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LinhaOrcamentoDTO {

    private Categoria categoria;
    private List<BigDecimal> valoresMes;
    private BigDecimal total;
}
