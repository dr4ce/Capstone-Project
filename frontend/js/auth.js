// auth.js — JWT storage and helpers

const AUTH_KEY = 'cityhealth_auth';

export const auth = {
  save(data) {
    localStorage.setItem(AUTH_KEY, JSON.stringify(data));
  },
  get() {
    try { return JSON.parse(localStorage.getItem(AUTH_KEY)); } catch { return null; }
  },
  getToken() { return this.get()?.token || null; },
  getUserId() { return this.get()?.userId || null; },
  getFullName() { return this.get()?.fullName || 'User'; },
  getRole() { return this.get()?.role || null; },
  isLoggedIn() {
    const token = this.getToken();
    if (!token) return false;
    return !this.isTokenExpired(token);
  },
  isAdmin() { return this.getRole() === 'ROLE_BRANCH_ADMIN'; },
  isTokenExpired(token) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return Date.now() >= payload.exp * 1000;
    } catch { return true; }
  },
  logout() {
    localStorage.removeItem(AUTH_KEY);
    window.location.hash = '#/login';
  }
};
