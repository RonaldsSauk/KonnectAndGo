#!/bin/bash
set -e
# Saves the ssl certificate before destroying
gcloud compute ssh konnect-and-go-vm --zone=europe-west1-b --command="sudo tar -czf /tmp/certs.tar.gz -C /etc letsencrypt && gsutil cp /tmp/certs.tar.gz gs://konnect-and-go-certs/certs.tar.gz"

gcloud compute instances delete konnect-and-go-vm --zone=europe-west1-b --quiet
gcloud sql instances delete konnect-and-go-db --quiet
gcloud compute firewall-rules delete allow-web-ssh --quiet