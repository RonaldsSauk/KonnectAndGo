#!/bin/bash
set -e
gcloud compute instances delete app-server-vm --zone=europe-west1-b --quiet
gcloud sql instances delete postgres-prod-db --quiet
gcloud compute firewall-rules delete allow-web-ssh --quiet