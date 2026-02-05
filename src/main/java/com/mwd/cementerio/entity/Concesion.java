package com.mwd.cementerio.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "concesion")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Concesion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotNull
    @PastOrPresent
    private LocalDate fechaCompra;

    @Column(nullable = false)
    //@FutureThanCompra #TODO
    private LocalDate fechaCaducidad;

    @Column(nullable = false)
    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal precio;

    @Column(nullable = false)
    @NotNull
    private boolean vencido;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoConcesion estado = EstadoConcesion.PENDIENTE_PAGO;

    @JsonIgnore
    @OneToOne(mappedBy = "concesion", cascade = CascadeType.ALL, orphanRemoval = true)
    private Pago pago;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = true)
    private Cliente cliente;

    @OneToMany(mappedBy = "concesion", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Parcela> parcelas = new ArrayList<>();
}
