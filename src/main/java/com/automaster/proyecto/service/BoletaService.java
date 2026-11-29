package com.automaster.proyecto.service;

import com.automaster.proyecto.model.Boleta;
import com.automaster.proyecto.model.DetalleBoleta;
import com.automaster.proyecto.model.Vehiculo;
import com.automaster.proyecto.repository.BoletaRepository;
import com.automaster.proyecto.repository.UsuarioRepository;
import com.automaster.proyecto.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BoletaService {

    @Autowired
    private BoletaRepository boletaRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<Boleta> listarTodas() {
        return boletaRepository.findAllByOrderByFechaEmisionDesc();
    }

    public List<Boleta> listarPorEmail(String email) {
        return boletaRepository.findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(email);
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public Boleta registrarBoleta(Map<String, Object> payload) {
        Boleta boleta = new Boleta();
        boleta.setNumeroOrden(String.valueOf(payload.getOrDefault("orderNumber", "AM-" + System.currentTimeMillis())));
        boleta.setFechaEmision(LocalDateTime.now());
        boleta.setTotal(Double.valueOf(String.valueOf(payload.getOrDefault("total", 0))));
        boleta.setEstado("PAGADO");
        boleta.setCuotas(Integer.valueOf(String.valueOf(payload.getOrDefault("installments", 1))));
        boleta.setValorCuota(Double.valueOf(String.valueOf(payload.getOrDefault("installmentAmount", boleta.getTotal()))));

        Object customerObj = payload.get("customer");
        if (customerObj instanceof Map) {
            Map<String, Object> customer = (Map<String, Object>) customerObj;
            boleta.setClienteNombre(String.valueOf(customer.getOrDefault("name", "")));
            String email = String.valueOf(customer.getOrDefault("email", ""));
            boleta.setClienteEmail(email);
            boleta.setClienteTelefono(String.valueOf(customer.getOrDefault("phone", "")));
            boleta.setModalidadEntrega(String.valueOf(customer.getOrDefault("delivery", "sucursal")));

            String direccion = String.valueOf(customer.getOrDefault("address", ""));
            String comuna = String.valueOf(customer.getOrDefault("commune", ""));
            String region = String.valueOf(customer.getOrDefault("region", ""));
            boleta.setDireccionEntrega((direccion + " " + comuna + " " + region).trim());

            usuarioRepository.findByEmail(email).ifPresent(boleta::setUsuario);
        }

        Object itemsObj = payload.get("items");
        List<DetalleBoleta> detalles = new ArrayList<>();

        if (itemsObj instanceof List) {
            for (Object itemObj : (List<?>) itemsObj) {
                Map<String, Object> item = (Map<String, Object>) itemObj;
                Long vehiculoId = Long.valueOf(String.valueOf(item.get("vehicleId")));
                Integer cantidad = Integer.valueOf(String.valueOf(item.get("quantity")));
                Double precioUnitario = Double.valueOf(String.valueOf(item.get("price")));
                String nombreVehiculo = String.valueOf(item.getOrDefault("name", "Vehículo"));

                Vehiculo vehiculo = vehiculoRepository.findById(vehiculoId)
                        .orElseThrow(() -> new RuntimeException("Vehículo no encontrado: ID " + vehiculoId));

                if (vehiculo.getStock() == null || vehiculo.getStock() < cantidad) {
                    throw new RuntimeException("Stock insuficiente para " + vehiculo.getMarca() + " " + vehiculo.getModelo());
                }

                vehiculo.setStock(vehiculo.getStock() - cantidad);
                vehiculoRepository.save(vehiculo);

                DetalleBoleta detalle = new DetalleBoleta();
                detalle.setBoleta(boleta);
                detalle.setVehiculo(vehiculo);
                detalle.setNombreVehiculo(nombreVehiculo);
                detalle.setCantidad(cantidad);
                detalle.setPrecioUnitario(precioUnitario);
                detalle.setSubtotal(precioUnitario * cantidad);
                detalles.add(detalle);
            }
        }

        boleta.setDetalles(detalles);
        return boletaRepository.save(boleta);
    }

    @Transactional
    public Boleta reembolsarBoleta(String numeroOrden) {
        Boleta boleta = boletaRepository.findByNumeroOrden(numeroOrden)
                .orElseThrow(() -> new RuntimeException("Boleta no encontrada: " + numeroOrden));

        if ("REEMBOLSADO".equalsIgnoreCase(boleta.getEstado())) {
            return boleta;
        }

        boleta.setEstado("REEMBOLSADO");

        for (DetalleBoleta detalle : boleta.getDetalles()) {
            Vehiculo vehiculo = detalle.getVehiculo();
            if (vehiculo != null) {
                int stockActual = vehiculo.getStock() != null ? vehiculo.getStock() : 0;
                vehiculo.setStock(stockActual + detalle.getCantidad());
                vehiculoRepository.save(vehiculo);
            }
        }

        return boletaRepository.save(boleta);
    }
}