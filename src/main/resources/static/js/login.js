const form = document.getElementById('login-form');
const errorBox = document.getElementById('login-error');
const button = document.getElementById('login-btn');

// Already logged in? Go straight to your portal.
fetch('/api/auth/me', { credentials: 'same-origin' })
  .then(res => res.ok ? res.json() : null)
  .then(user => { if (user) window.location.href = user.homeUrl; })
  .catch(() => {});

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  errorBox.classList.add('d-none');
  const username = document.getElementById('username').value.trim();
  const password = document.getElementById('password').value;
  if (!username || !password) {
    errorBox.textContent = 'Enter your username and password.';
    errorBox.classList.remove('d-none');
    return;
  }
  button.disabled = true;
  button.textContent = 'Logging in…';
  try {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    const data = await res.json().catch(() => null);
    if (!res.ok) throw new Error((data && data.message) || 'Login failed');
    window.location.href = data.homeUrl;
  } catch (err) {
    errorBox.textContent = err.message;
    errorBox.classList.remove('d-none');
    button.disabled = false;
    button.textContent = 'Log in';
  }
});
