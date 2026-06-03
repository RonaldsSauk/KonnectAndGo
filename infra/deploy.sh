#!/bin/bash
set -e
NEW_IMAGE=$1
DB_IP=$2
DB_PASS=$3
GOOGLE_CLIENT_ID=$4
GOOGLE_CLIENT_SECRET=$5
MAIL_USERNAME=$6
MAIL_PASSWORD=$7
DELIJN_API_KEY=$8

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
  -e GOOGLE_CLIENT_ID="$GOOGLE_CLIENT_ID" \
  -e GOOGLE_CLIENT_SECRET="$GOOGLE_CLIENT_SECRET" \
  -e MAIL_USERNAME="$MAIL_USERNAME" \
  -e MAIL_PASSWORD="$MAIL_PASSWORD" \
  -e DELIJN_API_KEY="$DELIJN_API_KEY" \
  $NEW_IMAGE

# Wait for Spring Boot to start
sleep 20

# UPDATE NGINX WITH UPSTREAM BLOCK
echo "upstream spring_app { server 127.0.0.1:$IDLE_PORT; }" | sudo tee /etc/nginx/conf.d/active_port.conf

sudo systemctl reload nginx

docker stop app-$ACTIVE_ENV || true
docker rm app-$ACTIVE_ENV || true