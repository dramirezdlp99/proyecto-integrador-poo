package com.lavado.vehiculos.controller;

import com.lavado.vehiculos.dto.OrdenDetalleDTO;
import com.lavado.vehiculos.model.Orden;
import com.lavado.vehiculos.model.OrdenServicio;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import com.lavado.vehiculos.service.OrdenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    @GetMapping
    public ResponseEntity<List<Orden>> listar() {
        return ResponseEntity.ok(ordenService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Orden> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ordenService.buscarPorId(id));
    }

    @GetMapping("/{id}/detalle")
    public ResponseEntity<OrdenDetalleDTO> detalle(@PathVariable Long id) {
        return ResponseEntity.ok(ordenService.obtenerDetalle(id));
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Orden>> porEstado(@PathVariable EstadoOrden estado) {
        return ResponseEntity.ok(ordenService.listarPorEstado(estado));
    }

    @PostMapping("/vehiculo/{vehiculoId}")
    public ResponseEntity<Orden> crear(@PathVariable Long vehiculoId,
                                       @RequestBody(required = false) Map<String, String> body) {
        String obs = body != null ? body.get("observaciones") : null;
        return ResponseEntity.ok(ordenService.crearOrden(vehiculoId, obs));
    }

    @PostMapping("/{ordenId}/servicios/{servicioId}")
    public ResponseEntity<OrdenServicio> agregarServicio(@PathVariable Long ordenId,
                                                         @PathVariable Long servicioId,
                                                         @RequestBody(required = false) Map<String, String> body) {
        String obs = body != null ? body.get("observacion") : null;
        return ResponseEntity.ok(ordenService.agregarServicio(ordenId, servicioId, obs));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Orden> cambiarEstado(@PathVariable Long id,
                                               @RequestBody Map<String, String> body) {
        EstadoOrden nuevoEstado = EstadoOrden.valueOf(body.get("estado"));
        return ResponseEntity.ok(ordenService.cambiarEstado(id, nuevoEstado));
    }
}