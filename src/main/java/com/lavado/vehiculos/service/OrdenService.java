package com.lavado.vehiculos.service;

import com.lavado.vehiculos.dto.OrdenDetalleDTO;
import com.lavado.vehiculos.model.*;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import com.lavado.vehiculos.repository.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final VehiculoService vehiculoService;
    private final ServicioService servicioService;
    private final OrdenServicioRepository ordenServicioRepository;

    public OrdenService(OrdenRepository ordenRepository, VehiculoService vehiculoService,
                        ServicioService servicioService, OrdenServicioRepository ordenServicioRepository) {
        this.ordenRepository = ordenRepository;
        this.vehiculoService = vehiculoService;
        this.servicioService = servicioService;
        this.ordenServicioRepository = ordenServicioRepository;
    }

    public List<Orden> listarTodas() {
        return ordenRepository.findAll();
    }

    public Orden buscarPorId(Long id) {
        return ordenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id));
    }

    public List<Orden> listarPorEstado(EstadoOrden estado) {
        return ordenRepository.findByEstado(estado);
    }

    public Orden crearOrden(Long vehiculoId, String observaciones) {
        Vehiculo vehiculo = vehiculoService.buscarPorId(vehiculoId);
        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setFechaCreacion(LocalDateTime.now());
        orden.setEstado(EstadoOrden.REGISTRADA);
        orden.setObservaciones(observaciones);
        orden.setTotal(BigDecimal.ZERO);
        return ordenRepository.save(orden);
    }

    public OrdenServicio agregarServicio(Long ordenId, Long servicioId, String observacion) {
        Orden orden = buscarPorId(ordenId);
        if (orden.getEstado() == EstadoOrden.FINALIZADA ||
                orden.getEstado() == EstadoOrden.ENTREGADA ||
                orden.getEstado() == EstadoOrden.CANCELADA) {
            throw new RuntimeException("No se pueden agregar servicios a una orden en estado: " + orden.getEstado());
        }
        Servicio servicio = servicioService.buscarPorId(servicioId);
        OrdenServicio os = new OrdenServicio();
        os.setOrden(orden);
        os.setServicio(servicio);
        os.setPrecioAplicado(servicio.getPrecio());
        os.setObservacion(observacion);
        OrdenServicio guardado = ordenServicioRepository.save(os);
        recalcularTotal(orden);
        return guardado;
    }

    public Orden cambiarEstado(Long ordenId, EstadoOrden nuevoEstado) {
        Orden orden = buscarPorId(ordenId);
        List<OrdenServicio> servicios = ordenServicioRepository.findByOrdenId(ordenId);
        if (nuevoEstado == EstadoOrden.EN_PROCESO && servicios.isEmpty()) {
            throw new RuntimeException("No se puede procesar una orden sin servicios registrados.");
        }
        orden.setEstado(nuevoEstado);
        if (nuevoEstado == EstadoOrden.FINALIZADA) {
            orden.setFechaFinalizacion(LocalDateTime.now());
        }
        return ordenRepository.save(orden);
    }

    public OrdenDetalleDTO obtenerDetalle(Long ordenId) {
        Orden orden = buscarPorId(ordenId);
        List<OrdenServicio> servicios = ordenServicioRepository.findByOrdenId(ordenId);
        OrdenDetalleDTO dto = new OrdenDetalleDTO();
        dto.setOrdenId(orden.getId());
        dto.setEstado(orden.getEstado());
        dto.setFechaCreacion(orden.getFechaCreacion());
        dto.setPlacaVehiculo(orden.getVehiculo().getPlaca());
        dto.setNombreCliente(orden.getVehiculo().getCliente().getNombre()
                + " " + orden.getVehiculo().getCliente().getApellido());
        dto.setServicios(servicios.stream()
                .map(os -> os.getServicio().getNombre() + " - $" + os.getPrecioAplicado())
                .collect(Collectors.toList()));
        dto.setTotal(orden.getTotal());
        dto.setPagada(orden.getPago() != null);
        return dto;
    }

    private void recalcularTotal(Orden orden) {
        List<OrdenServicio> servicios = ordenServicioRepository.findByOrdenId(orden.getId());
        BigDecimal total = servicios.stream()
                .map(OrdenServicio::getPrecioAplicado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        orden.setTotal(total);
        ordenRepository.save(orden);
    }
}