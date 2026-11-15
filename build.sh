#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
(cd frontend && npm ci && npm run build)
mkdir -p backend/src/main/resources/static
cp -R frontend/dist/. backend/src/main/resources/static/
(cd backend && mvn clean verify)
cp backend/target/campusly-1.0.0.jar campusly.jar
