package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "difunto")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Difunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank
    private String nombre;

    @Column(nullable = false)
    private String apellidos;

    
    private String mensaje;

    @Column()
    //@Pattern con la sintax de la foto AAAAA.jpg/png...etc #TODO
    private String foto;

    @Column(nullable = false)
    @Past
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    @PastOrPresent
    private LocalDate fechaDefuncion;

    @Column(nullable = true)
    private LocalDate fechaEntierro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parcela_id", nullable = false)
    private Parcela parcela;

}
