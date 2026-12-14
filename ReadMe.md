# ContactApp - Full Stack Application

### Overview

ContactApp is a full-stack web application built to showcase my skills in Spring Boot, PostgreSQL, and TypeScript. This application allows users to manage their contacts through a user-friendly interface.

### Live Demo

#### Frontend: https://contactapp-springboot-frontend.onrender.com/

#### Backend: https://contactapp-springboot.onrender.com

### Features

✅ Full CRUD operations (Create, Read, Update, Delete) for managing contacts

✅ RESTful API with Spring Boot backend

✅ PostgreSQL database integration

✅ JWT-based registration and login endpoints

✅ TypeScript frontend with React

✅ Deployed using Render

Contact CRUD endpoints are intentionally public and do not require authentication. The JWT endpoints are not currently used by the frontend and do not protect contact operations.

### Tech Stack

#### Backend:

Spring Boot (Java 25)

PostgreSQL (Database)

Spring Data JPA

Spring Web

Docker (for deployment)

#### Frontend:

React (with TypeScript)

Vite (for fast builds)

Axios (for API calls)

Tailwind CSS (for styling)

### Setup Instructions

#### Backend (Spring Boot)

Requires JDK 25.

Clone the repository:

git clone https://github.com/TobyQuality/contactapp-springboot.git
cd contactapp-springboot/backend

Create a `.env` file in the backend directory with the Spring datasource settings:

SPRING_DATASOURCE_URL=jdbc:postgresql://your-database-host:5432/your-database?sslmode=require
SPRING_DATASOURCE_USERNAME=your-db-username
SPRING_DATASOURCE_PASSWORD=your-db-password

Set a strong JWT signing secret in the environment (at least 32 bytes):

export JWT_SECRET="$(openssl rand -base64 32)"

Configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, and `JWT_SECRET` in your deployment service. Use a JDBC URL for `SPRING_DATASOURCE_URL`; the application does not convert provider-specific `DATABASE_URL` values. `CORS_ALLOWED_ORIGINS` is an optional comma-separated list; by default, localhost and the deployed frontend are allowed. Do not commit secrets.

Database schema changes are managed with Flyway migrations in `backend/src/main/resources/db/migration`. New databases are created from the migrations. Existing non-empty databases are baselined at migration version 1 on first startup; check that their schema matches the initial migration before deploying. Add future schema changes as new versioned migrations instead of editing applied migrations.

Build and run the backend:

sh ./mvnw spring-boot:run

#### Frontend (React + TypeScript)

In a separate terminal, from the repository root, enter the frontend directory:

cd frontend
Install dependencies:

npm install

Start the frontend:

npm run dev

#### API Endpoints

Base URL: https://contactapp-springboot.onrender.com

Method

Endpoint

Description

GET

/contacts

Get all contacts

GET

/contacts/{id}

Get a specific contact (404 if it does not exist)

POST

/contacts

Create a new contact

PUT

/contacts/{id}

Update a contact

DELETE

/contacts/{id}

Delete a contact

Contact creation and update request bodies must include a non-blank `name` and a valid `email`, each no longer than 255 characters. `phone` is optional and limited to 255 characters. Invalid requests return `400 Bad Request`.

### Future Improvements

✅ Improve UI/UX with more features

✅ Deploy with a CI/CD pipeline

💡 Developed by Topias Laatu – A demonstration of Spring Boot, PostgreSQL, and TypeScript skills. 🚀
