#!/bin/bash
set -e

# Build and run the builder service to generate APKs
docker-compose build --no-cache
# Run builder; artifacts are written to ./artifacts on host
docker-compose run --rm builder
# Tear down (containers will exit)
docker-compose down

echo "Artifacts (if any) available in ./artifacts"
