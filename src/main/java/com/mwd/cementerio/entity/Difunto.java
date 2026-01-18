package com.mwd.cementerio.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "difunto")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Difunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-záéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras y espacios"
    )
    private String titulo;

    @Pattern(
            regexp = "^[A-ZÁÉÍÓÚÑ][a-zA-Z0-9áéíóúñ]*(\\s[A-ZÁÉÍÓÚÑ][a-zA-Z0-9áéíóúñ]*)*$",
            message = "El nombre debe empezar con mayúscula y contener solo letras, números y espacios"
    )
    private String mensaje;

    @Column(nullable = false)
    @Min(1900)
    //@Present Validar que <= 2026 #TODO
    private int nacimientoYear;

    @Column(nullable = false)
    @Min(0)
    //@Present Validar que <= 2026 #TODO
    private int defuncionYear;

    @Column(nullable = false)
    @NotNull
    private LocalDate fechaEntierro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parcela_id")
    private Parcela parcela;

}
