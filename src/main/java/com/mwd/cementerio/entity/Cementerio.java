package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cementerio")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Cementerio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Column(nullable = false, unique = true)
    @NotBlank
    private String direccion;

    @Column(name = "mapa_url")
    private String mapaUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ayuntamiento_id")
    private Ayuntamiento ayuntamiento;

    @Builder.Default
    @OneToMany(mappedBy = "cementerio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Zona> zonas = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "cementerio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Tarifa> tarifas = new ArrayList<>();

    public String getNombreLocalidad() {
        return this.ayuntamiento != null &&
                this.ayuntamiento.getLocalidad() != null ?
                this.ayuntamiento.getLocalidad().getNombre() : null;
    }
}
