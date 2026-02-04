package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.servicio.ServicioRequestDTO;
import com.mwd.cementerio.dto.servicio.ServicioResponseDTO;
import com.mwd.cementerio.entity.TipoServicio; // Tu Enum
import com.mwd.cementerio.service.ServicioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(value = "/api/servicios", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ServiciosController {

    private final ServicioService servicioService;

    @GetMapping
    public ResponseEntity<List<ServicioResponseDTO>> findAll() {
        return ResponseEntity.ok(servicioService.findAll());
    }

    @GetMapping("/tipos")
    public ResponseEntity<List<String>> getTiposServicio() {
        List<String> tipos = Arrays.stream(TipoServicio.values())
                .map(Enum::name)
                .toList();
        return ResponseEntity.ok(tipos);
    }

    @PostMapping
    public ResponseEntity<ServicioResponseDTO> create(@Valid @RequestBody ServicioRequestDTO dto) {
        ServicioResponseDTO created = servicioService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicioResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ServicioRequestDTO dto) {
        return ResponseEntity.ok(servicioService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}