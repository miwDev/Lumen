package com.mwd.cementerio.dto.difunto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DifuntoRequestDTO {

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellidos;

    
    private String mensaje;

    @Past
    private LocalDate fechaNacimiento;

    @PastOrPresent
    private LocalDate fechaDefuncion;

    private LocalDate fechaEntierro;

    @NotNull
    private Long parcelaId;

}
