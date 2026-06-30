# Kurumsal Ziyaretçi ve Personel Yönetim Sistemi (VMS)

A modern, full-stack Corporate Visitor and Personnel Management System developed to track office visitors, manage personnel data, and provide real-time reporting. This project was built as part of an internship at Cybersoft, emphasizing enterprise architecture standards, RESTful API design, and decoupled full-stack development.

## Tech Stack

**Frontend:**
* Svelte
* Vite (Development Server & API Proxy)
* Tailwind CSS (Styling)
* Chart.js (Data Visualization)

**Backend:**
* Java 21 (Records, Virtual Threads)
* Quarkus (RESTEasy Reactive)
* Hibernate ORM
* PostgreSQL (Quarkus Dev Services / Docker)

## Architecture

The application operates on a decoupled architecture:
* The **Backend (Port 8080)** exposes RESTful APIs utilizing a strict layered architecture (`Entity` → `Repository` → `Service` → `Resource`).
* The **Frontend (Port 5173)** consumes these APIs via Svelte stores and the native Fetch API.
* Local development utilizes a **Vite Proxy** to seamlessly bridge the ports and bypass CORS restrictions.

## How to Run Locally

### Prerequisites
* Java 21+
* Node.js & npm
* Docker (for PostgreSQL Dev Services)

### 1. Start the Backend
Navigate to the `backend` directory and run the development server:

```bash
./mvnw clean compile quarkus:dev
``` 

### 2. Start the Frontend
Navigate to the frontend directory on a separate window:

```bash
npm install   
npm run dev
``` <-- And make sure these are here too!

The frontend will be available at http://localhost:5173