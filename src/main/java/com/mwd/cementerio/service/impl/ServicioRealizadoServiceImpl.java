package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.servicioRealizado.SRealizadoRequestDTO;
import com.mwd.cementerio.dto.servicioRealizado.SRealizadoResponseDTO;
import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.mapper.ServicioRMapper;
import com.mwd.cementerio.repository.DifuntoRepository;
import com.mwd.cementerio.repository.ParcelaRepository;
import com.mwd.cementerio.repository.ServicioRealizadoRepository;
import com.mwd.cementerio.repository.TarifaRepository;
import com.mwd.cementerio.service.ServicioRealizadoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ServicioRealizadoServiceImpl implements ServicioRealizadoService {

    private final ServicioRealizadoRepository servicioRealizadoRepository;
    private final ParcelaRepository parcelaRepository;
    private final DifuntoRepository difuntoRepository;
    private final TarifaRepository tarifaRepository;
    private final ServicioRMapper servicioRMapper;

    @Override
    public List<SRealizadoResponseDTO> findAll() {
        return servicioRealizadoRepository.findAll().stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public List<SRealizadoResponseDTO> findByParcela(Long parcelaId) {
        if (!parcelaRepository.existsById(parcelaId)) {
            throw new EntityNotFoundException("Parcela no encontrada con id: " + parcelaId);
        }
        return servicioRealizadoRepository.findByParcela_IdOrderByFechaRealizacionDesc(parcelaId)
                .stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public List<SRealizadoResponseDTO> findPendientesDeFacturar(Long cementerioId) {
        return servicioRealizadoRepository.findByFacturaIsNullAndParcela_Zona_Cementerio_Id(cementerioId)
                .stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public List<SRealizadoResponseDTO> findSolicitadoByAytoId(Long id, EstadoServicio estado) {
        return servicioRealizadoRepository.findSolicitudesPorAyuntamiento(id, estado)
                .stream()
                .map(servicioRMapper::toDTO)
                .toList();
    }

    @Override
    public SRealizadoResponseDTO create(SRealizadoRequestDTO dto) {
        ServicioRealizado entidad = servicioRMapper.toEntity(dto);

        if (dto.getPrecio() == null) {
            Parcela parcela = parcelaRepository.findById(dto.getParcelaId())
                    .orElseThrow(() -> new EntityNotFoundException("Parcela no encontrada"));

            Long cementerioId = parcela.getZona().getCementerio().getId();
            Integer anio = dto.getFechaRealizacion().getYear();

            Tarifa tarifa = tarifaRepository.findByServicio_IdAndCementerio_IdAndAnio(
                    dto.getServicioId(),
                    cementerioId,
                    anio
            ).orElseThrow(() -> new IllegalArgumentException(
                    "No existe una tarifa definida para este servicio en el cementerio y año (" + anio + ") indicados."
            ));

            entidad.setPrecio(tarifa.getPrecio());
        } else {
            entidad.setPrecio(dto.getPrecio());
        }

        return servicioRMapper.toDTO(servicioRealizadoRepository.save(entidad));
    }

    @Override
    public SRealizadoResponseDTO update(Long id, SRealizadoRequestDTO dto) {
        ServicioRealizado existente = servicioRealizadoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio Realizado no encontrado: " + id));

        if (existente.getFactura() != null) {
            throw new IllegalStateException("No se puede modificar un servicio que ya ha sido facturado.");
        }

        servicioRMapper.updateEntity(dto, existente);

        return servicioRMapper.toDTO(servicioRealizadoRepository.save(existente));
    }

    @Override
    public void delete(Long id) {
        ServicioRealizado existente = servicioRealizadoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio Realizado no encontrado: " + id));

        if (existente.getFactura() != null) {
            throw new IllegalStateException("No se puede eliminar un servicio que ya ha sido facturado.");
        }

        servicioRealizadoRepository.delete(existente);
    }

    @Override
    @Transactional
    public void ejecutarTraslado(Long servicioId) {
        ServicioRealizado servicio = servicioRealizadoRepository.findById(servicioId)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        if (servicio.getEstado() == EstadoServicio.REALIZADO) {
            throw new RuntimeException("Este traslado ya se ha realizado.");
        }

        String obs = servicio.getObservaciones();
        if (obs == null || !obs.startsWith("TRASLADO|")) {
            throw new RuntimeException("Este servicio no contiene datos válidos de traslado.");
        }

        try {
            String[] partes = obs.split("\\|");

            Long difuntoId = Long.parseLong(partes[1].split(":")[1]);

            Long destinoId = Long.parseLong(partes[2].split(":")[1]);

            Difunto difunto = difuntoRepository.findById(difuntoId)
                    .orElseThrow(() -> new RuntimeException("El difunto a trasladar ya no existe."));

            Parcela nuevaParcela = parcelaRepository.findById(destinoId)
                    .orElseThrow(() -> new RuntimeException("La parcela destino ya no existe."));

            if (nuevaParcela.getDifuntos().size() >= nuevaParcela.getCapacidad()) {
                throw new RuntimeException("La parcela destino se ha llenado mientras se tramitaba la solicitud.");
            }

            difunto.setParcela(nuevaParcela);
            difuntoRepository.save(difunto);

            servicio.setEstado(EstadoServicio.REALIZADO);
            servicio.setObservaciones(obs + "|EJECUTADO:" + LocalDate.now());
            servicioRealizadoRepository.save(servicio);

        } catch (Exception e) {
            throw new RuntimeException("Error procesando los datos del traslado: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void finalizarServicio(Long id, LocalDate fechaReal) {
        ServicioRealizado servicio = servicioRealizadoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Servicio no encontrado"));

        if (servicio.getEstado() == EstadoServicio.REALIZADO) {
            return;
        }

        String obs = servicio.getObservaciones();
        if (obs != null && obs.startsWith("INHUMACION|")) {
            try {
                String[] partes = obs.split("\\|");
                String idPart = partes[1];
                Long difuntoId = Long.parseLong(idPart.split(":")[1]);

                Difunto difunto = difuntoRepository.findById(difuntoId)
                        .orElseThrow(() -> new EntityNotFoundException("El difunto asociado no existe"));

                if (fechaReal != null) {
                    difunto.setFechaEntierro(fechaReal);
                    difuntoRepository.save(difunto);
                }
            } catch (Exception e) {
                System.err.println("Error vinculando difunto en inhumación: " + e.getMessage());
            }
        }

        servicio.setEstado(EstadoServicio.REALIZADO);
        if (fechaReal != null) {
            servicio.setFechaRealizacion(fechaReal);
        }

        servicioRealizadoRepository.save(servicio);
    }
}