// pages/clinics.js — Clinics listing with geolocation-based nearby search

import { api } from '../api.js';
import { toast } from '../toast.js';

const STATUS_LABEL = { ACTIVE: '✅ Active', INACTIVE: '⚫ Inactive' };

export async function renderClinics(container) {
  container.innerHTML = `
    <div class="page-header">
      <h1>Our Clinics</h1>
      <p>Find a CityHealth clinic near you across Almaty.</p>
    </div>

    <div class="clinics-toolbar glass-card">
      <div class="clinics-toolbar-left">
        <span class="toolbar-label">Showing all clinics</span>
        <span class="clinic-count" id="clinic-count"></span>
      </div>
      <button class="btn btn-primary" id="nearby-btn">
        📍 Find Nearby My Location
      </button>
    </div>

    <div id="clinics-grid" class="clinics-grid">
      ${[1,2,3].map(() => `<div class="clinic-card glass-card skeleton"></div>`).join('')}
    </div>
  `;

  let allClinics = [];

  // Load all clinics
  try {
    allClinics = await api.get('/api/clinics');
    renderCards(allClinics);
  } catch (err) {
    document.getElementById('clinics-grid').innerHTML =
      `<div class="error-block">⚠️ Could not load clinics. Is the backend running?<br><small>${err.message}</small></div>`;
    return;
  }

  // Nearby button — uses browser Geolocation API
  document.getElementById('nearby-btn').addEventListener('click', () => {
    const btn = document.getElementById('nearby-btn');
    if (!navigator.geolocation) {
      toast.error('Geolocation is not supported by your browser.');
      return;
    }

    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Getting location...';

    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        const { latitude, longitude } = pos.coords;
        try {
          const nearby = await api.get(`/api/clinics/nearby?lat=${latitude}&lng=${longitude}`);
          if (!nearby || nearby.length === 0) {
            toast.info('No clinics found near your location. Showing all clinics.');
            renderCards(allClinics);
            btn.innerHTML = '📍 Find Nearby My Location';
          } else {
            renderCards(nearby, true);
            toast.success(`Found ${nearby.length} clinic(s) near you!`);
            btn.innerHTML = '🔄 Show All Clinics';
          }
        } catch (err) {
          toast.error(err.message || 'Nearby search failed.');
          btn.innerHTML = '📍 Find Nearby My Location';
        }
        btn.disabled = false;
      },
      (err) => {
        toast.error('Location access denied. Please allow location in browser settings.');
        btn.disabled = false;
        btn.innerHTML = '📍 Find Nearby My Location';
      }
    );
  });

  // Toggle back to all
  document.getElementById('nearby-btn').addEventListener('click', function onToggle() {
    if (this.innerHTML.includes('Show All')) {
      renderCards(allClinics);
      this.innerHTML = '📍 Find Nearby My Location';
    }
  }, { once: false });

  function renderCards(list, isNearby = false) {
    const grid = document.getElementById('clinics-grid');
    const countEl = document.getElementById('clinic-count');
    countEl.textContent = `${list.length} clinic${list.length !== 1 ? 's' : ''}`;

    const btn = document.getElementById('nearby-btn');
    if (!isNearby) {
      btn.innerHTML = '📍 Find Nearby My Location';
      btn.disabled = false;
    }

    if (!list || list.length === 0) {
      grid.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">🏥</div>
          <h3>No clinics found</h3>
          <p>Try expanding the search radius or viewing all clinics.</p>
        </div>
      `;
      return;
    }

    grid.innerHTML = list.map((c, i) => `
      <div class="clinic-card glass-card" style="animation-delay: ${i * 0.07}s">
        <div class="clinic-card-header">
          <div class="clinic-icon">🏥</div>
          <div class="clinic-status-badge ${c.status === 'ACTIVE' ? 'status-confirmed' : 'status-cancelled'}">
            ${c.status === 'ACTIVE' ? 'Active' : 'Inactive'}
          </div>
        </div>
        <div class="clinic-info">
          <h3>${c.name}</h3>
          <div class="clinic-address">📍 ${c.address || 'Almaty, Kazakhstan'}</div>
          ${isNearby && c.distanceKm !== undefined ?
            `<div class="nearby-badge">📡 ${c.distanceKm} km away</div>` :
            isNearby ? '<div class="nearby-badge">📡 Near you</div>' : ''
          }
        </div>
        <div class="clinic-footer">
          <a href="#/providers?clinicId=${c.id}" class="btn btn-outline btn-sm">View doctors →</a>
        </div>
      </div>
    `).join('');
  }
}
