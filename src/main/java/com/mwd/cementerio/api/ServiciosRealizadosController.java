package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.service.ServicioRealizadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/servicios-realizados", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ServiciosRealizadosController {

    private final ServicioRealizadoService servicioRealizadoService;

    @GetMapping
    public ResponseEntity<List<SRealizadoResponseDTO>> findAll() {
        return ResponseEntity.ok(servicioRealizadoService.findAll());
    }

    @GetMapping("/parcela/{parcelaId}")
    public ResponseEntity<List<SRealizadoResponseDTO>> findByParcela(@PathVariable Long parcelaId) {
        return ResponseEntity.ok(servicioRealizadoService.findByParcela(parcelaId));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<SRealizadoResponseDTO>> findPendientes(@RequestParam Long cementerioId) {
        return ResponseEntity.ok(servicioRealizadoService.findPendientesDeFacturar(cementerioId));
    }

    @PostMapping
    public ResponseEntity<SRealizadoResponseDTO> create(@Valid @RequestBody SRealizadoRequestDTO dto) {
        SRealizadoResponseDTO created = servicioRealizadoService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SRealizadoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody SRealizadoRequestDTO dto) {
        return ResponseEntity.ok(servicioRealizadoService.update(id, dto));
    }

    @PostMapping("/{id}/ejecutar-traslado")
    public ResponseEntity<Void> ejecutarTraslado(@PathVariable Long id) {
        servicioRealizadoService.ejecutarTraslado(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        servicioRealizadoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}