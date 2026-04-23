package com.taller.lavadero.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taller.lavadero.model.EstadoOrden;
import com.taller.lavadero.model.OrdenServicio;
import com.taller.lavadero.service.OrdenServicioService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrdenServicioController {

    private final OrdenServicioService service;

    @GetMapping
    public ResponseEntity<List<OrdenServicio>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrdenServicio> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<OrdenServicio>> porEstado(@PathVariable EstadoOrden estado) {
        return ResponseEntity.ok(service.porEstado(estado));
    }

    @PostMapping
    public ResponseEntity<OrdenServicio> crear(
            @RequestParam Long vehiculoId,
            @RequestParam(required = false) String observaciones) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.crearOrden(vehiculoId, observaciones));
    }

    @PostMapping("/{id}/servicios")
    public ResponseEntity<OrdenServicio> agregarServicio(
            @PathVariable Long id,
            @RequestParam Long servicioId,
            @RequestParam(required = false) Double precio) {
        return ResponseEntity.ok(service.agregarServicio(id, servicioId, precio));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<OrdenServicio> cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoOrden estado) {
        return ResponseEntity.ok(service.cambiarEstado(id, estado));
    }
}