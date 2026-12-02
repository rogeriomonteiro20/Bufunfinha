package br.edu.ifpb.pweb2.spendwise.model.dto;

import java.math.BigDecimal;

import br.edu.ifpb.pweb2.spendwise.model.Comentario;
import br.edu.ifpb.pweb2.spendwise.model.Transacao;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ItemExtratoDTO {

    private Transacao transacao;
    private BigDecimal saldoApos;
    private Comentario comentario;

    public boolean isPossuiComentario() {
        return comentario != null && comentario.getTexto() != null && !comentario.getTexto().isBlank();
    }
}
