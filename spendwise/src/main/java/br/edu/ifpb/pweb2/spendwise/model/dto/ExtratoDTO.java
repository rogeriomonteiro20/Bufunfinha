package br.edu.ifpb.pweb2.spendwise.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;

import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ExtratoDTO {

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private BigDecimal saldoInicial;
    private BigDecimal totalEntradas;
    private BigDecimal totalSaidas;
    private BigDecimal saldoFinal;
    private Page<Transacao> pagina;
    private List<ItemExtratoDTO> itens;
}
