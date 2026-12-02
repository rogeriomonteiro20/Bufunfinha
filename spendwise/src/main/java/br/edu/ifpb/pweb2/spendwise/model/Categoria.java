package br.edu.ifpb.pweb2.spendwise.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "categorias")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome obrigatório!")
    private String nome;

    private boolean ativo;

    @NotBlank(message = "Natureza obrigatória!")
    @Pattern(regexp = "^(\\s*|ENTRADA|SAIDA|SAÍDA|INVESTIMENTO)$", message = "Natureza inválida! Escolha ENTRADA, SAIDA ou INVESTIMENTO.")
    private String natureza;

    @NotNull(message = "Ordem obrigatória!")
    @Min(value = 0, message = "A ordem não pode ser negativa!")
    private Integer ordem;

    @OneToMany(mappedBy = "categoria")
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Transacao> transacoes = new ArrayList<>();
}