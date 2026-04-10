# 🏥 CityHealth — Project Overview

## 🎯 What is CityHealth?

CityHealth is an **online doctor appointment booking system**. Instead of calling a clinic and waiting, a user can:

1. Register on the website
2. Browse available doctors and choose a service
3. See real-time free time slots in the doctor's schedule
4. Book an appointment at a specific time
5. Receive an email confirmation automatically

This is an **SDU Capstone Project** demonstrating a full-stack web application:
**SPA Frontend** (HTML/CSS/JS) + **Spring Boot REST API** + **MySQL Database**

---

## 🏗 Architecture

```
┌──────────────────────────────────────┐
│           BROWSER (Frontend)          │
│   HTML + CSS + Vanilla JavaScript     │
│   localhost:3000                      │
│   All files in: frontend/             │
└───────────────┬──────────────────────┘
                │  HTTP Requests (JSON)
                │  Authorization: Bearer <JWT>
                ▼
┌──────────────────────────────────────┐
│        BACKEND (Spring Boot API)      │
│   Java + Spring Security + JPA        │
│   localhost:8080                      │
│   12 REST endpoints                   │
└───────────────┬──────────────────────┘
                │  SQL Queries
                ▼
┌──────────────────────────────────────┐
│          DATABASE (MySQL)             │
│   cityhealth_db                       │
│   7 tables: users, providers,         │
│   clinics, services, schedules,       │
│   appointments, audit_logs            │
└──────────────────────────────────────┘
```

---

## 👥 User Roles

| Role | Who | What they can do |
|------|-----|-----------------|
| `ROLE_PATIENT` | Regular user | Book, view, reschedule, cancel their appointments |
| `ROLE_BRANCH_ADMIN` | Clinic admin | Everything a patient can + see all patients' appointments, change statuses |

---

## 🛤 Full Flow: From Registration to Booking

### Step 1️⃣ — Registration

User opens `http://localhost:3000/#/register` and fills out the form:
```
Full Name: Arman Serikov
Phone:     +77011112233
Email:     arman@example.kz
Password:  password123
```

Frontend sends:
```
POST http://localhost:8080/api/auth/register
Body: { email, password, fullName, phone }
```

Backend:
- ✅ Checks that email is unique
- ✅ Hashes the password with BCrypt (never stored as plain text)
- ✅ Creates a record in the `users` table with role `ROLE_PATIENT`
- ✅ Generates a JWT token (valid for 24 hours)

Backend returns:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "email": "arman@example.kz",
  "fullName": "Arman Serikov",
  "role": "ROLE_PATIENT"
}
```

Frontend:
- Saves everything to `localStorage` under the key `cityhealth_auth`
- Redirects to the doctors page `#/providers`

---

### Step 2️⃣ — Login

If the user already has an account, they go to `#/login`:
```
POST /api/auth/login
Body: { email, password }
```

Backend verifies the password via BCrypt → returns the same JSON with the token.

Frontend saves the token and redirects:
- Patient → `#/providers`
- Admin → `#/admin`

---

### Step 3️⃣ — Browsing Doctors

User sees the page `#/providers`:
```
GET /api/providers   ← public endpoint, no token needed
```

Backend returns all doctors from the `providers` table, joined with `users` (for name) and `clinics` (for clinic info).

Displayed:
- Doctor's name
- Specialty (Cardiology / Dermatology / General Practice)
- Which clinic they work at
- A "Book Now" button
- A "📅 Schedule" button — opens their working hours modal

---

### Step 4️⃣ — Booking Wizard

Clicking "Book Now" → navigates to `#/book?providerId=1`

#### Step 4.1 — Select a Doctor
The list of doctors is already loaded from `GET /api/providers`. The doctor is pre-selected from `?providerId=1` in the URL.

#### Step 4.2 — Select a Service
```
GET /api/services/provider/1
```
Returns the doctor's services:
```json
[
  { "id": 1, "name": "Cardiology Consultation", "durationMinutes": 30, "price": 75.00 },
  { "id": 2, "name": "ECG Test",               "durationMinutes": 45, "price": 100.00 },
  { "id": 3, "name": "Follow-up Visit",         "durationMinutes": 20, "price": 50.00 }
]
```

#### Step 4.3 — Pick Date & Time Slot

User selects a date, e.g. `2026-03-01`:
```
GET /api/schedules/provider/1/available-slots?date=2026-03-01
```

Backend logic:
1. Looks up the doctor's schedule for that weekday (e.g. Mon–Fri, 9:00–17:00, lunch 12–13)
2. Fetches existing appointments on that day
3. Generates 30-minute slots
4. Marks each slot as available or not

```json
[
  { "startTime": "09:00", "endTime": "09:30", "available": true  },
  { "startTime": "09:30", "endTime": "10:00", "available": false }, ← already booked
  { "startTime": "10:00", "endTime": "10:30", "available": true  }
]
```

On screen: teal buttons = free, grey/crossed out = taken.

#### Step 4.4 — Confirm Booking

User reviews the summary and clicks **"Confirm Booking"**:
```
POST /api/appointments
Authorization: Bearer eyJhbGciOiJI...
Body:
{
  "patientId":  1,
  "providerId": 1,
  "clinicId":   1,
  "serviceId":  1,
  "startTime":  "2026-03-01T09:00:00",
  "endTime":    "2026-03-01T09:30:00",
  "notes":      "Боли в груди"
}
```

Backend:
- ✅ Validates the JWT token (verifies who is making the request)
- ✅ Checks for conflicts (is the slot still free? — double-booking protection)
- ✅ Creates a record in the `appointments` table with status `PENDING`
- ✅ Sends an email confirmation to the patient (asynchronously)
- ✅ Writes to `audit_logs` (who, what, when)

Frontend: shows a success screen 🎉

---

### Step 5️⃣ — Viewing My Appointments

`#/my-appointments`:
```
GET /api/appointments/my
Authorization: Bearer <token>
```

Backend extracts `userId` from the JWT token and returns **only that patient's appointments**.

Each appointment card shows:
- Doctor, service, clinic
- Date and time
- Notes
- Status with color: 🟡 PENDING / 🟢 CONFIRMED / 🔴 CANCELLED / 🔵 COMPLETED

---

### Step 6️⃣ — Rescheduling

Clicking **"Reschedule"** opens a modal:

1. Choose a new date
2. Available slots load: `GET /api/schedules/provider/{id}/available-slots?date=...`
3. Choose a free slot
4. Click "Reschedule":
```
PUT /api/appointments/1/reschedule
Authorization: Bearer <token>
Body: {
  "newStartTime": "2026-03-05T14:00:00",
  "newEndTime":   "2026-03-05T14:30:00"
}
```

Backend checks for conflicts → updates the record → sends a reschedule email.

---

### Step 7️⃣ — Cancelling

Clicking **"Cancel"** shows a confirmation dialog:
```
DELETE /api/appointments/1
Authorization: Bearer <token>
```

Backend changes the status to `CANCELLED` → sends a cancellation email.

---

## 🛡 Admin Flow

### Login
```
admin@clinic.kz / password123
```
After login, an **"Admin"** tab appears in the navbar → redirects to `#/admin`.

### View All Appointments
```
GET /api/appointments
Authorization: Bearer <admin-token>
```
No filters = all appointments from all patients.

### Filter Appointments
```
GET /api/appointments?date=2026-03-01
GET /api/appointments?providerId=1
GET /api/appointments?date=2026-03-01&providerId=1
```

### Update Status
Directly from the table via a dropdown:
```
PUT /api/appointments/1/status?status=CONFIRMED
Authorization: Bearer <admin-token>
```
Status flow: `PENDING → CONFIRMED → COMPLETED → CANCELLED`

---

## 🔐 How JWT Authentication Works

```
User logs in
     │
     ▼
Backend creates JWT token (expires in 24h)
     │
     ▼
Frontend saves it in localStorage:
  { token: "eyJ...", userId: 1, role: "ROLE_PATIENT" }
     │
     ▼
Every request to a protected endpoint:
  Authorization: Bearer eyJ...
     │
     ▼
Backend decodes token → knows who is making the request
     │
     ▼
If token expired → router redirects to #/login
```

Logout = delete token from `localStorage`.
