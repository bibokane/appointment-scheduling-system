# Installation Guide

## Prerequisites

Before installing the Appointment Scheduling System, ensure you have the following installed:

- **Java 17+** - [Download](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** - [Download](https://maven.apache.org/download.cgi)
- **Node.js 20+** - [Download](https://nodejs.org/)
- **npm** or **yarn**
- **Docker** & **Docker Compose** - [Download](https://www.docker.com/get-started)
- **PostgreSQL** (optional if using Docker)

## Step 1: Clone the Repository

```bash
git clone <repository-url>
cd appointment-scheduling-system
```

## Step 2: Start Infrastructure Services

Start the required infrastructure services using Docker Compose:

```bash
docker-compose up -d
```

This will start:
- PostgreSQL databases for each service
- RabbitMQ message broker
- Eureka service discovery (if configured)

Verify services are running:
```bash
docker ps
```

## Step 3: Build and Start Backend Services

### Auth Service

```bash
cd auth-service
mvn clean install
mvn spring-boot:run
```

Auth service will start on **http://localhost:8081**

### Booking Service

Open a new terminal:

```bash
cd booking-service
mvn clean install
mvn spring-boot:run
```

Booking service will start on **http://localhost:8082**

### Notification Service

Open a new terminal:

```bash
cd notification-service
mvn clean install
mvn spring-boot:run
```

Notification service will start on **http://localhost:8083**

### API Gateway

Open a new terminal:

```bash
cd api-gateway
mvn clean install
mvn spring-boot:run
```

API Gateway will start on **http://localhost:8080**

## Step 4: Build and Start Frontend

Open a new terminal:

```bash
cd frontend
npm install
ng serve
```

Frontend will start on **http://localhost:4200**

## Step 5: Access the Application

Open your browser and navigate to: **http://localhost:4200**

### Default Credentials

You can register a new user using the registration form.

## Verification

### Check Backend Services

1. **Auth Service**: http://localhost:8081/swagger-ui.html
2. **Booking Service**: http://localhost:8082/swagger-ui.html
3. **Notification Service**: http://localhost:8083/swagger-ui.html
4. **API Gateway**: http://localhost:8080

### Check Infrastructure

1. **RabbitMQ Management**: http://localhost:15672
   - Username: `admin`
   - Password: `admin`

2. **PostgreSQL Databases**:
   - Auth DB: `localhost:5432`
   - Booking DB: `localhost:5433`
   - Notification DB: `localhost:5434`

## Troubleshooting

### Port Already in Use

If you encounter port conflicts:

1. Stop the service using that port
2. Or modify the port in `application.yml` file

### Database Connection Issues

Ensure Docker containers are running:
```bash
docker-compose ps
docker-compose logs
```

### RabbitMQ Connection Issues

If you see errors like `Connection refused: getsockopt` or `AmqpConnectException` in your logs:

1. **Check if RabbitMQ is running:**
   ```bash
   docker ps | grep rabbitmq
   ```

2. **Start RabbitMQ if it's not running:**
   ```bash
   docker-compose up -d rabbitmq
   ```

3. **Verify RabbitMQ is accessible:**
   - Management UI: http://localhost:15672
   - Username: `admin`
   - Password: `admin`

4. **Check RabbitMQ logs:**
   ```bash
   docker-compose logs rabbitmq
   ```

5. **If RabbitMQ fails to start, remove and recreate:**
   ```bash
   docker-compose down rabbitmq
   docker volume rm appointment-scheduling-system_rabbitmq_data
   docker-compose up -d rabbitmq
   ```

**Note:** The notification service and booking service require RabbitMQ to be running. They will continuously retry connecting until RabbitMQ is available.

### CORS (Cross-Origin Resource Sharing) Errors

If you see errors like `Access to XMLHttpRequest blocked by CORS policy` or `No 'Access-Control-Allow-Origin' header is present`:

1. **Check if all services are running:**
   ```bash
   # Verify all backend services are up
   # API Gateway: http://localhost:8080
   # Auth Service: http://localhost:8081
   # Booking Service: http://localhost:8082
   # Notification Service: http://localhost:8083
   ```

2. **Restart the Booking Service** (if you just added CORS configuration):
   ```bash
   cd booking-service
   mvn clean install
   mvn spring-boot:run
   ```

3. **Restart the API Gateway** (if CORS configuration was updated):
   ```bash
   cd api-gateway
   mvn clean install
   mvn spring-boot:run
   ```

4. **Verify CORS is configured correctly:**
   - API Gateway: Should allow `http://localhost:4200`
   - Booking Service: Should allow `http://localhost:4200`
   - All services should allow OPTIONS requests (preflight)

5. **Check browser console** for specific error messages:
   - Open Developer Tools (F12)
   - Go to Console tab
   - Look for CORS-related errors

6. **If using direct service URLs** instead of the API Gateway:
   - Each service must have its own CORS configuration
   - Or use the API Gateway as the single entry point (recommended)

**Note:** The application is configured to use the API Gateway at `http://localhost:8080/api/*` as the entry point. The frontend should make requests to the gateway, not directly to individual services.

### Frontend Build Errors

Clear node_modules and reinstall:
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Email Notifications Not Working

Configure email settings in `notification-service/src/main/resources/application.yml`:

```yaml
spring:
  mail:
    username: ${MAIL_USERNAME:your-email@gmail.com}
    password: ${MAIL_PASSWORD:your-app-password}
```

**⚠️ Security Best Practice:** Use environment variables instead of hardcoding passwords:

```bash
# Windows PowerShell
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-app-password"

# Linux/Mac
export MAIL_USERNAME="your-email@gmail.com"
export MAIL_PASSWORD="your-app-password"
```

For Gmail, you may need to enable "App Passwords" in your Google account settings.

### Security Best Practices

**⚠️ Important:** For production environments, never hardcode sensitive data:

1. **Database Passwords:**
   - Use environment variables: `${DB_PASSWORD:defaultPassword}`
   - Store in secure configuration files or secrets management systems

2. **JWT Secrets:**
   - Use strong, randomly generated secrets
   - Store in environment variables: `${JWT_SECRET:your-secret}`
   - Never commit secrets to version control

3. **API Keys and Credentials:**
   - Use environment variables or secrets management
   - Example: `${RABBITMQ_PASSWORD:admin}`

4. **Configuration Files:**
   - Never commit `application.yml` with real passwords to Git
   - Use `application-dev.yml` for development
   - Use `application-prod.yml` for production (excluded from Git)
   - Store production credentials securely (e.g., AWS Secrets Manager, HashiCorp Vault)

5. **Example for Production:**
   ```yaml
   # application-prod.yml (NOT committed to Git)
   spring:
     datasource:
       password: ${DB_PASSWORD}
   jwt:
     secret: ${JWT_SECRET}
   ```

## Development Tips

1. **Hot Reload**: All Spring Boot services support hot reload. Modify code and it will auto-compile.

2. **Frontend**: Angular supports hot reload. Changes will be visible immediately in the browser.

3. **Database Changes**: Services use `ddl-auto: update` for automatic schema updates during development.

4. **Logs**: Check logs in each service's console for debugging information.

## Production Deployment

For production deployment:

1. Change `ddl-auto` from `update` to `validate`
2. Use proper database credentials
3. Configure proper JWT secrets
4. Enable HTTPS
5. Use environment variables for sensitive data
6. Build frontend: `ng build --configuration production`
7. Deploy to a web server or use Docker containers

## Docker Production Build

Create Docker images for each service:

```bash
# Build images
docker build -t auth-service:latest ./auth-service
docker build -t booking-service:latest ./booking-service
docker build -t notification-service:latest ./notification-service
docker build -t api-gateway:latest ./api-gateway

# Run with docker-compose
docker-compose up -d
```

## Support

For issues or questions, please check:
- README.md for general information
- Swagger UI for API documentation
- Logs for error messages

