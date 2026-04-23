package com.lavado.vehiculos.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "servicios")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String descripcion;

    @Column(nullable = false)
    private BigDecimal precio;

    private Boolean activo = true;

    @JsonIgnore
    @OneToMany(mappedBy = "servicio")
    private List<OrdenServicio> ordenServicios;
}