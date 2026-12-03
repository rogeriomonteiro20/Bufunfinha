package br.edu.ifpb.pweb2.spendwise.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "comentarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NotBlank(message = "O comentário não pode ser vazio.")
    @Size(max = 255, message = "O comentário deve ter no máximo 255 caracteres.")
    private String texto;

    @ManyToOne
    @JoinColumn(name = "transacao_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Transacao transacao;
}