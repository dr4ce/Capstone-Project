// pages/my-appointments.js

import { api } from '../api.js';
import { toast } from '../toast.js';

const STATUS_CLASS = {
  PENDING: 'status-pending',
  CONFIRMED: 'status-confirmed',
  CANCELLED: 'status-cancelled',
  COMPLETED: 'status-completed',
};

function formatDT(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  return d.toLocaleString('en-US', {
    weekday: 'short', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
}

function formatTime(t) {
  if (!t) return '';
  const [h, m] = t.split(':');
  const H = parseInt(h);
  return `${H > 12 ? H - 12 : H === 0 ? 12 : H}:${m} ${H >= 12 ? 'PM' : 'AM'}`;
}

export async function renderMyAppointments(container) {
  const tomorrow = new Date();
  tomorrow.setDate(tomorrow.getDate() + 1);
  const minDate = tomorrow.toISOString().split('T')[0];

  container.innerHTML = `
    <div class="page-header">
      <h1>My Appointments</h1>
      <p>Manage your upcoming and past appointments</p>
    </div>
    <div id="appt-list" class="appt-list">
      <div class="step-loading"><span class="spinner-lg"></span><p>Loading...</p></div>
    </div>
    <!-- Reschedule Modal -->
    <div id="reschedule-modal" class="modal-overlay hidden">
      <div class="modal glass-card">
        <h3>Reschedule Appointment</h3>
        <div id="rs-working-days"></div>
        <div class="form-group">
          <label>New Date</label>
          <input type="date" id="rs-date" class="date-input" min="${minDate}">
        </div>
        <div id="rs-slots" class="slots-section"><p class="slots-hint">Pick a date to see available slots</p></div>
        <div id="rs-error" class="form-error hidden"></div>
        <div class="modal-actions">
          <button class="btn btn-ghost" id="rs-cancel">Cancel</button>
          <button class="btn btn-primary" id="rs-confirm" disabled>Reschedule</button>
        </div>
      </div>
    </div>
  `;

  let appointments;
  try {
    appointments = await api.get('/api/appointments/my');
  } catch (err) {
    document.getElementById('appt-list').innerHTML = `<div class="error-block">${err.message}</div>`;
    return;
  }

  renderList(appointments);

  function renderList(list) {
    const el = document.getElementById('appt-list');
    if (!list || list.length === 0) {
      el.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">📅</div>
          <h3>No appointments yet</h3>
          <p>Book your first appointment with one of our specialists.</p>
          <a href="#/book" class="btn btn-primary">Book Now</a>
        </div>
      `;
      return;
    }

    el.innerHTML = list.map(a => `
      <div class="appt-card glass-card" data-id="${a.id}">
        <div class="appt-left">
          <div class="appt-status-dot ${STATUS_CLASS[a.status] || ''}"></div>
          <div class="appt-icon">
            ${a.specialty === 'Cardiology' ? '❤️' : a.specialty === 'Dermatology' ? '🔬' : '🩺'}
          </div>
        </div>
        <div class="appt-info">
          <div class="appt-doctor">${a.providerName || 'Doctor'}</div>
          <div class="appt-service">${a.serviceName || 'Appointment'} — ${a.clinicName || ''}</div>
          <div class="appt-time">📅 ${formatDT(a.startTime)}</div>
          ${a.notes ? `<div class="appt-notes">📝 ${a.notes}</div>` : ''}
        </div>
        <div class="appt-right">
          <span class="status-badge ${STATUS_CLASS[a.status] || ''}">${a.status}</span>
          ${a.status !== 'CANCELLED' && a.status !== 'COMPLETED' ? `
            <div class="appt-btns">
              <button class="btn btn-sm btn-outline reschedule-btn" data-id="${a.id}" data-provider="${a.providerId}">Reschedule</button>
              <button class="btn btn-sm btn-danger cancel-btn" data-id="${a.id}">Cancel</button>
            </div>
          ` : ''}
        </div>
      </div>
    `).join('');

    // Cancel
    document.querySelectorAll('.cancel-btn').forEach(btn => {
      btn.addEventListener('click', async () => {
        if (!confirm('Are you sure you want to cancel this appointment?')) return;
        const id = btn.dataset.id;
        btn.disabled = true;
        try {
          await api.del(`/api/appointments/${id}`);
          toast.success('Appointment cancelled.');
          const cards = await api.get('/api/appointments/my');
          renderList(cards);
        } catch (err) {
          toast.error(err.message || 'Could not cancel appointment.');
          btn.disabled = false;
        }
      });
    });

    // Reschedule
    document.querySelectorAll('.reschedule-btn').forEach(btn => {
      btn.addEventListener('click', () => openReschedule(btn.dataset.id, btn.dataset.provider));
    });
  }

  // ─── Reschedule modal ──────────────────────────────────────────────────────
  let rsProviderId = null;
  let rsApptId = null;
  let rsSelectedSlot = null;
  let rsSlots = [];

  async function openReschedule(apptId, providerId) {
    rsApptId = apptId;
    rsProviderId = providerId;
    rsSelectedSlot = null;
    rsSlots = [];
    document.getElementById('rs-date').value = '';
    document.getElementById('rs-slots').innerHTML = '<p class="slots-hint">Pick a date to see available slots</p>';
    document.getElementById('rs-confirm').disabled = true;
    document.getElementById('rs-error').classList.add('hidden');
    document.getElementById('reschedule-modal').classList.remove('hidden');

    // Load provider schedule to show working days
    try {
      const schedule = await api.get(`/api/schedules/provider/${providerId}`);
      if (schedule && schedule.length > 0) {
        const workingDays = schedule.map(s => {
          const day = s.dayOfWeek;
          return day.charAt(0) + day.slice(1).toLowerCase();
        }).join(', ');
        document.getElementById('rs-working-days').innerHTML = `
          <div class="working-days-info" style="margin-bottom: 16px;">
            <span class="info-icon">📅</span>
            Doctor works on: <strong>${workingDays}</strong>
          </div>
        `;
      }
    } catch (err) {
      console.log('Could not load provider schedule');
    }
  }

  document.getElementById('rs-cancel').addEventListener('click', () => {
    document.getElementById('reschedule-modal').classList.add('hidden');
  });

  document.getElementById('rs-date').addEventListener('change', async (e) => {
    const date = e.target.value;
    const slotsEl = document.getElementById('rs-slots');
    slotsEl.innerHTML = '<div class="step-loading"><span class="spinner-lg"></span></div>';
    rsSelectedSlot = null;
    document.getElementById('rs-confirm').disabled = true;
    try {
      rsSlots = await api.get(`/api/schedules/provider/${rsProviderId}/available-slots?date=${date}`);
      if (!rsSlots || rsSlots.length === 0) {
        const selectedDate = new Date(date);
        const dayName = selectedDate.toLocaleDateString('en-US', { weekday: 'long' });
        slotsEl.innerHTML = `<div class="empty-block">
          <p>😔 No appointments available on this day.</p>
          <p class="hint-text">Doctor doesn't work on ${dayName}s. Please select a different day.</p>
        </div>`;
        return;
      }

      const availableCount = rsSlots.filter(s => s.isAvailable).length;
      if (availableCount === 0) {
        slotsEl.innerHTML = `<div class="empty-block">
          <p>📅 All time slots are fully booked for this date.</p>
          <p class="hint-text">Please choose another day to see available appointments.</p>
        </div>`;
        return;
      }

      slotsEl.innerHTML = `
        <p class="slots-label" style="margin-bottom: 12px;">${availableCount} available slots</p>
        <div class="slots-grid">
          ${rsSlots.map((s, i) => `
            <button class="slot-btn ${!s.isAvailable ? 'slot-booked' : ''}" data-idx="${i}" ${!s.isAvailable ? 'disabled' : ''}>
              ${formatTime(s.startTime)} – ${formatTime(s.endTime)}
            </button>
          `).join('')}
        </div>
      `;
      slotsEl.querySelectorAll('.slot-btn:not([disabled])').forEach(btn => {
        btn.addEventListener('click', () => {
          rsSelectedSlot = parseInt(btn.dataset.idx);
          slotsEl.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('slot-selected'));
          btn.classList.add('slot-selected');
          document.getElementById('rs-confirm').disabled = false;
        });
      });
    } catch (err) {
      console.error('Failed to load slots:', err);
      const selectedDate = new Date(date);
      const dayName = selectedDate.toLocaleDateString('en-US', { weekday: 'long' });
      slotsEl.innerHTML = `<div class="error-block">
        <p>😔 Unable to load appointments for ${dayName}.</p>
        <p class="hint-text">Doctor may not be available on this day. Please try another date.</p>
      </div>`;
    }
  });

  document.getElementById('rs-confirm').addEventListener('click', async () => {
    const btn = document.getElementById('rs-confirm');
    const errEl = document.getElementById('rs-error');
    const slot = rsSlots[rsSelectedSlot];
    const date = document.getElementById('rs-date').value;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span>';
    errEl.classList.add('hidden');
    try {
      await api.put(`/api/appointments/${rsApptId}/reschedule`, {
        newStartTime: `${date}T${slot.startTime}`,
        newEndTime: `${date}T${slot.endTime}`,
      });
      document.getElementById('reschedule-modal').classList.add('hidden');
      toast.success('Appointment rescheduled!');
      const cards = await api.get('/api/appointments/my');
      renderList(cards);
    } catch (err) {
      errEl.textContent = err.message || 'Could not reschedule.';
      errEl.classList.remove('hidden');
    } finally {
      btn.disabled = false;
      btn.textContent = 'Reschedule';
    }
  });
}
