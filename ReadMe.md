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

✅ Secure API handling with CORS setup

✅ TypeScript frontend with React

✅ Deployed using Render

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

Create a `.env` file in the backend directory and configure database credentials:

DB_URL=jdbc:postgresql://your-database-url
DB_USERNAME=your-db-username
DB_PASSWORD=your-db-password

Set a strong JWT signing secret in the environment (at least 32 bytes):

export JWT_SECRET="$(openssl rand -base64 32)"

Configure the same `JWT_SECRET` as an environment variable in your deployment service. Do not commit the secret.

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

✅ Authentication & Authorization (JWT-based login system)

✅ Improve UI/UX with more features

✅ Deploy with a CI/CD pipeline

💡 Developed by Topias Laatu – A demonstration of Spring Boot, PostgreSQL, and TypeScript skills. 🚀
