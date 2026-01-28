package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.provincia.ProvinciaResponse;
import com.mwd.cementerio.entity.Provincia;
import com.mwd.cementerio.service.ProvinciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/provincias",
        produces = "application/json")
@RequiredArgsConstructor
public class ProvinciaController {

    private final ProvinciaService provinciaService;

    @GetMapping("")
    public ResponseEntity<List<ProvinciaResponse>> getByProvincias() {
        List<ProvinciaResponse> provincias = provinciaService.findAllProvincias();
        return ResponseEntity.ok(provincias);
    }

    @GetMapping("/localidad/{id}")
    public ResponseEntity<ProvinciaResponse> getByProvinciaByLocalidadId(@PathVariable Long id) {
        ProvinciaResponse provincia = provinciaService.findByLocalidadId(id);
        return ResponseEntity.ok(provincia);
    }
}