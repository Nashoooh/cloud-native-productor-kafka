# Microservicio Productor de Kafka - Sistema de Monitorización de Vehículos

## 📋 Descripción

Microservicio productor de Kafka que **simula automáticamente** ubicaciones de vehículos en tiempo real. Al iniciar la aplicación, comienza a publicar mensajes cada 5 segundos en el tópico:
- `ubicaciones_vehiculos`: Ubicaciones GPS de los vehículos en tiempo real

**Nota:** Los horarios serán generados por el **Microservicio de Procesamiento de Señales** que consumirá las ubicaciones y publicará en el tópico `horarios`.

## 🎯 Características

- ✅ **Inicio automático**: La simulación comienza al levantar la aplicación
- ✅ **Publicación continua**: Envía ubicaciones cada 5 segundos por defecto
- ✅ **5 vehículos simulados**: Con rutas y ubicaciones realistas
- ✅ **Datos coherentes**: Movimiento gradual hacia paradas predefinidas
- ✅ **API REST**: Para controlar manualmente la simulación si es necesario

## 🏗️ Arquitectura

```
┌─────────────────────────────────────────┐
│  Microservicio Productor                │
│                                          │
│  ┌──────────────────────────────────┐   │
│  │  @PostConstruct                  │   │
│  │  Inicio automático al arrancar   │   │
│  └──────────┬───────────────────────┘   │
│             │                            │
│  ┌──────────▼───────────────────────┐   │
│  │  VehiculoSimuladorService        │   │
│  │  - 5 vehículos                   │   │
│  │  - Actualiza cada 5 seg          │   │
│  └──────────┬───────────────────────┘   │
│             │                            │
│  ┌──────────▼───────────────────────┐   │
│  │  KafkaProducerService            │   │
│  │  - Publica ubicaciones           │   │
│  │  - Publica horarios              │   │
│  └──────────┬───────────────────────┘   │
└─────────────┼───────────────────────────┘
              │
              ▼
    ┌─────────────────────┐
    │   Kafka Cluster     │
    │   ┌─────────────┐   │
    │   │ ubicaciones_│   │
    │   │  vehiculos  │   │
    │   └─────────────┘   │
    └─────────┬───────────┘
              │
              │ Consumirán otros MS:
              │ - MS Procesamiento de Señales
              │ - MS Monitorización
              ▼
```

## 🚀 Tecnologías

- Java 21
- Spring Boot 4.0.3
- Spring Kafka
- Lombok
- Maven

## 📦 Estructura del Proyecto

```
src/main/java/com/example/productor_kafka/
├── ProductorKafkaApplication.java       # Clase principal
├── config/
│   └── KafkaProducerConfig.java         # Configuración de Kafka
├── controller/
│   └── ProductorController.java         # API REST de control
├── model/
│   ├── UbicacionVehiculo.java          # DTO de ubicación
│   └── HorarioVehiculo.java            # DTO de horario
└── service/
    ├── KafkaProducerService.java       # Servicio de publicación
    └── VehiculoSimuladorService.java   # Simulador de vehículos
```

## ⚙️ Configuración

### application.properties

```properties
server.port=8081

# Kafka
spring.kafka.bootstrap-servers=localhost:29092,localhost:39092,localhost:49092
kafka.topic.ubicaciones=ubicaciones_vehiculos
kafka.topic.horarios=horarios

# Simulación
simulation.interval.ms=5000      # Intervalo entre actualizaciones (5 segundos)
simulation.vehicles.count=5      # Número de vehículos a simular
```

## 🎯 Modelos de Datos

### UbicacionVehiculo

```json
{
  "vehiculoId": "VEH-001",
  "placaVehiculo": "ABC-001",
  "latitud": -12.0464,
  "longitud": -77.0428,
  "velocidad": 45.50,
  "direccion": "Av. Principal 456",
  "ciudad": "Lima",
  "estado": "EN_RUTA",
  "timestamp": "2026-02-24T10:30:00",
  "conductor": "Juan Pérez",
  "pasajeros": 25,
  "ruta": "Ruta A - Norte"
}
```

### HorarioVehiculo

```json
{
  "vehiculoId": "VEH-001",
  "placaVehiculo": "ABC-001",
  "paradaId": "P001",
  "nombreParada": "Terminal Norte",
  "direccionParada": "Av. Principal 123",
  "horarioEstimado": "10:25:00",
  "horarioReal": "10:28:00",
  "retrasoMinutos": 3,
  "timestamp": "2026-02-24T10:28:00",
  "ruta": "Ruta A - Norte",
  "secuenciaParada": 1,
  "estado": "LLEGADO"
}
```

## 🔧 API REST (Opcional)

La simulación inicia automáticamente, pero puedes controlarla manualmente si lo necesitas:

### Consultar Estado
```bash
GET http://localhost:8081/api/productor/estado
```

Respuesta:
```json
{
  "activo": true,
  "vehiculos": {
    "VEH-001": "Lat: -12.0464, Lon: -77.0428, Vel: 45.50 km/h",
    "VEH-002": "Lat: -12.0565, Lon: -77.0352, Vel: 32.15 km/h"
  }
}
```

### Detener Simulación
```bash
POST http://localhost:8081/api/productor/detener
```

### Reiniciar Simulación
```bash
POST http://localhost:8081/api/productor/iniciar
```

### Health Check
```bash
GET http://localhost:8081/api/productor/health
```

## 🚦 Instalación y Ejecución

### 1. Iniciar Kafka (Docker)

Primero, levanta el clúster de Kafka con ZooKeeper:

```bash
cd c:\Users\ignac\OneDrive\Documents\GitHub\productor_kafka
docker-compose up -d
```

Espera 1-2 minutos para que Kafka esté completamente operativo.

### 2. Crear el tópico en Kafka

Conéctate a un contenedor de Kafka y crea el tópico necesario:

```bash
# Entrar al contenedor de Kafka
docker exec -it kafka-1 bash

# Crear tópico de ubicaciones
kafka-topics --create --bootstrap-server localhost:9092 --topic ubicaciones_vehiculos --partitions 3 --replication-factor 2

# Verificar que el tópico existe
kafka-topics --list --bootstrap-server localhost:9092

# Salir del contenedor
exit
```

**Nota:** El tópico `horarios` será creado por el Microservicio de Procesamiento de Señales.

### 3. Compilar el proyecto

```bash
.\mvnw.cmd clean install
```

### 4. Ejecutar la aplicación

```bash
.\mvnw.cmd spring-boot:run
```

**¡Eso es todo!** La simulación se inicia automáticamente y comenzarás a ver logs como:

```
🚀 Iniciando simulación automáticamente...
🚀 Simulación iniciada - Intervalo: 5000ms
✓ Ubicación enviada: Vehículo=VEH-001, Lat=-12.0464, Lon=-77.0428, Offset=0
✓ Ubicación enviada: Vehículo=VEH-002, Lat=-12.0565, Lon=-77.0352, Offset=1
✓ Ubicación enviada: Vehículo=VEH-003, Lat=-12.0689, Lon=-77.0389, Offset=2
```

## 📊 Base de Datos Oracle Cloud

El archivo `database/schema.sql` contiene las tablas básicas para Oracle Cloud:

### Tablas

1. **UBICACIONES_VEHICULO**: Almacena el historial de ubicaciones GPS
   - Los microservicios consumidores insertarán los datos de Kafka aquí
   
2. **HORARIOS_VEHICULO**: Registra horarios estimados y reales
   - El microservicio de procesamiento de señales actualizará esta tabla
   
3. **RESUMEN_DIARIO_UBICACIONES**: Resúmenes agregados por día
   - El microservicio de monitorización generará resúmenes al final del día

### Estructura de UBICACIONES_VEHICULO
```sql
- ID (autoincremental)
- VEHICULO_ID
- PLACA_VEHICULO
- LATITUD, LONGITUD
- VELOCIDAD
- DIRECCION, CIUDAD
- ESTADO (EN_RUTA, DETENIDO, EN_PARADA)
- TIMESTAMP_UBICACION
- CONDUCTOR, PASAJEROS
- RUTA
- FECHA_REGISTRO
```

### Estructura de HORARIOS_VEHICULO
```sql
- ID (autoincremental)
- VEHICULO_ID
- PLACA_VEHICULO
- PARADA_ID, NOMBRE_PARADA
- HORARIO_ESTIMADO, HORARIO_REAL
- RETRASO_MINUTOS
- RUTA, SECUENCIA_PARADA
- ESTADO (ESTIMADO, LLEGANDO, LLEGADO, PASADO)
```

## 🔍 Monitoreo

### Kafka UI

Acceder a: http://localhost:8090

Aquí puedes ver:
- Mensajes en los tópicos
- Estado del cluster
- Consumidores conectados

### Logs de la Aplicación

Los logs muestran cada mensaje publicado:

```
✓ Ubicación enviada: Vehículo=VEH-001, Lat=-12.0464, Lon=-77.0428, Offset=125
✓ Horario enviado: Vehículo=VEH-001, Parada=Terminal Norte, Estado=LLEGADO, Offset=42
```

## 🧪 Verificación

### Ver estado de la simulación
```bash
curl http://localhost:8081/api/productor/estado
```

### Consumir mensajes desde Kafka (para testing)
```bash
# Entrar al contenedor de Kafka
docker exec -it kafka-1 bash

# Ver mensajes de ubicaciones
kafka-console-consumer --bootstrap-server localhost:9092 --topic ubicaciones_vehiculos --from-beginning --max-messages 5

# Ver mensajes de horarios
kafka-console-consumer --bootstrap-server localhost:9092 --topic horarios --from-beginning --max-messages 5
```

## 📝 Notas Importantes

1. **Inicio Automático**: La simulación comienza automáticamente al levantar la aplicación (implementado con `@PostConstruct`)

2. **Tópico Kafka**: Debes crear el tópico `ubicaciones_vehiculos` antes de iniciar la aplicación

3. **Solo Ubicaciones**: Este productor **SOLO** publica ubicaciones. Los horarios serán generados por el MS de Procesamiento de Señales

4. **Simulación Realista**: 
   - 5 vehículos con diferentes rutas y conductores
   - Movimiento GPS gradual hacia paradas definidas
   - Velocidades entre 20-60 km/h
   - Pasajeros aleatorios (0-40)
   - 6 paradas predefinidas en Lima

5. **Configuración Kafka**: 
   - `enable.idempotence=true`: Evita mensajes duplicados
   - `acks=all`: Garantiza que todos los brokers confirmen la escritura
   - `retries=3`: Reintenta en caso de fallo temporal

## 🔗 Siguiente Paso

Este productor está listo para ser consumido por:
1. **Microservicio de Procesamiento de Señales**: Lee `ubicaciones_vehiculos`, procesa la lógica de horarios y publica en `horarios`
2. **Microservicio de Monitorización**: Lee ambos tópicos (`ubicaciones_vehiculos` y `horarios`) y persiste en Oracle Cloud

Ver documentación completa en: `docs/ESPECIFICACION_MICROSERVICIOS.md`

## 🤝 Contribución

Para agregar más funcionalidades:
- Modificar `VehiculoSimuladorService` para cambiar la lógica de simulación
- Ajustar parámetros en `application.properties`
- Extender los modelos DTOs según necesidades

## 📄 Licencia

Proyecto educativo - Uso libre
