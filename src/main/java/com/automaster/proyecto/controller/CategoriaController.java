package com.automaster.proyecto.controller;

import com.automaster.proyecto.model.Categoria;
import com.automaster.proyecto.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Endpoints para la gestión de categorías de vehículos")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Obtiene todas las categorías registradas")
    public List<Categoria> listarCategorias() {
        return categoriaService.obtenerTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría", description = "Busca una categoría por su ID")
    public ResponseEntity<Categoria> obtenerCategoria(@PathVariable Long id) {
        return categoriaService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear categoría", description = "Registra una nueva categoría")
    public Categoria crearCategoria(@RequestBody Categoria categoria) {
        return categoriaService.guardarCategoria(categoria);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría", description = "Modifica los datos de una categoría existente")
    public ResponseEntity<Categoria> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria detalles) {
        return categoriaService.obtenerPorId(id).map(cat -> {
            cat.setNombre(detalles.getNombre());
            cat.setDescripcion(detalles.getDescripcion());
            return ResponseEntity.ok(categoriaService.guardarCategoria(cat));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría", description = "Elimina una categoría por su ID")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        return categoriaService.obtenerPorId(id).map(cat -> {
            categoriaService.eliminarCategoria(id);
            return ResponseEntity.ok().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
