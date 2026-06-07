# PowerShell build script for Windows
Set-StrictMode -Version Latest

# Build and run the builder service to generate APKs
docker-compose build --no-cache
# Run builder; artifacts are written to ./artifacts on host
docker-compose run --rm builder
# Tear down
docker-compose down

Write-Host "Artifacts (if any) available in .\artifacts"
