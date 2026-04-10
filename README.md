# 🏥 CityHealth Booking System

Online appointment booking system for clinics. Full-stack application with a Spring Boot backend and Vanilla JavaScript frontend.

---

## ✅ Features

**Patient:**
- Register & log in
- Browse doctors and clinics
- Book appointments with real-time slot availability
- View, reschedule, and cancel bookings
- Email notifications for every action

**Admin:**
- View all patients' appointments
- Filter by date or doctor
- Update appointment statuses

---

## 🔧 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot, Spring Security, Spring Data JPA |
| Database | MySQL 8.0 |
| Auth | JWT (JSON Web Tokens), BCrypt |
| Email | JavaMailSender (Gmail SMTP) |
| Geolocation | Uber H3 (hexagonal spatial indexing) |
| Frontend | Vanilla JS (ES Modules), HTML5, CSS3 |

---

## 🚀 Quick Start

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (works on Windows, macOS, Linux)
- Потом запускай

### 1. Start the application
Open a terminal in the project root folder and run:
```bash
docker compose up --build
```

That's it! Docker will automatically:
- Download and start the MySQL database
- Build the Spring Boot backend
- Start the server on **http://localhost:8080**
- Start the frontend server on **http://localhost:3000**
- Auto-load test data (doctors, clinics, services) on first startup.

Open **http://localhost:3000** in your browser.

*(To stop the application, press `Ctrl+C` in the terminal or run `docker compose down`)*

---

## 📧 Email Configuration

To enable automated email notifications (Booking, Reschedule, Cancellation), you must use a **Gmail App Password**. Regular passwords will not work.

1.  Go to your [Google Account](https://myaccount.google.com/) → **Security**.
1.  Enable **2-Step Verification**.
1.  Search for **App passwords** in the search bar.
1.  Create a new app password (Select *Mail* and *Other* name like "CityHealth").
1.  Copy the **16-character code**.
1.  Edit `src/main/resources/application.yaml`:
    ```yaml
    spring:
      mail:
        username: your-email@gmail.com
        password: your-16-character-code-without-spaces
    ```

---

## 🔑 Test Accounts

Password for all accounts: **`password123`**

**Patients (10 users):**
- `arman@example.kz` and others like `ainur.b@example.kz`

**Admins (2 users):**
- `admin@clinic.kz`
- `manager@clinic.kz`

**Doctors (5 users):**
- `dr.nurgaliyev@clinic.kz` (Cardiologist)
- `dr.saparova@clinic.kz` (Dermatologist)
- `dr.isayev@clinic.kz` (General Practice)
- `dr.tulegenova@clinic.kz` (Pediatrician)
- `dr.smailov@clinic.kz` (Orthopedist)

**Sample Data (auto-loaded on first startup):**
- 5 clinics across Almaty
- 15 different medical services
- 20 appointments (dates relative to current day, tomorrow to 1 week ahead)

> The login page has a **"🔑 Test Credentials"** section — click any row to auto-fill the form.

---

## 📡 API Endpoints

### Authentication (no token required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create account |
| POST | `/api/auth/login` | Login, returns JWT |

### Public (no token required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/providers` | All doctors |
| GET | `/api/clinics` | All clinics |
| GET | `/api/clinics/nearby?lat=&lng=` | Nearby clinics by location |
| GET | `/api/services/provider/{id}` | Doctor's services |
| GET | `/api/services` | All services |
| GET | `/api/schedules/provider/{id}` | Doctor's working hours |
| GET | `/api/schedules/provider/{id}/available-slots?date=` | Free time slots |

### Patient (JWT required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/appointments` | Create appointment |
| GET | `/api/appointments/my` | My appointments |
| PUT | `/api/appointments/{id}/reschedule` | Reschedule |
| DELETE | `/api/appointments/{id}` | Cancel |

### Admin (Admin JWT required)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/appointments` | All appointments (filterable) |
| PUT | `/api/appointments/{id}/status` | Update status |

---

## 📁 Project Structure

```
CityHealth API/
├── src/main/java/          # Spring Boot backend
│   └── kz/sdu/cityhealth/booking/
│       ├── entity/         # Database models
│       ├── repository/     # Data access (JPA)
│       ├── service/        # Business logic
│       ├── controller/     # REST API
│       ├── security/       # JWT filter & utils
│       ├── dto/            # Request/response objects
│       ├── exception/      # Error handling
│       ├── config/         # Security & DB initializer
│       └── aop/            # Audit logging
├── frontend/               # SPA frontend
│   ├── index.html
│   ├── app.js
│   ├── styles.css
│   └── js/
│       ├── api.js, auth.js, router.js, toast.js
│       └── pages/          # One file per page
├── docs/README.md          # Backend technical docs
├── frontend/README.md      # Frontend docs
├── PROJECT_OVERVIEW.md     # Full project walkthrough
└── API_TESTING_GUIDE.md    # API request examples
```

---

## 📚 Documentation

| File | Contents |
|------|----------|
| [`docs/PROJECT_OVERVIEW.md`](docs/PROJECT_OVERVIEW.md) | Full plain-English walkthrough of the entire system |
| [`docs/README.md`](docs/README.md) | Backend: database schema, all endpoints with examples, security |
| [`frontend/README.md`](frontend/README.md) | Frontend: every page explained, routing, auth, file structure |

---

**SDU University — Capstone Project 2026**
Team: Dias Zhakayev · Baubek Bolat · Sultanmurat Murzaliev · Madi Saktagan
