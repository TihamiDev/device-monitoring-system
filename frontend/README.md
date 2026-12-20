# Infrastructure Monitor frontend

React + Vite frontend for the Spring Boot API.

## Run
1. Ensure the backend is running on `http://localhost:8081`.
2. Run `npm install`.
3. Run `npm run dev` and open `http://localhost:5173`.

Vite proxies `/api` requests to the backend at port 8081.

## API routes expected
- GET/POST `/api/devices`
- GET/PUT/DELETE `/api/devices/{id}`
- POST `/api/monitoring/devices/{id}/check`
- GET `/api/monitoring/devices/{id}/history`

The UI expects camelCase fields such as `ipAddress`, `deviceType`, `monitoringEnabled`, `checkIntervalSeconds`, `checkedAt`, `reachable`, `responseTimeMs`, and `errorMessage`.
