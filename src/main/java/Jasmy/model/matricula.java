/* package Jasmy.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "matriculas",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"aluno_id", "ano_lectivo"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "aluno_id", nullable = false)
    private aluno aluno;

    @Column(name = "ano_lectivo", nullable = false)
    private Integer anoLectivo;

    @Column(nullable = false)
    private String nivelEnsino;

    @Column(nullable = false)
    private String classe;

    @Column(nullable = false)
    private String turma;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "curso_id")
    private curso curso;

    @Column(nullable = false)
    private LocalDate dataMatricula;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoAplicado;

    @Column(nullable = false)
    private String estado = "Activa";
} */



package Jasmy.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "matriculas",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"aluno_id", "ano_lectivo"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "aluno_id", nullable = false)
    private aluno aluno;

    @Column(name = "ano_lectivo", nullable = false)
    private Integer anoLectivo;

    @Column(name = "nivel_ensino", nullable = false)
    private String nivelEnsino;

    @Column(name = "classe", nullable = false)
    private String classe;

    @Column(name = "turma", nullable = false)
    private String turma;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "curso_id")
    private curso curso;

    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula;

    @Column(name = "preco_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoAplicado;

    @Column(name = "estado", nullable = false)
    private String estado = "Activa";
}
