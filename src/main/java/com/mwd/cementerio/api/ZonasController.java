package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.zona.ZonaRequestDTO;
import com.mwd.cementerio.dto.zona.ZonaResponseDTO;
import com.mwd.cementerio.service.ZonaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * The type Zonas.
 */
@RestController
@RequestMapping(value = "/api/zonas",
        produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class ZonasController {

    private final ZonaService zonaService;

    //GET

    /**
     * Gets by id.
     *
     * @param id the id
     * @return the by id
     */
    @GetMapping("/{id}")
    public ResponseEntity<ZonaResponseDTO> getById(@PathVariable Long id) {
        ZonaResponseDTO zonaResponseDTO = zonaService.getById(id);
        return ResponseEntity.ok(zonaResponseDTO);
    }

    /**
     * Find by parcela id response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @GetMapping("/parcela/{id}")
    public ResponseEntity<ZonaResponseDTO> findByParcelaId(@PathVariable Long id) {
        ZonaResponseDTO zonaResponseDTO = zonaService.findZonaByParcelaId(id);
        return ResponseEntity.ok(zonaResponseDTO);
    }

    /**
     * Find zonas by cementerio id response entity.
     *
     * @param id the id
     * @return the response entity
     */
    @GetMapping("/cementerio/{id}")
    public ResponseEntity<List<ZonaResponseDTO>> findZonasByCementerioId(@PathVariable Long id) {
        List<ZonaResponseDTO> zonasResponseDTO = zonaService.getZonasByCementerioId(id);
        return ResponseEntity.ok(zonasResponseDTO);
    }

    @GetMapping("/concesion/{id}")
    public ResponseEntity<ZonaResponseDTO> findZonasByConcesionId(@PathVariable Long id) {
        ZonaResponseDTO zonasResponseDTO = zonaService.getZonaByConcesionId(id);
        return ResponseEntity.ok(zonasResponseDTO);
    }

    /**
     * Buscar difunto response entity.
     *
     * @param nombre    the nombre
     * @param apellidos the apellidos
     * @return the response entity
     */
    @GetMapping("/difunto") // difunto?nombre=Juan&apellidos=perez
    public ResponseEntity<List<ZonaResponseDTO>> buscarDifunto(
            @RequestParam String nombre,
            @RequestParam String apellidos) {

        List<ZonaResponseDTO> zonasResponse = zonaService.getZonaByNombreDifunto(nombre, apellidos);
        return ResponseEntity.ok(zonasResponse);
    }

    //POST

    /**
     * Create response entity.
     *
     * @param zonaRequestDTO the zona request dto
     * @return the response entity
     */

    @PostMapping
    public ResponseEntity<ZonaResponseDTO> create(@Valid @RequestBody ZonaRequestDTO zonaRequestDTO) {
        ZonaResponseDTO zonaCreated = zonaService.create(zonaRequestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(zonaCreated.getId())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(zonaCreated);
    }

    //PUT

    /**
     * Update response entity.
     *
     * @param id             the id
     * @param zonaRequestDTO the zona request dto
     * @return the response entity
     */
    @PutMapping("/{id}")
    public ResponseEntity<ZonaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ZonaRequestDTO zonaRequestDTO) {
        ZonaResponseDTO updatedZona = zonaService.update(id, zonaRequestDTO);
        return ResponseEntity.ok(updatedZona);
    }

    // DELETE

    /**
     * Delete response entity.
     *
     * @param id the id
     * @return the response entity
     */

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        zonaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
