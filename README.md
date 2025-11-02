# Appointment Scheduling System

A professional full-stack microservices application for appointment scheduling (e.g., doctor, hairdresser, coach).

## Architecture

### Microservices
- **Auth-Service**: Customer & Admin authentication and authorization
- **Booking-Service**: Appointment management and availability
- **Notification-Service**: E-Mail & In-App notifications
- **API-Gateway**: Entry point for all client requests

### Technology Stack
- **Backend**: Spring Boot 3.x
- **Frontend**: Angular 20
- **Database**: PostgreSQL
- **Message Broker**: RabbitMQ
- **Service Discovery**: Eureka
- **Docker**: Containerization

## Quick Start

### Prerequisites
- Java 17+
- Node.js 20+
- Docker & Docker Compose
- PostgreSQL

### Running the Application

1. Start infrastructure services:
```bash
docker-compose up -d
```

2. Start all microservices (in order):
```bash
cd auth-service && mvn spring-boot:run
cd booking-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

3. Start the frontend:
```bash
cd frontend && npm install && ng serve
```

Access the application at: http://localhost:4200

## Project Structure

```
appointment-scheduling-system/
├── auth-service/          # Authentication & Authorization
├── booking-service/       # Appointment Management
├── notification-service/  # Notifications
├── api-gateway/          # API Gateway
├── frontend/             # Angular 20 Frontend
└── docker-compose.yml    # Infrastructure services
```

## Features

- User authentication (Customer & Admin roles)
- Appointment booking and management
- Real-time availability checking
- Email notifications
- In-app notifications
- Professional, modern UI
- Scalable microservices architecture

## API Documentation

Once running, visit:
- API Gateway: http://localhost:8080
- Swagger UI for each service: http://localhost:{service-port}/swagger-ui.html

