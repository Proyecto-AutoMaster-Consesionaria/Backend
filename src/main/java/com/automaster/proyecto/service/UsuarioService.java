package com.automaster.proyecto.service;

import com.automaster.proyecto.model.Rol;
import com.automaster.proyecto.model.Usuario;
import com.automaster.proyecto.repository.RolRepository;
import com.automaster.proyecto.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario registrarUsuario(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        usuario.setContrasena(passwordEncoder.encode(usuario.getContrasena()));

        if (usuario.getRol() == null) {
            Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                    .orElseThrow(() -> new RuntimeException("Error: Rol ROLE_CLIENTE no encontrado en la BD."));
            usuario.setRol(rolCliente);
        }

        return usuarioRepository.save(usuario);
    }

    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Usuario actualizarUsuario(Long id, Usuario detalles) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!usuario.getEmail().equalsIgnoreCase(detalles.getEmail())
                && usuarioRepository.existsByEmail(detalles.getEmail())) {
            throw new RuntimeException("El email ya está registrado por otro usuario");
        }

        usuario.setNombre(detalles.getNombre());
        usuario.setEmail(detalles.getEmail());

        if (detalles.getContrasena() != null && !detalles.getContrasena().isBlank()) {
            usuario.setContrasena(passwordEncoder.encode(detalles.getContrasena()));
        }

        return usuarioRepository.save(usuario);
    }
}
