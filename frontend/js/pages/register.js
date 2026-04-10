// pages/register.js

import { api } from '../api.js';
import { auth } from '../auth.js';
import { toast } from '../toast.js';

export function renderRegister(container) {
  if (auth.isLoggedIn()) {
    window.location.hash = '#/providers';
    return;
  }

  container.innerHTML = `
    <div class="auth-page">
      <div class="auth-card glass-card">
        <div class="auth-header">
          <div class="auth-logo">🏥</div>
          <h2>Create Account</h2>
          <p>Join CityHealth and book appointments instantly</p>
        </div>
        <form id="register-form" class="auth-form">
          <div class="form-row">
            <div class="form-group">
              <label for="fullName">Full Name</label>
              <input type="text" id="fullName" name="fullName" placeholder="Arman Serikov" required>
            </div>
            <div class="form-group">
              <label for="phone">Phone Number</label>
              <input type="tel" id="phone" name="phone" placeholder="+77011112233" required>
            </div>
          </div>
          <div class="form-group">
            <label for="email">Email Address</label>
            <input type="email" id="email" name="email" placeholder="you@example.kz" required autocomplete="email">
          </div>
          <div class="form-group">
            <label for="password">Password <span class="label-hint">(min. 6 characters)</span></label>
            <div class="input-wrapper">
              <input type="password" id="password" name="password" placeholder="••••••••" required minlength="6" autocomplete="new-password">
              <button type="button" class="toggle-pw" id="toggle-pw">👁</button>
            </div>
          </div>
          <div class="form-group">
            <label for="confirm">Confirm Password</label>
            <input type="password" id="confirm" name="confirm" placeholder="••••••••" required autocomplete="new-password">
          </div>
          <div id="register-error" class="form-error hidden"></div>
          <button type="submit" class="btn btn-primary btn-full" id="register-btn">
            <span>Create Account</span>
          </button>
        </form>
        <div class="auth-footer">
          Already have an account? <a href="#/login">Sign in</a>
        </div>
      </div>
    </div>
  `;

  document.getElementById('toggle-pw').addEventListener('click', () => {
    const pw = document.getElementById('password');
    pw.type = pw.type === 'password' ? 'text' : 'password';
  });

  const form = document.getElementById('register-form');
  const btn = document.getElementById('register-btn');
  const errEl = document.getElementById('register-error');

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errEl.classList.add('hidden');

    if (form.password.value !== form.confirm.value) {
      errEl.textContent = 'Passwords do not match.';
      errEl.classList.remove('hidden');
      return;
    }

    btn.disabled = true;
    btn.innerHTML = '<span class="spinner"></span> Creating account...';

    try {
      const data = await api.post('/api/auth/register', {
        email: form.email.value.trim(),
        password: form.password.value,
        fullName: form.fullName.value.trim(),
        phone: form.phone.value.trim(),
      });
      auth.save(data);
      toast.success('Account created! Welcome to CityHealth 🎉');
      window.location.hash = '#/providers';
    } catch (err) {
      errEl.textContent = err.message || 'Registration failed. Please try again.';
      errEl.classList.remove('hidden');
      btn.disabled = false;
      btn.innerHTML = '<span>Create Account</span>';
    }
  });
}
