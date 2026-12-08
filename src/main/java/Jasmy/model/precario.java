
package Jasmy.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "precarios")
@Getter
@Setter
@NoArgsConstructor
public class precario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nivelEnsino;

    @Column(nullable = false)
    private String classe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "curso_id")
    private curso curso;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoMatricula;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precoConfirmacao;

    private Boolean ativo = true;
}
