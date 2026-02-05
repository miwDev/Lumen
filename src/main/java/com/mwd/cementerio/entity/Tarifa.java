package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifa", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"cementerio_id", "servicio_id", "anio"})
})
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cementerio_id", nullable = false)
    private Cementerio cementerio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @Column(nullable = false)
    private Integer anio;

    @Column(nullable = false)
    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal precio;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;
}