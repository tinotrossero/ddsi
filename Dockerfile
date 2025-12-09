# --- STAGE 1: BUILD ---
# Usamos una imagen de Maven con Java 17 para compilar el proyecto.
FROM maven:3.9.5-eclipse-temurin-17 AS builder

# Establecemos el directorio de trabajo dentro del contenedor.
WORKDIR /app

# Copiamos los archivos de configuración de Maven (pom.xml) y el wrapper.
# Esto permite que Docker cachee esta capa si solo cambian los módulos.
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Descargamos las dependencias. Si el pom.xml no cambia, esta capa se cachea.
# Esto acelera las compilaciones subsecuentes.


# Copiamos todo el código fuente del proyecto.

# Copiamos todos los directorios de los submódulos.
COPY ServicioAgregador ServicioAgregador
COPY ServicioDinamico ServicioDinamico
COPY ServicioEstadisticas ServicioEstadisticas
COPY ServicioEstatico ServicioEstatico
COPY ServicioFrontEnd ServicioFrontEnd
COPY ServicioGestorDeUsuarios ServicioGestorDeUsuarios
COPY ServicioProxy ServicioProxy
# Agrega aquí cualquier otro submódulo...

# Compilamos el proyecto, creando los JARs ejecutables.
# Usamos -DskipTests para una compilación más rápida.
RUN chmod +x ./mvnw
RUN ./mvnw dependency:go-offline -B -X
RUN ./mvnw clean package -Dmaven.test.skip=true

# --- STAGE 2: RUNTIME (Producción) ---
# Usamos una imagen base ligera de Java 17 (JRE solamente) para el runtime.
FROM eclipse-temurin:17-jre-alpine AS runner

# Establecemos el directorio de trabajo.
WORKDIR /app

# Exponemos el puerto estándar de Spring Boot (u otro que uses).
EXPOSE 8083 8040 8020 8030 8001 8050 8082

COPY start.sh /app/start.sh
RUN sed -i 's/\r$//' /app/start.sh
RUN chmod +x /app/start.sh
RUN mkdir /app/jars

# Creamos un usuario no-root para seguridad.




COPY --from=builder /app/ServicioAgregador/target/*.jar /app/jars/agregador.jar
COPY --from=builder /app/ServicioDinamico/target/*.jar /app/jars/dinamico.jar
COPY --from=builder /app/ServicioEstadisticas/target/*.jar /app/jars/estadisticas.jar
COPY --from=builder /app/ServicioEstatico/target/*.jar /app/jars/estatico.jar
COPY --from=builder /app/ServicioFrontEnd/target/*.jar /app/jars/frontend.jar
COPY --from=builder /app/ServicioGestorDeUsuarios/target/*.jar /app/jars/usuarios.jar
COPY --from=builder /app/ServicioProxy/target/*.jar /app/jars/proxy.jar


# Comando para ejecutar la aplicación Spring Boot.
CMD ["/app/start.sh"]

# NOTA IMPORTANTE:
# Si tu proyecto NO tiene un único JAR principal que orquesta todo,
# deberás crear un Dockerfile individual para CADA servicio y un servicio
# separado en el docker-compose.yml para cada uno.
# La configuración anterior asume que un solo JAR ejecutará todo.