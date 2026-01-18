package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cliente extends User{
    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String nombre;

    @Column(nullable = false)
    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String apellidos;

    @Column(nullable = false, unique = true)
    //@validaDni #TODO
    private String dni;

    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^(\\+34|0034|34)?[67]\\d{8}$",
            message = "Número de teléfono inválido"
    )
    private String telefono;

    @OneToMany(mappedBy = "cliente", cascade= CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Concesion> concesiones = new ArrayList<>();

    public void addConcesion(Concesion concesion){
        this.concesiones.add(concesion);
        concesion.setCliente(this);
    }

}
