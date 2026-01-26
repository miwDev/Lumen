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
            regexp = "^[A-ZÁÉÍÓÚÑ].*$",
            message = "El mensaje debe empezar con mayúscula"
    )
    private String mensaje;

    @Column(nullable = false)
    @NotBlank
    //@Pattern con la sintax de la foto AAAAA.jpg/png...etc #TODO
    private String foto;

    @Column(nullable = false)
    @Min(1900)
    //@Present Validar que <= 2026 #TODO
    @Min(value = 1800, message = "El año de nacimiento no puede ser tan antiguo")
    @Max(value = 2026, message = "El año no puede ser superior al actual")
    private int nacimientoYear;

    @Column(nullable = false)
    @Min(0)
    //@Present Validar que <= 2026 #TODO
    @Min(value = 1800, message = "El año de defunción no puede ser tan antiguo")
    @Max(value = 2026, message = "El año no puede ser superior al actual")
    private int defuncionYear;

    @Column(nullable = false)
    @NotNull
    private LocalDate fechaEntierro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parcela_id", nullable = false)
    private Parcela parcela;

}
