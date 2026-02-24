package com.example.productor_kafka.service;

import com.example.productor_kafka.model.UbicacionVehiculo;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Servicio que simula el movimiento de vehículos en tiempo real
 */
@Service
@Slf4j
public class VehiculoSimuladorService {

    @Autowired
    private KafkaProducerService producerService;

    @Value("${simulation.interval.ms:5000}")
    private long intervalMs;

    @Value("${simulation.vehicles.count:5}")
    private int vehiculosCount;

    private ScheduledExecutorService scheduler;
    private boolean activo = false;
    private final Map<String, EstadoVehiculo> vehiculos = new HashMap<>();
    private final Random random = new Random();

    // Paradas simuladas
    private static final List<Parada> PARADAS = Arrays.asList(
        new Parada("P001", "Terminal Norte", "Av. Principal 123", -12.0464, -77.0428),
        new Parada("P002", "Plaza Mayor", "Jr. Unión 456", -12.0565, -77.0352),
        new Parada("P003", "Parque Central", "Av. Arequipa 789", -12.0689, -77.0389),
        new Parada("P004", "Centro Comercial", "Av. Javier Prado 321", -12.0834, -77.0321),
        new Parada("P005", "Universidad", "Av. Universitaria 654", -12.0721, -77.0784),
        new Parada("P006", "Hospital Regional", "Av. Salud 987", -12.0612, -77.0456)
    );

    private static final String[] CIUDADES = {"Lima", "Callao", "San Isidro", "Miraflores", "San Borja"};
    private static final String[] ESTADOS_UBICACION = {"EN_RUTA", "DETENIDO", "EN_PARADA"};
    private static final String[] RUTAS = {"Ruta A - Norte", "Ruta B - Sur", "Ruta C - Centro", "Ruta D - Este", "Ruta E - Oeste"};
    private static final String[] CONDUCTORES = {"Juan Pérez", "María García", "Carlos López", "Ana Martínez", "Pedro Rodríguez"};

    @PostConstruct
    public void init() {
        inicializarVehiculos();
        log.info("✓ Simulador de vehículos inicializado con {} vehículos", vehiculosCount);
        
        // Iniciar automáticamente la simulación al arrancar la aplicación
        log.info("🚀 Iniciando simulación automáticamente...");
        iniciarSimulacion();
    }

    private void inicializarVehiculos() {
        for (int i = 1; i <= vehiculosCount; i++) {
            String vehiculoId = String.format("VEH-%03d", i);
            String placa = String.format("ABC-%03d", i);
            Parada paradaInicial = PARADAS.get(random.nextInt(PARADAS.size()));
            
            EstadoVehiculo estado = new EstadoVehiculo(
                vehiculoId,
                placa,
                paradaInicial.latitud,
                paradaInicial.longitud,
                RUTAS[i % RUTAS.length],
                CONDUCTORES[i % CONDUCTORES.length],
                0
            );
            
            vehiculos.put(vehiculoId, estado);
        }
    }

    /**
     * Inicia la simulación de vehículos
     */
    public void iniciarSimulacion() {
        if (activo) {
            log.warn("⚠ La simulación ya está activa");
            return;
        }

        activo = true;
        scheduler = Executors.newScheduledThreadPool(1);
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                simularMovimiento();
            } catch (Exception e) {
                log.error("Error en la simulación: {}", e.getMessage(), e);
            }
        }, 0, intervalMs, TimeUnit.MILLISECONDS);

        log.info("🚀 Simulación iniciada - Intervalo: {}ms", intervalMs);
    }

    /**
     * Detiene la simulación de vehículos
     */
    public void detenerSimulacion() {
        if (!activo) {
            log.warn("⚠ La simulación no está activa");
            return;
        }

        activo = false;
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
        log.info("🛑 Simulación detenida");
    }

    /**
     * Simula el movimiento de todos los vehículos
     */
    private void simularMovimiento() {
        LocalDateTime ahora = LocalDateTime.now();
        
        vehiculos.values().forEach(vehiculo -> {
            // Simular movimiento (cambio de coordenadas)
            moverVehiculo(vehiculo);
            
            // Crear y enviar solo ubicación
            UbicacionVehiculo ubicacion = crearUbicacion(vehiculo, ahora);
            producerService.enviarUbicacion(ubicacion);
        });
    }

    /**
     * Mueve el vehículo a una nueva posición
     */
    private void moverVehiculo(EstadoVehiculo vehiculo) {
        // Simular movimiento hacia la siguiente parada
        Parada paradaObjetivo = PARADAS.get(vehiculo.paradaActualIndex);
        
        // Movimiento gradual hacia la parada (con algo de aleatoriedad)
        double deltaLat = (paradaObjetivo.latitud - vehiculo.latitud) * 0.1;
        double deltaLon = (paradaObjetivo.longitud - vehiculo.longitud) * 0.1;
        
        vehiculo.latitud += deltaLat + (random.nextDouble() - 0.5) * 0.001;
        vehiculo.longitud += deltaLon + (random.nextDouble() - 0.5) * 0.001;
        
        // Velocidad aleatoria entre 20 y 60 km/h
        vehiculo.velocidad = 20 + random.nextDouble() * 40;
        
        // Pasajeros aleatorios entre 0 y 40
        vehiculo.pasajeros = random.nextInt(41);
        
        // Verificar si llegó cerca de la parada (100 metros) y avanzar a la siguiente
        double distancia = calcularDistancia(vehiculo.latitud, vehiculo.longitud, 
            paradaObjetivo.latitud, paradaObjetivo.longitud);
        
        if (distancia < 0.001) { // Aproximadamente 100 metros
            vehiculo.paradaActualIndex = (vehiculo.paradaActualIndex + 1) % PARADAS.size();
        }
    }
    
    /**
     * Calcula la distancia euclidiana aproximada entre dos puntos
     */
    private double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        double deltaLat = lat2 - lat1;
        double deltaLon = lon2 - lon1;
        return Math.sqrt(deltaLat * deltaLat + deltaLon * deltaLon);
    }

    /**
     * Crea un mensaje de ubicación
     */
    private UbicacionVehiculo crearUbicacion(EstadoVehiculo vehiculo, LocalDateTime timestamp) {
        return UbicacionVehiculo.builder()
            .vehiculoId(vehiculo.vehiculoId)
            .placaVehiculo(vehiculo.placa)
            .latitud(Math.round(vehiculo.latitud * 10000.0) / 10000.0)
            .longitud(Math.round(vehiculo.longitud * 10000.0) / 10000.0)
            .velocidad(Math.round(vehiculo.velocidad * 100.0) / 100.0)
            .direccion(generarDireccion())
            .ciudad(CIUDADES[random.nextInt(CIUDADES.length)])
            .estado(ESTADOS_UBICACION[random.nextInt(ESTADOS_UBICACION.length)])
            .timestamp(timestamp)
            .conductor(vehiculo.conductor)
            .pasajeros(vehiculo.pasajeros)
            .ruta(vehiculo.ruta)
            .build();
    }

    private String generarDireccion() {
        String[] calles = {"Av. Principal", "Jr. Los Olivos", "Calle Real", "Av. Libertad", "Jr. Comercio"};
        return calles[random.nextInt(calles.length)] + " " + (100 + random.nextInt(900));
    }

    public boolean isActivo() {
        return activo;
    }

    public Map<String, String> getEstadoVehiculos() {
        Map<String, String> estado = new HashMap<>();
        vehiculos.forEach((id, vehiculo) -> {
            estado.put(id, String.format("Lat: %.4f, Lon: %.4f, Vel: %.2f km/h", 
                vehiculo.latitud, vehiculo.longitud, vehiculo.velocidad));
        });
        return estado;
    }

    @PreDestroy
    public void shutdown() {
        detenerSimulacion();
    }

    // Clases internas
    private static class EstadoVehiculo {
        String vehiculoId;
        String placa;
        double latitud;
        double longitud;
        double velocidad;
        String ruta;
        String conductor;
        int pasajeros;
        int paradaActualIndex;

        EstadoVehiculo(String vehiculoId, String placa, double latitud, double longitud, 
                      String ruta, String conductor, int paradaActualIndex) {
            this.vehiculoId = vehiculoId;
            this.placa = placa;
            this.latitud = latitud;
            this.longitud = longitud;
            this.velocidad = 0;
            this.ruta = ruta;
            this.conductor = conductor;
            this.pasajeros = 0;
            this.paradaActualIndex = paradaActualIndex;
        }
    }

    private static class Parada {
        String id;
        String nombre;
        String direccion;
        double latitud;
        double longitud;

        Parada(String id, String nombre, String direccion, double latitud, double longitud) {
            this.id = id;
            this.nombre = nombre;
            this.direccion = direccion;
            this.latitud = latitud;
            this.longitud = longitud;
        }
    }
}
