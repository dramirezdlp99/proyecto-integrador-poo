package com.lavado.vehiculos.controller;

import com.lavado.vehiculos.dto.PagoRequestDTO;
import com.lavado.vehiculos.model.Pago;
import com.lavado.vehiculos.service.PagoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping
    public ResponseEntity<List<Pago>> listar() {
        return ResponseEntity.ok(pagoService.listarTodos());
    }

    @GetMapping("/orden/{ordenId}")
    public ResponseEntity<Pago> porOrden(@PathVariable Long ordenId) {
        return ResponseEntity.ok(pagoService.buscarPorOrden(ordenId));
    }

    @PostMapping
    public ResponseEntity<Pago> registrar(@RequestBody PagoRequestDTO dto) {
        return ResponseEntity.ok(pagoService.registrarPago(dto));
    }
}