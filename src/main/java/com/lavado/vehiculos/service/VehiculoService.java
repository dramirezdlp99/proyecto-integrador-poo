package com.lavado.vehiculos.service;

import com.lavado.vehiculos.model.Cliente;
import com.lavado.vehiculos.model.Vehiculo;
import com.lavado.vehiculos.repository.VehiculoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final ClienteService clienteService;

    public VehiculoService(VehiculoRepository vehiculoRepository, ClienteService clienteService) {
        this.vehiculoRepository = vehiculoRepository;
        this.clienteService = clienteService;
    }

    public List<Vehiculo> listarTodos() {
        return vehiculoRepository.findAll();
    }

    public Vehiculo buscarPorId(Long id) {
        return vehiculoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado con id: " + id));
    }

    public Vehiculo buscarPorPlaca(String placa) {
        return vehiculoRepository.findByPlaca(placa)
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado con placa: " + placa));
    }

    public List<Vehiculo> listarPorCliente(Long clienteId) {
        return vehiculoRepository.findByClienteId(clienteId);
    }

    public Vehiculo guardar(Vehiculo vehiculo, Long clienteId) {
        if (vehiculoRepository.existsByPlaca(vehiculo.getPlaca())) {
            throw new RuntimeException("Ya existe un vehículo con la placa: " + vehiculo.getPlaca());
        }
        Cliente cliente = clienteService.buscarPorId(clienteId);
        vehiculo.setCliente(cliente);
        return vehiculoRepository.save(vehiculo);
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        vehiculoRepository.deleteById(id);
    }
}