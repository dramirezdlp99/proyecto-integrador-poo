// OrdenDetalleDTO.java
package com.lavado.vehiculos.dto;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrdenDetalleDTO {
    private Long ordenId;
    private EstadoOrden estado;
    private LocalDateTime fechaCreacion;
    private String placaVehiculo;
    private String nombreCliente;
    private List<String> servicios;
    private BigDecimal total;
    private boolean pagada;
}