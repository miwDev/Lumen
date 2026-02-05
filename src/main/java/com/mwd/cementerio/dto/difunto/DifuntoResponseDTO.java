package com.mwd.cementerio.dto.difunto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DifuntoResponseDTO {
    private Long id;
    private String nombre;
    private String apellidos;
    private String mensaje;
    private String foto;
    private LocalDate fechaNacimiento;
    private LocalDate fechaDefuncion;
    private LocalDate fechaEntierro;
    private Long parcelaId;
}
