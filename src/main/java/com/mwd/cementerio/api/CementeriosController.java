package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.cementerio.CementerioRequestDTO;
import com.mwd.cementerio.dto.cementerio.CementerioResponseDTO;
import com.mwd.cementerio.service.CementerioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/cementerios",
        produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class CementeriosController {
    private final CementerioService cementerioService;

    //GET

    @GetMapping("/{id}")
    public ResponseEntity<CementerioResponseDTO> findById(@PathVariable Long id) {
        CementerioResponseDTO cementerioResponse = cementerioService.getById(id);
        return ResponseEntity.ok(cementerioResponse);
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<List<CementerioResponseDTO>> findByNombre(@PathVariable String nombre) {
        List<CementerioResponseDTO> cementeriosResponse = cementerioService.findByNombre(nombre);
        return ResponseEntity.ok(cementeriosResponse);
    }

    @GetMapping("/ayuntamiento/{id}")
    public ResponseEntity<List<CementerioResponseDTO>> findByAytoId(@PathVariable Long id) {
        List<CementerioResponseDTO> cementeriosResponse = cementerioService.findByAyuntamientoId(id);
        return ResponseEntity.ok(cementeriosResponse);
    }

    @GetMapping("/ayuntamiento/nombre/{nombre}")
    public ResponseEntity<List<CementerioResponseDTO>> findByAytoNombre(@PathVariable String nombre) {
        List<CementerioResponseDTO> cementeriosResponse = cementerioService.findByAyuntamientoNombre(nombre);
        return ResponseEntity.ok(cementeriosResponse);
    }

    @GetMapping("/localidad/{nombre}")
    public ResponseEntity<List<CementerioResponseDTO>> findByLocalidadNombre(@PathVariable String nombre) {
        List<CementerioResponseDTO> cementeriosResponse = cementerioService.findByLocalidadNombre(nombre);
        return ResponseEntity.ok(cementeriosResponse);
    }

    //POST

    @PostMapping
    public ResponseEntity<CementerioResponseDTO> create(@Valid @RequestBody CementerioRequestDTO cementerioRequestDTO) {
        CementerioResponseDTO cementerioCreated = cementerioService.create(cementerioRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cementerioCreated.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(cementerioCreated); // vuelve a localhost:8080/api/cementerios/id del recien creado
    }


    //PUT

    @PutMapping("/{id}")
    public ResponseEntity<CementerioResponseDTO> update(@PathVariable Long id, @Valid @RequestBody CementerioRequestDTO cementerioRequestDTO) {
        CementerioResponseDTO updatedCementerio = cementerioService.update(id, cementerioRequestDTO);
        return ResponseEntity.ok(updatedCementerio);
    }

    //DELETE

    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cementerioService.delete(id);
        return ResponseEntity.noContent().build(); // 204 no Content
    }


}