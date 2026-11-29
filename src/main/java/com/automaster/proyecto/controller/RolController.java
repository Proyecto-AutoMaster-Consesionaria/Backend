package com.automaster.proyecto.controller;

import com.automaster.proyecto.model.Rol;
import com.automaster.proyecto.service.RolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/roles")
@Tag(name = "Roles", description = "Endpoints para la gestión de roles de usuario")
public class RolController {

    @Autowired
    private RolService rolService;

    @GetMapping("/{nombre}")
    @Operation(summary = "Obtener rol por nombre", description = "Busca un rol específico (ej. ROLE_ADMIN o ROLE_CLIENTE)")
    public ResponseEntity<Rol> obtenerRol(@PathVariable String nombre) {
        return rolService.obtenerPorNombre(nombre)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear rol", description = "Registra un nuevo rol en el sistema")
    public Rol crearRol(@RequestBody Rol rol) {
        return rolService.guardarRol(rol);
    }
}