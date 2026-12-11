const API_BASE = '/api';

export function getToken() {
  return localStorage.getItem('preppilot_token');
}

export function setToken(token) {
  if (token) {
    localStorage.setItem('preppilot_token', token);
  } else {
    localStorage.removeItem('preppilot_token');
  }
}

export async function apiRequest(path, options = {}) {
  const token = getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (res.status === 204) return null;

  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.message || `Request failed (${res.status})`);
  }
  return data;
}
