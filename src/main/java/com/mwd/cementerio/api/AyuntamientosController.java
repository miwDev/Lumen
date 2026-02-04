package com.mwd.cementerio.api;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import com.mwd.cementerio.service.AyuntamientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(value = "/api/ayuntamientos")
@RequiredArgsConstructor
public class AyuntamientosController {

    private final AyuntamientoService ayuntamientoService;
    //GET


    @GetMapping("/all")
    public ResponseEntity<List<AyuntamientoResponseDTO>> findAll() {
        List<AyuntamientoResponseDTO> aytoResponse = ayuntamientoService.findAll();
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("")
    public ResponseEntity<Page<AyuntamientoResponseDTO>> findAyuntamientos(
            @RequestParam(required = false) String search,
            org.springframework.data.domain.Pageable pageable
    ) {
        Page<AyuntamientoResponseDTO> aytoResponse = ayuntamientoService.findPaginated(search, pageable);
        return ResponseEntity.ok(aytoResponse);
    }


    @GetMapping("/{id}")
    public ResponseEntity<AyuntamientoResponseDTO> findById(@PathVariable Long id) {
        AyuntamientoResponseDTO aytoResponse = ayuntamientoService.findById(id);
        return ResponseEntity.ok(aytoResponse);
    }

    @GetMapping("/nombre/{nombre}")
    public ResponseEntity<List<AyuntamientoResponseDTO>> findByNombre(@PathVariable String nombre) {
        List<AyuntamientoResponseDTO> aytoResponse = ayuntamientoService.findByNombre(nombre);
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

    @GetMapping("/exists-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        return ResponseEntity.ok(ayuntamientoService.existsByEmail(email));
    }


    //POST
    //@PostMapping => AuthController

    //PUT
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AyuntamientoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestPart("ayuntamiento") AyuntamientoRequestDTO aytoRequestDTO,
            @RequestPart(value = "foto", required = false) MultipartFile foto) {

        AyuntamientoResponseDTO updatedAyuntamiento = ayuntamientoService.update(id, aytoRequestDTO, foto);
        return ResponseEntity.ok(updatedAyuntamiento);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ayuntamientoService.delete(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }


}
