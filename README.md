# CardCraft — Digital Business Card Platform

[![CI](https://github.com/PRANITH1804/cardcraft-digital-business-card/actions/workflows/ci.yml/badge.svg)](https://github.com/PRANITH1804/cardcraft-digital-business-card/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17+-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
![React](https://img.shields.io/badge/React-18-61dafb)

CardCraft is a full-stack web app that lets people **create, edit and share digital business cards** as a modern alternative to printed ones. Every card gets a unique public link and a **QR code**, so it can be shared by scanning, messaging, or saving straight to a phone's contacts.

## Features
## Screenshots

| Dashboard | Editor |
|---|---|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Editor](docs/screenshots/editor.png) |

![Public card with QR code](docs/screenshots/public-card.png)


| Area | What is implemented |
|---|---|
| **Create / edit / share cards** | Full CRUD for cards with a live preview, custom theme colour and shareable public page |
| **REST API** | Spring Boot REST API, JSON in / JSON out, consistent error format |
| **JWT auth & authorization** | Register / login with BCrypt-hashed passwords and signed JWTs. Users can only see and change **their own** cards |
| **QR code generation** | Server-side QR codes (ZXing) that link to the card's public page; downloadable as PNG |
| **Cloud storage** | Profile images are uploaded to **Cloudinary** through a `StorageService` abstraction, with a local-disk fallback for development |
| **Save to contacts** | Public page offers a downloadable vCard (`.vcf`) |
| **Safe by default** | Link fields accept only `http(s)` URLs, uploads are type- and size-checked, card ids of other users return 404 |

## Tech stack

- **Backend:** Java 17, Spring Boot 3.5, Spring Security 6, Spring Data JPA, JJWT, ZXing, Cloudinary SDK, H2 (swap for PostgreSQL / MySQL)
- **Frontend:** React 18, React Router 6, Vite 6, plain CSS
- **Testing / CI:** JUnit 5, MockMvc, GitHub Actions

## Architecture

```
React (Vite)  ──HTTP/JSON──▶  Spring Boot REST API  ──JPA──▶  Database (H2 / PostgreSQL)
   │                              │      │
   │  <img src=".../qr">          │      └──▶ StorageService ──▶ Cloudinary (or local disk in dev)
   └──────────────────────────────┘
                 └─ QrCodeService (ZXing) renders PNG QR codes that point to /c/{slug}
```

**How sharing works:** each card has a random 12-character `slug`. The public page lives at `/c/{slug}` in the React app; the QR code encodes exactly that URL. The slug is unguessable, so cards are only discoverable by people who were given the link.

## Getting started

**Prerequisites:** JDK 17+, Maven 3.9+, Node.js 18+.

### 1. Start the backend (port 8080)

```bash
cd backend
mvn spring-boot:run
```

By default images are saved to `./uploads` and data to a local H2 file database, so no accounts or setup are needed.

### 2. Start the frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>, sign up, create a card, then open its public page to see the QR code.

### 3. Use Cloudinary for image storage (optional)

Create a free [Cloudinary](https://cloudinary.com) account, then start the backend with:

```bash
export STORAGE_PROVIDER=cloudinary
export CLOUDINARY_CLOUD_NAME=your_cloud_name
export CLOUDINARY_API_KEY=your_api_key
export CLOUDINARY_API_SECRET=your_api_secret
mvn spring-boot:run
```

### Configuration

| Environment variable | Default | Purpose |
|---|---|---|
| `JWT_SECRET` | dev placeholder | Signing key for tokens (**set 32+ random characters in production**) |
| `PUBLIC_BASE_URL` | `http://localhost:5173` | Frontend URL used inside share links and QR codes |
| `PUBLIC_API_URL` | `http://localhost:8080` | Backend URL used for locally stored images |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Browser origins allowed to call the API |
| `STORAGE_PROVIDER` | `local` | `local` or `cloudinary` |
| `CLOUDINARY_*` | – | Cloudinary credentials (when provider is `cloudinary`) |
| `VITE_API_URL` (frontend) | empty | Backend URL in production builds (dev uses the Vite proxy) |

## API reference

Authenticated endpoints need `Authorization: Bearer <token>`.

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | – | Create an account, returns a JWT |
| POST | `/api/auth/login` | – | Log in, returns a JWT |
| GET | `/api/cards` | ✔ | List my cards |
| POST | `/api/cards` | ✔ | Create a card |
| GET | `/api/cards/{id}` | ✔ | Get one of my cards |
| PUT | `/api/cards/{id}` | ✔ | Update one of my cards |
| DELETE | `/api/cards/{id}` | ✔ | Delete one of my cards |
| POST | `/api/cards/{id}/avatar` | ✔ | Upload a profile image (`multipart/form-data`, field `file`) |
| GET | `/api/public/cards/{slug}` | – | Public card data |
| GET | `/api/public/cards/{slug}/qr?size=320` | – | QR code PNG (128–1024 px) |
| GET | `/api/public/cards/{slug}/vcard` | – | Download contact as `.vcf` |

Errors share one JSON shape (`timestamp`, `status`, `error`, `message`, `path`, optional `details` per field) and use the right HTTP status: 400 validation, 401 unauthenticated, 404 not found, 409 conflict, 413 file too large.

## Tests

```bash
cd backend && mvn test
```

The suite covers registration and login, authentication enforcement, card CRUD, **ownership isolation between users**, validation (including rejecting `javascript:` links), public card access, QR output (a unit test **decodes the generated QR image and checks it matches the original URL**), vCard escaping, and avatar upload rules.

## Project structure

```
cardcraft-digital-business-card
├── backend/                      Spring Boot API
│   └── src/main/java/com/pranith/cardcraft
│       ├── controller/           Auth, Card, PublicCard endpoints
│       ├── service/              CardService, QrCodeService, VCardService
│       ├── storage/              StorageService, CloudinaryStorageService, LocalStorageService
│       ├── security/             JWT service, filter, security + CORS config
│       ├── model/ repository/ dto/ exception/ config/
└── frontend/                     React app
    └── src
        ├── pages/                Login, Register, Dashboard, CardEditor, PublicCard
        ├── components/           Navbar, CardPreview
        └── api.js  auth.jsx      API client and auth context
```

## Possible improvements

- Card templates / layouts and multiple themes
- View and scan analytics per card
- Refresh tokens and email verification
- Deploy: backend on Render / Railway, frontend on Vercel / Netlify, PostgreSQL for the database

## Author

**Pranith N** — [LinkedIn](https://linkedin.com/in/pranith18) · [GitHub](https://github.com/PRANITH1804)
