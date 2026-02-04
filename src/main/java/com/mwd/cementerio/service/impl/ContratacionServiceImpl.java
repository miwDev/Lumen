package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.dto.concesion.ContratacionRequestDTO;
import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.mapper.ClienteMapper;
import com.mwd.cementerio.repository.*;
import com.mwd.cementerio.service.ContratacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ContratacionServiceImpl implements ContratacionService {

    private final ClienteRepository clienteRepository;
    private final FacturacionRepository facturacionRepository;
    private final ConcesionRepository concesionRepository;
    private final ParcelaRepository parcelaRepository;
    private final PagoRepository pagoRepository;
    private final RoleRepository roleRepository;
    private final ClienteMapper clienteMapper;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public Map<String, String> procesarContratacion(ContratacionRequestDTO request) {


        // GUARDADO DEL CLIENTE

        Cliente cliente = clienteRepository.findByDni(request.getCliente().getDni())
                .orElse(null);

        if (cliente == null) {
            cliente = clienteMapper.toEntity(request.getCliente());

            cliente.setPassword(passwordEncoder.encode(request.getCliente().getPassword()));

            Role userRole = roleRepository.findByName("CLIENTE")
                    .orElseThrow(() -> new RuntimeException("Error: Rol CLIENTE no encontrado"));
            cliente.setRole(userRole);

            cliente = clienteRepository.save(cliente);
        }

        // GUARDADO DE LA CONCESION

        Concesion concesion = Concesion.builder()
                .cliente(cliente)
                .fechaCompra(LocalDate.now())
                .fechaCaducidad(request.getFechaCaducidad())
                .precio(request.getTotalCalculado())
                .vencido(false)
                .estado(EstadoConcesion.PENDIENTE_PAGO)
                .build();

        concesion = concesionRepository.save(concesion);

        //Guardado y creado de factura

        Facturacion factura = Facturacion.builder()
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellidos())
                .dni(cliente.getDni())
                .direccion(cliente.getDireccion())
                .fechaEmision(LocalDateTime.now())
                .importe(request.getTotalCalculado())
                .numeroFactura("FAC-" + System.currentTimeMillis())
                .pagada(true)
                .cliente(cliente)
                .build();

        // Guardamos la factura para tener su ID disponible
        factura = facturacionRepository.save(factura);


        // GUARDADO DE PARCELAS

        List<Parcela> parcelasSeleccionadas = parcelaRepository.findAllById(request.getParcelasIds());


        if (parcelasSeleccionadas.isEmpty()) {
            throw new RuntimeException("No se han seleccionado parcelas válidas");
        }

        for (Parcela p : parcelasSeleccionadas) {
            if (p.getConcesion() != null) {
                throw new RuntimeException("La parcela " + p.getId() + " ya está ocupada.");
            }
            p.setConcesion(concesion);
        }

        parcelaRepository.saveAll(parcelasSeleccionadas);


        // REGISTRO DEL PAGO (PENDIENTE)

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

        // UNA VEZ TO SETTEADO DEVOLVEMOS LA DIRECCION DE CONTROLLER QUE PINTA LA PASARELA

        return Map.of(
                "redirectUrl",
                "http://localhost:8080/mock-redsys/pay?orderId=" + referenciaUnica
        );
    }
}
