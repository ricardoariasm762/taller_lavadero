package com.taller.lavadero.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.taller.lavadero.model.Cliente;
import com.taller.lavadero.model.Vehiculo;
import com.taller.lavadero.repository.ClienteRepository;
import com.taller.lavadero.repository.VehiculoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository repo;
    private final ClienteRepository clienteRepo;

    public List<Vehiculo> listar() {
        return repo.findAll();
    }

    public List<Vehiculo> listarPorCliente(Long clienteId) {
        if (!clienteRepo.existsById(clienteId))
            throw new NoSuchElementException("Cliente no encontrado con id: " + clienteId);
        return repo.findByClienteId(clienteId);
    }

    public Vehiculo buscar(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Vehículo no encontrado con id: " + id));
    }

    public Vehiculo guardar(Long clienteId, Vehiculo vehiculo) {
        if (vehiculo.getPlaca() == null || vehiculo.getPlaca().isBlank())
            throw new IllegalArgumentException("La placa es obligatoria");
        if (repo.findByPlaca(vehiculo.getPlaca()).isPresent())
            throw new IllegalArgumentException("Ya existe un vehículo con la placa: " + vehiculo.getPlaca());

        Cliente cliente = clienteRepo.findById(clienteId)
            .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado con id: " + clienteId));

        vehiculo.setCliente(cliente);
        return repo.save(vehiculo);
    }

    public void eliminar(Long id) {
        buscar(id); // valida que existe
        repo.deleteById(id);
    }
}