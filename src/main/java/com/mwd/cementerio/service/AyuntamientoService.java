package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoRequestDTO;
import com.mwd.cementerio.dto.ayuntamiento.AyuntamientoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * The interface Ayuntamiento service.
 */
public interface AyuntamientoService {

    boolean existsByEmail(String email);

    Page<AyuntamientoResponseDTO> findPaginated(String search, Pageable pageable);

    List<AyuntamientoResponseDTO> findAll();

    /**
     * Find by id ayuntamiento response dto.
     *
     * @param id the id
     * @return the ayuntamiento response dto
     */
//@Get
    AyuntamientoResponseDTO findById(Long id);

    /**
     * Find by nombre ayuntamiento response dto.
     *
     * @param nombre the nombre
     * @return the ayuntamiento response dto
     */
    List<AyuntamientoResponseDTO> findByNombre(String nombre);

    /**
     * Find by nombre localidad list.
     *
     * @param nombreLoc the nombre loc
     * @return the list
     */
    List<AyuntamientoResponseDTO> findByNombreLocalidad(String nombreLoc);

    /**
     * Find by nombre provincia list.
     *
     * @param nombreProv the nombre prov
     * @return the list
     */
    List<AyuntamientoResponseDTO> findByNombreProvincia(String nombreProv);

    /**
     * Find by cementerio nombre ayuntamiento response dto.
     *
     * @param nombreCementerio the nombre cementerio
     * @return the ayuntamiento response dto
     */
    AyuntamientoResponseDTO findByCementerioNombre(String nombreCementerio);

    /**
     * Find by cementerio id ayuntamiento response dto.
     *
     * @param id the id
     * @return the ayuntamiento response dto
     */
    AyuntamientoResponseDTO findByCementerioId(Long id);

    /**
     * Register ayuntamiento ayuntamiento response dto.
     *
     * @param aytoRequest the ayto request
     * @return the ayuntamiento response dto
     */
//@Post (Auth Controller) para gestionar JWT
    AyuntamientoResponseDTO registerAyuntamiento(AyuntamientoRequestDTO aytoRequest, MultipartFile foto);

    /**
     * Update ayuntamiento response dto.
     *
     * @param id      the id
     * @param aytoDTO the ayto dto
     * @return the ayuntamiento response dto
     */
//@Put
    AyuntamientoResponseDTO update(Long id, AyuntamientoRequestDTO aytoDTO, MultipartFile foto);

    /**
     * Delete.
     *
     * @param id the id
     */
//@Delete
    void delete(Long id);


}
