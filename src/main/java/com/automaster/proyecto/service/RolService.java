package com.automaster.proyecto.service;

import com.automaster.proyecto.model.Rol;
import com.automaster.proyecto.repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class RolService {

    @Autowired
    private RolRepository rolRepository;
    public Optional<Rol> obtenerPorNombre(String nombre) {
        return rolRepository.findByNombre(nombre);
    }
    public Rol guardarRol(Rol rol) {
        return rolRepository.save(rol);
    }
}