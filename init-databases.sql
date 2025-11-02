-- Erstelle die benötigten Datenbanken für die Microservices
-- Führe dieses Script in deiner lokalen PostgreSQL aus (Port 5432)

-- Datenbank für Auth Service
CREATE DATABASE authdb;

-- Datenbank für Booking Service
CREATE DATABASE bookingdb;

-- Datenbank für Notification Service
CREATE DATABASE notificationdb;

-- Überprüfe, ob die Datenbanken erstellt wurden
\list


