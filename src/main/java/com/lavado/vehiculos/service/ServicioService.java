package com.lavado.vehiculos.service;

import com.lavado.vehiculos.model.Servicio;
import com.lavado.vehiculos.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ServicioService {

    private final ServicioRepository servicioRepository;

    public ServicioService(ServicioRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    public List<Servicio> listarTodos() {
        return servicioRepository.findAll();
    }

    public List<Servicio> listarActivos() {
        return servicioRepository.findByActivoTrue();
    }

    public Servicio buscarPorId(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con id: " + id));
    }

    public Servicio guardar(Servicio servicio) {
        return servicioRepository.save(servicio);
    }

    public Servicio actualizar(Long id, Servicio servicioActualizado) {
        Servicio existente = buscarPorId(id);
        existente.setNombre(servicioActualizado.getNombre());
        existente.setDescripcion(servicioActualizado.getDescripcion());
        existente.setPrecio(servicioActualizado.getPrecio());
        existente.setActivo(servicioActualizado.getActivo());
        return servicioRepository.save(existente);
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        servicioRepository.deleteById(id);
    }
}