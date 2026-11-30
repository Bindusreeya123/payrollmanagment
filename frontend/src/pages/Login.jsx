import { useState } from 'react';
import { api } from '../api.js';

export default function Login({ onLogin }) {
  const [f, setF] = useState({ username: 'hr', password: 'hr123' });
  const [err, setErr] = useState('');

  async function submit(e) {
    e.preventDefault();
    try {
      const u = await api('/auth/login', { method: 'POST', body: f });
      localStorage.setItem('token', u.token);
      onLogin({ username: u.username, role: u.role });
    } catch (x) { setErr(x.message); }
  }

  return (
    <div className="login">
      <form onSubmit={submit} className="panel">
        <h1>Payroll</h1>
        <p className="muted">Sign in to run and approve payroll.</p>
        <label>Username<input value={f.username} onChange={(e) => setF({ ...f, username: e.target.value })} /></label>
        <label>Password<input type="password" value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></label>
        {err && <p className="error">{err}</p>}
        <button className="primary">Sign in</button>
        <p className="muted small">Demo accounts: hr / hr123 (runs payroll), manager / manager123 (approves).</p>
      </form>
    </div>
  );
}
