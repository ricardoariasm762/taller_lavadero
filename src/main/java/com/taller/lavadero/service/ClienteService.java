package com.taller.lavadero.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.taller.lavadero.model.Cliente;
import com.taller.lavadero.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;

    public List<Cliente> listar() {
        return repo.findAll();
    }

    public Cliente buscar(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Cliente no encontrado con id: " + id));
    }

    public Cliente guardar(Cliente cliente) {
        if (cliente.getNombre() == null || cliente.getNombre().isBlank())
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        if (cliente.getTelefono() == null || cliente.getTelefono().isBlank())
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio");
        return repo.save(cliente);
    }

    public Cliente actualizar(Long id, Cliente datos) {
        Cliente cliente = buscar(id);
        cliente.setNombre(datos.getNombre());
        cliente.setTelefono(datos.getTelefono());
        cliente.setCorreo(datos.getCorreo());
        return repo.save(cliente);
    }

    public void eliminar(Long id) {
        buscar(id); // valida que existe
        repo.deleteById(id);
    }
}