const API_BASE = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:3000/api';

export const destinationService = {
  async getSavedDestinations(userId) {
    const res = await fetch(`${API_BASE}/saved-destinations?userId=${encodeURIComponent(userId)}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to fetch saved destinations');
    return data;
  },

  async toggleSaveDestination(userId, destinationId, isSaved) {
    if (isSaved) {
      const res = await fetch(
        `${API_BASE}/saved-destinations?userId=${encodeURIComponent(userId)}&destinationId=${encodeURIComponent(destinationId)}`,
        { method: 'DELETE' }
      );
      if (!res.ok) throw new Error('Failed to remove saved destination');
      return false;
    } else {
      const res = await fetch(`${API_BASE}/saved-destinations`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ userId, destinationId }),
      });
      if (!res.ok) throw new Error('Failed to save destination');
      return true;
    }
  },
};
