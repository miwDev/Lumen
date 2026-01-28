package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.localidad.LocalidadResponse;
import com.mwd.cementerio.entity.Localidad;
import com.mwd.cementerio.service.LocalidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/localidades",
        produces = "application/json")
@RequiredArgsConstructor
public class LocalidadController {

    private final LocalidadService localidadService;

    @GetMapping("/provincia/{id}")
    public ResponseEntity<List<LocalidadResponse>> getByProvincia(@PathVariable Long id) {
        List<LocalidadResponse> localidades = localidadService.findAllByProvinciaId(id);
        return ResponseEntity.ok(localidades);
    }


}
