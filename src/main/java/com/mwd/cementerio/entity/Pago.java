package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String referencia;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus estado = PaymentStatus.PENDIENTE;


    @Column(nullable = false)
    @PositiveOrZero
    @DecimalMin("0.0")
    private BigDecimal importe;

    @Column(nullable = false)
    @NotNull
    @PastOrPresent
    private LocalDateTime fecha;

    @Column(nullable = false)
    @NotNull
    @Enumerated(EnumType.STRING)
    //@ValidateEnum #TODO
    private MetodoPago metodo;

    @Column(name = "porcentaje_descuento")
    @Min(0)
    @Max(100)
    private Integer porcentajeDescuento;

    @OneToOne
    @JoinColumn(name = "concesion_id")
    private Concesion concesion;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "factura_id")
    private Facturacion factura;
}
