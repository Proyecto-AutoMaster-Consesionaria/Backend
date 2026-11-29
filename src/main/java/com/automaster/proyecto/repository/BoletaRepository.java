package com.automaster.proyecto.repository;

import com.automaster.proyecto.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByFechaEmisionDesc();
    List<Boleta> findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(String clienteEmail);
    Optional<Boleta> findByNumeroOrden(String numeroOrden);
}