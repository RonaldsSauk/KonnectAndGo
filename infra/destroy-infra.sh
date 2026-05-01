#!/bin/bash
set -e
gcloud compute instances delete konnect-and-go-vm --zone=europe-west1-b --quiet
gcloud sql instances delete konnect-and-go-db --quiet
gcloud compute firewall-rules delete allow-web-ssh --quiet