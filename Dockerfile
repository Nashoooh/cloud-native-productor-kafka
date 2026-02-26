FROM eclipse-temurin:21-jre-alpine

# Crear usuario no-root para seguridad
RUN addgroup -g 1001 spring && \
    adduser -D -u 1001 -G spring spring

# Configurar directorio de trabajo
WORKDIR /app

# Copiar JAR de la aplicación
COPY target/productor_kafka-0.0.1-SNAPSHOT.jar app.jar

# Cambiar ownership al usuario spring
RUN chown spring:spring app.jar

# Cambiar al usuario no-root
USER spring

# Exponer puerto 9000
EXPOSE 9000

# Variables de entorno por defecto
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=docker
ENV SERVER_PORT=9000

# Ejecutar la aplicación
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -Dserver.port=$SERVER_PORT -jar app.jar"]
