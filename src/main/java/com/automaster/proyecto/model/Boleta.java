package com.automaster.proyecto.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Table(name = "boletas")
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numeroOrden;

    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(nullable = false)
    private Double total;

    private String estado = "PAGADO"; // PAGADO o REEMBOLSADO

    private Integer cuotas = 1;

    private Double valorCuota;

    private String clienteNombre;
    private String clienteEmail;
    private String clienteTelefono;
    private String direccionEntrega;
    private String modalidadEntrega;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<DetalleBoleta> detalles = new ArrayList<>();
}