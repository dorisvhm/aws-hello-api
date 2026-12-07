# aws-hello-api

API REST mínima con **Spring Boot 3 (Java 17)**, empaquetada con **Docker** y desplegada en **AWS (EC2)**.
Es un proyecto de práctica para demostrar el ciclo completo: código → contenedor → nube.

## Endpoints

| Método | Ruta            | Descripción                          |
|--------|-----------------|--------------------------------------|
| GET    | `/api/hello`    | Saludo. Acepta `?name=Doris`         |
| GET    | `/actuator/health` | Estado de la aplicación           |

Ejemplo de respuesta:

```json
{ "message": "Hola, mundo!", "environment": "local", "timestamp": "2026-12-07T15:00:00Z" }
```

## 1. Ejecutar en local

```bash
# Con Maven (requiere Java 17)
mvn spring-boot:run

# O con Docker
docker build -t aws-hello-api .
docker run -p 8080:8080 aws-hello-api
```

Prueba: http://localhost:8080/api/hello

## 2. Desplegar en AWS (EC2 + Docker)

### Antes de empezar
1. Crea tu cuenta de AWS y **configura una alerta de presupuesto** (Billing → Budgets) para evitar cobros inesperados.
2. No uses el usuario *root* para el trabajo diario: crea un usuario o rol de IAM con permisos limitados.
3. Revisa en aws.amazon.com qué incluye actualmente el nivel gratuito, porque sus condiciones cambian.

### Crear el servidor
1. En la consola, abre **EC2 → Launch instance**.
2. Imagen: **Amazon Linux 2023**. Tipo: una instancia pequeña (por ejemplo `t3.micro`, o la que indique el nivel gratuito).
3. Crea un **key pair** y guarda el archivo `.pem` (nunca lo subas a Git).
4. En el **Security Group** permite:
   - SSH (puerto 22) **solo desde tu IP**.
   - HTTP (puerto 80) desde cualquier lugar.
5. Lanza la instancia y copia su **IP pública**.

### Instalar Docker y desplegar
```bash
chmod 400 mi-llave.pem
ssh -i mi-llave.pem ec2-user@<IP_PUBLICA>

# Dentro del servidor
sudo dnf install -y docker git
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user
exit   # vuelve a entrar por SSH para aplicar el grupo

ssh -i mi-llave.pem ec2-user@<IP_PUBLICA>
git clone https://github.com/<tu-usuario>/aws-hello-api.git
cd aws-hello-api
docker build -t aws-hello-api .
docker run -d --name hello-api --restart unless-stopped \
  -p 80:8080 -e APP_ENV=aws aws-hello-api
```

Prueba: `http://<IP_PUBLICA>/api/hello` (debe mostrar `"environment": "aws"`).

### Limpieza (importante)
Cuando termines de practicar, **termina la instancia** (EC2 → Instance state → Terminate) para no generar costos.

## 3. Siguientes pasos (para crecer el proyecto)
- Subir la imagen a **Amazon ECR** y ejecutarla en **ECS con Fargate**.
- Agregar una base de datos en **RDS**.
- Automatizar el despliegue con **GitHub Actions** o **CodePipeline**.
- Enviar logs a **CloudWatch**.
- Poner un frontend **React** en **S3 + CloudFront** que consuma esta API.

## Tecnologías
Java 17 · Spring Boot 3 · Maven · Docker · AWS EC2 · Amazon Linux 2023
