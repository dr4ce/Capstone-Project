// router.js — Hash-based SPA router

import { auth } from './auth.js';
import { renderLanding } from './pages/landing.js';
import { renderLogin } from './pages/login.js';
import { renderRegister } from './pages/register.js';
import { renderProviders } from './pages/providers.js';
import { renderBook } from './pages/book.js';
import { renderMyAppointments } from './pages/my-appointments.js';
import { renderAdmin } from './pages/admin.js';
import { renderClinics } from './pages/clinics.js';

const routes = {
    '#/': { render: renderLanding, public: true },
    '#/login': { render: renderLogin, public: true },
    '#/register': { render: renderRegister, public: true },
    '#/providers': { render: renderProviders, public: true },
    '#/clinics': { render: renderClinics, public: true },
    '#/book': { render: renderBook, public: false },
    '#/my-appointments': { render: renderMyAppointments, public: false },
    '#/admin': { render: renderAdmin, public: false, adminOnly: true },
};

function enforceRoleRoute(hash, loggedIn, isAdmin) {
    const normalized = (hash || '#/').split('?')[0];

    if (!loggedIn) return hash;

    if (isAdmin && normalized !== '#/admin') return '#/admin';
    if (!isAdmin && normalized === '#/admin') return '#/';

    return hash;
}

function getHash() {
    return window.location.hash || '#/';
}

function updateNavActive() {
    const hash = getHash();
    document.querySelectorAll('.nav-link').forEach(a => {
        a.classList.toggle('active', a.getAttribute('href') === hash);
    });
}

function updateNav() {
    const nav = document.getElementById('nav-links');
    if (!nav) return;
    const loggedIn = auth.isLoggedIn();
    const isAdmin = auth.isAdmin();

    let links = '';
    if (isAdmin) {
        links = `<a href="#/admin" class="nav-link">Admin</a>`;
    } else {
        links = `
            <a href="#/providers" class="nav-link">Doctors</a>
            <a href="#/clinics" class="nav-link">Clinics</a>
            ${loggedIn ? `<a href="#/book" class="nav-link">Book</a>` : ''}
            ${loggedIn ? `<a href="#/my-appointments" class="nav-link">My Appointments</a>` : ''}
        `;
    }

    nav.innerHTML = `
    ${links}
    ${loggedIn
            ? `<span class="nav-user">👤 ${auth.getFullName()}</span>
         <button class="btn btn-ghost btn-sm" id="logout-btn">Logout</button>`
            : `<a href="#/login" class="btn btn-primary btn-sm">Login</a>
         <a href="#/register" class="btn btn-outline btn-sm">Sign Up</a>`}
  `;

    const logoutBtn = document.getElementById('logout-btn');
    if (logoutBtn) logoutBtn.addEventListener('click', () => auth.logout());

    updateNavActive();
}

export function navigate(hash) {
    window.location.hash = hash;
}

export function initRouter() {
    async function route() {
        const loggedIn = auth.isLoggedIn();
        const isAdmin = auth.isAdmin();

        const enforcedHash = enforceRoleRoute(getHash(), loggedIn, isAdmin);
        if (enforcedHash !== getHash()) {
            window.location.hash = enforcedHash;
            return;
        }

        const hash = getHash();
        updateNav();

        // Normalize hash
        const normalized = hash.split('?')[0];
        const config = routes[normalized] || routes['#/'];

        // Auth guard
        if (!config.public && !auth.isLoggedIn()) {
            window.location.hash = '#/login';
            return;
        }
        if (config.adminOnly && !auth.isAdmin()) {
            window.location.hash = '#/';
            return;
        }

        const app = document.getElementById('app');
        app.innerHTML = '';
        app.classList.add('page-enter');

        try {
            await config.render(app);
        } catch (e) {
            app.innerHTML = `<div class="error-page"><h2>Something went wrong</h2><p>${e.message}</p></div>`;
        }

        setTimeout(() => app.classList.remove('page-enter'), 400);
        updateNavActive();
    }

    window.addEventListener('hashchange', route);
    route(); // initial load
}
