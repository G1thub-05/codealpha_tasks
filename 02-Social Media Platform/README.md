# *Commonroom*

<p align=justify>Commonroom is a full-stack social networking application designed to provide users with a simple and seamless platform for social interaction. The application follows a separate frontend and backend architecture, making development and maintenance easier. The frontend is developed using React.js and Vite, while the backend is powered by Java Spring Boot. When users open the application, a guest profile is automatically created, allowing them to access the platform without requiring signup or login.</p>

## *Key Features*
- Automatic Guest Profile: Creates a guest profile automatically when the application starts.
- No Authentication Required: Users can access the application without signup or login.
- Social Interactions: Supports social actions through backend REST APIs.
- REST API Integration: Enables communication between frontend and backend.
- Database Management: Uses H2 database to store and manage application data.
- Separate Architecture: Maintains independent frontend and backend folders.

## *Run locally*

1. Start the API: `cd backend && mvn spring-boot:run` API: `http://localhost:8080`;
2. In another terminal start the frontend: `cd frontend && npm install && npm run dev` (web: `http://localhost:3000`).
3. Backend details [backend/README.md](backend/README.md) and frontend details [frontend/README.md](frontend/README.md).

## *Screenshots*
![Commonroom](frontend/public/images/img.png)