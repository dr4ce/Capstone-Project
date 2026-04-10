# 🖥 CityHealth Frontend

A **Single-Page Application (SPA)** built with plain HTML, CSS, and Vanilla JavaScript. No frameworks, no build step — just open and run.

---

## Quick Start

> ⚠️ The backend must be running at `http://localhost:8080` first.

```bash
cd frontend
python3 -m http.server 3000
# Open http://localhost:3000
```

---

## File Structure

```
frontend/
├── index.html              # The only HTML file. Contains the navbar and <div id="app">
│                           # where all pages are rendered into.
├── app.js                  # Entry point — initializes the router.
├── styles.css              # All CSS: colors, layout, components, animations.
└── js/
    ├── api.js              # Fetch wrapper. Auto-attaches JWT Bearer header to requests.
    ├── auth.js             # JWT helpers: save, read, check expiry, logout.
    ├── router.js           # Hash-based routing (#/login, #/book…). Guards protected pages.
    ├── toast.js            # Pop-up notifications (green = success, red = error).
    └── pages/
        ├── landing.js          # Hero page with dynamic CTAs
        ├── login.js            # Login form
        ├── register.js         # Registration form
        ├── providers.js        # Doctors list + schedule modal
        ├── clinics.js          # Clinics list + geolocation nearby search
        ├── book.js             # 4-step booking wizard
        ├── my-appointments.js  # My bookings + reschedule modal + cancel
        └── admin.js            # Admin dashboard
```

---

## Pages

### 🏠 Landing (`#/`)
Hero section with headline, stats, and feature highlights.
Buttons change based on login status:
- Not logged in → "Get Started", "Browse Doctors"
- Logged in → "Book Appointment", "My Appointments"

---

### 🔑 Login (`#/login`)
- Email + password form
- Eye icon to show/hide password
- **"🔑 Test Credentials"** expandable section — click any row to auto-fill
- After login: Patient → `#/providers`, Admin → `#/admin`
- `POST /api/auth/login`

---

### 📝 Register (`#/register`)
- Full name, phone, email, password, confirm password
- Validates password match in the browser before sending
- After registration: auto-login → `#/providers`
- `POST /api/auth/register`

---

### 👨‍⚕️ Doctors (`#/providers`)
- Loads all doctors from `GET /api/providers`
- Supports clinic-scoped list from clinics page via `GET /api/providers?clinicId={id}`
- Shows skeleton loading cards while fetching
- Each card: specialty icon, name, specialty, clinic
- **"📅 Schedule"** button → modal with working hours (`GET /api/schedules/provider/{id}`)
- **"Book Now"** → goes to booking wizard with this doctor pre-selected

---

### 🏥 Clinics (`#/clinics`)
- Loads all clinics from `GET /api/clinics`
- Shows name, address, and Active/Inactive badge
- **"📍 Find Nearby My Location"** button:
  1. Browser asks permission to access location
  2. Gets coordinates from `navigator.geolocation`
  3. Sends `GET /api/clinics/nearby?lat=...&lng=...`
  4. Backend uses Uber H3 hexagonal indexing to find nearby clinics
  5. Nearby clinics are tagged with "📡 Near you"

---

### 📅 Book Appointment (`#/book`)
A 4-step wizard:

| Step | What happens | API call |
|------|-------------|---------|
| 1. Doctor | Select a doctor (pre-filled if `?providerId=` in URL) | `GET /api/providers` |
| 2. Service | Select a service offered by that doctor | `GET /api/services/provider/{id}` |
| 3. Date & Time | Pick a date, then pick a free slot | `GET /api/schedules/provider/{id}/available-slots?date=` |
| 4. Confirm | Review summary, add optional notes, submit | `POST /api/appointments` |

Free slots = teal buttons. Taken slots = grey, disabled. After confirmation → success screen 🎉

---

### 📋 My Appointments (`#/my-appointments`)
- Loads only the logged-in patient's appointments: `GET /api/appointments/my`
- Status badges: 🟡 PENDING / 🟢 CONFIRMED / 🔴 CANCELLED / 🔵 COMPLETED
- **"Reschedule"** → modal: pick new date + slot → `PUT /api/appointments/{id}/reschedule`
- **"Cancel"** → confirmation dialog → `DELETE /api/appointments/{id}`

---

### 🛡 Admin Dashboard (`#/admin`)
Visible only to `ROLE_BRANCH_ADMIN` accounts.

- All appointments in a table: patient, doctor, service, date, status
- Stats badges: count per status
- Filter by date interval (`startDate` + `endDate`) and/or doctor → `GET /api/appointments?startDate=&endDate=&providerId=`
- Inline status dropdown → `PUT /api/appointments/{id}/status`

---

## Routing

The app uses **hash-based navigation**:
```
http://localhost:3000/#/login       → login page
http://localhost:3000/#/providers   → doctors page
http://localhost:3000/#/book        → booking wizard
```

When the hash changes, `router.js` clears `<div id="app">` and renders the new page — no browser reload.

**Route guards:**
- `#/book`, `#/my-appointments` → redirects to `#/login` if not authenticated
- `#/admin` → redirects to `#/` if not an admin

---

## How Authentication Works

After login or register, the backend returns a JWT token. The frontend stores it:
```js
localStorage["cityhealth_auth"] = {
  token: "eyJhbGciOiJIUzI1NiJ9...",
  userId: 1,
  fullName: "Arman Serikov",
  role: "ROLE_PATIENT"
}
```

`api.js` automatically adds the token to every protected request:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Token expires after **24 hours** → router redirects to login.
Logout → token removed from `localStorage`.

---

## Test Accounts

Password for all: **`password123`**

| Email | Role |
|-------|------|
| `arman@example.kz` | Patient |
| `ainur.b@example.kz` | Patient |
| `admin@clinic.kz` | Admin |
