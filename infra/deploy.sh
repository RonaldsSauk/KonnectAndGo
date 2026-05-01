#!/bin/bash
set -e
NEW_IMAGE=$1
DB_IP=$2
DB_PASS=$3

docker pull $NEW_IMAGE

if docker ps | grep -q app-blue; then
    ACTIVE_ENV="blue"
    IDLE_ENV="green"
    IDLE_PORT=8081
else
    ACTIVE_ENV="green"
    IDLE_ENV="blue"
    IDLE_PORT=8080
fi

docker stop app-$IDLE_ENV || true
docker rm app-$IDLE_ENV || true

docker run -d --name app-$IDLE_ENV -p $IDLE_PORT:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://$DB_IP:5432/postgres" \
  -e SPRING_DATASOURCE_USERNAME="postgres" \
  -e SPRING_DATASOURCE_PASSWORD="$DB_PASS" \
  $NEW_IMAGE

sleep 20 # Wait for Spring Boot to start

echo "set \$app_port $IDLE_PORT;" | sudo tee /etc/nginx/conf.d/active_port.conf
sudo systemctl reload nginx

docker stop app-$ACTIVE_ENV || true
docker rm app-$ACTIVE_ENV || true