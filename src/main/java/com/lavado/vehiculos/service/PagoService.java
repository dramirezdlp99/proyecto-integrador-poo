package com.lavado.vehiculos.service;

import com.lavado.vehiculos.dto.PagoRequestDTO;
import com.lavado.vehiculos.model.Orden;
import com.lavado.vehiculos.model.Pago;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import com.lavado.vehiculos.repository.PagoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final OrdenService ordenService;

    public PagoService(PagoRepository pagoRepository, OrdenService ordenService) {
        this.pagoRepository = pagoRepository;
        this.ordenService = ordenService;
    }

    public List<Pago> listarTodos() {
        return pagoRepository.findAll();
    }

    public Pago buscarPorOrden(Long ordenId) {
        return pagoRepository.findByOrdenId(ordenId)
                .orElseThrow(() -> new RuntimeException("No hay pago registrado para la orden: " + ordenId));
    }

    public Pago registrarPago(PagoRequestDTO dto) {
        Orden orden = ordenService.buscarPorId(dto.getOrdenId());
        if (orden.getEstado() != EstadoOrden.FINALIZADA) {
            throw new RuntimeException("Solo se pueden pagar órdenes en estado FINALIZADA.");
        }
        if (pagoRepository.existsByOrdenId(dto.getOrdenId())) {
            throw new RuntimeException("Esta orden ya tiene un pago registrado.");
        }
        if (dto.getMonto().compareTo(orden.getTotal()) < 0) {
            throw new RuntimeException("El monto pagado es menor al total de la orden.");
        }
        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMonto(dto.getMonto());
        pago.setMetodoPago(dto.getMetodoPago());
        pago.setReferencia(dto.getReferencia());
        pago.setFechaPago(LocalDateTime.now());
        Pago guardado = pagoRepository.save(pago);
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.ENTREGADA);
        return guardado;
    }
}