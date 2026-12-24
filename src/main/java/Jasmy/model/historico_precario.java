
package Jasmy.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonBackReference;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "historico_precarios")
@Getter
@Setter
@NoArgsConstructor
public class historico_precario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "precario_id", nullable = false)
    @JsonBackReference
    private precario precario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorAnterior;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorNovo;

    @Column(nullable = false)
    private LocalDateTime data;

    @PrePersist
    protected void aoCriar() {
        if (data == null) {
            data = LocalDateTime.now();
        }
    }
}
