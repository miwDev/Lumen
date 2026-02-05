package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;
import com.mwd.cementerio.dto.difunto.DifuntoRequestDTO;
import com.mwd.cementerio.dto.difunto.ExhumacionRequestDTO;
import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.mapper.ClienteMapper;
import com.mwd.cementerio.mapper.DifuntoMapper;
import com.mwd.cementerio.repository.*;
import com.mwd.cementerio.service.ContratacionService;
import com.mwd.cementerio.service.impl.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContratacionServiceImpl implements ContratacionService {

    private final ClienteRepository clienteRepository;
    private final FacturacionRepository facturacionRepository;
    private final ConcesionRepository concesionRepository;
    private final ParcelaRepository parcelaRepository;
    private final PagoRepository pagoRepository;
    private final RoleRepository roleRepository;
    private final TarifaRepository tarifaRepository;
    private final DifuntoRepository difuntoRepository;
    private final ServicioRealizadoRepository servicioRealizadoRepository;

    private final ClienteMapper clienteMapper;
    private final DifuntoMapper difuntoMapper;
    private final PasswordEncoder passwordEncoder;
    private final StorageService storageService;

    private static final String FRONT_URL_BASE = "http://localhost:4200";
    private static final String URL_LOGIN = FRONT_URL_BASE + "/login";
    private static final String URL_CLIENTE_SERVICIOS = FRONT_URL_BASE + "/cliente/servicios-disponibles";
    private static final String URL_GENERAL_ERROR = FRONT_URL_BASE + "/pago/error";

    @Override
    @Transactional
    public Map<String, String> procesarContratacion(ContratacionRequestDTO request) {

        Cliente cliente = clienteRepository.findByDni(request.getCliente().getDni())
                .orElseGet(() -> {
                    Cliente nuevo = clienteMapper.toEntity(request.getCliente());
                    nuevo.setPassword(passwordEncoder.encode(request.getCliente().getPassword()));

                    Role userRole = roleRepository.findByName("CLIENTE")
                            .orElseThrow(() -> new RuntimeException("Error: Rol CLIENTE no configurado en BD"));
                    nuevo.setRole(userRole);

                    return clienteRepository.save(nuevo);
                });

        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .fechaEmision(LocalDateTime.now())
                .importe(request.getTotalCalculado())
                .numeroFactura("FAC-" + System.currentTimeMillis())
                .pagada(false)
                .cliente(cliente)
                .build();

        factura = facturacionRepository.save(factura);

        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now())
                .fechaCaducidad(request.getFechaCaducidad())
                .precio(request.getTotalCalculado())
                .vencido(false)
                .estado(EstadoConcesion.PENDIENTE_PAGO)
                .build();

        concesion = concesionRepository.save(concesion);

        List<Parcela> parcelasSeleccionadas = parcelaRepository.findAllById(request.getParcelasIds());

        if (parcelasSeleccionadas.isEmpty()) {
            throw new RuntimeException("No se han seleccionado parcelas válidas");
        }

        for (Parcela p : parcelasSeleccionadas) {
            if (p.getConcesion() != null) {
                throw new RuntimeException("La parcela " + p.getId() + " ya está ocupada/concedida.");
            }
            p.setConcesion(concesion);
        }
        parcelaRepository.saveAll(parcelasSeleccionadas);

        String referenciaUnica = UUID.randomUUID().toString();

        Pago pago = Pago.builder()
                .referencia(referenciaUnica)
                .importe(request.getTotalCalculado())
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(PaymentStatus.PENDIENTE)
                .concesion(concesion)
                .factura(factura)
                .build();

        pagoRepository.save(pago);

        String redirectUrl = String.format(
                "http://localhost:8080/mock-redsys/pay?orderId=%s&urlOk=%s&urlKo=%s",
                referenciaUnica,
                URL_LOGIN,
                URL_GENERAL_ERROR
        );

        return Map.of("redirectUrl", redirectUrl);
    }

    @Override
    @Transactional
    public Map<String, String> procesarInhumacion(DifuntoRequestDTO request, MultipartFile foto, Long tarifaId, Long userId) {

        Cliente cliente = clienteRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Tarifa tarifa = tarifaRepository.findById(tarifaId)
                .orElseThrow(() -> new RuntimeException("Tarifa no encontrada"));

        Parcela parcela = parcelaRepository.findById(request.getParcelaId())
                .orElseThrow(() -> new RuntimeException("Parcela no encontrada"));

        if (parcela.getConcesion() == null) {
            throw new RuntimeException("Esta parcela no tiene una concesión activa.");
        }

        if (!parcela.getConcesion().getCliente().getId().equals(cliente.getId())) {
            throw new RuntimeException("No tiene permisos para realizar inhumaciones en esta parcela. No es el titular.");
        }

        int ocupacionActual = parcela.getDifuntos() != null ? parcela.getDifuntos().size() : 0;
        if (ocupacionActual >= parcela.getCapacidad()) {
            throw new RuntimeException("La parcela está completa. Capacidad: " + parcela.getCapacidad());
        }

        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .fechaEmision(LocalDateTime.now())
                .importe(tarifa.getPrecio())
                .numeroFactura("FAC-SERV-" + System.currentTimeMillis())
                .pagada(false)
                .cliente(cliente)
                .build();

        factura = facturacionRepository.save(factura);

        Difunto difunto = difuntoMapper.toEntity(request);
        difunto.setParcela(parcela);
        if (foto != null && !foto.isEmpty()) {
            String ruta = storageService.store(foto, "deceased");
            difunto.setFoto(ruta);
        }
        difunto = difuntoRepository.save(difunto);

        String infoVinculacion = "INHUMACION|DIFUNTO_ID:" + difunto.getId();

        ServicioRealizado servicio = ServicioRealizado.builder()
                .servicio(tarifa.getServicio())
                .parcela(parcela)
                .precio(tarifa.getPrecio())
                .fechaRealizacion(LocalDate.now())
                .estado(EstadoServicio.PENDIENTE_PAGO)
                .factura(factura)
                .observaciones(infoVinculacion)
                .build();

        servicioRealizadoRepository.save(servicio);

        String referencia = UUID.randomUUID().toString();

        Pago pago = Pago.builder()
                .referencia(referencia)
                .importe(tarifa.getPrecio())
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(PaymentStatus.PENDIENTE)
                .factura(factura)
                .build();

        pagoRepository.save(pago);

        String redirectUrl = String.format(
                "http://localhost:8080/mock-redsys/pay?orderId=%s&urlOk=%s&urlKo=%s",
                referencia,
                URL_CLIENTE_SERVICIOS,
                URL_GENERAL_ERROR
        );

        return Map.of("redirectUrl", redirectUrl);
    }

    @Override
    @Transactional
    public Map<String, String> procesarExhumacion(ExhumacionRequestDTO request, Long tarifaId, Long userId) {

        Cliente cliente = clienteRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Difunto difunto = difuntoRepository.findById(request.getDifuntoId())
                .orElseThrow(() -> new RuntimeException("Difunto no encontrado"));

        Parcela nuevaParcela = parcelaRepository.findById(request.getNuevaParcelaId())
                .orElseThrow(() -> new RuntimeException("Parcela destino no encontrada"));

        Tarifa tarifa = tarifaRepository.findById(tarifaId)
                .orElseThrow(() -> new RuntimeException("Tarifa no encontrada"));


        if (nuevaParcela.getConcesion() == null ||
                !nuevaParcela.getConcesion().getCliente().getId().equals(cliente.getId())) {
            throw new RuntimeException("La parcela destino no le pertenece o no tiene concesión activa.");
        }

        int ocupacion = nuevaParcela.getDifuntos() != null ? nuevaParcela.getDifuntos().size() : 0;
        if (ocupacion >= nuevaParcela.getCapacidad()) {
            throw new RuntimeException("La parcela destino no tiene huecos libres.");
        }

        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .fechaEmision(LocalDateTime.now())
                .importe(tarifa.getPrecio())
                .numeroFactura("FAC-TRSL-" + System.currentTimeMillis())
                .pagada(false)
                .cliente(cliente)
                .build();
        factura = facturacionRepository.save(factura);

        String datosTraslado = String.format("TRASLADO|DIFUNTO_ID:%d|DESTINO_ID:%d",
                difunto.getId(),
                nuevaParcela.getId());

        ServicioRealizado servicio = ServicioRealizado.builder()
                .servicio(tarifa.getServicio())
                .parcela(difunto.getParcela())
                .precio(tarifa.getPrecio())
                .fechaRealizacion(LocalDate.now())
                .estado(EstadoServicio.PENDIENTE_PAGO)
                .factura(factura)
                .observaciones(datosTraslado)
                .build();
        servicioRealizadoRepository.save(servicio);

        // 4. PAGO
        String referencia = UUID.randomUUID().toString();
        Pago pago = Pago.builder()
                .referencia(referencia)
                .importe(tarifa.getPrecio())
                .fecha(LocalDateTime.now())
                .metodo(MetodoPago.TARJETA)
                .estado(PaymentStatus.PENDIENTE)
                .factura(factura)
                .build();
        pagoRepository.save(pago);


        String redirectUrl = "http://localhost:8080/mock-redsys/pay?orderId=" + referencia +
                "&urlOk=" + URL_CLIENTE_SERVICIOS +
                "&urlKo=" + URL_GENERAL_ERROR;

        return Map.of("redirectUrl", redirectUrl);
    }
}