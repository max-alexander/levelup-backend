#!/usr/bin/env bash
# Despliegue de LEVEL/UP en una EC2 Ubuntu 24.04 en un solo comando (compila desde GitHub).
# Uso (dentro de la EC2, por EC2 Instance Connect o SSH):
#   curl -fsSL https://raw.githubusercontent.com/max-alexander/levelup-backend/main/deploy/instalar-desde-github.sh | bash
set -euo pipefail

echo ">> Memoria swap de 2 GB (t2.micro tiene solo 1 GB de RAM)"
if ! swapon --show | grep -q /swapfile; then
  sudo fallocate -l 2G /swapfile && sudo chmod 600 /swapfile && sudo mkswap /swapfile && sudo swapon /swapfile
fi

echo ">> Instalando herramientas de compilación"
sudo apt-get update -y
sudo apt-get install -y git maven openjdk-17-jdk-headless curl ca-certificates
if ! command -v node >/dev/null || [ "$(node -v | cut -c2- | cut -d. -f1)" -lt 18 ]; then
  curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
  sudo apt-get install -y nodejs
fi

echo ">> Descargando código"
rm -rf ~/src && mkdir -p ~/src && cd ~/src
git clone --depth 1 https://github.com/max-alexander/levelup-backend.git
git clone --depth 1 https://github.com/max-alexander/levelup-react.git

echo ">> Compilando backend"
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
export PATH="$JAVA_HOME/bin:$PATH"
(cd levelup-backend && mvn -q -B clean package -DskipTests)
cp levelup-backend/target/levelup-backend-*.jar ~/levelup-backend.jar
rm -rf ~/deploy && cp -r levelup-backend/deploy ~/deploy

echo ">> Compilando frontend"
(cd levelup-react && echo "VITE_API_URL=/api" > .env.production && npm ci --no-audit --no-fund && npm run build)
rm -rf ~/dist && cp -r levelup-react/dist ~/dist

bash ~/deploy/setup-ec2.sh
