package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ayuntamiento")
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class Ayuntamiento extends User {

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    @Column(nullable = false)
    @NotBlank
    @Pattern(
            regexp = "^(\\+34|0034|34)?[6789]\\d{8}$",
            message = "Número de teléfono inválido"
    )
    private String telefono;

    @Column(nullable = false)
    @NotBlank
    private String direccion;

    @Column(nullable = false)
    @NotBlank
    //@Pattern con la sintax de la foto AAAAA.jpg/png...etc #TODO
    private String foto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "localidad_id")
    private Localidad localidad;

    @Builder.Default
    @OneToMany(mappedBy = "ayuntamiento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cementerio> cementerios = new ArrayList<>();
}
