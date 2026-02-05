package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.tarifa.TarifaRequestDTO;
import com.mwd.cementerio.dto.tarifa.TarifaResponseDTO;
import com.mwd.cementerio.service.TarifaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/tarifas", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class TarifasController {

    private final TarifaService tarifaService;

    @GetMapping
    public ResponseEntity<List<TarifaResponseDTO>> findAll() {
        return ResponseEntity.ok(tarifaService.findAll());
    }

    @GetMapping("/vigentes")
    public ResponseEntity<List<TarifaResponseDTO>> findVigentes(
            @RequestParam Long cementerioId,
            @RequestParam Integer anio
    ) {
        return ResponseEntity.ok(tarifaService.findVigentes(cementerioId, anio));
    }

    @GetMapping("/vigentes/parcela/{id}")
    public ResponseEntity<List<TarifaResponseDTO>> findVigentesByParcelaId(@PathVariable Long id) {
        return ResponseEntity.ok(tarifaService.findVigentesByParcelaId(id));
    }

    @PostMapping
    public ResponseEntity<TarifaResponseDTO> create(@Valid @RequestBody TarifaRequestDTO dto) {
        TarifaResponseDTO created = tarifaService.create(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarifaResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody TarifaRequestDTO dto) {
        return ResponseEntity.ok(tarifaService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tarifaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}