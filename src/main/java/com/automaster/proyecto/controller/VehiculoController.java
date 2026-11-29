package com.automaster.proyecto.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.automaster.proyecto.model.Vehiculo;
import com.automaster.proyecto.service.VehiculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehiculos")
@Tag(name = "Vehículos", description = "Endpoints para la gestión del inventario de vehículos")
public class VehiculoController {

    @Autowired
    private VehiculoService vehiculoService;

    @GetMapping
    @Operation(summary = "Listar vehículos", description = "Obtiene todos los vehículos del inventario")
    public List<Vehiculo> listarVehiculos() {
        return vehiculoService.obtenerTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener vehículo", description = "Busca un vehículo por su ID")
    public ResponseEntity<Vehiculo> obtenerVehiculo(@PathVariable Long id) {
        return vehiculoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Filtrar por categoría", description = "Obtiene los vehículos que pertenecen a una categoría específica")
    public List<Vehiculo> listarPorCategoria(@PathVariable Long categoriaId) {
        return vehiculoService.obtenerPorCategoria(categoriaId);
    }

    @PostMapping
    @Operation(summary = "Crear vehículo", description = "Añade un nuevo vehículo")
    public Vehiculo crearVehiculo(@RequestBody Vehiculo vehiculo) {
        return vehiculoService.guardarVehiculo(vehiculo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar vehículo", description = "Modifica los datos de un vehículo existente")
    public ResponseEntity<Vehiculo> actualizarVehiculo(@PathVariable Long id, @RequestBody Vehiculo detalles) {
        return vehiculoService.obtenerPorId(id).map(vehiculo -> {
            vehiculo.setMarca(detalles.getMarca());
            vehiculo.setModelo(detalles.getModelo());
            vehiculo.setAnio(detalles.getAnio());
            vehiculo.setPrecio(detalles.getPrecio());
            vehiculo.setDescuento(detalles.getDescuento() != null ? detalles.getDescuento() : 0);
            vehiculo.setStock(detalles.getStock());
            vehiculo.setImagenUrl(detalles.getImagenUrl());
            vehiculo.setCategoria(detalles.getCategoria());
            return ResponseEntity.ok(vehiculoService.guardarVehiculo(vehiculo));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar vehículo", description = "Elimina un vehículo del inventario")
    public ResponseEntity<Void> eliminarVehiculo(@PathVariable Long id) {
        return vehiculoService.obtenerPorId(id).map(vehiculo -> {
            vehiculoService.eliminarVehiculo(id);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}