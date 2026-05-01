#!/bin/bash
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
    include /etc/nginx/conf.d/active_port.conf;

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