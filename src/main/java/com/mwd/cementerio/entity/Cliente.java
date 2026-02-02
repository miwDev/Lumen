package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Cliente extends User {

    @Column(nullable = false, length = 50)
    @NotBlank
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula"
    )
    private String nombre;

    @Column(nullable = false, length = 100)
    @NotBlank // Añadido NotBlank que faltaba
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "Los apellidos deben empezar con mayúscula"
    )
    private String apellidos;

    @Column(nullable = false, unique = true, length = 20)
    @NotBlank
    @Pattern(
            regexp = "^([0-9]{8}[A-Z])|[XYZ][0-9]{7}[A-Z]$",
            message = "Formato de DNI o NIE inválido"
    )
    private String dni;

    @Column(nullable = false, length = 15)
    @NotBlank
    @Pattern(
            regexp = "^(\\+34|0034|34)?[6789]\\d{8}$",
            message = "Teléfono inválido"
    )
    private String telefono;

    @Column(nullable = false)
    @NotBlank
    private String direccion;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Concesion> concesiones = new ArrayList<>();

    // Método helper para mantener la consistencia bidireccional
    public void addConcesion(Concesion concesion) {
        this.concesiones.add(concesion);
        concesion.setCliente(this);
    }
}