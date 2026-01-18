package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "facturacion")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Facturacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    @NotBlank
    private String apellido;


    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^(\\+34|0034|34)?[67]\\d{8}$",
            message = "Número de teléfono inválido"
    )
    private String telefono;

    @Column(nullable = false, unique = true)
    @NotBlank
    private String direccion;

    @OneToOne(mappedBy = "factura")
    private Pago pago;

    @OneToMany(mappedBy = "factura", cascade= CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ServicioRealizado> serviciosRealizados = new ArrayList<>();
}
