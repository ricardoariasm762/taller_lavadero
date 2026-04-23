package com.taller.lavadero.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.taller.lavadero.model.EstadoOrden;
import com.taller.lavadero.model.OrdenDetalle;
import com.taller.lavadero.model.OrdenServicio;
import com.taller.lavadero.model.Servicio;
import com.taller.lavadero.model.Vehiculo;
import com.taller.lavadero.repository.OrdenServicioRepository;
import com.taller.lavadero.repository.ServicioRepository;
import com.taller.lavadero.repository.VehiculoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrdenServicioService {

    private final OrdenServicioRepository ordenRepo;
    private final VehiculoRepository vehiculoRepo;
    private final ServicioRepository servicioRepo;

    public List<OrdenServicio> listar() {
        return ordenRepo.findAll();
    }

    public OrdenServicio buscar(Long id) {
        return ordenRepo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Orden no encontrada con id: " + id));
    }

    public List<OrdenServicio> porEstado(EstadoOrden estado) {
        return ordenRepo.findByEstado(estado);
    }

    public OrdenServicio crearOrden(Long vehiculoId, String observaciones) {
        Vehiculo vehiculo = vehiculoRepo.findById(vehiculoId)
            .orElseThrow(() -> new NoSuchElementException("Vehículo no encontrado con id: " + vehiculoId));

        OrdenServicio orden = new OrdenServicio();
        orden.setVehiculo(vehiculo);
        orden.setEstado(EstadoOrden.REGISTRADA);
        orden.setFechaCreacion(LocalDateTime.now());
        orden.setTotal(0.0);
        orden.setObservaciones(observaciones);
        orden.setDetalles(new ArrayList<>());
        return ordenRepo.save(orden);
    }

    public OrdenServicio agregarServicio(Long ordenId, Long servicioId, Double precioPersonalizado) {
        OrdenServicio orden = buscar(ordenId);

        if (orden.getEstado() == EstadoOrden.CANCELADA || orden.getEstado() == EstadoOrden.ENTREGADA)
            throw new IllegalArgumentException("No se pueden agregar servicios a una orden " + orden.getEstado());

        Servicio servicio = servicioRepo.findById(servicioId)
            .orElseThrow(() -> new NoSuchElementException("Servicio no encontrado con id: " + servicioId));

        if (!servicio.getActivo())
            throw new IllegalArgumentException("El servicio está inactivo y no puede agregarse");

        OrdenDetalle detalle = new OrdenDetalle();
        detalle.setOrden(orden);
        detalle.setServicio(servicio);
        detalle.setPrecioAplicado(precioPersonalizado != null ? precioPersonalizado : servicio.getPrecioBase());

        orden.getDetalles().add(detalle);
        orden.setTotal(orden.getDetalles().stream()
            .mapToDouble(OrdenDetalle::getPrecioAplicado).sum());

        return ordenRepo.save(orden);
    }

    public OrdenServicio cambiarEstado(Long ordenId, EstadoOrden nuevoEstado) {
        OrdenServicio orden = buscar(ordenId);

        if (orden.getEstado() == EstadoOrden.CANCELADA)
            throw new IllegalArgumentException("No se puede cambiar el estado de una orden cancelada");

        if (orden.getEstado() == EstadoOrden.ENTREGADA)
            throw new IllegalArgumentException("No se puede cambiar el estado de una orden ya entregada");

        if (nuevoEstado == EstadoOrden.FINALIZADA && orden.getDetalles().isEmpty())
            throw new IllegalArgumentException("No se puede finalizar una orden sin servicios");

        orden.setEstado(nuevoEstado);
        return ordenRepo.save(orden);
    }
}