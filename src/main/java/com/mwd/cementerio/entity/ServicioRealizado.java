package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "servicio_realizado")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServicioRealizado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal precio;

    @Column(nullable = false)
    @NotNull
    @PastOrPresent
    private LocalDate fechaRealizacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoServicio estado;
    
    @Column(nullable = true)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id")
    private Servicio servicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id")
    private Facturacion factura;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parcela_id")
    private Parcela parcela;
}
