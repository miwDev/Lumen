package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "parcela")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Parcela {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotNull
    @Min(0)
    private Double coordenadaX;

    @Column(nullable = false)
    @NotNull
    @Min(0)
    private Double coordenadaY;

    @Column(nullable = false)
    private Double ancho;

    @Column(nullable = false)
    private Double alto;

    @Column(nullable = false)
    @NotBlank
    //@Pattern con la sintax de la foto AAAAA.jpg/png...etc #TODO
    private String foto;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private int capacidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "concesion_id", nullable = true)
    private Concesion concesion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "zona_id", nullable = false)
    private Zona zona;

    @OneToMany(mappedBy = "parcela", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Difunto> difuntos = new ArrayList<>();

    @OneToMany(mappedBy = "parcela", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<ServicioRealizado> serviciosRealizados = new ArrayList<>();
}
