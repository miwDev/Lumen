package com.mwd.cementerio.dto.difunto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DifuntoResponseDTO {
    private Long id;
    private String nombre;
    private String apellidos;
    private String mensaje;
    //private String foto; #TODO
    private int nacimientoYear;
    private int defuncionYear;
    private Long parcelaId;
}
