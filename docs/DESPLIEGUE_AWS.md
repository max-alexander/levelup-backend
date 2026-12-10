# Despliegue en AWS (AWS Academy Learner Lab)

Arquitectura: **una instancia EC2 Ubuntu** con

- **Nginx** en el puerto 80: sirve el frontend React (build de Vite) y reenvía `/api/*` y Swagger al backend.
- **Spring Boot** como servicio `systemd` en el puerto 8080 (solo accesible desde la misma máquina).
- **MySQL 8** local con la base `levelup`.

```
Navegador ──HTTP:80──▶ Nginx ──▶ /            → /var/www/levelup (React)
                              └─▶ /api, /swagger-ui → 127.0.0.1:8080 (Spring Boot) ──▶ MySQL :3306
```

Como el frontend y la API quedan en el mismo dominio, el frontend se compila con `VITE_API_URL=/api` y no hay problemas de CORS.

## Opción rápida: un solo comando (usada en la entrega)

1. Learner Lab → **Start Lab** → **AWS** → abrir **CloudShell**.
2. Crear un security group con los puertos 80 y 22 abiertos y lanzar una instancia Ubuntu 24.04 (`t3.small`, 16 GB, key `vockey`).
3. Conectarse (`aws ec2-instance-connect ssh --instance-id ID --os-user ubuntu`) y ejecutar:

```bash
curl -fsSL https://raw.githubusercontent.com/max-alexander/levelup-backend/main/deploy/instalar-desde-github.sh | bash
```

El script clona ambos repositorios, compila backend (Java 17) y frontend (`VITE_API_URL=/api`) y luego ejecuta `setup-ec2.sh`. Tarda unos 6 minutos.

## Opción manual

## 1. Crear la instancia

1. Entrar al Learner Lab → **Start Lab** → cuando el círculo esté verde, abrir **AWS**.
2. EC2 → **Launch instance**:
   - Nombre: `levelup`
   - AMI: **Ubuntu Server 24.04 LTS**
   - Tipo: **t2.micro** (o t3.small si el build va lento)
   - Key pair: `vockey` (descargar `labsuser.pem` desde *AWS Details* en el Learner Lab)
   - Security group: permitir **SSH (22)** desde *My IP* y **HTTP (80)** desde *Anywhere*.
3. Copiar la **IP pública** de la instancia.

> En el Learner Lab la IP pública cambia cada vez que se detiene y vuelve a iniciar el laboratorio. No hace falta recompilar el frontend (usa `/api`), pero sí conviene actualizar `CORS_ORIGINS` en `/opt/levelup/levelup.env` si usas el frontend local contra la nube.

## 2. Generar los artefactos (en tu computador)

```bash
# Backend
cd levelup-backend
mvn clean package -DskipTests          # → target/levelup-backend-1.0.0.jar

# Frontend (rama con la integración)
cd ../levelup-react
echo "VITE_API_URL=/api" > .env.production
npm install
npm run build                          # → dist/
```

## 3. Subir a la EC2

```bash
chmod 400 labsuser.pem
scp -i labsuser.pem levelup-backend/target/levelup-backend-1.0.0.jar ubuntu@IP_PUBLICA:~/levelup-backend.jar
scp -i labsuser.pem -r levelup-backend/deploy ubuntu@IP_PUBLICA:~/deploy
scp -i labsuser.pem -r levelup-react/dist ubuntu@IP_PUBLICA:~/dist
```

En Windows se puede usar PowerShell con los mismos comandos o WinSCP.

## 4. Instalar y publicar

```bash
ssh -i labsuser.pem ubuntu@IP_PUBLICA
bash ~/deploy/setup-ec2.sh
```

El script instala Java 17, Nginx y MySQL, crea la base y un usuario con clave aleatoria, genera un `JWT_SECRET` aleatorio en `/opt/levelup/levelup.env`, registra el servicio `levelup-api` y publica el frontend. Al final muestra la URL.

## 5. Verificar

- Tienda: `http://IP_PUBLICA/`
- Swagger: `http://IP_PUBLICA/swagger-ui.html`
- API: `curl http://IP_PUBLICA/api/categories`
- Postman: en la colección cambiar la variable `baseUrl` a `http://IP_PUBLICA/api` y ejecutar el Collection Runner.

## Operación

| Acción | Comando |
|---|---|
| Ver logs de la API | `sudo journalctl -u levelup-api -f` |
| Reiniciar la API | `sudo systemctl restart levelup-api` |
| Actualizar el backend | subir el nuevo jar a `~/levelup-backend.jar` y `sudo cp ~/levelup-backend.jar /opt/levelup/ && sudo systemctl restart levelup-api` |
| Actualizar el frontend | subir `dist/` y `sudo cp -r ~/dist/* /var/www/levelup/` |
| Ver la configuración | `sudo cat /opt/levelup/levelup.env` |

## Problemas comunes

- **La página no carga:** revisar que el security group tenga el puerto 80 abierto.
- **"No se pudo conectar con la tienda":** la API no está arriba → `sudo systemctl status levelup-api`.
- **Error de MySQL al iniciar:** revisar usuario/clave en `/opt/levelup/levelup.env`.
- **El laboratorio se apagó:** al reiniciar el Learner Lab hay que iniciar la instancia; los servicios arrancan solos.
