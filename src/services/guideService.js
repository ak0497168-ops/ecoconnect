const API_BASE = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:3000/api';

export const guideService = {
  async getGuides() {
    const res = await fetch(`${API_BASE}/guides`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to fetch guides');
    return data;
  },

  async createGuide(guideData) {
    const res = await fetch(`${API_BASE}/guides`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(guideData),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to create guide');
    return data;
  },
};
