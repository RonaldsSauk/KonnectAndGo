#!/bin/bash

# 1. Wait for Ubuntu's background security updates to finish so we don't hit a lock
echo "Waiting for apt lock to release..."
while sudo fuser /var/lib/dpkg/lock-frontend >/dev/null 2>&1; do sleep 5; done

# 2. Install everything
echo "Installing dependencies..."
sudo apt-get update
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y docker.io nginx postgresql-client certbot python3-certbot-nginx

# 3. Start Docker
sudo systemctl enable docker
sudo systemctl start docker

# 4. Create the Nginx port config
echo 'set $app_port 8080;' | sudo tee /etc/nginx/active_port.conf

set -e
DOMAIN=$1
DUCKDNS_TOKEN=$2
EMAIL=$3
VM_IP=$(curl -s ifconfig.me)

SUBDOMAIN=$(echo $DOMAIN | cut -d'.' -f1)
curl -s "https://www.duckdns.org/update?domains=$SUBDOMAIN&token=$DUCKDNS_TOKEN&ip=$VM_IP"
sleep 10

cat <<EOF | sudo tee /etc/nginx/sites-available/default
server {
    listen 80;
    server_name $DOMAIN;
    include /etc/nginx/active_port.conf;

    location / {
        proxy_pass http://127.0.0.1:\$app_port;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }
}
EOF

sudo systemctl restart nginx
sudo certbot --nginx -d $DOMAIN --non-interactive --agree-tos -m $EMAIL || true