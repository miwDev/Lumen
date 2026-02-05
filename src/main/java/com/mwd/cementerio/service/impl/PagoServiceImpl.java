package com.mwd.cementerio.service.impl;

import com.mwd.cementerio.entity.*;
import com.mwd.cementerio.repository.PagoRepository;
import com.mwd.cementerio.repository.ServicioRealizadoRepository;
import com.mwd.cementerio.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final ServicioRealizadoRepository servicioRealizadoRepository;

    @Override
    @Transactional
    public void confirmarPago(String referencia, boolean exito) {
        Pago pago = pagoRepository.findByReferencia(referencia)
                .orElseThrow(() -> new RuntimeException("Referencia de pago no encontrada"));

        if (!exito) {
            pago.setEstado(PaymentStatus.FALLIDO);
            pagoRepository.save(pago);
            return;
        }

        pago.setEstado(PaymentStatus.COMPLETADO);

        if (pago.getFactura() != null) {
            Facturacion factura = pago.getFactura();
            factura.setPagada(true);

            List<ServicioRealizado> servicios = servicioRealizadoRepository.findByFactura(factura);
            servicios.forEach(s -> s.setEstado(EstadoServicio.SOLICITADO));
        }

        if (pago.getConcesion() != null) {
            pago.getConcesion().setEstado(EstadoConcesion.ACTIVA);
        }

        pagoRepository.save(pago);
    }
}