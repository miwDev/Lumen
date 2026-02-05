package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.servicioRealizado.FinalizarServicioDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.entity.EstadoServicio;
import com.mwd.cementerio.service.ServicioRealizadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    @GetMapping("/pendientes/ayuntamiento/{id}")
    public ResponseEntity<List<SRealizadoResponseDTO>> findPendientes(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "SOLICITADO") EstadoServicio estado) {

        return ResponseEntity.ok(servicioRealizadoService.findSolicitadoByAytoId(id, estado));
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

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<Void> finalizarServicio(
            @PathVariable Long id,
            @RequestBody(required = false) FinalizarServicioDTO dto) { // <--- AHORA ACEPTA BODY

        LocalDate fecha = (dto != null) ? dto.getFechaRealizacion() : LocalDate.now();
        servicioRealizadoService.finalizarServicio(id, fecha);
        return ResponseEntity.ok().build();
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