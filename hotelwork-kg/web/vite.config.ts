import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// /api is proxied to the Spring Boot backend, so the browser sees a single origin in dev.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: { "/api": "http://localhost:8080" } },
});
