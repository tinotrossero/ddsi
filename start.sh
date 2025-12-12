#!/bin/sh

# Railway GitHub deploy automatic variable:
# Contains a full JDBC URL, including host, port, user, password
DB_URL="jdbc:${MYSQL_PRIVATE_URL}"

# Database prefix (you set this in Railway)
DB_NAME_PREFIX="${DB_NAME_PREFIX:-dds_db_}"

echo "Using Railway private URL:"
echo "$DB_URL"


echo "Starting Servicio FrontEnd..."
java -jar /app/jars/frontend.jar --server.port=8082 --spring.servlet.multipart.enabled=true \
 --spring.servlet.multipart.max-file-size="5500MB" --spring.servlet.multipart.max-request-size="5500MB" &
sleep 10
echo "Starting Servicio GestorDeUsuarios..."
java -jar /app/jars/usuarios.jar \
  --server.port=8083 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}usuarios" \
  --spring.jpa.hibernate.ddl-auto="create" &

sleep 60
echo "Starting Servicio Proxy..."
java -jar /app/jars/proxy.jar \
  --server.port=8040 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}proxy" \
  --spring.jpa.hibernate.ddl-auto="create" &

sleep 60
echo "Starting Servicio Estático..."
java -jar /app/jars/estatico.jar \
  --server.port=8020 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}estatico" \
  --spring.jpa.hibernate.ddl-auto="create" \
 --spring.servlet.multipart.max-file-size="5500MB" --spring.servlet.multipart.max-request-size="5500MB" &

sleep 60
echo "Starting Servicio Dinámico..."
java -jar /app/jars/dinamico.jar \
  --server.port=8030 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}dinamico" \
  --spring.jpa.hibernate.ddl-auto="create" &

sleep 60
echo "Starting Servicio Agregador..."
java -jar /app/jars/agregador.jar \
  --server.port=8001 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}agregador" \
  --spring.jpa.hibernate.ddl-auto="create" \
 --spring.servlet.multipart.max-file-size="5500MB" --spring.servlet.multipart.max-request-size="5500MB" &

sleep 360
echo "Starting Servicio Estadísticas..."
java -jar /app/jars/estadisticas.jar \
  --server.port=8050 \
  --spring.datasource.url="${DB_URL}/${DB_NAME_PREFIX}estadisticas" \
  --spring.jpa.hibernate.ddl-auto="create" &



echo "All services started. Waiting..."
wait -n
