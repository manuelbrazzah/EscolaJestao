package Jasmy.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "trabalhadores",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "numero_funcionario")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class trabalhador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificação
    @Column(name = "numero_funcionario", nullable = false, unique = true, length = 30)
    private String numeroFuncionario;

    @Column(nullable = false, length = 150)
    private String nomeCompleto;

    private LocalDate dataNascimento;

    @Column(length = 20)
    private String sexo;

    @Column(length = 30)
    private String contacto;

    @Column(length = 150)
    private String email;

    @Column(length = 255)
    private String morada;

    @Column(length = 50)
    private String documentoIdentificacao;

    // Dados profissionais
    @Column(nullable = false, length = 100)
    private String cargo;

    @Column(nullable = false, length = 100)
    private String departamento;

    @Column(nullable = false, length = 50)
    private String tipoVinculo;

    private LocalDate dataAdmissao;

    @Column(nullable = false, length = 30)
    private String estado = "Activo";

    // Dados específicos dos professores
    @Column(length = 150)
    private String especialidade;

    @Column(length = 50)
    private String nivelEnsino;

    @Column(columnDefinition = "TEXT")
    private String disciplinas;

    // Dados salariais
    @Column(precision = 15, scale = 2)
    private BigDecimal salarioBase = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal subsidios = BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private BigDecimal descontos = BigDecimal.ZERO;

    @PrePersist
    public void prepararRegisto() {
        if (estado == null || estado.isBlank()) {
            estado = "Activo";
        }

        if (salarioBase == null) {
            salarioBase = BigDecimal.ZERO;
        }

        if (subsidios == null) {
            subsidios = BigDecimal.ZERO;
        }

        if (descontos == null) {
            descontos = BigDecimal.ZERO;
        }
    }
}