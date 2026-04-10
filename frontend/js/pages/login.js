// pages/login.js

import { api } from '../api.js';
import { auth } from '../auth.js';
import { toast } from '../toast.js';

export function renderLogin(container) {
  if (auth.isLoggedIn()) {
    window.location.hash = '#/providers';
    return;
  }

  container.innerHTML = `
    <div class="auth-page">
      <div class="auth-card glass-card">
        <div class="auth-header">
          <div class="auth-logo">🏥</div>
          <h2>Welcome Back</h2>
          <p>Sign in to your CityHealth account</p>
        </div>
        <form id="login-form" class="auth-form">
          <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email" placeholder="you@example.kz" required autocomplete="email">
          </div>
          <div class="form-group">
            <label for="password">Password</label>
            <div class="input-wrapper">
              <input type="password" id="password" name="password" placeholder="••••••••" required autocomplete="current-password">
              <button type="button" class="toggle-pw" id="toggle-pw">👁</button>
            </div>
          </div>
          <button type="submit" class="btn btn-primary btn-full" id="login-btn">
            <span>Sign In</span>
          </button>
        </form>
        <div class="auth-test-creds">
          <details>
            <summary>🔑 Test Credentials</summary>
            <div class="creds-list">
              <div class="cred-row" data-email="arman@example.kz" data-pw="password123">
                <span>👤 Patient</span><code>arman@example.kz</code>
              </div>
              <div class="cred-row" data-email="admin@clinic.kz" data-pw="password123">
                <span>🛡 Admin</span><code>admin@clinic.kz</code>
              </div>
            </div>
          </details>
        </div>
        <div class="auth-footer">
          Don't have an account? <a href="#/register">Sign up</a>
        </div>
      </div>
    </div>
  `;

  const form = document.getElementById('login-form');
  const btn = document.getElementById('login-btn');

  // Toggle password visibility
  document.getElementById('toggle-pw').addEventListener('click', () => {
    const pw = document.getElementById('password');
    pw.type = pw.type === 'password' ? 'text' : 'password';
  });

  // Quick-fill test credentials
  document.querySelectorAll('.cred-row').forEach(row => {
    row.addEventListener('click', () => {
      document.getElementById('email').value = row.dataset.email;
      document.getElementById('password').value = row.dataset.pw;
    });
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Signing in...';

    try {
      const data = await api.post('/api/auth/login', {
        email: form.email.value.trim(),
        password: form.password.value,
      });
      auth.save(data);
      toast.success(`Welcome back, ${data.fullName}!`);
      window.location.hash = data.role === 'ROLE_BRANCH_ADMIN' ? '#/admin' : '#/providers';
    } catch (err) {
      toast.error(err.message || 'Invalid email or password');
      btn.disabled = false;
      btn.innerHTML = '<span>Sign In</span>';
    }
  });
}
