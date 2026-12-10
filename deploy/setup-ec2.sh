#!/usr/bin/env bash
# Instala y publica LEVEL/UP en una instancia EC2 Ubuntu 22.04/24.04 (AWS Academy Learner Lab).
# Uso (dentro de la EC2):  bash setup-ec2.sh
# Antes: subir levelup-backend.jar y la carpeta dist/ del frontend a /home/ubuntu (ver docs/DESPLIEGUE_AWS.md).
set -euo pipefail

echo ">> Instalando Java 17, Nginx y MySQL"
sudo apt-get update -y
sudo apt-get install -y openjdk-17-jre-headless nginx mysql-server

echo ">> Creando base de datos y usuario MySQL"
DB_PASS=${DB_PASSWORD:-$(openssl rand -hex 12)}
sudo mysql -e "CREATE DATABASE IF NOT EXISTS levelup CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'levelup'@'localhost' IDENTIFIED BY '${DB_PASS}';
ALTER USER 'levelup'@'localhost' IDENTIFIED BY '${DB_PASS}';
GRANT ALL PRIVILEGES ON levelup.* TO 'levelup'@'localhost'; FLUSH PRIVILEGES;"

echo ">> Copiando backend"
sudo mkdir -p /opt/levelup
sudo cp ~/levelup-backend.jar /opt/levelup/levelup-backend.jar
if [ ! -f /opt/levelup/levelup.env ]; then
  PUBLIC_IP=$(curl -s http://checkip.amazonaws.com || echo "localhost")
  sudo tee /opt/levelup/levelup.env >/dev/null <<ENV
SPRING_PROFILES_ACTIVE=mysql
DB_URL=jdbc:mysql://localhost:3306/levelup?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USER=levelup
DB_PASSWORD=${DB_PASS}
JWT_SECRET=$(openssl rand -base64 48 | tr -d '\n')
CORS_ORIGINS=http://${PUBLIC_IP},http://localhost:5173
ENV
fi
sudo chown -R ubuntu:ubuntu /opt/levelup
sudo chmod 600 /opt/levelup/levelup.env

echo ">> Registrando el servicio systemd"
sudo cp ~/deploy/levelup-api.service /etc/systemd/system/levelup-api.service
sudo systemctl daemon-reload
sudo systemctl enable --now levelup-api
sudo systemctl restart levelup-api

echo ">> Publicando el frontend con Nginx"
sudo mkdir -p /var/www/levelup
sudo rm -rf /var/www/levelup/*
sudo cp -r ~/dist/* /var/www/levelup/
sudo cp ~/deploy/nginx-levelup.conf /etc/nginx/sites-available/levelup
sudo ln -sf /etc/nginx/sites-available/levelup /etc/nginx/sites-enabled/levelup
sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t && sudo systemctl reload nginx

echo ">> Esperando a que la API responda..."
for i in $(seq 1 40); do
  curl -sf http://localhost:8080/api/categories >/dev/null && break
  sleep 3
done
curl -sf http://localhost/api/categories >/dev/null && echo "OK: tienda publicada en http://$(curl -s http://checkip.amazonaws.com)/" \
  || echo "La API aún no responde: revisa 'sudo journalctl -u levelup-api -n 100'"
