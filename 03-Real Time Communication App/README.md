# *AeroMeet — real-time collaboration*

<p align=justify>AeroMeet is a full-stack real-time collaboration platform designed to make online meetings and team communication easier. It provides users with a centralized environment where they can conduct video meetings, communicate through chat, share files, and collaborate using an interactive drawing board. The application is developed using React.js for the frontend and Spring Boot for the backend. React provides a responsive and user-friendly interface, while Spring Boot manages backend operations, business logic, and REST API communication.</p>

<p align=justify>The API uses file-backed H2 and a local <code>backend/data/uploads</code> folder for development. Set <code>JWT_SECRET</code> to a strong key before deployment. Use managed database and object storage for production. For a compact meeting view, the desktop layout fits the viewport; the sidebar collapse control and fullscreen control are in the top bar/stage toolbar.</p>

## *System Architecture*

The application follows a structured frontend-backend architecture.
- Frontend Layer: React.js handles UI components, user interactions, and application state.
- Backend Layer: Spring Boot manages APIs and business logic.
- Controller Layer: Handles incoming HTTP requests.
- Service Layer: Implements application-specific business logic.
- Repository Layer: Manages database operations.
- Data Layer: Handles application data persistence.

## *Technology Stack*

```text
React.js      -   Frontend development
Java          -   Backend programming
Spring Boot	  -   REST API and backend
Spring Data   -   JPA Database operations
MongoDB       -   Data persistence
Maven	      -   Dependency management
```


## *Run locally*

1. Start the API: `cd backend && mvn spring-boot:run` API: `http://localhost:8080`;
2. In another terminal start the frontend: `cd frontend && npm install && npm run dev` (web: `http://localhost:5173`).
3. Create a Google OAuth **Web application** client in Google Cloud and allow `http://localhost:5173` as a JavaScript origin.
4. Paste the same client ID once into `frontend/.env.local` on the `VITE_GOOGLE_CLIENT_ID` line. This local file is ignored by Git.
5. Start the backend from your Java IDE as `AeroMeetApplication` with the working directory set to `backend` (port 8080).
6. Spring Boot reads the same client ID from `frontend/.env.local` automatically.
7. Start the web app from your IDE's npm run configuration (Vite, port 5173). Restart Vite after changing the ID.
8. Open the Vite URL and continue with Google. The first successful Google sign-in creates the AeroMeet profile automatically;
9. participants don't need a separate AeroMeet registration. The API verifies each Google ID token before issuing its session token.

<p align=justify>Invite teammates with the room link. The API stores user profiles, room messages, and uploaded files in H2/local storage. Chat is visible to the API. WebRTC media is encrypted in transit with DTLS-SRTP; it is not application-level end-to-end encryption. Browser camera access requires HTTPS or localhost and user permission. Mesh WebRTC is intended for small rooms; a production multi-party service should use an SFU and configured TURN servers. The whiteboard shares strokes while participants are connected; files are limited to 10 MB each.</p>

## *Screenshots*
![AeroMeet](frontend/public/images/SS.png)