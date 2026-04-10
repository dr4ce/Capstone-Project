// pages/providers.js

import { api } from '../api.js';
import { auth } from '../auth.js';

const SPECIALTY_ICONS = {
  'Cardiology': '❤️',
  'Dermatology': '🔬',
  'General Practice': '🩺',
  'default': '👨‍⚕️',
};

const DAY_ORDER = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
const DAY_LABELS = { MONDAY: 'Mon', TUESDAY: 'Tue', WEDNESDAY: 'Wed', THURSDAY: 'Thu', FRIDAY: 'Fri', SATURDAY: 'Sat', SUNDAY: 'Sun' };

function getIcon(specialty) {
  return SPECIALTY_ICONS[specialty] || SPECIALTY_ICONS.default;
}

function fmt12(t) {
  if (!t) return '';
  const [h, m] = t.split(':');
  const H = parseInt(h);
  return `${H > 12 ? H - 12 : H === 0 ? 12 : H}:${m} ${H >= 12 ? 'PM' : 'AM'}`;
}

function getClinicIdFromHash() {
  const hash = window.location.hash;
  const qIndex = hash.indexOf('?');
  if (qIndex === -1) return null;
  const params = new URLSearchParams(hash.slice(qIndex + 1));
  return params.get('clinicId');
}

export async function renderProviders(container) {
  const clinicId = getClinicIdFromHash();

  container.innerHTML = `
    <div class="page-header">
      <h1>Our Doctors</h1>
      <p>${clinicId ? 'Doctors available in selected clinic.' : 'Browse our team of specialists and book an appointment today.'}</p>
    </div>
    <div id="providers-grid" class="providers-grid">
      ${[1, 2, 3].map(() => `<div class="provider-card glass-card skeleton"></div>`).join('')}
    </div>

    <!-- Schedule Modal -->
    <div id="schedule-modal" class="modal-overlay hidden">
      <div class="modal glass-card schedule-modal">
        <div class="modal-header">
          <h3 id="schedule-modal-title">Doctor's Schedule</h3>
          <button class="btn-icon" id="schedule-close">✕</button>
        </div>
        <div id="schedule-body" class="schedule-body">
          <div class="step-loading"><span class="spinner-lg"></span></div>
        </div>
      </div>
    </div>
  `;

  let providers;
  try {
    providers = await api.get(clinicId ? `/api/providers?clinicId=${clinicId}` : '/api/providers');
  } catch (err) {
    document.getElementById('providers-grid').innerHTML =
      `<div class="error-block">⚠️ Could not load providers. Is the backend running?</div>`;
    return;
  }

  if (!providers || providers.length === 0) {
    document.getElementById('providers-grid').innerHTML =
      `<div class="empty-block">No doctors found for this clinic.</div>`;
    return;
  }

  const grid = document.getElementById('providers-grid');
  grid.innerHTML = providers.map(p => {
    const name = p.user?.fullName || 'Doctor';
    const clinic = p.clinic?.name || 'Clinic';
    const icon = getIcon(p.specialty);
    return `
      <div class="provider-card glass-card" data-id="${p.id}">
        <div class="provider-avatar">${icon}</div>
        <div class="provider-info">
          <h3>${name}</h3>
          <div class="provider-specialty">${p.specialty || 'General'}</div>
          <div class="provider-clinic">📍 ${clinic}</div>
        </div>
        <div class="provider-actions">
          <button class="btn btn-ghost btn-sm schedule-btn" data-id="${p.id}" data-name="${name}">
            📅 Schedule
          </button>
          ${auth.isLoggedIn()
        ? `<a href="#/book?providerId=${p.id}" class="btn btn-primary btn-sm">Book Now</a>`
        : `<a href="#/login" class="btn btn-outline btn-sm">Login to Book</a>`
      }
        </div>
      </div>
    `;
  }).join('');

  // ─── Schedule modal logic ──────────────────────────────────────────────────
  const modal = document.getElementById('schedule-modal');
  const modalTitle = document.getElementById('schedule-modal-title');
  const scheduleBody = document.getElementById('schedule-body');

  document.getElementById('schedule-close').addEventListener('click', () => {
    modal.classList.add('hidden');
  });

  modal.addEventListener('click', (e) => {
    if (e.target === modal) modal.classList.add('hidden');
  });

  document.querySelectorAll('.schedule-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
      const id = btn.dataset.id;
      const name = btn.dataset.name;
      modalTitle.textContent = `${name}'s Working Hours`;
      scheduleBody.innerHTML = `<div class="step-loading"><span class="spinner-lg"></span><p>Loading schedule...</p></div>`;
      modal.classList.remove('hidden');

      try {
        const schedules = await api.get(`/api/schedules/provider/${id}`);

        if (!schedules || schedules.length === 0) {
          scheduleBody.innerHTML = `<div class="empty-block">No schedule defined for this doctor.</div>`;
          return;
        }

        // Sort by day of week
        const sorted = [...schedules].sort((a, b) =>
          DAY_ORDER.indexOf(a.dayOfWeek) - DAY_ORDER.indexOf(b.dayOfWeek)
        );

        scheduleBody.innerHTML = `
          <div class="schedule-grid">
            ${sorted.map(s => `
              <div class="schedule-row">
                <div class="schedule-day">${DAY_LABELS[s.dayOfWeek] || s.dayOfWeek}</div>
                <div class="schedule-hours">
                  <span class="schedule-time">${fmt12(s.startTime)} – ${fmt12(s.endTime)}</span>
                  ${s.breakStart ? `
                    <span class="schedule-break">
                      🍽 Break: ${fmt12(s.breakStart)} – ${fmt12(s.breakEnd)}
                    </span>
                  ` : ''}
                </div>
              </div>
            `).join('')}
          </div>
          <div class="schedule-note">
            <span class="badge">⏱ Slots every 30 min</span>
          </div>
        `;
      } catch (err) {
        scheduleBody.innerHTML = `<div class="error-block">Could not load schedule: ${err.message}</div>`;
      }
    });
  });
}
