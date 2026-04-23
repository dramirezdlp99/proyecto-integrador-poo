// OrdenRepository.java
package com.lavado.vehiculos.repository;
import com.lavado.vehiculos.model.Orden;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByVehiculoId(Long vehiculoId);
    List<Orden> findByEstado(EstadoOrden estado);
}