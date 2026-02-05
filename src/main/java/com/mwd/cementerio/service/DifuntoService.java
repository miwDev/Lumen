package com.mwd.cementerio.service;

import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface DifuntoService {
    boolean existsInParcela(String nombre, String apellidos, Long parcelaId);

    DifuntoResponseDTO getById(Long id);

    List<DifuntoResponseDTO> getByNombre(String nombre);

    DifuntoResponseDTO getByNombreCompleto(String nombre, String apellidos);

    List<DifuntoResponseDTO> findByNacimientoY(int year);

    List<DifuntoResponseDTO> findByDefuncionY(int year);

    List<DifuntoResponseDTO> findByFechaEntierro(LocalDate fecha);

    List<DifuntoResponseDTO> findByParcelaId(Long id);

    List<DifuntoResponseDTO> findByConcesionId(Long id);

    // Método actualizado para aceptar foto
    DifuntoResponseDTO create(DifuntoRequestDTO difuntoRequestDTO, MultipartFile foto);

    // Método actualizado para aceptar foto
    DifuntoResponseDTO update(Long id, DifuntoRequestDTO difuntoRequestDTO, MultipartFile foto);

    void delete(Long id);
}