const API_BASE = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:3000/api';

export const bookingService = {
  async createBooking(bookingData) {
    const res = await fetch(`${API_BASE}/bookings`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(bookingData),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to create booking');
    return data;
  },

  async getTouristBookings(touristId) {
    const res = await fetch(`${API_BASE}/bookings?touristId=${encodeURIComponent(touristId)}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to fetch tourist bookings');
    return data;
  },

  async getGuideBookings(guideId) {
    const res = await fetch(`${API_BASE}/bookings?guideId=${encodeURIComponent(guideId)}`);
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to fetch guide bookings');
    return data;
  },

  async updateBookingStatus(bookingId, status) {
    const res = await fetch(`${API_BASE}/bookings/${encodeURIComponent(bookingId)}/status`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status }),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Failed to update status');
    return data;
  },
};
