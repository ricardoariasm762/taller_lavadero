package com.taller.lavadero.service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.taller.lavadero.model.EstadoOrden;
import com.taller.lavadero.model.OrdenServicio;
import com.taller.lavadero.model.Pago;
import com.taller.lavadero.repository.OrdenServicioRepository;
import com.taller.lavadero.repository.PagoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepo;
    private final OrdenServicioRepository ordenRepo;

    public Pago buscar(Long id) {
        return pagoRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Pago no encontrado con id: " + id));
    }

    public Pago registrarPago(Long ordenId, Double monto, String metodoPago) {
        OrdenServicio orden = ordenRepo.findById(ordenId)
            .orElseThrow(() -> new NoSuchElementException("Orden no encontrada con id: " + ordenId));

        if (orden.getEstado() != EstadoOrden.FINALIZADA)
            throw new IllegalArgumentException("Solo se puede pagar una orden en estado FINALIZADA");

        if (orden.getPago() != null)
            throw new IllegalArgumentException("Esta orden ya tiene un pago registrado");

        if (monto == null || monto <= 0)
            throw new IllegalArgumentException("El monto del pago debe ser mayor a cero");

        if (metodoPago == null || metodoPago.isBlank())
            throw new IllegalArgumentException("El método de pago es obligatorio");

        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMonto(monto);
        pago.setMetodoPago(metodoPago);
        pago.setFechaPago(LocalDateTime.now());

        orden.setEstado(EstadoOrden.ENTREGADA);
        ordenRepo.save(orden);

        return pagoRepo.save(pago);
    }
}