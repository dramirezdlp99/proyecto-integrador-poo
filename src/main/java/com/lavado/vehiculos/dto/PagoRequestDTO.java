// PagoRequestDTO.java
package com.lavado.vehiculos.dto;
import com.lavado.vehiculos.model.enums.MetodoPago;
import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PagoRequestDTO {
    private Long ordenId;
    private BigDecimal monto;
    private MetodoPago metodoPago;
    private String referencia;
}