// toast.js — Lightweight notification system

export const toast = {
    _container: null,

    _init() {
        if (!this._container) {
            this._container = document.createElement('div');
            this._container.id = 'toast-container';
            document.body.appendChild(this._container);
        }
    },

    _show(message, type = 'info') {
        this._init();
        const el = document.createElement('div');
        el.className = `toast toast-${type}`;
        el.innerHTML = `
      <span class="toast-icon">${type === 'success' ? '✓' : type === 'error' ? '✕' : 'ℹ'}</span>
      <span class="toast-msg">${message}</span>
    `;
        this._container.appendChild(el);

        // Animate in
        requestAnimationFrame(() => el.classList.add('toast-visible'));

        setTimeout(() => {
            el.classList.remove('toast-visible');
            el.classList.add('toast-hiding');
            setTimeout(() => el.remove(), 300);
        }, 3500);
    },

    success(msg) { this._show(msg, 'success'); },
    error(msg) { this._show(msg, 'error'); },
    info(msg) { this._show(msg, 'info'); },
};
