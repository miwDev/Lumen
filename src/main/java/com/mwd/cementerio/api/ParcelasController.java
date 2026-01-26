package com.mwd.cementerio.api;


import com.mwd.cementerio.dto.parcela.ParcelaRequestDTO;
import com.mwd.cementerio.dto.parcela.ParcelaResponseDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.service.ParcelaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * The type Parcelas.
 */
@RestController
@RequestMapping(value = "/api/parcelas",
        produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ParcelasController {

    private final ParcelaService parcelaService;


    @GetMapping("")
    public ResponseEntity<List<ParcelaResponseDTO>> getAll() {
        List<ParcelaResponseDTO> parcelaResponseDTO = parcelaService.getAll();
        return ResponseEntity.ok(parcelaResponseDTO);
    }

    /**
     * Gets by id.
     *
     * @param id the id
     * @return the by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<ParcelaResponseDTO> getById(@PathVariable Long id) {
        ParcelaResponseDTO parcelaResponseDTO = parcelaService.getById(id);
        return ResponseEntity.ok(parcelaResponseDTO);
    }

    /**
     * Find by coordenadas response entity.
     *
     * @param x the x
     * @param y the y
     * @return the response entity
     */
    @GetMapping("/coordenadas")
    public ResponseEntity<List<ParcelaResponseDTO>> findByCoordenadas(
            @RequestParam Double x,
            @RequestParam Double y) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.findByCoordenadas(x, y);
        return ResponseEntity.ok(parcelasResponse);
    }

    /**
     * Gets by difunto id.
     *
     * @param id the id
     * @return the by difunto id
     */
    @GetMapping("/difunto/{id}")
    public ResponseEntity<ParcelaResponseDTO> getByDifuntoId(@PathVariable Long id) {
        ParcelaResponseDTO parcelaResponseDTO = parcelaService.getByDifuntoId(id);
        return ResponseEntity.ok(parcelaResponseDTO);
    }

    /**
     * Find by zona id response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @GetMapping("/zona/{id}")
    public ResponseEntity<List<ParcelaResponseDTO>> findByZonaId(@PathVariable Long id) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.getByZonaId(id);
        return ResponseEntity.ok(parcelasResponse);
    }

    @GetMapping("/cementerio/{id}")
    public ResponseEntity<List<ParcelaResponseDTO>> findByCementerioId(@PathVariable Long id) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.getByCementerioId(id);
        return ResponseEntity.ok(parcelasResponse);
    }

    /**
     * Find by concesion id response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @GetMapping("/concesion/{id}")
    public ResponseEntity<List<ParcelaResponseDTO>> findByConcesionId(@PathVariable Long id) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.getByConcesionId(id);
        return ResponseEntity.ok(parcelasResponse);
    }

    /**
     * Find by cliente id response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @GetMapping("/cliente/{id}")
    public ResponseEntity<List<ParcelaResponseDTO>> findByClienteId(@PathVariable Long id) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.getByClienteId(id);
        return ResponseEntity.ok(parcelasResponse);
    }

    @GetMapping("/difunto")
    public ResponseEntity<List<ParcelaResponseDTO>> findByDifuntoNombre(
            @RequestParam String nombre,
            @RequestParam String apellidos) {
        List<ParcelaResponseDTO> parcelasResponse = parcelaService.getByDifuntoNombre(nombre, apellidos);
        return ResponseEntity.ok(parcelasResponse);
    }

    @GetMapping("/cementerio")
    public ResponseEntity<List<ParcelaResponseDTO>> getByDifuntoInCementerio(
            @RequestParam Long id,
            @RequestParam String nombre,
            @RequestParam String apellidos
    ) {
        List<ParcelaResponseDTO> parcelasResponseDTO = parcelaService.getByDifuntoInCementerio(nombre, apellidos, id);
        return ResponseEntity.ok(parcelasResponseDTO);
    }

    /**
     * Create response entity.
     *
     * @param parcelaRequestDTO the parcela request dto
     * @return the response entity
     */
    @PostMapping
    public ResponseEntity<ParcelaResponseDTO> create(@Valid @RequestBody ParcelaRequestDTO parcelaRequestDTO) {
        ParcelaResponseDTO parcelaCreated = parcelaService.create(parcelaRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(parcelaCreated.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(parcelaCreated);
    }

    /**
     * Update response entity.
     *
     * @param id                the id
     * @param parcelaRequestDTO the parcela request dto
     * @return the response entity
     */
    @PutMapping("/{id}")
    public ResponseEntity<ParcelaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ParcelaRequestDTO parcelaRequestDTO) {
        ParcelaResponseDTO updatedParcela = parcelaService.update(id, parcelaRequestDTO);
        return ResponseEntity.ok(updatedParcela);
    }

    /**
     * Delete response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        parcelaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
