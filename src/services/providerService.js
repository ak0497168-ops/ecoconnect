const API_BASE = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:3000/api';

export const profileService = {
  async getProfiles() {
    const res = await fetch(`${API_BASE}/profiles`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to fetch profiles');
    return data;
  },

  async uploadAvatar(userId, base64File) {
    const fileName = `${userId}-${Date.now()}.jpg`;
    const res = await fetch(`${API_BASE}/upload`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        file: base64File,
        fileName,
        folder: '/ecoconnect/avatars',
      }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'ImageKit upload failed');
    return data.url;
  },
};
