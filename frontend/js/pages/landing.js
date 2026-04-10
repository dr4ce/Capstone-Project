// pages/landing.js

import { auth } from '../auth.js';

export function renderLanding(container) {
    container.innerHTML = `
    <section class="hero">
      <div class="hero-bg"></div>
      <div class="hero-content">
        <div class="hero-badge">🏥 Healthcare Made Simple</div>
        <h1 class="hero-title">Book Your<br><span class="gradient-text">Doctor Appointment</span><br>in Minutes</h1>
        <p class="hero-subtitle">Connect with top specialists across Almaty. No waiting rooms, no phone calls — just seamless online booking.</p>
        <div class="hero-actions">
          ${auth.isLoggedIn()
            ? `<a href="#/book" class="btn btn-primary btn-lg">Book Appointment</a>
               <a href="#/my-appointments" class="btn btn-outline btn-lg">My Appointments</a>`
            : `<a href="#/register" class="btn btn-primary btn-lg">Get Started Free</a>
               <a href="#/providers" class="btn btn-outline btn-lg">Browse Doctors</a>`
        }
        </div>
        <div class="hero-stats">
          <div class="stat"><span class="stat-num">3+</span><span class="stat-label">Clinics</span></div>
          <div class="stat"><span class="stat-num">3+</span><span class="stat-label">Specialists</span></div>
          <div class="stat"><span class="stat-num">9+</span><span class="stat-label">Services</span></div>
        </div>
      </div>
      <div class="hero-visual">
        <div class="hero-card glass-card">
          <div class="hc-header">
            <div class="hc-avatar">👨‍⚕️</div>
            <div>
              <div class="hc-name">Dr. John Smith</div>
              <div class="hc-spec">Cardiology</div>
            </div>
            <div class="hc-badge confirmed">Available</div>
          </div>
          <div class="hc-slots">
            <div class="slot-chip active">09:00</div>
            <div class="slot-chip">09:30</div>
            <div class="slot-chip active">10:00</div>
            <div class="slot-chip booked">10:30</div>
            <div class="slot-chip active">11:00</div>
            <div class="slot-chip active">11:30</div>
          </div>
          <div class="hc-footer">
            <span>📍 Central Medical Clinic</span>
          </div>
        </div>
      </div>
    </section>

    <section class="features">
      <h2 class="section-title">Why CityHealth?</h2>
      <div class="features-grid">
        <div class="feature-card glass-card">
          <div class="feature-icon">🔐</div>
          <h3>Secure & Private</h3>
          <p>Your medical data is protected with JWT authentication and BCrypt encryption.</p>
        </div>
        <div class="feature-card glass-card">
          <div class="feature-icon">⚡</div>
          <h3>Instant Booking</h3>
          <p>Real-time slot availability. No double-bookings, guaranteed conflict prevention.</p>
        </div>
        <div class="feature-card glass-card">
          <div class="feature-icon">📧</div>
          <h3>Smart Notifications</h3>
          <p>Automatic email confirmations for every booking, reschedule, and cancellation.</p>
        </div>
      </div>
    </section>
  `;
}
