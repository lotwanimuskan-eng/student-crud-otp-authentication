# Student CRUD and OTP Authentication System

A Spring Boot REST API for managing student records with email integration, password hashing and OTP-based login verification.

## Features

- Create, retrieve, update and delete student records
- MySQL database integration
- BCrypt password hashing
- Email and mobile number validation
- Duplicate email and mobile number prevention
- Automated welcome email after registration
- Email and password-based login
- Six-digit OTP verification through Gmail
- OTP expiration after 5 minutes
- OTP resend cooldown of 60 seconds
- Maximum 3 incorrect OTP attempts
- Prevention of OTP reuse
- Global exception handling
- Environment-based credential configuration

## Technologies Used

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Spring Mail
- BCrypt
- Postman
- Git and GitHub

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /students | Register a new student |
| GET | /students | Retrieve all students |
| GET | /students/{id} | Retrieve student by ID |
| PUT | /students/{id} | Update student details |
| DELETE | /students/{id} | Delete student |
| POST | /login | Validate credentials and send OTP |
| POST | /verifywithotp | Verify login OTP |

## Project Structure

    src/main/java/com/example/studentcrud/
    ├── controller/
    ├── dto/
    ├── exception/
    ├── model/
    ├── repository/
    ├── service/
    ├── serviceimpl/
    └── StudentcrudApplication.java

## Database Configuration

Create a MySQL database:

    CREATE DATABASE student_db;

The application uses MySQL port 3307 by default.
Update application.properties if your MySQL port differs.

## Environment Variables

Configure the following environment variables before running the application:

| Variable | Description |
|----------|-------------|
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| MAIL_USERNAME | Gmail sender address |
| MAIL_PASSWORD | Gmail App Password |

Enable two-step verification on the sender Gmail account and generate an App Password.

Never commit actual credentials to the repository.

## Running the Application

Ensure Java 21 and MySQL are installed.

Run the following command on Windows:

    mvnw.cmd spring-boot:run

Alternatively, run StudentcrudApplication.java as a Spring Boot application in STS with the required environment variables.

The application runs at:

    http://localhost:8081

## Authentication Workflow

1. Register a student using the registration endpoint.
2. A welcome email is sent to the registered email address.
3. Submit the registered email and password to the login endpoint.
4. The application validates the credentials.
5. A six-digit OTP is generated and sent through email.
6. Submit the email and OTP to the verification endpoint.
7. Successful OTP verification completes the verification process.

## Security

- Passwords are stored using BCrypt hashing.
- OTP values are stored as hashes.
- OTP expiration and attempt limits are implemented.
- Database and SMTP credentials use environment variables.
- Passwords are excluded from student API responses.

## Current Scope

This project implements backend CRUD operations and OTP-based login verification. JWT tokens, session management and authorization of CRUD endpoints are not currently implemented.

## API Testing

The REST API can be tested using Postman.
