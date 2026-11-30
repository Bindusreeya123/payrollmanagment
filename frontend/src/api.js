export async function api(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token');
  const res = await fetch('/api' + path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (!res.ok) {
    let msg = res.statusText;
    try { msg = (await res.json()).message || msg; } catch { /* no body */ }
    if (res.status === 401 && path !== '/auth/login') { localStorage.clear(); location.reload(); }
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json().catch(() => null);
}

export const money = (n) =>
  Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

export const monthLabel = (m) =>
  new Date(m + '-01').toLocaleDateString('en-GB', { month: 'long', year: 'numeric' });

export const currentMonth = () => new Date().toISOString().slice(0, 7);
