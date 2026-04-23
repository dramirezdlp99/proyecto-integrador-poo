// OrdenServicioRepository.java
package com.lavado.vehiculos.repository;
import com.lavado.vehiculos.model.OrdenServicio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrdenServicioRepository extends JpaRepository<OrdenServicio, Long> {
    List<OrdenServicio> findByOrdenId(Long ordenId);
}