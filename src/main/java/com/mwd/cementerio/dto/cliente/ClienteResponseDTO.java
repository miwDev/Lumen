package com.mwd.cementerio.dto.cliente;

import com.mwd.cementerio.dto.user.UserResponseDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ClienteResponseDTO extends UserResponseDTO {
    private Long id;
    private String nombre;
    private String apellidos;
    private String telefono;
    private String direccion;
    private String dni;

}
