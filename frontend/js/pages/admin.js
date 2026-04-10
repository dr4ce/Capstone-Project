// pages/admin.js — Admin dashboard

import { api } from '../api.js';
import { toast } from '../toast.js';

const STATUS_CLASS = {
    PENDING: 'status-pending',
    CONFIRMED: 'status-confirmed',
    CANCELLED: 'status-cancelled',
    COMPLETED: 'status-completed',
};

const STATUSES = ['PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED'];

function formatDT(iso) {
    if (!iso) return '—';
    return new Date(iso).toLocaleString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
}

export async function renderAdmin(container) {
    container.innerHTML = `
    <div class="page-header">
      <h1>🛡 Admin Dashboard</h1>
      <p>Manage all appointments across all clinics</p>
    </div>
    <div class="admin-filters glass-card">
      <div class="filter-row">
        <div class="form-group">
          <label>Start Date</label>
          <input type="date" id="filter-start-date" class="date-input">
        </div>
        <div class="form-group">
          <label>End Date</label>
          <input type="date" id="filter-end-date" class="date-input">
        </div>
        <div class="form-group">
          <label>Filter by Doctor</label>
          <select id="filter-provider" class="select-input">
            <option value="">All Doctors</option>
          </select>
        </div>
        <div class="filter-actions">
          <button class="btn btn-primary" id="apply-filters">Apply</button>
          <button class="btn btn-ghost" id="clear-filters">Clear</button>
        </div>
      </div>
    </div>
    <div class="admin-stats" id="admin-stats"></div>
    <div id="admin-table-wrap" class="admin-table-wrap glass-card">
      <div class="step-loading"><span class="spinner-lg"></span><p>Loading appointments...</p></div>
    </div>
  `;

    // Load providers for filter dropdown
    try {
        const providers = await api.get('/api/providers');
        const sel = document.getElementById('filter-provider');
        providers.forEach(p => {
            sel.insertAdjacentHTML('beforeend', `<option value="${p.id}">${p.user?.fullName || 'Doctor'}</option>`);
        });
    } catch { /* ignore */ }

    async function load() {
        const startDate = document.getElementById('filter-start-date').value;
        const endDate = document.getElementById('filter-end-date').value;
        const prov = document.getElementById('filter-provider').value;

        if (startDate && endDate && startDate > endDate) {
            toast.error('Start date cannot be after end date.');
            return;
        }

        const effectiveStartDate = startDate || endDate || '';
        const effectiveEndDate = endDate || startDate || '';

        let path = '/api/appointments';
        const params = new URLSearchParams();
        if (effectiveStartDate) params.set('startDate', effectiveStartDate);
        if (effectiveEndDate) params.set('endDate', effectiveEndDate);
        if (prov) params.set('providerId', prov);
        if (params.size > 0) path += `?${params.toString()}`;

        const wrap = document.getElementById('admin-table-wrap');
        wrap.innerHTML = `<div class="step-loading"><span class="spinner-lg"></span></div>`;

        let appts;
        try {
            appts = await api.get(path);
        } catch (err) {
            wrap.innerHTML = `<div class="error-block">${err.message}</div>`;
            return;
        }

        // Stats
        const statEl = document.getElementById('admin-stats');
        const counts = { PENDING: 0, CONFIRMED: 0, COMPLETED: 0, CANCELLED: 0 };
        (appts || []).forEach(a => { if (counts[a.status] !== undefined) counts[a.status]++; });
        statEl.innerHTML = Object.entries(counts).map(([s, n]) => `
      <div class="stat-pill ${STATUS_CLASS[s]}">
        <span class="sp-count">${n}</span>
        <span class="sp-label">${s}</span>
      </div>
    `).join('');

        if (!appts || appts.length === 0) {
            wrap.innerHTML = `<div class="empty-block">No appointments found for the selected filters.</div>`;
            return;
        }

        wrap.innerHTML = `
      <table class="admin-table">
        <thead>
          <tr>
            <th>#</th>
            <th>Patient</th>
            <th>Doctor</th>
            <th>Service</th>
            <th>Date & Time</th>
            <th>Status</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          ${appts.map(a => `
            <tr data-id="${a.id}">
              <td class="td-id">${a.id}</td>
              <td>${a.patient?.fullName || '—'}</td>
              <td>${a.provider?.user?.fullName || '—'}</td>
              <td>${a.service?.name || '—'}</td>
              <td>${formatDT(a.startTime)}</td>
              <td><span class="status-badge ${STATUS_CLASS[a.status] || ''}">${a.status}</span></td>
              <td>
                <select class="status-select select-sm" data-id="${a.id}">
                  ${STATUSES.map(s => `<option value="${s}" ${a.status === s ? 'selected' : ''}>${s}</option>`).join('')}
                </select>
              </td>
            </tr>
          `).join('')}
        </tbody>
      </table>
    `;

        // Status change
        wrap.querySelectorAll('.status-select').forEach(sel => {
            sel.addEventListener('change', async () => {
                const id = sel.dataset.id;
                const status = sel.value;
                try {
                    await api.put(`/api/appointments/${id}/status?status=${status}`);
                    toast.success(`Status updated to ${status}`);
                    // Update badge in same row
                    const badge = sel.closest('tr').querySelector('.status-badge');
                    badge.className = `status-badge ${STATUS_CLASS[status] || ''}`;
                    badge.textContent = status;
                } catch (err) {
                    toast.error(err.message || 'Could not update status.');
                    load(); // reload to reset
                }
            });
        });
    }

    document.getElementById('apply-filters').addEventListener('click', load);
    document.getElementById('clear-filters').addEventListener('click', () => {
        document.getElementById('filter-start-date').value = '';
        document.getElementById('filter-end-date').value = '';
        document.getElementById('filter-provider').value = '';
        load();
    });

    await load();
}
