package Jasmy.dto;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "O email é obrigatório")
    @Email(message = "Introduza um email válido")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    private String senha;
}