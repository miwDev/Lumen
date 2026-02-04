package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.dto.concesion.ConcesionRequestDTO;
import com.mwd.cementerio.dto.concesion.ConcesionResponseDTO;
import com.mwd.cementerio.service.ConcesionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/concesiones", produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ConcesionesController {

    private final ConcesionService concesionService;

    @GetMapping("/ayuntamiento/{aytoId}")
    public ResponseEntity<Page<ConcesionResponseDTO>> findConcesiones(
            @PathVariable Long aytoId,
            Pageable pageable
    ) {
        Page<ConcesionResponseDTO> concesionResponse = concesionService.findAllPaginated(aytoId, pageable);
        return ResponseEntity.ok(concesionResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConcesionResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(concesionService.getById(id));
    }

    @GetMapping("/cliente/{id}")
    public ResponseEntity<List<ConcesionResponseDTO>> getByClienteId(@PathVariable Long id) {
        return ResponseEntity.ok(concesionService.getByClienteId(id));
    }

    @PostMapping
    public ResponseEntity<ConcesionResponseDTO> create(@Valid @RequestBody ConcesionRequestDTO dto) {
        ConcesionResponseDTO created = concesionService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConcesionResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ConcesionRequestDTO dto) {
        return ResponseEntity.ok(concesionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        concesionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}