package com.mwd.cementerio.dto.ayuntamiento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// en los DTO de respuesta no validamos porque esta informacion se gesta en el servidor
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AyuntamientoResponseDTO {
    private Long id;
    private String nombre;
    private String telefono;
    private String direccion;
    private String localidadNombre;
    private int numeroCementerios;
}
