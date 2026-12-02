package br.edu.ifpb.pweb2.spendwise.model;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifpb.pweb2.spendwise.enums.TipoConta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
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
@Table(name = "contas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Pattern(regexp = "^(\\s*|\\d{4}-\\d{1})$", message = "O número da conta deve estar no formato XXXX-X")
    @NotBlank(message = "O número da conta é obrigatório")
    private String numero;

    @NotBlank(message = "A descrição é obrigatória")
    private String descricao;

    @NotNull(message = "O tipo da conta é obrigatório")
    @Enumerated(EnumType.STRING)
    private TipoConta tipo;

    @Min(value = 1, message = "O dia de fechamento deve ser entre 1 e 31")
    @Max(value = 31, message = "O dia de fechamento deve ser entre 1 e 31")
    @Column(name = "dia_fechamento", nullable = true)
    private Integer diaFechamento;

    @OneToMany(mappedBy = "conta")
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Transacao> transacoes = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "correntista_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Correntista correntista;
}