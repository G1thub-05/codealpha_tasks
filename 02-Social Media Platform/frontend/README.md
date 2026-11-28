# Commonroom React Frontend

React and Vite client. It automatically opens in guest mode, so there is no sign-in step. Vite forwards `/api` requests to the Spring Boot server at `http://localhost:8080`.

Start the frontend separately:

```powershell
cd frontend
npm install
npm run dev
```

Open [http://localhost:3000](http://localhost:3000). Start the Spring Boot backend separately; Vite forwards API requests to it.

## Structure

- `src/components/` contains the React UI components. Each component has a nearby CSS file.
- `src/styles/commonroom.css` contains shared page layout and responsive styles.
- `src/App.jsx` connects the components to the backend API.
- `vite.config.js` configures the React plugin and local dev server.
