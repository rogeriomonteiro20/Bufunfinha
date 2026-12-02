package br.edu.ifpb.pweb2.spendwise.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CorrentistaCadastroDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    private String nome;

    @NotBlank(message = "O username é obrigatório")
    @Size(min = 3, max = 50, message = "O username deve ter entre 3 e 50 caracteres")
    @Pattern(regexp = "^\\S*$", message = "O username não pode conter espaços")
    private String username;

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 4, max = 100, message = "A senha deve ter entre 4 e 100 caracteres")
    private String password;
}