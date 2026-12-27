const API_BASE = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:3000/api';

let currentToken = null;
let currentUser = null;

export const authService = {
  async signUp(email, password, fullName, role = 'tourist', phone = '', district = 'Ranchi') {
    const res = await fetch(`${API_BASE}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password, fullName, role, phone, district }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Registration failed');
    currentToken = data.token;
    currentUser = data.user;
    return data;
  },

  async signIn(identifier, password, role = 'tourist') {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ identifier, password, role }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Login failed');
    currentToken = data.token;
    currentUser = data.user;
    return data;
  },

  async signOut() {
    currentToken = null;
    currentUser = null;
  },

  async getCurrentSession() {
    if (!currentToken) return null;
    return { token: currentToken, user: currentUser };
  },
};
