package com.lavado.vehiculos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lavado.vehiculos.model.enums.EstadoOrden;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "ordenes")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaFinalizacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoOrden estado;

    private String observaciones;

    private BigDecimal total;

    @ManyToOne
    @JoinColumn(name = "vehiculo_id", nullable = false)
    private Vehiculo vehiculo;

    @JsonIgnore
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL)
    private List<OrdenServicio> ordenServicios;

    @JsonIgnore
    @OneToOne(mappedBy = "orden", cascade = CascadeType.ALL)
    private Pago pago;
}