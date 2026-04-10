# 📖 CityHealth Backend — Technical Documentation

---

## Architecture

The backend follows a standard 4-layer architecture:

```
Request → Controller → Service → Repository → Database
```

| Layer | Responsibility | Example |
|-------|---------------|---------|
| **Controller** | Receives HTTP requests, returns HTTP responses | `AppointmentController.java` |
| **Service** | Business logic, rules, validations | `AppointmentService.java` |
| **Repository** | Database queries | `AppointmentRepository.java` |
| **Entity** | Represents a database table | `Appointment.java` |

Additional components:
- **DTO** — request/response data objects with validation
- **JWT Filter** — intercepts every request and validates the token
- **GlobalExceptionHandler** — catches exceptions, returns structured JSON errors
- **AuditAspect (AOP)** — automatically logs critical operations
- **EmailService (@Async)** — sends emails in a background thread

---

## Database Schema

### `users`
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `email` | String | Unique, used to log in |
| `password_hash` | String | BCrypt-hashed password |
| `full_name` | String | Display name |
| `phone` | String | Phone number |
| `role` | Enum | `ROLE_PATIENT`, `ROLE_BRANCH_ADMIN`, `ROLE_PROVIDER` |

### `clinics`
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `name` | String | Clinic name |
| `address` | String | Street address |
| `h3_index` | String | H3 hexagonal geo-index (for nearby search) |
| `status` | String | `ACTIVE` or `INACTIVE` |

### `providers` (doctors)
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `user_id` | FK → users | Doctor's user account |
| `clinic_id` | FK → clinics | Which clinic they work at |
| `specialty` | String | e.g. Cardiology, Dermatology |

### `services`
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `name` | String | Service name |
| `description` | String | Details |
| `duration_minutes` | Int | How long it takes |
| `price` | Decimal | Cost |
| `provider_id` | FK → providers | Who provides it |
| `is_active` | Boolean | Whether it's available |

### `schedules` (working hours)
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `provider_id` | FK → providers | Whose schedule |
| `day_of_week` | Enum | `MONDAY` … `SUNDAY` |
| `start_time` | Time | Work start |
| `end_time` | Time | Work end |
| `break_start` | Time | Lunch break start |
| `break_end` | Time | Lunch break end |

### `appointments`
| Column | Type | Description |
|--------|------|-------------|
| `id` | Long | Primary key |
| `patient_id` | FK → users | Who booked |
| `provider_id` | FK → providers | Which doctor |
| `clinic_id` | FK → clinics | Which clinic |
| `service_id` | FK → services | Which service |
| `start_time` | DateTime | Appointment start |
| `end_time` | DateTime | Appointment end |
| `status` | Enum | `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| `notes` | String | Patient notes |

### `audit_logs`
Automatically logged on every appointment create / update / delete via Spring AOP.

---

## API Reference

### Authentication

#### `POST /api/auth/register`
```json
// Request:
{ "email": "arman@example.kz", "password": "password123", "fullName": "Arman Serikov", "phone": "+77011112233" }

// Response 200:
{ "token": "eyJhbGc...", "userId": 1, "email": "arman@example.kz", "fullName": "Arman Serikov", "role": "ROLE_PATIENT" }
```

#### `POST /api/auth/login`
```json
// Request:
{ "email": "arman@example.kz", "password": "password123" }

// Response 200: same format as register
```

---

### Providers

#### `GET /api/providers`
```json
// Response 200:
[
  {
    "id": 1,
    "specialty": "Cardiology",
    "user": { "fullName": "Dr. Berik Nurgaliyev" },
    "clinic": { "name": "Dostyk Med Central", "address": "Dostyk Ave 105, Almaty" }
  }
]
```

---

### Clinics

#### `GET /api/clinics`
```json
// Response 200:
[ { "id": 1, "name": "Central Medical Clinic", "address": "123 Main St", "status": "ACTIVE" } ]
```

#### `GET /api/clinics/nearby?lat=51.18&lng=71.44&radius=1`
Returns clinics within H3 hexagonal radius. Uses **Uber H3** spatial indexing.

---

### Services

#### `GET /api/services`
All services across all providers.

#### `GET /api/services/provider/{providerId}`
```json
// Response 200:
[ { "id": 1, "name": "Консультация кардиолога", "durationMinutes": 30, "price": 15000.00, "isActive": true } ]
```

---

### Schedules & Availability

#### `GET /api/schedules/provider/{providerId}`
```json
// Response 200:
[ { "dayOfWeek": "MONDAY", "startTime": "09:00:00", "endTime": "17:00:00", "breakStart": "12:00:00", "breakEnd": "13:00:00" } ]
```

#### `GET /api/schedules/provider/{providerId}/available-slots?date=2026-03-01`
```json
// Response 200:
[
  { "startTime": "09:00", "endTime": "09:30", "available": true  },
  { "startTime": "09:30", "endTime": "10:00", "available": false },
  { "startTime": "10:00", "endTime": "10:30", "available": true  }
]
```
`available: false` = slot is already booked or falls during break time.

---

### Appointments

#### `POST /api/appointments` — Create (Patient/Admin)
```http
Authorization: Bearer <token>
```
```json
// Request:
{ "patientId": 1, "providerId": 1, "clinicId": 1, "serviceId": 1, "startTime": "2026-03-01T09:00:00", "endTime": "2026-03-01T09:30:00", "notes": "Боли в груди" }

// Response 200: full appointment object
// Response 409: "Time slot is not available"
```

#### `GET /api/appointments/my` — My appointments (Patient only)
```http
Authorization: Bearer <patient-token>
```
```json
// Response 200:
[ { "id": 1, "patientName": "Arman Serikov", "providerName": "Dr. Berik Nurgaliyev", "serviceName": "Консультация кардиолога", "startTime": "2026-03-01T09:00:00", "status": "CONFIRMED" } ]
```

#### `PUT /api/appointments/{id}/reschedule` — Reschedule
```json
// Request:
{ "newStartTime": "2026-03-05T14:00:00", "newEndTime": "2026-03-05T14:30:00" }
```

#### `DELETE /api/appointments/{id}` — Cancel
Status changed to `CANCELLED`. Cancellation email sent.

#### `GET /api/appointments` — All appointments (Admin only)
Optional filters: `?date=2026-03-01`, `?providerId=1`, or both combined.

#### `PUT /api/appointments/{id}/status?status=CONFIRMED` — Update status (Admin only)
Valid values: `PENDING`, `CONFIRMED`, `COMPLETED`, `CANCELLED`

---

### Error Format

All errors follow the same structure:
```json
{
  "timestamp": "2026-02-27T20:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Time slot is not available. Please choose a different time.",
  "path": "/api/appointments"
}
```

| Code | Meaning |
|------|---------|
| `200` | Success |
| `400` | Validation error |
| `401` | Missing or expired token |
| `403` | Insufficient role permissions |
| `404` | Resource not found |
| `409` | Appointment time conflict |

---

## Security

### JWT Token
Created at login, valid for **24 hours**. Contains:
```json
{ "userId": 1, "email": "arman@example.kz", "role": "ROLE_PATIENT", "exp": 1709136000 }
```
Used in every protected request:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### Password Hashing
BCrypt (strength 10) — passwords are never stored in plain text.

### Access Control

| Endpoint | Public | Patient | Admin |
|----------|--------|---------|-------|
| `GET /api/providers` | ✅ | ✅ | ✅ |
| `GET /api/clinics/**` | ✅ | ✅ | ✅ |
| `GET /api/services/**` | ✅ | ✅ | ✅ |
| `GET /api/schedules/**` | ✅ | ✅ | ✅ |
| `POST /api/appointments` | ❌ | ✅ | ✅ |
| `GET /api/appointments/my` | ❌ | ✅ | ❌ |
| `GET /api/appointments` (all) | ❌ | ❌ | ✅ |
| `PUT /api/appointments/{id}/status` | ❌ | ❌ | ✅ |

---

## Key Algorithms

### Available Slots Generation
```
1. Get the doctor's schedule for the requested weekday
2. Get all existing appointments on that date
3. Generate 30-minute slots from start to end time
4. For each slot:
   - If it falls during break time → available = false
   - If it overlaps an existing appointment → available = false
5. Return the full list
```

### Double-Booking Prevention
On `POST /api/appointments`:
```
Check: does the doctor already have an appointment overlapping this time range?
If yes → throw AppointmentConflictException → HTTP 409
If no  → create the appointment
```

### Nearby Clinics (H3)
```
1. Receive user coordinates (lat, lng)
2. Convert to H3 hexagon at resolution 8
3. Get neighboring hexagons using gridDisk()
4. Find clinics whose h3_index is in the list
5. Return matching clinics
```

---

## Email Notifications

The system sends automated emails using the `EmailService` class. All email sending is **asynchronous** (marked with `@Async`), meaning it happens in a background thread and does not slow down the API response.

### When are emails sent?

-   **Booking Confirmation:** Sent immediately after a patient successfully creates an appointment (`POST /api/appointments`).
-   **Cancellation Notice:** Sent after a patient or admin cancels an appointment (`DELETE /api/appointments/{id}`).
-   **Reschedule Notice:** Sent after an appointment time is updated (`PUT /api/appointments/{id}/reschedule`).

### Technical Implementation

-   **Service:** `EmailService.java`
-   **Sender:** `JavaMailSender` (Spring Mail)
-   **Template:** Simple text emails with dynamic data (Patient Name, Provider, Time, Clinic).

---

## Configuration

`src/main/resources/application.yaml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/cityhealth_db
    username: root
    password: YOUR_PASSWORD

  mail:
    host: smtp.gmail.com
    port: 587
    username: your@gmail.com
    password: your-app-password   # Gmail App Password, not regular password

jwt:
  secret: YourSecretKey
  expiration: 86400000            # 24 hours in milliseconds
```

---

## Startup Data

On first run, `DatabaseInitializer` automatically creates:
- 3 clinics
- 3 doctors with specialties and schedules
- 9 services
- 7 user accounts (patients + admin)
- 3 sample appointments

---

**SDU University — Capstone Project 2026**  
Team: Dias Zhakayev · Baubek Bolat · Sultanmurat Murzaliev · Madi Saktagan
