
package Jasmy.dto;

import Jasmy.model.usuario;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioResponse {

    private Long id;
    private String nomeCompleto;
    private String email;
    private String perfil;
    private String estado;

    public UsuarioResponse(usuario utilizador) {

        this.id = utilizador.getId();
        this.nomeCompleto = utilizador.getNomeCompleto();
        this.email = utilizador.getEmail();
        this.perfil = utilizador.getPerfil();
        this.estado = utilizador.getEstado();
    }
}
