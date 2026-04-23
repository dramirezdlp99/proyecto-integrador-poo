// PagoRepository.java
package com.lavado.vehiculos.repository;
import com.lavado.vehiculos.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    Optional<Pago> findByOrdenId(Long ordenId);
    boolean existsByOrdenId(Long ordenId);
}