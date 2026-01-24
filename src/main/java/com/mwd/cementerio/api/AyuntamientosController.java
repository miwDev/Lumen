package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.service.AyuntamientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/ayuntamientos",
        produces = "application/json")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
public class AyuntamientosController {

    private final AyuntamientoService ayuntamientoService;
    //GET

    @GetMapping("/{id}")
    public ResponseEntity<AyuntamientoResponseDTO> findById(@PathVariable Long id) {
        AyuntamientoResponseDTO aytoResponse = ayuntamientoService.findById(id);
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<AyuntamientoResponseDTO> findByNombre(@PathVariable String nombre) {
        AyuntamientoResponseDTO aytoResponse = ayuntamientoService.findByNombre(nombre);
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("/cementerio/{id}")
    public ResponseEntity<AyuntamientoResponseDTO> findByCementerioId(@PathVariable Long id) {
        AyuntamientoResponseDTO aytoResponse = ayuntamientoService.findByCementerioId(id);
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("/cementerio/nombre/{nombre}")
    public ResponseEntity<AyuntamientoResponseDTO> findByCementerioNombre(@PathVariable String nombre) {
        AyuntamientoResponseDTO aytoResponse = ayuntamientoService.findByCementerioNombre(nombre);
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("/cementerio/localidad/{localidad}")
    public ResponseEntity<List<AyuntamientoResponseDTO>> findByLocalidadNombre(@PathVariable String localidad) {
        List<AyuntamientoResponseDTO> aytosResponse = ayuntamientoService.findByNombreLocalidad(localidad);
        return ResponseEntity.ok(aytosResponse);
    }

    @GetMapping("/cementerio/provincia/{provincia}")
    public ResponseEntity<List<AyuntamientoResponseDTO>> findByProvinciaNombre(@PathVariable String provincia) {
        List<AyuntamientoResponseDTO> aytosResponse = ayuntamientoService.findByNombreProvincia(provincia);
        return ResponseEntity.ok(aytosResponse);
    }

    //POST
    //@PostMapping => AuthController

    //PUT
    @PutMapping("/{id}")
    public ResponseEntity<AyuntamientoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody AyuntamientoRequestDTO aytoRequestDTO) {
        AyuntamientoResponseDTO updatedAyuntamiento = ayuntamientoService.update(id, aytoRequestDTO);
        return ResponseEntity.ok(updatedAyuntamiento); // 200 updated
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ayuntamientoService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }


}
