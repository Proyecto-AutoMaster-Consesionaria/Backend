package com.automaster.proyecto.config;

import com.automaster.proyecto.model.Categoria;
import com.automaster.proyecto.model.Rol;
import com.automaster.proyecto.model.Usuario;
import com.automaster.proyecto.model.Vehiculo;
import com.automaster.proyecto.repository.CategoriaRepository;
import com.automaster.proyecto.repository.RolRepository;
import com.automaster.proyecto.repository.UsuarioRepository;
import com.automaster.proyecto.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        Rol rolAdmin = crearRolSiNoExiste("ROLE_ADMIN");
        Rol rolVendedor = crearRolSiNoExiste("ROLE_VENDEDOR");
        Rol rolCliente = crearRolSiNoExiste("ROLE_CLIENTE");

        if (usuarioRepository.findByEmail("admin@automaster.cl").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador AutoMaster");
            admin.setEmail("admin@automaster.cl");
            admin.setContrasena(passwordEncoder.encode("123"));
            admin.setRol(rolAdmin);
            usuarioRepository.save(admin);
        }

        if (usuarioRepository.findByEmail("vendedor@automaster.cl").isEmpty()) {
            Usuario vendedor = new Usuario();
            vendedor.setNombre("Vendedor AutoMaster");
            vendedor.setEmail("vendedor@automaster.cl");
            vendedor.setContrasena(passwordEncoder.encode("123"));
            vendedor.setRol(rolVendedor);
            usuarioRepository.save(vendedor);
        }

        if (usuarioRepository.findByEmail("cliente1@automaster.cl").isEmpty()) {
            Usuario cliente = new Usuario();
            cliente.setNombre("Cliente AutoMaster");
            cliente.setEmail("cliente1@automaster.cl");
            cliente.setContrasena(passwordEncoder.encode("123"));
            cliente.setRol(rolCliente);
            usuarioRepository.save(cliente);
        }

        if (vehiculoRepository.count() == 0) {
            Categoria suv = crearCategoriaSiNoExiste("SUV", "Vehículos utilitarios deportivos espaciosos y versátiles");
            Categoria sedan = crearCategoriaSiNoExiste("Sedán", "Automóviles confortables para ciudad y carretera");
            Categoria deportivo = crearCategoriaSiNoExiste("Deportivo", "Alto rendimiento y diseño aerodinámico");
            Categoria hatchback = crearCategoriaSiNoExiste("Hatchback", "Compactos ágiles y eficientes para uso diario");

            crearVehiculo("BMW", "X3 xDrive20i", 2024, 18990000.0, 0, 4, "Automática", "Bencina",
                    "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=900&q=80", suv);

            crearVehiculo("Toyota", "Corolla Hybrid", 2025, 14490000.0, 8, 6, "CVT", "Híbrido",
                    "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=900&q=80", sedan);

            crearVehiculo("Nissan", "350Z", 2025, 30000000.0, 0, 2, "Manual", "Bencina",
                    "https://images.unsplash.com/photo-1580273916550-e323be2ae537?auto=format&fit=crop&w=900&q=80", deportivo);

            crearVehiculo("Kia", "Rio 1.4", 2024, 11990000.0, 5, 5, "Manual", "Bencina",
                    "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=900&q=80", hatchback);

            crearVehiculo("Hyundai", "Tucson", 2025, 21500000.0, 10, 3, "Automática", "Diésel",
                    "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=900&q=80", suv);

            crearVehiculo("Tesla", "Model 3", 2025, 34990000.0, 0, 3, "Automática", "Eléctrico",
                    "https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=900&q=80", sedan);
        }
    }

    private Rol crearRolSiNoExiste(String nombreRol) {
        return rolRepository.findByNombre(nombreRol)
                .orElseGet(() -> {
                    Rol nuevo = new Rol();
                    nuevo.setNombre(nombreRol);
                    return rolRepository.save(nuevo);
                });
    }

    private Categoria crearCategoriaSiNoExiste(String nombre, String descripcion) {
        return categoriaRepository.findAll().stream()
                .filter(c -> c.getNombre() != null && c.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Categoria nueva = new Categoria();
                    nueva.setNombre(nombre);
                    nueva.setDescripcion(descripcion);
                    return categoriaRepository.save(nueva);
                });
    }

    private void crearVehiculo(String marca, String modelo, Integer anio, Double precio, Integer descuento,
                               Integer stock, String transmision, String combustible, String imagenUrl, Categoria categoria) {
        Vehiculo v = new Vehiculo();
        v.setMarca(marca);
        v.setModelo(modelo);
        v.setAnio(anio);
        v.setPrecio(precio);
        v.setDescuento(descuento);
        v.setStock(stock);
        v.setTransmision(transmision);
        v.setCombustible(combustible);
        v.setImagenUrl(imagenUrl);
        v.setCategoria(categoria);
        vehiculoRepository.save(v);
    }
}