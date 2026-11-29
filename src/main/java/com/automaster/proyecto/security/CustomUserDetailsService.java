package com.automaster.proyecto.security;

import com.automaster.proyecto.model.Usuario;
import com.automaster.proyecto.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + email));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(usuario.getRol().getNombre());
        return new User(
                usuario.getEmail(),
                usuario.getContrasena(),
                Collections.singletonList(authority)
        );
    }
}