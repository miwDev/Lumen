package com.mwd.cementerio.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "localidad")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Localidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provincia_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Provincia provincia;

    @Builder.Default
    @OneToMany(mappedBy = "localidad", fetch = FetchType.LAZY)
    private List<Ayuntamiento> ayuntamientos = new ArrayList<>();
}
