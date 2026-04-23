package com.taller.lavadero.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.taller.lavadero.model.Servicio;
import com.taller.lavadero.repository.ServicioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ServicioService {

    private final ServicioRepository repo;

    public List<Servicio> listar() {
        return repo.findAll();
    }

    public List<Servicio> listarActivos() {
        return repo.findByActivoTrue();
    }

    public Servicio buscar(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Servicio no encontrado con id: " + id));
    }

    public Servicio guardar(Servicio servicio) {
        if (servicio.getNombre() == null || servicio.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre del servicio es obligatorio");
        if (servicio.getPrecioBase() == null || servicio.getPrecioBase() <= 0)
            throw new IllegalArgumentException("El precio base debe ser mayor a cero");
        servicio.setActivo(true);
        return repo.save(servicio);
    }

    public void desactivar(Long id) {
        Servicio servicio = buscar(id);
        servicio.setActivo(false);
        repo.save(servicio);
    }
}