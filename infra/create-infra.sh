#!/bin/bash
set -e

REGION="europe-west1"
ZONE="europe-west1-b"
VM_NAME="konnect-and-go-vm"
DB_NAME="konnect-and-go-db"
DB_USER="postgres"

echo "1. Creating Firewall Rules..."
gcloud compute firewall-rules create allow-web-ssh \
    --allow tcp:22,tcp:80,tcp:443 \
    --target-tags=web-server || true

echo "2. Creating GCE VM..."
gcloud compute instances create $VM_NAME \
    --zone=$ZONE \
    --machine-type=e2-micro \
    --address=konnect-and-go-static-ip \
    --image-family=ubuntu-2404-lts-amd64 \
    --image-project=ubuntu-os-cloud \
    --tags=web-server \
    --scopes=storage-rw \
    --metadata=ssh-keys="ubuntu:$SSH_PUBLIC_KEY" || true

echo "3. Fetching VM IP..."
VM_IP=$(gcloud compute instances describe $VM_NAME --zone=$ZONE --format='get(networkInterfaces[0].accessConfigs[0].natIP)')

echo "4. Creating Cloud SQL Instance..."
gcloud sql instances create $DB_NAME \
    --database-version=POSTGRES_18 \
    --edition=ENTERPRISE \
    --tier=db-f1-micro \
    --region=$REGION \
    --authorized-networks=$VM_IP || true

echo "5. Setting DB Password..."
gcloud sql users set-password $DB_USER --instance=$DB_NAME --password="$DB_PASSWORD"