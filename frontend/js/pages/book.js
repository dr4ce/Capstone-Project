// pages/book.js — 4-step booking wizard

import { api } from '../api.js';
import { auth } from '../auth.js';
import { toast } from '../toast.js';

function getQueryParam(name) {
  const hash = window.location.hash;
  const qIndex = hash.indexOf('?');
  if (qIndex === -1) return null;
  const params = new URLSearchParams(hash.slice(qIndex + 1));
  return params.get(name);
}

function formatTime(t) {
  if (!t) return '';
  const [h, m] = t.split(':');
  const H = parseInt(h);
  return `${H > 12 ? H - 12 : H === 0 ? 12 : H}:${m} ${H >= 12 ? 'PM' : 'AM'}`;
}

function formatDate(d) {
  return new Date(d).toLocaleDateString('en-US', { weekday: 'long', month: 'long', day: 'numeric', year: 'numeric' });
}

export async function renderBook(container) {
  const state = {
    step: 1,
    provider: null,
    service: null,
    date: null,
    slot: null,
    providers: [],
    services: [],
    slots: [],
    clinics: [],
  };

  // Pre-select provider from query param
  const preProviderId = getQueryParam('providerId');

  function renderStep() {
    container.innerHTML = `
      <div class="book-page">
        <div class="book-header">
          <h1>Book an Appointment</h1>
          <div class="stepper">
            ${['Provider', 'Service', 'Date & Time', 'Confirm'].map((label, i) => `
              <div class="step ${state.step === i + 1 ? 'active' : state.step > i + 1 ? 'done' : ''}">
                <div class="step-num">${state.step > i + 1 ? '✓' : i + 1}</div>
                <div class="step-label">${label}</div>
              </div>
              ${i < 3 ? '<div class="step-line"></div>' : ''}
            `).join('')}
          </div>
        </div>
        <div class="book-body glass-card" id="book-body"></div>
      </div>
    `;
    const body = document.getElementById('book-body');
    steps[state.step - 1](body);
  }

  // ─── Step 1: Select Provider ───────────────────────────────────────────────
  async function step1(body) {
    body.innerHTML = `<div class="step-loading"><span class="spinner-lg"></span><p>Loading doctors...</p></div>`;
    try {
      if (!state.providers.length) state.providers = await api.get('/api/providers');
    } catch {
      body.innerHTML = `<div class="error-block">Could not load providers.</div>`;
      return;
    }

    body.innerHTML = `
      <h2 class="step-title">Select a Doctor</h2>
      <div class="provider-select-grid">
        ${state.providers.map(p => `
          <div class="select-card ${state.provider?.id === p.id ? 'selected' : ''}" data-id="${p.id}">
            <div class="sc-icon">${p.specialty === 'Cardiology' ? '❤️' : p.specialty === 'Dermatology' ? '🔬' : '🩺'}</div>
            <div class="sc-info">
              <div class="sc-name">${p.user?.fullName || 'Doctor'}</div>
              <div class="sc-spec">${p.specialty || ''}</div>
              <div class="sc-clinic">📍 ${p.clinic?.name || ''}</div>
            </div>
            ${state.provider?.id === p.id ? '<div class="sc-check">✓</div>' : ''}
          </div>
        `).join('')}
      </div>
      <div class="step-actions">
        <button class="btn btn-primary" id="next-1" ${!state.provider ? 'disabled' : ''}>Next →</button>
      </div>
    `;

    body.querySelectorAll('.select-card').forEach(card => {
      card.addEventListener('click', () => {
        const id = parseInt(card.dataset.id);
        state.provider = state.providers.find(p => p.id === id);
        state.service = null; state.slot = null;

        // Remove selected class and checkmark from all cards
        body.querySelectorAll('.select-card').forEach(c => {
          c.classList.remove('selected');
          c.querySelector('.sc-check')?.remove();
        });

        // Add to clicked card
        card.classList.add('selected');
        card.insertAdjacentHTML('beforeend', '<div class="sc-check">✓</div>');
        document.getElementById('next-1').disabled = false;
      });
    });

    document.getElementById('next-1').addEventListener('click', () => {
      state.step = 2; renderStep();
    });

    // Auto-select if preset
    if (preProviderId && !state.provider) {
      const card = body.querySelector(`[data-id="${preProviderId}"]`);
      if (card) card.click();
    }
  }

  // ─── Step 2: Select Service ────────────────────────────────────────────────
  async function step2(body) {
    body.innerHTML = `<div class="step-loading"><span class="spinner-lg"></span><p>Loading services...</p></div>`;
    try {
      state.services = await api.get(`/api/services/provider/${state.provider.id}`);
    } catch {
      body.innerHTML = `<div class="error-block">Could not load services.</div>`;
      return;
    }

    body.innerHTML = `
      <h2 class="step-title">Select a Service</h2>
      <div class="service-list">
        ${state.services.map(s => `
          <div class="service-item ${state.service?.id === s.id ? 'selected' : ''}" data-id="${s.id}">
            <div class="si-info">
              <div class="si-name">${s.name}</div>
              <div class="si-desc">${s.description || ''}</div>
              <div class="si-meta">
                <span class="badge">⏱ ${s.durationMinutes} min</span>
                <span class="badge badge-teal">💰 ${s.price} тг</span>
              </div>
            </div>
            ${state.service?.id === s.id ? '<div class="sc-check">✓</div>' : ''}
          </div>
        `).join('')}
      </div>
      <div class="step-actions">
        <button class="btn btn-ghost" id="back-2">← Back</button>
        <button class="btn btn-primary" id="next-2" ${!state.service ? 'disabled' : ''}>Next →</button>
      </div>
    `;

    body.querySelectorAll('.service-item').forEach(item => {
      item.addEventListener('click', () => {
        const id = parseInt(item.dataset.id);
        state.service = state.services.find(s => s.id === id);
        state.slot = null;
        body.querySelectorAll('.service-item').forEach(i => { i.classList.remove('selected'); i.querySelector('.sc-check')?.remove(); });
        item.classList.add('selected');
        item.insertAdjacentHTML('beforeend', '<div class="sc-check">✓</div>');
        document.getElementById('next-2').disabled = false;
      });
    });

    document.getElementById('back-2').addEventListener('click', () => { state.step = 1; renderStep(); });
    document.getElementById('next-2').addEventListener('click', () => { state.step = 3; renderStep(); });
  }

  // ─── Step 3: Pick Date & Slot ──────────────────────────────────────────────
  async function step3(body) {
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    const minDate = tomorrow.toISOString().split('T')[0];

    // Auto-select tomorrow if no date chosen
    if (!state.date) {
      state.date = minDate;
    }

    // Load provider schedule to show working days
    let providerSchedule = [];
    let workingDaysText = '';
    try {
      providerSchedule = await api.get(`/api/schedules/provider/${state.provider.id}`);
      const workingDays = providerSchedule.map(s => {
        const day = s.dayOfWeek;
        return day.charAt(0) + day.slice(1).toLowerCase();
      }).join(', ');
      workingDaysText = `<div class="working-days-info">
        <span class="info-icon">📅</span>
        <strong>${state.provider.user?.fullName || 'Doctor'}</strong> works on: ${workingDays}
      </div>`;
    } catch (err) {
      console.log('Could not load provider schedule');
    }

    // Render date picker first
    body.innerHTML = `
      <h2 class="step-title">Pick Date & Time</h2>
      ${workingDaysText}
      <div class="date-picker-wrap">
        <label for="appt-date">Select Date</label>
        <input type="date" id="appt-date" class="date-input" min="${minDate}" value="${state.date || minDate}">
      </div>
      <div id="slots-section" class="slots-section">
        <p class="slots-hint">Loading available slots...</p>
      </div>
      <div class="step-actions">
        <button class="btn btn-ghost" id="back-3">← Back</button>
        <button class="btn btn-primary" id="next-3" ${!state.slot ? 'disabled' : ''}>Next →</button>
      </div>
    `;

    async function loadSlots(date) {
      const slotsSection = document.getElementById('slots-section');
      slotsSection.innerHTML = `<div class="step-loading"><span class="spinner-lg"></span></div>`;
      try {
        const slots = await api.get(`/api/schedules/provider/${state.provider.id}/available-slots?date=${date}`);
        state.slots = slots;
        console.log('Loaded slots:', slots);

        if (!slots || slots.length === 0) {
          const selectedDate = new Date(date);
          const dayName = selectedDate.toLocaleDateString('en-US', { weekday: 'long' });
          slotsSection.innerHTML = `<div class="empty-block">
            <p>😔 No appointments available on this day.</p>
            <p class="hint-text">Doctor doesn't work on ${dayName}s. Please select a different day.</p>
          </div>`;
          return;
        }

        const availableCount = slots.filter(s => s.isAvailable).length;

        if (availableCount === 0) {
          slotsSection.innerHTML = `<div class="empty-block">
            <p>📅 All time slots are fully booked for this date.</p>
            <p class="hint-text">Please choose another day to see available appointments.</p>
          </div>`;
          return;
        }

        slotsSection.innerHTML = `
          <p class="slots-label">Available Slots — ${formatDate(date)} (${availableCount} available)</p>
          <div class="slots-grid">
            ${slots.map((s, i) => `
              <button class="slot-btn ${!s.isAvailable ? 'slot-booked' : ''} ${state.slot === i ? 'slot-selected' : ''}"
                data-idx="${i}" ${!s.isAvailable ? 'disabled' : ''}>
                ${formatTime(s.startTime)} – ${formatTime(s.endTime)}
              </button>
            `).join('')}
          </div>
        `;
        slotsSection.querySelectorAll('.slot-btn:not([disabled])').forEach(btn => {
          btn.addEventListener('click', () => {
            state.slot = parseInt(btn.dataset.idx);
            slotsSection.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('slot-selected'));
            btn.classList.add('slot-selected');
            document.getElementById('next-3').disabled = false;
          });
        });
      } catch (err) {
        console.error('Failed to load slots:', err);
        const selectedDate = new Date(date);
        const dayName = selectedDate.toLocaleDateString('en-US', { weekday: 'long' });
        slotsSection.innerHTML = `<div class="error-block">
          <p>😔 Unable to load appointments for ${dayName}.</p>
          <p class="hint-text">Doctor may not be available on this day. Please try another date.</p>
        </div>`;
      }
    }

    const dateInput = document.getElementById('appt-date');
    if (state.date) loadSlots(state.date);

    dateInput.addEventListener('change', () => {
      state.date = dateInput.value;
      state.slot = null;
      document.getElementById('next-3').disabled = true;
      if (state.date) loadSlots(state.date);
    });

    document.getElementById('back-3').addEventListener('click', () => { state.step = 2; renderStep(); });
    document.getElementById('next-3').addEventListener('click', () => { state.step = 4; renderStep(); });
  }

  // ─── Step 4: Confirm ───────────────────────────────────────────────────────
  async function step4(body) {
    const slot = state.slots[state.slot];
    const dateStr = state.date;

    // Build ISO datetimes
    const startISO = `${dateStr}T${slot.startTime}`;
    const endISO = `${dateStr}T${slot.endTime}`;

    // Need clinic id — get from provider
    const clinicId = state.provider.clinic?.id;

    body.innerHTML = `
      <h2 class="step-title">Confirm Booking</h2>
      <div class="confirm-summary">
        <div class="confirm-row">
          <span class="cr-label">Doctor</span>
          <span class="cr-value">${state.provider.user?.fullName}</span>
        </div>
        <div class="confirm-row">
          <span class="cr-label">Specialty</span>
          <span class="cr-value">${state.provider.specialty}</span>
        </div>
        <div class="confirm-row">
          <span class="cr-label">Clinic</span>
          <span class="cr-value">${state.provider.clinic?.name}</span>
        </div>
        <div class="confirm-row">
          <span class="cr-label">Service</span>
          <span class="cr-value">${state.service.name} — ${state.service.price} тг</span>
        </div>
        <div class="confirm-row">
          <span class="cr-label">Date</span>
          <span class="cr-value">${formatDate(dateStr)}</span>
        </div>
        <div class="confirm-row highlight">
          <span class="cr-label">Time</span>
          <span class="cr-value">${formatTime(slot.startTime)} – ${formatTime(slot.endTime)}</span>
        </div>
      </div>
      <div class="form-group">
        <label for="notes">Notes (optional)</label>
        <textarea id="notes" class="textarea" placeholder="Any symptoms, special requests..." rows="3"></textarea>
      </div>
      <div id="confirm-error" class="form-error hidden"></div>
      <div class="step-actions">
        <button class="btn btn-ghost" id="back-4">← Back</button>
        <button class="btn btn-primary" id="confirm-btn">✓ Confirm Booking</button>
      </div>
    `;

    document.getElementById('back-4').addEventListener('click', () => { state.step = 3; renderStep(); });

    document.getElementById('confirm-btn').addEventListener('click', async () => {
      const btn = document.getElementById('confirm-btn');
      const errEl = document.getElementById('confirm-error');
      btn.disabled = true;
      btn.innerHTML = '<span class="spinner"></span> Booking...';
      errEl.classList.add('hidden');

      try {
        await api.post('/api/appointments', {
          patientId: auth.getUserId(),
          providerId: state.provider.id,
          clinicId: clinicId,
          serviceId: state.service.id,
          startTime: startISO,
          endTime: endISO,
          notes: document.getElementById('notes').value.trim(),
        });
        // Success screen
        container.innerHTML = `
          <div class="success-page">
            <div class="success-icon">🎉</div>
            <h2>Appointment Booked!</h2>
            <p>Your appointment with <strong>${state.provider.user?.fullName}</strong><br>
               on <strong>${formatDate(dateStr)}</strong> at <strong>${formatTime(slot.startTime)}</strong> is confirmed.</p>
            <p class="success-sub">A confirmation email will be sent shortly.</p>
            <div class="success-actions">
              <a href="#/my-appointments" class="btn btn-primary">View My Appointments</a>
              <a href="#/book" class="btn btn-outline">Book Another</a>
            </div>
          </div>
        `;
        toast.success('Appointment booked successfully!');
      } catch (err) {
        errEl.textContent = err.message || 'Booking failed. Please try again.';
        errEl.classList.remove('hidden');
        btn.disabled = false;
        btn.innerHTML = '✓ Confirm Booking';
      }
    });
  }

  const steps = [step1, step2, step3, step4];
  renderStep();
}
