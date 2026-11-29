package com.automaster.proyecto.controller;

import com.automaster.proyecto.model.Boleta;
import com.automaster.proyecto.service.BoletaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/boletas")
@CrossOrigin(origins = "*")
public class BoletaController {

    @Autowired
    private BoletaService boletaService;

    @GetMapping
    public ResponseEntity<List<Boleta>> obtenerTodas() {
        return ResponseEntity.ok(boletaService.listarTodas());
    }

    @GetMapping("/cliente/{email}")
    public ResponseEntity<List<Boleta>> obtenerPorCliente(@PathVariable String email) {
        return ResponseEntity.ok(boletaService.listarPorEmail(email));
    }

    @PostMapping
    public ResponseEntity<?> crearBoleta(@RequestBody Map<String, Object> payload) {
        try {
            Boleta guardada = boletaService.registrarBoleta(payload);
            return ResponseEntity.ok(guardada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{numeroOrden}/reembolsar")
    public ResponseEntity<?> reembolsar(@PathVariable String numeroOrden) {
        try {
            Boleta actualizada = boletaService.reembolsarBoleta(numeroOrden);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
