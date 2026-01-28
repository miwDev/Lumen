package com.mwd.cementerio.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "provincia")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Provincia {
    @Id
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    @Builder.Default
    @JsonIgnore
    @OneToMany(mappedBy = "provincia", fetch = FetchType.LAZY)
    private List<Localidad> localidades = new ArrayList<>();
}
