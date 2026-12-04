# Nasheto Vreme Frontend (Local)

Minimal local frontend that works with the backend API.

## What it supports

- Register / login / refresh / me
- Get question of the day
- Create answer
- Create and list moments
- Upload image

## Requirements

- Node.js (installed)
- Running backend on `http://localhost:8088`

## Run locally

```bash
cd "C:/Users/t1t_vgnikolov/Desktop/nasheto-vreme/nasheto-vreme-frontend"
npm install
npm test
npm start
```

Open:

- `http://localhost:5173`

## Backend note

This frontend expects backend API base URL:

- `http://localhost:8088/api/v1`

You can change it in the page from **Backend Config**.

## Auth storage note

- Access token is stored in memory only (runtime state).
- Refresh token is handled via HttpOnly cookie from backend.
- The frontend does not persist auth state in `sessionStorage` or `localStorage`.




