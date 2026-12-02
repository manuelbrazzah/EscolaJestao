
package Jasmy.model;

import jakarta.persistence.*;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "Alunos")
@Getter
@Setter
@NoArgsConstructor
public class aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nomeCompleto;

    @Column(unique = true, nullable = false, length = 30)
    private String numeroProcesso;

    private LocalDate dataNascimento;
    private String sexo;
    private String contacto;
    private String nomeEncarregado;
    private String contactoEncarregado;
    private String nivelEnsino;
    private String classe;
    private String turma;
    private Integer anoLectivo;
}
