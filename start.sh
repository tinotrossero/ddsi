#!/bin/sh

# --- CONFIGURACIÓN DE LA BASE DE DATOS ---
DB_URL="jdbc:mysql://db_proyecto:3306/"
DB_USER="root"
DB_PASS="root"

# --- INICIO DE SERVICIOS EN SEGUNDO PLANO (Paralelo) ---
echo "Esperando 5 segundos para asegurar que la base de datos esté lista..."
sleep 5
echo "Iniciando Servicio GestorDeUsuarios..."
java -jar /app/jars/usuarios.jar --server.port=8083 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_usuarios?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio Proxy..."
java -jar /app/jars/proxy.jar --server.port=8040 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_proxy?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio Estatico..."
java -jar /app/jars/estatico.jar --server.port=8020 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_estatico?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio Dinamico..."
java -jar /app/jars/dinamico.jar --server.port=8030 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_dinamico?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio Agregador..."
java -jar /app/jars/agregador.jar --server.port=8001 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_agregador?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio Estadisticas..."
java -jar /app/jars/estadisticas.jar --server.port=8050 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_estadisticas?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
sleep 5 
echo "Pausa de 5 segundos terminada."
echo "Iniciando Servicio FrontEnd..."
java -jar /app/jars/frontend.jar --server.port=8082 &
# echo "Reiniciando Servicio GestorDeUsuarios..."
# java -jar /app/jars/usuarios.jar --server.port=8083 --spring.datasource.username=$DB_USER --spring.datasource.password=$DB_PASS --spring.datasource.url="${DB_URL}dds_db_usuarios?useSSL=false&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true" &
# # --- Mantenimiento del Contenedor Activo ---

echo "Todos los servicios han sido lanzados. Esperando a que terminen..."
# 'wait -n' espera a que cualquier proceso en segundo plano termine, manteniendo el script vivo.
wait -n

# Notifica si uno de los servicios ha fallado.
EXIT_CODE=$?
if [ $EXIT_CODE -ne 0 ]; then
    echo "¡ERROR! Uno de los servicios falló. Código: $EXIT_CODE"
    exit $EXIT_CODE
fi