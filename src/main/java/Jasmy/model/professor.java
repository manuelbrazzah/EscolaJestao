
package Jasmy.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "professores")
@Getter
@Setter
@NoArgsConstructor
public class professor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nomeCompleto;

    @Column(unique = true, nullable = false, length = 30)
    private String numeroAgente;

    private LocalDate dataNascimento;

    private String sexo;

    private String contacto;

    private String email;

    private String especialidade;

    private String nivelEnsino;

    private LocalDate dataAdmissao;
}
