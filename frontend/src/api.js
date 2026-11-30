// Small fetch wrapper around the CardCraft REST API.

export const API_BASE = import.meta.env.VITE_API_URL ?? '';
const TOKEN_KEY = 'cardcraft_token';
const USER_KEY = 'cardcraft_user';

export class ApiError extends Error {
  constructor(message, status, details) {
    super(message);
    this.status = status;
    this.details = details || {};
  }
}

export const tokenStore = {
  get: () => localStorage.getItem(TOKEN_KEY),
  getUser: () => {
    try {
      return JSON.parse(localStorage.getItem(USER_KEY));
    } catch {
      return null;
    }
  },
  set: (token, user) => {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
  },
  clear: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
};

let onUnauthorized = () => {};
export const setUnauthorizedHandler = (fn) => {
  onUnauthorized = fn;
};

async function request(path, { method = 'GET', body, formData, auth = true } = {}) {
  const headers = {};
  const token = tokenStore.get();
  if (auth && token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      method,
      headers,
      body: formData ?? (body !== undefined ? JSON.stringify(body) : undefined),
    });
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running?', 0);
  }

  if (response.status === 204) return null;

  const isJson = (response.headers.get('content-type') || '').includes('application/json');
  const data = isJson ? await response.json() : null;

  if (!response.ok) {
    if (response.status === 401 && auth && token) onUnauthorized();
    throw new ApiError(data?.message || `Request failed (${response.status})`, response.status, data?.details);
  }
  return data;
}

export const api = {
  register: (payload) => request('/api/auth/register', { method: 'POST', body: payload, auth: false }),
  login: (payload) => request('/api/auth/login', { method: 'POST', body: payload, auth: false }),

  listCards: () => request('/api/cards'),
  getCard: (id) => request(`/api/cards/${id}`),
  createCard: (payload) => request('/api/cards', { method: 'POST', body: payload }),
  updateCard: (id, payload) => request(`/api/cards/${id}`, { method: 'PUT', body: payload }),
  deleteCard: (id) => request(`/api/cards/${id}`, { method: 'DELETE' }),
  uploadAvatar: (id, file) => {
    const formData = new FormData();
    formData.append('file', file);
    return request(`/api/cards/${id}/avatar`, { method: 'POST', formData });
  },

  getPublicCard: (slug) => request(`/api/public/cards/${slug}`, { auth: false }),
};

export const qrUrl = (slug, size = 320) => `${API_BASE}/api/public/cards/${slug}/qr?size=${size}`;
export const vcardUrl = (slug) => `${API_BASE}/api/public/cards/${slug}/vcard`;
